package am.samsoft.handcode.python

// Сообщения между приложением и процессом Python. Они идут через Binder — системный
// канал Android между процессами одного приложения. Сеть для этого не нужна.
//
// Номер запуска (runId) есть в каждом сообщении о программе: по нему приложение
// отбрасывает запоздавшие сообщения от программы, которую уже остановили.
internal object RunnerProtocol {
    // Приложение → процесс Python.
    /** Подключение. replyTo — куда процессу присылать ответы. */
    const val MSG_REGISTER = 1

    /** Запустить программу. arg1 — номер запуска, KEY_CODE — текст программы. */
    const val MSG_RUN = 2

    /** Строка, которую ввёл человек. arg1 — номер запуска, KEY_TEXT — строка. */
    const val MSG_INPUT = 3

    /**
     * Проверочный запуск для теста задачи: без консоли, ввод из теста.
     * arg1 — номер запуска, KEY_CODE — программа, KEY_INPUT — ввод, KEY_CHECK — код с assert,
     * KEY_SETUP — код, который готовит тест (например, задаёт «случайное» число).
     */
    const val MSG_CHECK = 4

    // Процесс Python → приложение.
    /** Python готов. arg1 — номер процесса (pid) для кнопки «Стоп», KEY_VERSION — версия Python. */
    const val MSG_READY = 10

    /** Python не запустился. KEY_TEXT — причина. */
    const val MSG_START_FAILED = 11

    /** Вывод программы. arg1 — номер запуска, arg2 — 1 для потока ошибок, KEY_TEXT — текст. */
    const val MSG_OUTPUT = 12

    /** Программа ждёт ввод (вызвала input()). arg1 — номер запуска. */
    const val MSG_INPUT_REQUEST = 13

    /** Программа завершилась. arg1 — номер запуска, KEY_ERROR — JSON ошибки или "". */
    const val MSG_FINISHED = 14

    /** Проверочный запуск завершился. arg1 — номер запуска, KEY_RESULT — JSON (см. handcode_runner.check). */
    const val MSG_CHECK_RESULT = 15

    /**
     * Программа нарисовала фигуры модуля draw. arg1 — номер запуска,
     * KEY_TEXT — фигуры, разделённые [DrawingBuffer.RECORD] (см. draw._encode).
     */
    const val MSG_DRAW = 16

    const val KEY_CODE = "code"
    const val KEY_TEXT = "text"
    const val KEY_VERSION = "version"
    const val KEY_ERROR = "error"
    const val KEY_INPUT = "input"
    const val KEY_CHECK = "check"
    const val KEY_SETUP = "setup"
    const val KEY_RESULT = "result"
}
