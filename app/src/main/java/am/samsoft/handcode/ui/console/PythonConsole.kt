package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.draw.Drawing
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.python.PythonHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Консоль экрана: запускает программу в общем Python ([PythonHost]), собирает её вывод,
 * передаёт ввод. Её держит ViewModel экрана (песочницы, урока, задачи) и вызывает [close],
 * когда экран закрыт навсегда. [scope] — фон этого ViewModel.
 */
class PythonConsole(private val python: PythonHost, scope: CoroutineScope) : PythonHost.User {

    private val _state = MutableStateFlow(ConsoleState())
    val state: StateFlow<ConsoleState> = _state.asStateFlow()

    // Программа этой консоли запущена (или ждёт, пока запустится Python).
    private var active = false

    init {
        scope.launch {
            python.status.collect { status ->
                _state.update {
                    when (status) {
                        PythonHost.Status.Starting -> it.copy(
                            status = if (active) it.status else RunnerStatus.Starting,
                        )
                        is PythonHost.Status.Ready -> it.copy(
                            status = if (active) it.status else RunnerStatus.Ready,
                            pythonVersion = status.version,
                        )
                        is PythonHost.Status.Failed -> it.copy(
                            status = RunnerStatus.Failed,
                            startError = status.reason,
                            waitingToRun = false,
                        )
                    }
                }
            }
        }
    }

    fun run(code: String) {
        if (!_state.value.canRun) return
        active = true
        _state.update { it.copy(console = emptyList(), error = null, input = "", waitingToRun = true, drawing = null) }
        // Если Python готов, программа начнётся сразу (onStarted), иначе — как только он запустится.
        python.run(this, code)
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
        python.sendInput(this, current.input)
    }

    fun stop() {
        if (!_state.value.canStop) return
        if (_state.value.waitingToRun) {
            // Программа ещё не началась: просто отменяем запуск.
            python.stop(this)
            active = false
            _state.update { it.copy(waitingToRun = false, status = hostStatus()) }
            return
        }
        python.stop(this)
    }

    /** Экран закрыт: его программа не должна работать дальше в фоне. */
    fun close() {
        if (active) python.stop(this)
    }

    override fun onStarted() = _state.update {
        it.copy(status = RunnerStatus.Running, waitingToRun = false)
    }

    override fun onOutput(text: String, isError: Boolean) = _state.update {
        it.copy(console = ConsoleLog.append(it.console, ConsoleSegment.Output(text, isError)))
    }

    override fun onDraw(shapes: String) = _state.update {
        it.copy(drawing = (it.drawing ?: Drawing()).withBatch(shapes))
    }

    override fun onInputRequested() = _state.update { it.copy(status = RunnerStatus.WaitingForInput) }

    override fun onFinished(error: PythonError?) {
        active = false
        _state.update {
            it.copy(
                status = hostStatus(),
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
    }

    override fun onInterrupted(reason: PythonHost.Interruption) {
        active = false
        val note = when (reason) {
            PythonHost.Interruption.Crashed -> R.string.console_crashed
            PythonHost.Interruption.Stopped, PythonHost.Interruption.Replaced -> R.string.console_stopped
        }
        _state.update {
            it.copy(
                status = hostStatus(),
                waitingToRun = false,
                input = "",
                console = ConsoleLog.append(it.console, ConsoleSegment.Note(note)),
            )
        }
    }

    // Что показывать, когда своей программы нет: состояние самого Python.
    private fun hostStatus(): RunnerStatus = when (python.status.value) {
        PythonHost.Status.Starting -> RunnerStatus.Starting
        is PythonHost.Status.Ready -> RunnerStatus.Ready
        is PythonHost.Status.Failed -> RunnerStatus.Failed
    }
}
