package am.samsoft.handcode.python

import am.samsoft.handcode.course.TaskChecker
import am.samsoft.handcode.course.TaskTest
import am.samsoft.handcode.course.TestResult
import am.samsoft.handcode.sandbox.SandboxFiles
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Файлы программ ученика на настоящем Python приложения: обычный запуск пишет в папку
 * песочницы, а каждая проверка задачи работает в своей чистой временной папке.
 *
 * Запуск (нужен работающий эмулятор): gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class ProgramFilesTest {

    private val sandbox = File(
        InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
        SandboxFiles.FOLDER,
    )

    @Test
    fun runWritesToSandbox() = runOnMain {
        val file = File(sandbox, "_test_run.txt")
        file.delete()
        try {
            // Сначала проверка: она уходит во временную папку и должна вернуться обратно.
            TaskChecker(python).run("x = 1", TaskTest())
            assertNull(run("open('_test_run.txt', 'w', encoding='utf-8').write('привет')"))
            assertEquals("привет", file.readText())
        } finally {
            file.delete()
        }
    }

    @Test
    fun checksDoNotShareFiles() = runOnMain {
        val checker = TaskChecker(python)
        assertEquals(TestResult.Passed, checker.run("open('_test_check.txt', 'w').write('1')", TaskTest()))
        val second = checker.run("print(open('_test_check.txt').read())", TaskTest())
        assertTrue("$second", second is TestResult.Crashed && second.error.kind == "FileNotFoundError")
        // И в песочницу проверка ничего не пишет.
        assertFalse(File(sandbox, "_test_check.txt").exists())
    }

    @Test
    fun programSeesFileFromSetup() = runOnMain {
        val test = TaskTest(
            setup = "open('marks.txt', 'w', encoding='utf-8').write('5\\n4\\n3\\n')",
            check = "assert total == 12, total",
        )
        val program = """
            total = 0
            with open("marks.txt", encoding="utf-8") as file:
                for line in file:
                    total += int(line)
        """.trimIndent()
        assertEquals(TestResult.Passed, TaskChecker(python).run(program, test))
    }

    /** Обычный запуск, как в песочнице. Возвращает ошибку программы или null. */
    private suspend fun run(code: String): PythonError? {
        val done = CompletableDeferred<PythonError?>()
        val user = object : PythonHost.User {
            override fun onFinished(error: PythonError?) {
                done.complete(error)
            }

            override fun onInterrupted(reason: PythonHost.Interruption) {
                done.completeExceptionally(AssertionError("Программу прервали: $reason"))
            }
        }
        python.run(user, code)
        return withTimeout(TIMEOUT_MS) { done.await() }
    }

    private fun runOnMain(block: suspend () -> Unit) = runBlocking(Dispatchers.Main) { block() }

    private companion object {
        const val TIMEOUT_MS = 60_000L

        // Один Python на все тесты, как один на всё приложение. Первое обращение — из runOnMain,
        // то есть в главном потоке, как требует PythonHost.
        val python: PythonHost by lazy {
            PythonHost(InstrumentationRegistry.getInstrumentation().targetContext)
        }
    }
}
