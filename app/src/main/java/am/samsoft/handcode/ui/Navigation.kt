package am.samsoft.handcode.ui

import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.docs.Docs
import am.samsoft.handcode.ui.about.AboutScreen
import am.samsoft.handcode.ui.about.LicenseScreen
import am.samsoft.handcode.ui.about.OpenSourceComponents
import am.samsoft.handcode.ui.course.LessonScreen
import am.samsoft.handcode.ui.course.ModuleScreen
import am.samsoft.handcode.ui.course.TaskScreen
import am.samsoft.handcode.ui.docs.DocsScreen
import am.samsoft.handcode.ui.docs.LocalOpenDocs
import am.samsoft.handcode.ui.home.HomeScreen
import am.samsoft.handcode.ui.sandbox.SandboxScreen
import am.samsoft.handcode.ui.settings.SettingsScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

/** Экраны приложения. Стек открытых экранов — обычный список таких значений. */
sealed interface Route {
    data object Home : Route
    data object Sandbox : Route
    data class Module(val id: String) : Route
    data class Lesson(val key: String) : Route
    data class Task(val key: String) : Route
    data object Settings : Route
    data object About : Route

    /** Справочник на странице [page], например «library/functions.html#print». */
    data class Docs(val page: String = am.samsoft.handcode.docs.Docs.INDEX) : Route

    /** Текст лицензии; [name] — название программы из списка OpenSourceComponents. */
    data class License(val name: String) : Route
}

/** Переходы между экранами. Меняет стек экранов; Navigation 3 сама показывает верхний. */
class Navigator(private val backStack: SnapshotStateList<Route>) {

    fun open(route: Route) {
        backStack.add(route)
    }

    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Заменяет верхний экран: например, следующая задача вместо решённой. */
    fun replaceTop(route: Route) {
        backStack[backStack.lastIndex] = route
    }

    /** Открывает урок так, чтобы «Назад» из него вёл к списку уроков его модуля. */
    fun openLesson(lesson: Lesson) {
        setStack(listOf(Route.Home, Route.Module(lesson.moduleId), Route.Lesson(lesson.key)))
    }

    // Общее начало старого и нового стека не трогаем: у этих экранов сохранится состояние.
    private fun setStack(routes: List<Route>) {
        var common = 0
        while (common < minOf(backStack.size, routes.size) && backStack[common] == routes[common]) common++
        while (backStack.size > common) backStack.removeAt(backStack.lastIndex)
        backStack.addAll(routes.drop(common))
    }
}

/** Все экраны приложения и переходы между ними. */
@Composable
fun HandCodeNavigation() {
    // Стек экранов переживает поворот телефона и закрытие приложения системой в фоне.
    val backStack = rememberSaveable(saver = BackStackSaver) { mutableStateListOf<Route>(Route.Home) }
    val navigator = remember(backStack) { Navigator(backStack) }
    // Ссылки «docs:…» в уроках открывают справочник (см. MarkdownView).
    val openDocs = remember(navigator) { { page: String -> navigator.open(Route.Docs(page)) } }
    CompositionLocalProvider(LocalOpenDocs provides openDocs) {
        AppScreens(backStack, navigator)
    }
}

@Composable
private fun AppScreens(backStack: SnapshotStateList<Route>, navigator: Navigator) {
    NavDisplay(
        backStack = backStack,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // У каждого экрана в стеке свой ViewModel; он удаляется, когда экран закрыли.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Route.Home> { HomeScreen(navigator) }
            entry<Route.Sandbox> { SandboxScreen(onBack = navigator::back) }
            entry<Route.Module> { ModuleScreen(it.id, navigator) }
            entry<Route.Lesson> { LessonScreen(it.key, navigator) }
            entry<Route.Task> { TaskScreen(it.key, navigator) }
            entry<Route.Docs> { DocsScreen(it.page, onBack = navigator::back) }
            entry<Route.Settings> {
                SettingsScreen(onBack = navigator::back, onAbout = { navigator.open(Route.About) })
            }
            entry<Route.About> {
                AboutScreen(onBack = navigator::back, onLicense = { navigator.open(Route.License(it.name)) })
            }
            entry<Route.License> { route ->
                val component = OpenSourceComponents.firstOrNull { it.name == route.name }
                LicenseScreen(
                    title = route.name,
                    file = component?.file.orEmpty(),
                    onBack = navigator::back,
                )
            }
        },
    )
}

// Стек сохраняем как строки: «home», «module:intro», «lesson:intro/hello»…
private val BackStackSaver = listSaver<SnapshotStateList<Route>, String>(
    save = { stack -> stack.map(::routeToString) },
    restore = { saved -> saved.mapNotNull(::routeFromString).ifEmpty { listOf(Route.Home) }.toMutableStateList() },
)

private fun routeToString(route: Route): String = when (route) {
    Route.Home -> "home"
    Route.Sandbox -> "sandbox"
    is Route.Module -> "module:${route.id}"
    is Route.Lesson -> "lesson:${route.key}"
    is Route.Task -> "task:${route.key}"
    Route.Settings -> "settings"
    Route.About -> "about"
    is Route.License -> "license:${route.name}"
    is Route.Docs -> "docs:${route.page}"
}

private fun routeFromString(text: String): Route? {
    val value = text.substringAfter(':')
    return when (text.substringBefore(':')) {
        "home" -> Route.Home
        "sandbox" -> Route.Sandbox
        "module" -> Route.Module(value)
        "lesson" -> Route.Lesson(value)
        "task" -> Route.Task(value)
        "settings" -> Route.Settings
        "about" -> Route.About
        "license" -> Route.License(value)
        "docs" -> Route.Docs(value.ifEmpty { Docs.INDEX })
        else -> null
    }
}
