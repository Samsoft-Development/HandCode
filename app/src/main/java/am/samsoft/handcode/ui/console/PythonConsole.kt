package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.python.PythonRunnerClient
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Консоль с Python: запускает программу, собирает её вывод, передаёт ввод.
 * Её держит ViewModel экрана (песочницы, а потом и урока) и вызывает [close],
 * когда экран закрыт навсегда.
 */
class PythonConsole(context: Context) : PythonRunnerClient.Listener {

    private val _state = MutableStateFlow(ConsoleState())
    val state: StateFlow<ConsoleState> = _state.asStateFlow()

    private val runner = PythonRunnerClient(context, this).also { it.connect() }

    // Программа, которая ждёт, пока Python запустится.
    private var pendingCode: String? = null

    fun run(code: String) {
        val current = _state.value
        if (!current.canRun) return
        _state.update { it.copy(console = emptyList(), error = null, input = "") }
        if (current.status == RunnerStatus.Ready) {
            _state.update { it.copy(status = RunnerStatus.Running) }
            runner.run(code)
        } else {
            pendingCode = code
            _state.update { it.copy(waitingToRun = true) }
        }
    }

    fun onInputChange(text: String) = _state.update { it.copy(input = text) }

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
        val current = _state.value
        if (!current.canStop) return
        if (current.waitingToRun) {
            // Программа ещё не началась: просто отменяем запуск.
            pendingCode = null
        } else {
            runner.stop()
        }
        _state.update {
            it.copy(
                status = if (current.waitingToRun) it.status else RunnerStatus.Starting,
                waitingToRun = false,
                input = "",
                console = ConsoleLog.append(it.console, ConsoleSegment.Note(R.string.console_stopped)),
            )
        }
    }

    fun close() {
        pendingCode = null
        runner.close()
    }

    override fun onPythonReady(version: String) {
        val code = pendingCode
        pendingCode = null
        _state.update {
            it.copy(
                status = when {
                    code != null -> RunnerStatus.Running
                    it.status == RunnerStatus.Starting -> RunnerStatus.Ready
                    else -> it.status
                },
                pythonVersion = version,
                waitingToRun = false,
            )
        }
        if (code != null) runner.run(code)
    }

    override fun onPythonStartFailed(reason: String) {
        pendingCode = null
        _state.update { it.copy(status = RunnerStatus.Failed, startError = reason, waitingToRun = false) }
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
        val wasRunning = it.status == RunnerStatus.Running || it.status == RunnerStatus.WaitingForInput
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
}
