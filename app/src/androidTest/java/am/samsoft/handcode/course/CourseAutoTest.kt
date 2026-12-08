package am.samsoft.handcode.course

import am.samsoft.handcode.docs.Docs
import am.samsoft.handcode.python.PythonHost
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * Автотест всего курса. Идёт на эмуляторе или телефоне, потому что проверять нужно на том же
 * Python 3.11, что у ученика: Python на компьютере может быть новее и пропустить код,
 * который 3.11 не поймёт.
 *
 * Для каждой задачи: эталонное решение проходит все тесты, а заготовка и заведомо неверные
 * решения (поле wrong) — нет. Каждый пример из урока выполняется без ошибки, а пример,
 * помеченный ```python error, — наоборот, с ошибкой.
 *
 * Запуск (нужен работающий эмулятор): gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class CourseAutoTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun wholeCourse() = runBlocking(Dispatchers.Main) {
        val course = withContext(Dispatchers.IO) {
            CourseLoader { path ->
                context.assets.open("course/ru/$path").bufferedReader().use { it.readText() }
            }.load()
        }
        // Python и проверка работают из главного потока, как в приложении.
        val checker = TaskChecker(PythonHost(context))
        val problems = mutableListOf<String>()
        var runs = 0

        for (lesson in course.lessons) {
            // Ссылки в уроке нажимаются: на сайты — только защищённые адреса,
            // а «docs:…» ведёт на существующую страницу справочника и место на ней.
            val texts = styledTexts(Markdown.parse(lesson.body)) +
                lesson.tasks.flatMap { styledTexts(Markdown.parse(it.text)) + it.hints.map(Markdown::parseInline) }
            for (url in texts.flatMap { text -> text.styles.mapNotNull { it.url } }) {
                val page = Docs.linkPage(url)
                when {
                    page != null -> docsProblem(page)?.let { problems += "${lesson.key}: $it" }
                    !url.startsWith("https://") -> problems += "${lesson.key}: ссылка не на https: $url"
                }
            }
            for ((index, example) in codeBlocks(Markdown.parse(lesson.body)).withIndex()) {
                if (!example.runnable) continue
                val result = checker.run(example.code, EXAMPLE_TEST)
                runs++
                val where = "${lesson.key}, пример ${index + 1}"
                if (example.expectsError) {
                    if (result == TestResult.Passed) problems += "$where: помечен error, но выполняется без ошибки"
                } else if (!exampleOk(result)) {
                    problems += "$where: ${describe(result)}"
                }
            }
            for (task in lesson.tasks) {
                val solution = checker.check(task, task.solution) { _, _ -> }
                runs += solution.total
                if (!solution.passed) {
                    problems += "${task.key}: решение не проходит тест ${(solution.failedIndex ?: 0) + 1}: " +
                        describe(solution.result)
                }
                val starter = checker.check(task, task.starter) { _, _ -> }
                runs += starter.total
                if (starter.passed) problems += "${task.key}: заготовка уже проходит все тесты"
                for ((index, wrong) in task.wrong.withIndex()) {
                    val report = checker.check(task, wrong) { _, _ -> }
                    runs += report.total
                    if (report.passed) problems += "${task.key}: неверное решение ${index + 1} проходит все тесты"
                }
            }
        }

        val tasks = course.lessons.sumOf { it.tasks.size }
        Log.i(TAG, "Курс: ${course.modules.size} модулей, ${course.lessons.size} уроков, $tasks задач, $runs запусков")
        problems.forEach { Log.e(TAG, it) }
        assertTrue("Ошибки в курсе:\n" + problems.joinToString("\n"), problems.isEmpty())
    }

    // Страницы справочника читаем по одному разу: на одну страницу ссылаются многие уроки.
    private val docsPages = mutableMapOf<String, String?>()

    /** Что не так со ссылкой на справочник; null — всё в порядке. */
    private fun docsProblem(page: String): String? {
        val file = Docs.assetPath(page)
        val html = docsPages.getOrPut(file) {
            try {
                context.assets.open(file).bufferedReader().use { it.readText() }
            } catch (_: IOException) {
                null
            }
        } ?: return "нет страницы справочника: $page"
        val anchor = Docs.anchor(page) ?: return null
        return if ("id=\"$anchor\"" in html) null else "на странице справочника нет места #$anchor: $page"
    }

    // Все блоки кода, в том числе внутри списков и цитат.
    private fun codeBlocks(blocks: List<MarkdownBlock>): List<MarkdownBlock.Code> = blocks.flatMap { block ->
        when (block) {
            is MarkdownBlock.Code -> listOf(block)
            is MarkdownBlock.ListBlock -> block.items.flatMap(::codeBlocks)
            is MarkdownBlock.Quote -> codeBlocks(block.blocks)
            else -> emptyList()
        }
    }

    // Все тексты с выделениями: заголовки, абзацы, пункты списков и цитаты.
    private fun styledTexts(blocks: List<MarkdownBlock>): List<StyledText> = blocks.flatMap { block ->
        when (block) {
            is MarkdownBlock.Heading -> listOf(block.text)
            is MarkdownBlock.Paragraph -> listOf(block.text)
            is MarkdownBlock.ListBlock -> block.items.flatMap(::styledTexts)
            is MarkdownBlock.Quote -> styledTexts(block.blocks)
            else -> emptyList()
        }
    }

    // Пример может ждать ввод дольше, чем мы его даём: «Ввод закончился» для примера — не ошибка.
    private fun exampleOk(result: TestResult): Boolean =
        result == TestResult.Passed || (result is TestResult.Crashed && result.error.kind == "EOFError")

    private fun describe(result: TestResult): String = when (result) {
        TestResult.Passed -> "прошёл"
        is TestResult.WrongOutput -> with(result.mismatch) {
            "строка $line: нужно «${expected ?: "(нет строки)"}», получилось «${actual ?: "(нет строки)"}»"
        }
        is TestResult.Crashed -> "${result.error.details} (строка ${result.error.line})"
        is TestResult.CheckFailed -> "не прошёл assert: ${result.message}"
        TestResult.TimedOut -> "работает дольше ${TaskChecker.TIME_LIMIT_MS / 1000} с"
        TestResult.TooMuchOutput -> "слишком много вывода"
        TestResult.PythonCrashed -> "Python аварийно завершился"
    }

    private companion object {
        const val TAG = "CourseAutoTest"

        // Примеры из уроков запускаем с вводом «5» на каждый input(): подходит и для int(), и для текста.
        val EXAMPLE_TEST = TaskTest(input = "5\n".repeat(20))
    }
}
