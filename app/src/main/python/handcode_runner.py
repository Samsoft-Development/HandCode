"""Запуск программы ученика внутри HandCode.

Kotlin (PythonRunnerService) вызывает run(code, bridge). Мы подменяем sys.stdout,
sys.stderr и sys.stdin так, чтобы print() отдавал текст в Kotlin, а input() брал
строку, которую человек ввёл на экране. Если программа упала, возвращаем описание
ошибки в JSON: Kotlin превратит его в объяснение по-русски.

Этот модуль выполняется в отдельном процессе Android. Остановить зависшую
программу просто: Kotlin завершает весь процесс.
"""

import builtins
import difflib
import io
import json
import sys
import traceback

# Имя «файла» программы ученика. По нему в трассировке находим строки именно его кода.
PROGRAM = "<program>"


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
    saved = sys.stdout, sys.stderr, sys.stdin
    sys.stdout = _Output(bridge, False)
    sys.stderr = _Output(bridge, True)
    sys.stdin = _Input(bridge)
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
    return ""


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
