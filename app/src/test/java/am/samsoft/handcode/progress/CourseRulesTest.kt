package am.samsoft.handcode.progress

import am.samsoft.handcode.course.Course
import am.samsoft.handcode.course.CourseModule
import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.course.Task
import am.samsoft.handcode.course.TaskTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseRulesTest {

    private fun task(lessonKey: String, id: String) =
        Task(lessonKey, id, 1, id, "текст", "", listOf(TaskTest(output = "1")), emptyList(), "print(1)")

    private fun lesson(module: String, id: String, number: Int, tasks: List<String> = emptyList()) =
        Lesson(module, id, number, id, "текст", tasks.map { task("$module/$id", it) })

    // Модуль m1: уроки a (с двумя задачами), b; модуль m2: уроки c, d.
    private val course = Course(
        listOf(
            CourseModule("m1", 0, "Первый", listOf(lesson("m1", "a", 1, listOf("t1", "t2")), lesson("m1", "b", 2))),
            CourseModule("m2", 1, "Второй", listOf(lesson("m2", "c", 1), lesson("m2", "d", 2))),
        ),
    )
    private val a = course.lessons[0]
    private val b = course.lessons[1]
    private val c = course.lessons[2]
    private val d = course.lessons[3]

    private fun statuses(progress: Progress) = course.lessons.map { CourseRules.lessonStatus(course, progress, it) }

    @Test
    fun beginning() {
        val progress = Progress()
        assertEquals(
            listOf(LessonStatus.Current, LessonStatus.Locked, LessonStatus.Locked, LessonStatus.Locked),
            statuses(progress),
        )
        assertEquals(a, CourseRules.currentLesson(course, progress))
        assertTrue(CourseRules.isOpen(course, progress, course.modules[0]))
        assertFalse(CourseRules.isOpen(course, progress, course.modules[1]))
    }

    @Test
    fun lessonsOpenInOrder() {
        val progress = Progress(completedLessons = setOf(a.key))
        assertEquals(
            listOf(LessonStatus.Completed, LessonStatus.Current, LessonStatus.Locked, LessonStatus.Locked),
            statuses(progress),
        )
        assertFalse(CourseRules.isOpen(course, progress, course.modules[1]))
    }

    @Test
    fun nextModuleOpensAfterPreviousOne() {
        val progress = Progress(completedLessons = setOf(a.key, b.key))
        assertTrue(CourseRules.isOpen(course, progress, course.modules[1]))
        assertEquals(c, CourseRules.currentLesson(course, progress))
        assertEquals(2, CourseRules.completedCount(progress, course.modules[0]))
        assertEquals(0, CourseRules.completedCount(progress, course.modules[1]))
    }

    @Test
    fun openLessonThatIsNotCurrent() {
        // Так бывает, если в обновлении курса между пройденными уроками появился новый (b).
        val progress = Progress(completedLessons = setOf(a.key, c.key))
        assertEquals(
            listOf(LessonStatus.Completed, LessonStatus.Current, LessonStatus.Completed, LessonStatus.Open),
            statuses(progress),
        )
        assertEquals(b, CourseRules.currentLesson(course, progress))
    }

    @Test
    fun wholeCourseDone() {
        val progress = Progress(completedLessons = course.lessons.map { it.key }.toSet())
        assertNull(CourseRules.currentLesson(course, progress))
        assertTrue(statuses(progress).all { it == LessonStatus.Completed })
    }

    @Test
    fun allTasksSolved() {
        val (t1, t2) = a.tasks
        assertFalse(CourseRules.allTasksSolved(Progress(solvedTasks = setOf(t1.key)), a))
        assertTrue(CourseRules.allTasksSolved(Progress(solvedTasks = setOf(t1.key, t2.key)), a))
        assertTrue(CourseRules.allTasksSolved(Progress(), d))
    }

    @Test
    fun solutionOpensAfterThreeFailedChecks() {
        val key = a.tasks[0].key
        assertFalse(CourseRules.canShowSolution(Progress(), key))
        assertFalse(CourseRules.canShowSolution(Progress(failedChecks = mapOf(key to 2)), key))
        assertTrue(CourseRules.canShowSolution(Progress(failedChecks = mapOf(key to 3)), key))
        assertTrue(CourseRules.canShowSolution(Progress(solvedTasks = setOf(key)), key))
    }
}
