package am.samsoft.handcode.progress

import am.samsoft.handcode.course.Course
import am.samsoft.handcode.course.CourseModule
import am.samsoft.handcode.course.Lesson

/**
 * Прогресс ученика. Хранится только на телефоне (см. [ProgressStore]).
 * Ключи — [Lesson.key] и [am.samsoft.handcode.course.Task.key].
 */
data class Progress(
    val completedLessons: Set<String> = emptySet(),
    val solvedTasks: Set<String> = emptySet(),
    /** Сколько раз задачу проверяли неудачно: после трёх можно открыть решение. */
    val failedChecks: Map<String, Int> = emptyMap(),
)

/** Состояние урока на экране модуля. */
enum class LessonStatus {
    /** Пройден. */
    Completed,

    /** Первый непройденный урок: с него продолжаем. */
    Current,

    /** Открыт, но это не текущий урок (бывает, если в обновлении курса появился новый урок). */
    Open,

    /** Закрыт, пока не пройден предыдущий урок. */
    Locked,
}

/**
 * Правила курса: уроки открываются по порядку. Урок открыт, если это первый урок курса
 * или пройден урок перед ним.
 */
object CourseRules {

    /** После скольких неудачных проверок можно посмотреть решение. */
    const val ATTEMPTS_BEFORE_SOLUTION = 3

    fun lessonStatus(course: Course, progress: Progress, lesson: Lesson): LessonStatus {
        if (lesson.key in progress.completedLessons) return LessonStatus.Completed
        val index = course.lessons.indexOf(lesson)
        val previous = course.lessons.getOrNull(index - 1)
        val open = previous == null || previous.key in progress.completedLessons
        return when {
            !open -> LessonStatus.Locked
            lesson == currentLesson(course, progress) -> LessonStatus.Current
            else -> LessonStatus.Open
        }
    }

    /** Урок, с которого продолжать: первый непройденный. null — весь курс пройден. */
    fun currentLesson(course: Course, progress: Progress): Lesson? =
        course.lessons.firstOrNull { it.key !in progress.completedLessons }

    fun isOpen(course: Course, progress: Progress, lesson: Lesson): Boolean =
        lessonStatus(course, progress, lesson) != LessonStatus.Locked

    /** Модуль открыт, если открыт его первый урок. */
    fun isOpen(course: Course, progress: Progress, module: CourseModule): Boolean =
        module.lessons.firstOrNull()?.let { isOpen(course, progress, it) } ?: false

    fun completedCount(progress: Progress, module: CourseModule): Int =
        module.lessons.count { it.key in progress.completedLessons }

    /** Все задачи урока решены (урок без задач считается пройденным, когда его дочитали). */
    fun allTasksSolved(progress: Progress, lesson: Lesson): Boolean =
        lesson.tasks.all { it.key in progress.solvedTasks }

    fun canShowSolution(progress: Progress, taskKey: String): Boolean =
        taskKey in progress.solvedTasks || (progress.failedChecks[taskKey] ?: 0) >= ATTEMPTS_BEFORE_SOLUTION
}
