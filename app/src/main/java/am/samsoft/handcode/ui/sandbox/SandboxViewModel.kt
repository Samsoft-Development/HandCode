package am.samsoft.handcode.ui.sandbox

import am.samsoft.handcode.HandCodeApp
import am.samsoft.handcode.R
import am.samsoft.handcode.editor.moveCursorToLine
import am.samsoft.handcode.sandbox.SandboxFiles
import am.samsoft.handcode.ui.console.PythonConsole
import android.app.Application
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

/** Что сейчас на экране песочницы. */
enum class SandboxMode { Editor, Console, Files }

data class SandboxUiState(
    val mode: SandboxMode = SandboxMode.Editor,
    val fileName: String = "",
    val files: List<SandboxFiles.Entry> = emptyList(),
    val saveFailed: Boolean = false,
    /** Нужно поставить курсор в редактор (после «Показать строку» или «Новая»). */
    val focusEditor: Boolean = false,
)

/**
 * Песочница: открытая программа, её автосохранение и запуск.
 * Код сохраняется сам — через секунду после правки и при сворачивании приложения.
 */
class SandboxViewModel(application: Application) : AndroidViewModel(application) {

    /** Текст программы в редакторе. Живёт здесь, чтобы пережить поворот экрана. */
    val editor = TextFieldState()
    val console = PythonConsole((application as HandCodeApp).python, viewModelScope)

    private val files = SandboxFiles(File(application.filesDir, "sandbox"))
    private val _state = MutableStateFlow(SandboxUiState())
    val state: StateFlow<SandboxUiState> = _state.asStateFlow()

    // Текст, который сейчас лежит в файле: если он не изменился, записывать нечего.
    private var savedText = ""
    private var saveJob: Job? = null

    init {
        val name = try {
            files.list().firstOrNull()?.name ?: createFile(application.getString(R.string.sandbox_starter_code))
        } catch (_: IOException) {
            _state.update { it.copy(saveFailed = true) }
            null
        }
        if (name != null) load(name)
        viewModelScope.launch {
            snapshotFlow { editor.text.toString() }.collect { text ->
                if (text != savedText) scheduleSave()
            }
        }
    }

    fun run() {
        saveNow()
        _state.update { it.copy(mode = SandboxMode.Console) }
        console.run(editor.text.toString())
    }

    /** Назад: из консоли и списка программ — к коду. Запущенная программа при этом останавливается. */
    fun backToEditor() {
        if (console.state.value.canStop) console.stop()
        _state.update { it.copy(mode = SandboxMode.Editor) }
    }

    /** Показать в коде строку с ошибкой. */
    fun goToLine(line: Int) {
        editor.moveCursorToLine(line)
        _state.update { it.copy(mode = SandboxMode.Editor, focusEditor = true) }
    }

    /** Курсор поставлен: при следующем возврате к коду клавиатура сама не откроется. */
    fun onEditorFocused() = _state.update { it.copy(focusEditor = false) }

    fun showFiles() {
        saveNow()
        refreshFiles()
        _state.update { it.copy(mode = SandboxMode.Files) }
    }

    fun openFile(name: String) {
        saveNow()
        load(name)
        _state.update { it.copy(mode = SandboxMode.Editor) }
    }

    fun newFile() {
        saveNow()
        try {
            load(createFile(""))
        } catch (_: IOException) {
            _state.update { it.copy(saveFailed = true) }
            return
        }
        _state.update { it.copy(mode = SandboxMode.Editor, focusEditor = true) }
    }

    fun checkName(input: String, current: String): SandboxFiles.NameCheck = files.checkName(input, current)

    fun rename(from: String, input: String) {
        val check = files.checkName(input, from) as? SandboxFiles.NameCheck.Ok ?: return
        // Сначала сохраняем под старым именем, чтобы правки не потерялись.
        if (from == _state.value.fileName) saveNow()
        if (files.rename(from, check.fileName) && from == _state.value.fileName) {
            _state.update { it.copy(fileName = check.fileName) }
        }
        refreshFiles()
    }

    fun delete(name: String) {
        files.delete(name)
        if (name == _state.value.fileName) {
            // Открытую программу удалили: открываем другую или создаём пустую.
            saveJob?.cancel()
            val next = files.list().firstOrNull()?.name
                ?: try {
                    createFile("")
                } catch (_: IOException) {
                    null
                }
            if (next != null) load(next)
        }
        refreshFiles()
    }

    /** Сохраняет программу сразу, не дожидаясь паузы в наборе. */
    fun saveNow() {
        saveJob?.cancel()
        saveJob = null
        val name = _state.value.fileName
        val text = editor.text.toString()
        if (name.isEmpty() || text == savedText) return
        try {
            files.write(name, text)
            savedText = text
            _state.update { it.copy(saveFailed = false) }
        } catch (_: IOException) {
            _state.update { it.copy(saveFailed = true) }
        }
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

    private fun createFile(text: String): String =
        files.create(getApplication<Application>().getString(R.string.sandbox_default_name), text)

    private fun load(name: String) {
        val text = files.read(name)
        savedText = text
        editor.edit {
            replace(0, length, text)
            selection = TextRange(0)
        }
        // Отмена не должна возвращать текст предыдущей программы.
        editor.undoState.clearHistory()
        _state.update { it.copy(fileName = name) }
    }

    private fun refreshFiles() = _state.update { it.copy(files = files.list()) }

    private companion object {
        const val SAVE_DELAY_MS = 1_000L
    }
}
