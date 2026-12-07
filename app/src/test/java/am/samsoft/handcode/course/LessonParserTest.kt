package am.samsoft.handcode.course

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LessonParserTest {

    private fun parse(source: String) = CourseLoader.parseLesson(source, "intro/hello.md", "intro", "hello", 1)

    private fun assertFormatError(source: String) {
        assertThrows(CourseFormatException::class.java) { parse(source) }
    }

    private val lesson = """
        |---
        |title: Первая программа
        |tasks:
        |  - id: hello
        |    title: Привет
        |    text: |
        |      Выведите строку.
        |
        |    tests:
        |      - output: Привет!
        |      - input: |
        |          Аня
        |          5
        |        check: assert x == 5
        |    hints:
        |      - Нужен print.
        |    solution: |
        |      print("Привет!")
        |---
        |
        |# Заголовок
        |
        |Текст урока.
        |
    """.trimMargin()

    @Test
    fun readsLessonAndTask() {
        val result = parse(lesson)
        assertEquals("Первая программа", result.title)
        assertEquals("intro/hello", result.key)
        assertEquals(1, result.number)
        assertEquals("# Заголовок\n\nТекст урока.", result.body)

        val task = result.tasks.single()
        assertEquals("intro/hello/hello", task.key)
        assertEquals(1, task.number)
        assertEquals("Выведите строку.", task.text)
        assertEquals("", task.starter)
        assertEquals(listOf("Нужен print."), task.hints)
        assertEquals("print(\"Привет!\")\n", task.solution)
    }

    @Test
    fun readsTests() {
        val tests = parse(lesson).tasks.single().tests
        assertEquals(TaskTest(input = "", output = "Привет!", check = null), tests[0])
        assertEquals(TaskTest(input = "Аня\n5\n", output = null, check = "assert x == 5"), tests[1])
    }

    @Test
    fun wrongSolutionsAndSetup() {
        val source = """
            |---
            |title: Угадай число
            |tasks:
            |  - id: guess
            |    title: Угадай
            |    text: Текст
            |    tests:
            |      - input: "7"
            |        setup: |
            |          import random
            |          random.randint = lambda a, b: 7
            |        output: Угадал!
            |    solution: print("Угадал!")
            |    wrong:
            |      - print("угадал")
            |      - |
            |        print("Не угадал")
            |---
        """.trimMargin()
        val task = parse(source).tasks.single()
        assertEquals("import random\nrandom.randint = lambda a, b: 7\n", task.tests.single().setup)
        assertEquals(listOf("print(\"угадал\")", "print(\"Не угадал\")\n"), task.wrong)
        // В обычной задаче этих полей нет.
        val plain = parse(lesson).tasks.single()
        assertTrue(plain.wrong.isEmpty())
        assertNull(plain.tests[0].setup)
    }

    @Test
    fun valuesStayText() {
        // В обычной схеме YAML «007» стало бы числом 7, а «2.50» — числом 2.5.
        val source = """
            |---
            |title: Числа
            |tasks:
            |  - id: numbers
            |    title: Числа
            |    text: Текст
            |    tests:
            |      - output: 007
            |      - output: 2.50
            |      - output: yes
            |    solution: print()
            |---
        """.trimMargin()
        val outputs = parse(source).tasks.single().tests.map { it.output }
        assertEquals(listOf("007", "2.50", "yes"), outputs)
    }

    @Test
    fun lessonWithoutTasks() {
        val result = parse("---\ntitle: Теория\n---\nТолько текст.")
        assertTrue(result.tasks.isEmpty())
        assertEquals("Только текст.", result.body)
    }

    @Test
    fun windowsLineEndings() {
        assertEquals("Теория", parse("---\r\ntitle: Теория\r\n---\r\nТекст").title)
    }

    @Test
    fun missingFrontMatter() = assertFormatError("# Урок без шапки")

    @Test
    fun unclosedFrontMatter() = assertFormatError("---\ntitle: Урок\n")

    @Test
    fun missingTitle() = assertFormatError("---\ntasks: []\n---\n")

    @Test
    fun brokenYaml() = assertFormatError("---\ntitle: [не закрыто\n---\n")

    @Test
    fun duplicateYamlKey() = assertFormatError("---\ntitle: Один\ntitle: Два\n---\n")

    @Test
    fun testNeedsOutputOrCheck() = assertFormatError(
        """
        |---
        |title: Урок
        |tasks:
        |  - id: a
        |    title: Задача
        |    text: Текст
        |    tests:
        |      - input: "5"
        |    solution: print()
        |---
        """.trimMargin(),
    )

    @Test
    fun taskNeedsTests() = assertFormatError(
        """
        |---
        |title: Урок
        |tasks:
        |  - id: a
        |    title: Задача
        |    text: Текст
        |    tests: []
        |    solution: print()
        |---
        """.trimMargin(),
    )

    @Test
    fun taskNeedsSolution() = assertFormatError(
        """
        |---
        |title: Урок
        |tasks:
        |  - id: a
        |    title: Задача
        |    text: Текст
        |    tests:
        |      - output: "1"
        |---
        """.trimMargin(),
    )

    @Test
    fun duplicateTaskIds() {
        val task = "  - id: a\n    title: Задача\n    text: Текст\n    tests:\n      - output: \"1\"\n    solution: print(1)\n"
        assertFormatError("---\ntitle: Урок\ntasks:\n$task$task---\n")
    }

    @Test
    fun badTaskId() = assertFormatError(
        "---\ntitle: Урок\ntasks:\n  - id: Задача\n    title: Т\n    text: Т\n    tests:\n      - output: \"1\"\n    solution: print(1)\n---\n",
    )

    @Test
    fun loadsCourse() {
        val files = mapOf(
            "course.yaml" to "modules:\n  - id: intro\n    title: Знакомство\n    lessons: [a, b]\n  - id: next\n    title: Дальше\n    lessons: [c]\n",
            "intro/a.md" to "---\ntitle: А\n---\n",
            "intro/b.md" to "---\ntitle: Б\n---\n",
            "next/c.md" to "---\ntitle: В\n---\n",
        )
        val course = CourseLoader { files.getValue(it) }.load()
        assertEquals(listOf("intro", "next"), course.modules.map { it.id })
        assertEquals(listOf(0, 1), course.modules.map { it.number })
        assertEquals(listOf("intro/a", "intro/b", "next/c"), course.lessons.map { it.key })
        assertEquals(listOf(1, 2, 1), course.lessons.map { it.number })
        assertEquals("next/c", course.nextLesson(course.lessons[1])?.key)
        assertNull(course.nextLesson(course.lessons[2]))
    }

    @Test
    fun duplicateLessonInModule() {
        val files = mapOf(
            "course.yaml" to "modules:\n  - id: intro\n    title: Знакомство\n    lessons: [a, a]\n",
            "intro/a.md" to "---\ntitle: А\n---\n",
        )
        assertThrows(CourseFormatException::class.java) { CourseLoader { files.getValue(it) }.load() }
    }

    @Test
    fun emptyCourse() {
        assertThrows(CourseFormatException::class.java) { CourseLoader { "modules: []" }.load() }
    }

    /** Настоящий курс из приложения: ошибка в его файлах должна ловиться здесь, а не у ученика. */
    @Test
    fun realCourseLoads() {
        val folder = File("src/main/assets/course/ru")
        val course = CourseLoader { File(folder, it).readText() }.load()
        assertTrue(course.lessons.isNotEmpty())
        for (lesson in course.lessons) {
            assertTrue("${lesson.key}: пустой текст урока", lesson.body.isNotBlank())
            // Каждый пример в уроке и решение — без табуляции: в Python отступ — 4 пробела.
            for (task in lesson.tasks) {
                assertTrue("${task.key}: табуляция в решении", '\t' !in task.solution)
                assertTrue("${task.key}: табуляция в заготовке", '\t' !in task.starter)
            }
        }
    }
}
