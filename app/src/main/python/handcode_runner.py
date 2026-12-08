"""Запуск программы ученика внутри HandCode.

Kotlin (PythonRunnerService) вызывает run(code, bridge). Мы подменяем sys.stdout,
sys.stderr и sys.stdin так, чтобы print() отдавал текст в Kotlin, а input() брал
строку, которую человек ввёл на экране. Если программа упала, возвращаем описание
ошибки в JSON: Kotlin превратит его в объяснение по-русски.

Проверка задачи (check) запускает программу без экрана: ввод берётся из теста,
вывод собирается в строку, и Kotlin сравнивает его с ожидаемым.

Модуль рисования draw перед каждым запуском загружается заново. При обычном запуске
его фигуры уходят в Kotlin и рисуются на экране, при проверке — собираются в список
_drawing, который видит проверочный код задачи.

Файлы. Обычный запуск идёт в папке песочницы: open("дневник.txt", "w") создаёт файл
рядом с программами ученика, и он остаётся до следующего запуска. Проверка задачи идёт
в своей временной папке, которую стираем до и после: тесты не видят файлов друг друга
и не засоряют песочницу. Папки задаёт Kotlin через configure().

Этот модуль выполняется в отдельном процессе Android. Остановить зависшую
программу просто: Kotlin завершает весь процесс.
"""

import builtins
import difflib
import importlib
import io
import json
import os
import random
import shutil
import sys
import traceback

# Имя «файла» программы ученика. По нему в трассировке находим строки именно его кода.
PROGRAM = "<program>"
# Имя «файла» проверочного кода из теста задачи.
CHECK = "<check>"
# Имя «файла» кода, который готовит тест (setup).
SETUP = "<setup>"
# Сколько символов программа может вывести при проверке. Бесконечный print в цикле
# иначе съел бы всю память слабого телефона раньше, чем сработает ограничение времени.
CHECK_OUTPUT_LIMIT = 100_000
# Сколько фигур программа может нарисовать при проверке — по той же причине.
CHECK_SHAPES_LIMIT = 100_000

# Рабочая папка обычного запуска (песочница) и временная папка проверок.
# None — папки не заданы (например, в тестах на компьютере): работаем там, где запущены.
_home = None
_scratch = None


def configure(home, scratch):
    """Задаёт папки для файлов программ. Kotlin вызывает это один раз при старте Python."""
    global _home, _scratch
    _home = str(home)
    _scratch = str(scratch)


def _enter_home():
    """Делает папку песочницы текущей: относительные имена файлов отсчитываются от неё."""
    if _home is not None:
        os.makedirs(_home, exist_ok=True)
        os.chdir(_home)


def _clear_scratch():
    """Стирает временную папку проверок и создаёт её пустой."""
    shutil.rmtree(_scratch, ignore_errors=True)
    os.makedirs(_scratch, exist_ok=True)


def _fresh_draw(sink):
    """Загружает модуль draw заново и направляет его фигуры в sink.

    Заново — чтобы цвет и перо не перешли из прошлого запуска и чтобы ошибка вроде
    draw.color = "red" (вместо draw.color("red")) не сломала следующие программы.
    """
    sys.modules.pop("draw", None)
    module = importlib.import_module("draw")
    module._sink = sink
    return module


class _Output(io.TextIOBase):
    """Поток вывода: всё, что пишет программа, сразу отдаём в Kotlin."""

    def __init__(self, bridge, is_error):
        super().__init__()
        self._bridge = bridge
        self._is_error = is_error

    @property
    def encoding(self):
        return "utf-8"

    def writable(self):
        return True

    def isatty(self):
        return False

    def write(self, text):
        if not isinstance(text, str):
            raise TypeError(f"write() argument must be str, not {type(text).__name__}")
        if text:
            self._bridge.write(self._is_error, text)
        return len(text)

    def flush(self):
        # Буфера здесь нет: текст уже передан в Kotlin.
        pass


class _Input(io.TextIOBase):
    """Поток ввода: строку берём у Kotlin, который ждёт, пока человек её введёт."""

    def __init__(self, bridge):
        super().__init__()
        self._bridge = bridge

    @property
    def encoding(self):
        return "utf-8"

    def readable(self):
        return True

    def isatty(self):
        return False

    def readline(self, size=-1):
        line = self._bridge.readLine()
        if line is None:
            # Конец ввода: input() в этом случае выбросит EOFError.
            return ""
        return str(line) + "\n"

    def read(self, size=-1):
        # Читать «весь ввод до конца» в приложении не нужно: отдаём одну строку.
        return self.readline()


def run(code, bridge):
    """Выполняет программу. Возвращает "" при успехе или JSON с описанием ошибки."""
    # Каждый запуск начинается в папке песочницы, даже если прошлая программа сменила её через os.chdir.
    _enter_home()
    saved = sys.stdout, sys.stderr, sys.stdin
    sys.stdout = _Output(bridge, False)
    sys.stderr = _Output(bridge, True)
    sys.stdin = _Input(bridge)
    draw = _fresh_draw(None)
    draw._sink = lambda shape: bridge.draw(draw._encode(shape))
    # Каждый запуск — с чистого листа: свои глобальные переменные, как у отдельного файла.
    namespace = {"__name__": "__main__", "__builtins__": builtins}
    try:
        exec(compile(code, PROGRAM, "exec"), namespace)
    except SystemExit as exit_request:
        # exit() и sys.exit() — обычное завершение. Текст в sys.exit("...") Python печатает.
        if isinstance(exit_request.code, str):
            sys.stderr.write(exit_request.code + "\n")
    except BaseException as error:
        return json.dumps(_describe(error, code, namespace), ensure_ascii=False)
    finally:
        sys.stdout, sys.stderr, sys.stdin = saved
        draw._sink = None
    return ""


class _OutputLimit(BaseException):
    """Программа напечатала больше CHECK_OUTPUT_LIMIT символов.

    BaseException, а не Exception: обычный except Exception в программе ученика
    не должен её перехватить.
    """


class _Capture(io.TextIOBase):
    """Поток вывода для проверки: собирает текст в строку, но не больше предела."""

    def __init__(self):
        super().__init__()
        self._parts = []
        self._size = 0

    @property
    def encoding(self):
        return "utf-8"

    def writable(self):
        return True

    def isatty(self):
        return False

    def write(self, text):
        if not isinstance(text, str):
            raise TypeError(f"write() argument must be str, not {type(text).__name__}")
        self._size += len(text)
        if self._size > CHECK_OUTPUT_LIMIT:
            raise _OutputLimit()
        self._parts.append(text)
        return len(text)

    def getvalue(self):
        return "".join(self._parts)


def check(code, input_text, check_code, setup_code=""):
    """Проверочный запуск программы для одного теста задачи.

    input_text — строки для input(), check_code — код с assert (или пустая строка).
    setup_code — код, который готовит тест до запуска программы: например, делает
    «случайное» число известным заранее (random.randint = lambda a, b: 7).
    Возвращает JSON: что программа вывела, ошибку (как в run), сообщение
    непрошедшего assert и признак слишком большого вывода.
    """
    # Тест может подменить функции random. После него всё возвращаем как было:
    # в этом же процессе потом работают песочница и другие тесты.
    saved_random = dict(vars(random))
    saved_random_state = random.getstate()
    # Каждый тест — в пустой временной папке: файлы из setup и программы видны только ему.
    if _scratch is not None:
        _clear_scratch()
        os.chdir(_scratch)
    try:
        return _check(code, input_text, check_code, setup_code)
    finally:
        _restore_module(random, saved_random)
        random.setstate(saved_random_state)
        if _scratch is not None:
            _enter_home()
            shutil.rmtree(_scratch, ignore_errors=True)


def _restore_module(module, saved):
    """Возвращает модулю атрибуты, которые были в saved, и убирает добавленные."""
    current = vars(module)
    for name in [name for name in current if name not in saved]:
        delattr(module, name)
    for name, value in saved.items():
        if current.get(name) is not value:
            setattr(module, name, value)


def _check(code, input_text, check_code, setup_code):
    output = _Capture()
    errors = _Capture()
    stdin = io.StringIO(str(input_text))

    def _input(prompt=""):
        # Подсказку из input("...") при проверке не печатаем: сравнивается только то,
        # что программа выводит через print.
        line = stdin.readline()
        if not line:
            raise EOFError("EOF when reading a line")
        return line.removesuffix("\n")

    shapes = []

    def _collect(shape):
        if len(shapes) >= CHECK_SHAPES_LIMIT:
            raise _OutputLimit()
        shapes.append(shape)

    draw = _fresh_draw(_collect)

    own_builtins = dict(builtins.__dict__)
    own_builtins["input"] = _input
    namespace = {"__name__": "__main__", "__builtins__": own_builtins}
    result = {"output": "", "error": None, "checkMessage": None, "outputLimit": False}

    saved = sys.stdout, sys.stderr, sys.stdin
    sys.stdout, sys.stderr, sys.stdin = output, errors, stdin
    try:
        if str(setup_code).strip():
            # Своё пространство имён: программа не должна увидеть, например, import random
            # из подготовки теста — иначе она прошла бы тест, забыв свой import.
            exec(compile(str(setup_code), SETUP, "exec"), {"__builtins__": own_builtins})
        try:
            exec(compile(code, PROGRAM, "exec"), namespace)
        except SystemExit:
            pass
        if str(check_code).strip():
            # Проверке доступен и весь вывод программы: assert len(_output.splitlines()) >= 3,
            # и всё, что она нарисовала: фигуры-словари модуля draw (см. draw.py).
            namespace["_output"] = output.getvalue()
            namespace["_drawing"] = shapes
            try:
                exec(compile(str(check_code), CHECK, "exec"), namespace)
            except AssertionError as failed:
                # Сообщение пишет автор урока: assert add(2, 3) == 5, "add(2, 3) должна вернуть 5".
                result["checkMessage"] = str(failed)
    except _OutputLimit:
        result["outputLimit"] = True
    except BaseException as error:
        result["error"] = _describe(error, code, namespace)
    finally:
        sys.stdout, sys.stderr, sys.stdin = saved
        draw._sink = None
    # Слишком большой вывод не отправляем: он не нужен, а сообщение между процессами ограничено.
    if not result["outputLimit"]:
        result["output"] = output.getvalue()
    return json.dumps(result, ensure_ascii=False)


def _describe(error, code, namespace):
    """Собирает всё, что нужно для объяснения ошибки: тип, строку, имя, подсказку."""
    line = None
    if isinstance(error, SyntaxError) and error.filename == PROGRAM:
        line = error.lineno
    else:
        frames = [frame for frame in traceback.extract_tb(error.__traceback__)
                  if frame.filename == PROGRAM]
        if frames:
            line = frames[-1].lineno

    lines = code.splitlines()
    line_text = lines[line - 1].strip() if line and 0 < line <= len(lines) else None

    name = None
    if isinstance(error, (NameError, AttributeError, ImportError)):
        name = getattr(error, "name", None)

    message = error.msg if isinstance(error, SyntaxError) else str(error)
    # Последняя строка — то, как ошибку напечатал бы сам Python: «NameError: name 'x' ...».
    details = traceback.format_exception_only(type(error), error)[-1].strip()

    return {
        "kind": type(error).__name__,
        "message": message,
        "line": line,
        "lineText": line_text,
        "name": name if isinstance(name, str) else None,
        "suggestion": _suggest(error, name, namespace),
        "details": details,
    }


def _suggest(error, name, namespace):
    """Ищет похожее имя для подсказки «Возможно, вы имели в виду …?»."""
    if not isinstance(name, str):
        return None
    if isinstance(error, NameError):
        candidates = list(namespace) + dir(builtins)
        # Переменные функции, в которой случилась ошибка (последний кадр трассировки).
        tb = error.__traceback__
        while tb is not None and tb.tb_next is not None:
            tb = tb.tb_next
        if tb is not None:
            candidates += list(tb.tb_frame.f_locals)
    elif isinstance(error, AttributeError) and getattr(error, "obj", None) is not None:
        candidates = dir(error.obj)
    else:
        return None
    candidates = [c for c in set(candidates) if not c.startswith("_") and c != name]
    matches = difflib.get_close_matches(name, candidates, n=1, cutoff=0.6)
    return matches[0] if matches else None
