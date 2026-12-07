package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.python.PythonRunnerClient
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Состояние экрана проверки Python. ViewModel переживает поворот телефона,
 * поэтому программа не прерывается, если повернуть экран.
 */
class ConsoleViewModel(application: Application) :
    AndroidViewModel(application), PythonRunnerClient.Listener {

    private val _state = MutableStateFlow(ConsoleUiState(code = Sample.Hello.code))
    val state: StateFlow<ConsoleUiState> = _state.asStateFlow()

    private val runner = PythonRunnerClient(application, this).also { it.connect() }

    fun onCodeChange(code: String) = _state.update { it.copy(code = code) }

    fun onInputChange(text: String) = _state.update { it.copy(input = text) }

    fun onSampleSelected(sample: Sample) = _state.update { it.copy(code = sample.code) }

    fun run() {
        val current = _state.value
        if (!current.canRun) return
        _state.update {
            it.copy(status = RunnerStatus.Running, console = emptyList(), error = null, input = "")
        }
        runner.run(current.code)
    }

    fun submitInput() {
        val current = _state.value
        if (current.status != RunnerStatus.WaitingForInput) return
        _state.update {
            it.copy(
                status = RunnerStatus.Running,
                input = "",
                console = ConsoleLog.append(it.console, ConsoleSegment.UserInput(current.input + "\n")),
            )
        }
        runner.sendInput(current.input)
    }

    fun stop() {
        if (!_state.value.canStop) return
        runner.stop()
        _state.update {
            it.copy(
                status = RunnerStatus.Starting,
                input = "",
                console = ConsoleLog.append(it.console, ConsoleSegment.Note(R.string.console_stopped)),
            )
        }
    }

    override fun onPythonReady(version: String) = _state.update {
        it.copy(
            status = if (it.status == RunnerStatus.Starting) RunnerStatus.Ready else it.status,
            pythonVersion = version,
        )
    }

    override fun onPythonStartFailed(reason: String) = _state.update {
        it.copy(status = RunnerStatus.Failed, startError = reason)
    }

    override fun onOutput(text: String, isError: Boolean) = _state.update {
        it.copy(console = ConsoleLog.append(it.console, ConsoleSegment.Output(text, isError)))
    }

    override fun onInputRequested() = _state.update { it.copy(status = RunnerStatus.WaitingForInput) }

    override fun onFinished(error: PythonError?) = _state.update {
        it.copy(
            status = RunnerStatus.Ready,
            error = error,
            input = "",
            // При ошибке вместо этой строки показывается карточка с объяснением.
            console = if (error == null) {
                ConsoleLog.append(it.console, ConsoleSegment.Note(R.string.console_finished))
            } else {
                it.console
            },
        )
    }

    override fun onPythonCrashed() = _state.update {
        val wasRunning = it.canStop
        it.copy(
            status = RunnerStatus.Starting,
            input = "",
            console = if (wasRunning) {
                ConsoleLog.append(it.console, ConsoleSegment.Note(R.string.console_crashed))
            } else {
                it.console
            },
        )
    }

    override fun onCleared() {
        runner.close()
        super.onCleared()
    }
}
