package am.samsoft.handcode.course

import am.samsoft.handcode.python.CheckRun
import am.samsoft.handcode.python.PythonError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskJudgeTest {

    @Test
    fun linesIgnoreInvisibleDifferences() {
        assertEquals(listOf("a", "b"), TaskJudge.lines("a  \r\nb\n\n\n"))
        assertEquals(listOf("", "a"), TaskJudge.lines("\na"))
        assertEquals(emptyList<String>(), TaskJudge.lines(""))
    }

    @Test
    fun sameOutput() {
        assertNull(TaskJudge.compare("Привет\nмир\n", "Привет \nмир"))
    }

    @Test
    fun differentLine() {
        assertEquals(OutputMismatch(2, "мир", "Мир"), TaskJudge.compare("Привет\nмир", "Привет\nМир"))
    }

    @Test
    fun missingLine() {
        assertEquals(OutputMismatch(2, "мир", null), TaskJudge.compare("Привет\nмир", "Привет\n"))
    }

    @Test
    fun extraLine() {
        assertEquals(OutputMismatch(2, null, "лишнее"), TaskJudge.compare("Привет", "Привет\nлишнее"))
    }

    @Test
    fun leadingSpacesMatter() {
        assertEquals(OutputMismatch(1, "5", " 5"), TaskJudge.compare("5", " 5"))
    }

    private val outputTest = TaskTest(output = "5")
    private val error = PythonError(kind = "NameError", message = "name 'x' is not defined", name = "x")

    @Test
    fun passes() {
        assertEquals(TestResult.Passed, TaskJudge.judge(outputTest, CheckRun(output = "5\n")))
    }

    @Test
    fun wrongOutput() {
        assertEquals(
            TestResult.WrongOutput(OutputMismatch(1, "5", "6"), "6\n"),
            TaskJudge.judge(outputTest, CheckRun(output = "6\n")),
        )
    }

    @Test
    fun errorBeatsOutput() {
        // Программа упала: сравнивать вывод нет смысла, важнее объяснить ошибку.
        assertEquals(TestResult.Crashed(error), TaskJudge.judge(outputTest, CheckRun(output = "", error = error)))
    }

    @Test
    fun tooMuchOutputBeatsEverything() {
        assertEquals(
            TestResult.TooMuchOutput,
            TaskJudge.judge(outputTest, CheckRun(output = "", error = error, outputLimitReached = true)),
        )
    }

    @Test
    fun failedCheck() {
        val test = TaskTest(check = "assert x == 5, 'x должен быть 5'")
        assertEquals(
            TestResult.CheckFailed("x должен быть 5"),
            TaskJudge.judge(test, CheckRun(output = "что угодно", checkMessage = "x должен быть 5")),
        )
    }

    @Test
    fun checkOnlyTestIgnoresOutput() {
        assertEquals(TestResult.Passed, TaskJudge.judge(TaskTest(check = "assert True"), CheckRun(output = "что угодно")))
    }

    @Test
    fun outputIsComparedBeforeCheck() {
        val test = TaskTest(output = "5", check = "assert x == 5")
        val result = TaskJudge.judge(test, CheckRun(output = "4", checkMessage = ""))
        assertEquals(TestResult.WrongOutput(OutputMismatch(1, "5", "4"), "4"), result)
    }
}
