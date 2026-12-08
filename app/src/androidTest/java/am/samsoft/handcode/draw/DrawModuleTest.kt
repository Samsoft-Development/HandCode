package am.samsoft.handcode.draw

import am.samsoft.handcode.course.TaskChecker
import am.samsoft.handcode.course.TaskTest
import am.samsoft.handcode.course.TestResult
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.python.PythonHost
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Модуль draw на настоящем Python 3.11 приложения: фигуры доходят из процесса Python
 * до рисунка на экране, а проверка задачи видит их в списке _drawing.
 *
 * Запуск (нужен работающий эмулятор): gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class DrawModuleTest {

    @Test
    fun drawingReachesTheScreen() = runOnMain {
        val done = CompletableDeferred<PythonError?>()
        var drawing = Drawing()
        val user = object : PythonHost.User {
            override fun onDraw(shapes: String) {
                drawing = drawing.withBatch(shapes)
            }

            override fun onFinished(error: PythonError?) {
                done.complete(error)
            }

            override fun onInterrupted(reason: PythonHost.Interruption) {
                done.completeExceptionally(AssertionError("Программу прервали: $reason"))
            }
        }
        // 3000 линий больше, чем помещается в DrawingBuffer за раз: программа должна
        // подождать, пока приложение заберёт фигуры, и ни одна не должна потеряться.
        python.run(
            user,
            """
            import draw
            draw.background("navy")
            draw.color("yellow")
            draw.circle(0, 0, 50)
            for i in range(4):
                draw.forward(100)
                draw.left(90)
            for i in range(3000):
                draw.line(0, 0, i % 200, 100)
            """.trimIndent(),
        )
        assertNull(withTimeout(TIMEOUT_MS) { done.await() })
        assertEquals(0x000080, drawing.background)
        assertEquals(1 + 4 + 3000, drawing.shapes.size)
        assertEquals(Shape.Circle(0f, 0f, 50f, color = 0xFFFF00, fill = null, width = 2f), drawing.shapes[0])
        assertEquals(Shape.Line(100f, 0f, 100f, 100f, color = 0xFFFF00, width = 2f), drawing.shapes[2])
        assertEquals(Pen(0f, 0f, 0f, down = true), drawing.pen)
    }

    @Test
    fun taskCheckSeesTheDrawing() = runOnMain {
        val checker = TaskChecker(python)
        val square = TaskTest(
            check = """
                lines = [s for s in _drawing if s["t"] == "line"]
                assert len(lines) == 4, "Нужен квадрат из четырёх линий"
                assert (lines[2]["x2"], lines[2]["y2"]) == (0, 100), "Третья линия должна прийти в (0, 100)"
            """.trimIndent(),
        )
        val good = "import draw\nfor i in range(4):\n    draw.forward(100)\n    draw.left(90)"
        assertEquals(TestResult.Passed, checker.run(good, square))
        assertEquals(
            TestResult.CheckFailed("Нужен квадрат из четырёх линий"),
            checker.run("import draw\ndraw.forward(100)", square),
        )
    }

    @Test
    fun everyRunStartsClean() = runOnMain {
        val checker = TaskChecker(python)
        // Частая ошибка: присвоить вместо вызова. Следующая программа не должна от неё сломаться.
        checker.run("import draw\ndraw.color = 'red'", TaskTest())
        val result = checker.run(
            "import draw\ndraw.color('blue')\ndraw.forward(10)",
            TaskTest(check = "assert _drawing[0]['color'] == '#0000ff'"),
        )
        assertEquals(TestResult.Passed, result)
    }

    @Test
    fun unknownColorIsAnError() = runOnMain {
        val result = TaskChecker(python).run("import draw\ndraw.color('redd')", TaskTest())
        assertTrue("$result", result is TestResult.Crashed && result.error.kind == "ValueError" && result.error.line == 2)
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
