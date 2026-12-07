package am.samsoft.handcode.ui.course

import am.samsoft.handcode.HandCodeApp
import am.samsoft.handcode.ui.console.PythonConsole
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Что на экране урока: сам текст или консоль с запущенным примером. */
enum class LessonMode { Reading, Example }

/** Урок: текст, запуск примеров из него и отметка «прочитан» для урока без задач. */
class LessonViewModel(private val app: HandCodeApp, private val lessonKey: String) : ViewModel() {

    val ui: StateFlow<CourseUi> = courseUi(app, viewModelScope)
    val console = PythonConsole(app.python, viewModelScope)

    private val _mode = MutableStateFlow(LessonMode.Reading)
    val mode: StateFlow<LessonMode> = _mode.asStateFlow()

    // Пример, который запускали последним: для кнопки «Ещё раз».
    private var example = ""

    fun runExample(code: String) {
        example = code
        _mode.value = LessonMode.Example
        console.run(code)
    }

    fun runAgain() = console.run(example)

    /** Назад к тексту урока. Пример, если он ещё работает, останавливается. */
    fun backToLesson() {
        if (console.state.value.canStop) console.stop()
        _mode.value = LessonMode.Reading
    }

    fun markRead() = app.progress.markLessonCompleted(lessonKey)

    override fun onCleared() {
        console.close()
        super.onCleared()
    }
}
