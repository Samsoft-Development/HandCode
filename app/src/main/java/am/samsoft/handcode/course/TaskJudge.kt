package am.samsoft.handcode.course

import am.samsoft.handcode.python.CheckRun
import am.samsoft.handcode.python.PythonError

/**
 * Где вывод программы разошёлся с ожидаемым.
 * [line] — номер строки с единицы; null в [expected] или [actual] — такой строки нет вовсе.
 */
data class OutputMismatch(val line: Int, val expected: String?, val actual: String?)

/** Итог одного теста задачи. */
sealed interface TestResult {
    data object Passed : TestResult

    /** Программа вывела не то. [output] — весь её вывод. */
    data class WrongOutput(val mismatch: OutputMismatch, val output: String) : TestResult

    /** Программа упала с ошибкой. */
    data class Crashed(val error: PythonError) : TestResult

    /** Не прошла проверка assert из теста. [message] — пояснение автора урока. */
    data class CheckFailed(val message: String) : TestResult

    /** Программа работала дольше отведённого времени — скорее всего, бесконечный цикл. */
    data object TimedOut : TestResult

    /** Программа напечатала слишком много текста. */
    data object TooMuchOutput : TestResult

    /** Процесс Python завершился сам (например, программе не хватило памяти). */
    data object PythonCrashed : TestResult
}

object TaskJudge {

    /**
     * Строки вывода для сравнения. Пробелы в конце строк и пустые строки в самом конце
     * не видны на экране, поэтому на них не спотыкаемся.
     */
    fun lines(text: String): List<String> =
        text.replace("\r\n", "\n").split('\n').map { it.trimEnd() }.dropLastWhile { it.isEmpty() }

    /** Первая строка, в которой вывод отличается от ожидаемого, или null, если всё совпало. */
    fun compare(expected: String, actual: String): OutputMismatch? {
        val want = lines(expected)
        val got = lines(actual)
        for (index in 0 until maxOf(want.size, got.size)) {
            val wantLine = want.getOrNull(index)
            val gotLine = got.getOrNull(index)
            if (wantLine != gotLine) return OutputMismatch(index + 1, wantLine, gotLine)
        }
        return null
    }

    /** Решает, прошла ли программа тест, по тому, что вернул проверочный запуск. */
    fun judge(test: TaskTest, run: CheckRun): TestResult {
        if (run.outputLimitReached) return TestResult.TooMuchOutput
        run.error?.let { return TestResult.Crashed(it) }
        test.output?.let { expected ->
            compare(expected, run.output)?.let { return TestResult.WrongOutput(it, run.output) }
        }
        run.checkMessage?.let { return TestResult.CheckFailed(it) }
        return TestResult.Passed
    }
}
