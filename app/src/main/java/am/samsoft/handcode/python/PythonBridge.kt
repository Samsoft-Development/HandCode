package am.samsoft.handcode.python

import java.util.concurrent.BlockingQueue

/**
 * Объект, который видит Python (handcode_runner.py): через него идут print() и input().
 * Chaquopy позволяет Python вызывать публичные методы Kotlin-объектов напрямую.
 * Методы вызываются из потока Python.
 */
class PythonBridge internal constructor(
    private val output: OutputBuffer,
    private val inputLines: BlockingQueue<String>,
    private val onInputNeeded: () -> Unit,
) {
    /** Программа что-то напечатала. */
    fun write(isError: Boolean, text: String) {
        output.write(isError, text)
    }

    /** Программа вызвала input(): просим приложение показать поле ввода и ждём строку. */
    fun readLine(): String? {
        onInputNeeded()
        return try {
            inputLines.take()
        } catch (_: InterruptedException) {
            // Процесс останавливают: для программы это «конец ввода».
            null
        }
    }
}
