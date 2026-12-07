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

    const val KEY_CODE = "code"
    const val KEY_TEXT = "text"
    const val KEY_VERSION = "version"
    const val KEY_ERROR = "error"
}
