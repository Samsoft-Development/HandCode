package am.samsoft.handcode.ui

import am.samsoft.handcode.course.Lesson
import androidx.compose.runtime.mutableStateListOf
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    private val stack = mutableStateListOf<Route>(Route.Home)
    private val navigator = Navigator(stack)

    private fun lesson(module: String, id: String) = Lesson(module, id, 1, id, "текст", emptyList())

    @Test
    fun backNeverLeavesEmptyStack() {
        navigator.open(Route.Sandbox)
        navigator.back()
        navigator.back()
        assertEquals(listOf(Route.Home), stack.toList())
    }

    @Test
    fun lessonFromHomeGetsItsModuleBehind() {
        navigator.openLesson(lesson("intro", "hello"))
        assertEquals(
            listOf(Route.Home, Route.Module("intro"), Route.Lesson("intro/hello")),
            stack.toList(),
        )
    }

    @Test
    fun nextLessonReplacesCurrentOneAndItsTasks() {
        navigator.openLesson(lesson("intro", "hello"))
        navigator.open(Route.Task("intro/hello/t1"))
        navigator.openLesson(lesson("intro", "name"))
        assertEquals(
            listOf(Route.Home, Route.Module("intro"), Route.Lesson("intro/name")),
            stack.toList(),
        )
    }

    @Test
    fun lessonOfNextModule() {
        navigator.openLesson(lesson("intro", "name"))
        navigator.openLesson(lesson("basics", "vars"))
        assertEquals(
            listOf(Route.Home, Route.Module("basics"), Route.Lesson("basics/vars")),
            stack.toList(),
        )
    }

    @Test
    fun nextTaskReplacesSolvedOne() {
        navigator.openLesson(lesson("intro", "hello"))
        navigator.open(Route.Task("intro/hello/t1"))
        navigator.replaceTop(Route.Task("intro/hello/t2"))
        navigator.back()
        assertEquals(Route.Lesson("intro/hello"), stack.last())
    }
}
