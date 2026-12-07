package am.samsoft.handcode.ui.course

import am.samsoft.handcode.HandCodeApp
import am.samsoft.handcode.course.CheckReport
import am.samsoft.handcode.course.CourseRepository
import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.course.Task
import am.samsoft.handcode.course.TaskChecker
import am.samsoft.handcode.course.TestResult
import am.samsoft.handcode.editor.moveCursorToLine
import am.samsoft.handcode.ui.console.PythonConsole
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Что на экране задачи: редактор, консоль своего запуска или результат проверки. */
enum class TaskMode { Editor, Console, Result }

/** Проверка решения. */
sealed interface CheckState {
    data object Idle : CheckState

    /** Идёт тест [test] (с нуля) из [total]; [waitingForPython] — Python ещё запускается. */
    data class Running(val test: Int, val total: Int, val waitingForPython: Boolean) : CheckState

    data class Done(val report: CheckReport) : CheckState
}

data class TaskUiState(
    val mode: TaskMode = TaskMode.Editor,
    /** Код (черновик или заготовка) уже в редакторе. */
    val loaded: Boolean = false,
    val check: CheckState = CheckState.Idle,
    /** Сколько подсказок уже открыто. */
    val hintsShown: Int = 0,
    val statementExpanded: Boolean = true,
    val solutionShown: Boolean = false,
    /** Нужно поставить курсор в редактор (после «Показать строку»). */
    val focusEditor: Boolean = false,
)

/**
 * Задача: редактор с черновиком решения, свой запуск, проверка тестами, подсказки и решение.
 * Черновик сохраняется сам — через секунду после правки и при сворачивании приложения.
 */
class TaskViewModel(private val app: HandCodeApp, private val taskKey: String) : ViewModel() {

    val ui: StateFlow<CourseUi> = courseUi(app, viewModelScope)
    val editor = TextFieldState()
    val console = PythonConsole(app.python, viewModelScope)

    private val checker = TaskChecker(app.python)
    private val _state = MutableStateFlow(TaskUiState())
    val state: StateFlow<TaskUiState> = _state.asStateFlow()

    // Текст, который уже сохранён: если он не изменился, записывать нечего.
    private var savedText: String? = null
    private var saveJob: Job? = null
    private var checkJob: Job? = null

    init {
        viewModelScope.launch {
            val course = app.course.state.filterIsInstance<CourseRepository.State.Loaded>().first().course
            val task = course.task(taskKey) ?: return@launch
            val text = app.progress.draft(taskKey) ?: task.starter
            savedText = text
            editor.edit {
                replace(0, length, text)
                selection = TextRange(text.length)
            }
            // «Отменить» не должна стирать заготовку целиком.
            editor.undoState.clearHistory()
            _state.update { it.copy(loaded = true) }
            snapshotFlow { editor.text.toString() }.collect { current ->
                if (current != savedText) scheduleSave()
            }
        }
    }

    /** Свой запуск — с консолью и вводом, как в песочнице. */
    fun run() {
        saveNow()
        _state.update { it.copy(mode = TaskMode.Console) }
        console.run(editor.text.toString())
    }

    fun check(task: Task, lesson: Lesson) {
        if (checkJob?.isActive == true || !_state.value.loaded) return
        saveNow()
        // Свой запуск больше не нужен; проверка дождётся, пока Python перезапустится.
        if (console.state.value.canStop) console.stop()
        val code = editor.text.toString()
        val total = task.tests.size
        _state.update { it.copy(mode = TaskMode.Result, check = CheckState.Running(0, total, false)) }
        checkJob = viewModelScope.launch {
            val report = checker.check(task, code) { test, waiting ->
                _state.update { it.copy(check = CheckState.Running(test, total, waiting)) }
            }
            when {
                report.passed -> app.progress.markSolved(task.key, lesson)
                // Если упал сам Python, ученик не виноват: попытку не засчитываем.
                report.result != TestResult.PythonCrashed -> app.progress.addFailedCheck(task.key)
            }
            _state.update { it.copy(check = CheckState.Done(report)) }
        }
    }

    /** Назад к коду из консоли или результата. Запуск и проверка при этом останавливаются. */
    fun backToEditor() {
        if (console.state.value.canStop) console.stop()
        if (checkJob?.isActive == true) {
            checkJob?.cancel()
            _state.update { it.copy(check = CheckState.Idle) }
        }
        _state.update { it.copy(mode = TaskMode.Editor) }
    }

    /** Показать в коде строку с ошибкой. */
    fun goToLine(line: Int) {
        backToEditor()
        editor.moveCursorToLine(line)
        _state.update { it.copy(focusEditor = true) }
    }

    /** Курсор поставлен: при следующем возврате к коду клавиатура сама не откроется. */
    fun onEditorFocused() = _state.update { it.copy(focusEditor = false) }

    fun showNextHint(task: Task) = _state.update {
        it.copy(hintsShown = (it.hintsShown + 1).coerceAtMost(task.hints.size), statementExpanded = true)
    }

    fun toggleStatement() = _state.update { it.copy(statementExpanded = !it.statementExpanded) }

    fun showSolution(shown: Boolean) = _state.update { it.copy(solutionShown = shown) }

    /** Вставляет решение вместо кода. Это обычная правка: её можно отменить кнопкой «Отменить». */
    fun insertSolution(solution: String) {
        editor.edit {
            replace(0, length, solution)
            selection = TextRange(solution.length)
        }
        _state.update { it.copy(solutionShown = false) }
        backToEditor()
    }

    /** Сохраняет черновик сразу, не дожидаясь паузы в наборе. */
    fun saveNow() {
        saveJob?.cancel()
        saveJob = null
        if (!_state.value.loaded) return
        val text = editor.text.toString()
        if (text == savedText) return
        app.progress.saveDraft(taskKey, text)
        savedText = text
    }

    override fun onCleared() {
        saveNow()
        console.close()
        super.onCleared()
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(SAVE_DELAY_MS)
            saveNow()
        }
    }

    private companion object {
        const val SAVE_DELAY_MS = 1_000L
    }
}
