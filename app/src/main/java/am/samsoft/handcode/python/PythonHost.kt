package am.samsoft.handcode.python

import android.content.Context
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Один Python на всё приложение.
 *
 * Процесс Python дорогой: на слабом телефоне он запускается несколько секунд и занимает
 * десятки мегабайт. Поэтому песочница, урок и задача не заводят каждый свой, а пользуются
 * одним по очереди. Программа выполняется одна: если экран запускает новую, а старая
 * (с другого, уже невидимого экрана) ещё работает, старую останавливаем.
 *
 * Все методы вызываются в главном потоке, и все события приходят туда же.
 */
class PythonHost(context: Context) : PythonRunnerClient.Listener {

    /** Состояние самого Python, а не программы. */
    sealed interface Status {
        data object Starting : Status
        data class Ready(val version: String) : Status
        data class Failed(val reason: String) : Status
    }

    /** Почему программа закончилась не сама. */
    enum class Interruption {
        /** Нажали «Стоп» или закрыли экран. */
        Stopped,

        /** Python понадобился другому экрану. */
        Replaced,

        /** Процесс Python завершился сам (например, программе не хватило памяти). */
        Crashed,
    }

    /** Тот, кто запускает программы: консоль экрана или проверка задачи. */
    interface User {
        /** Программа действительно началась (если Python запускался, это бывает не сразу). */
        fun onStarted() {}
        fun onOutput(text: String, isError: Boolean) {}

        /** Программа нарисовала фигуры (см. [PythonRunnerClient.Listener.onDraw]). */
        fun onDraw(shapes: String) {}
        fun onInputRequested() {}
        fun onFinished(error: PythonError?) {}
        fun onCheckFinished(result: CheckRun) {}
        fun onInterrupted(reason: Interruption) {}
    }

    private sealed interface Request {
        data class Run(val code: String) : Request
        data class Check(val code: String, val input: String, val checkCode: String, val setup: String) : Request
    }

    private val client = PythonRunnerClient(context, this)

    private val _status = MutableStateFlow<Status>(Status.Starting)
    val status: StateFlow<Status> = _status.asStateFlow()

    // Чья программа работает сейчас.
    private var owner: User? = null

    // Программа, которая ждёт, пока Python запустится.
    private var pending: Pair<User, Request>? = null

    init {
        // Запускаем Python сразу, заранее: к первому нажатию «Запустить» он уже готов.
        client.connect()
    }

    fun run(user: User, code: String) = start(user, Request.Run(code))

    fun check(user: User, code: String, input: String, checkCode: String, setup: String = "") =
        start(user, Request.Check(code, input, checkCode, setup))

    fun sendInput(user: User, line: String) {
        if (owner === user) client.sendInput(line)
    }

    /** Останавливает программу [user] (или отменяет её запуск, если она ещё не началась). */
    fun stop(user: User) {
        checkMainThread()
        if (pending?.first === user) pending = null
        if (owner === user) {
            owner = null
            restartPython()
            user.onInterrupted(Interruption.Stopped)
        }
    }

    private fun start(user: User, request: Request) {
        checkMainThread()
        pending?.let { (waiting, _) ->
            pending = null
            if (waiting !== user) waiting.onInterrupted(Interruption.Replaced)
        }
        owner?.let { current ->
            // Python занят программой другого экрана — останавливаем её.
            owner = null
            restartPython()
            current.onInterrupted(if (current === user) Interruption.Stopped else Interruption.Replaced)
        }
        if (_status.value is Status.Ready) launch(user, request) else pending = user to request
    }

    private fun launch(user: User, request: Request) {
        owner = user
        user.onStarted()
        when (request) {
            is Request.Run -> client.run(request.code)
            is Request.Check -> client.check(request.code, request.input, request.checkCode, request.setup)
        }
    }

    /** Остановить зависшую программу можно только вместе с процессом: он сразу запустится заново. */
    private fun restartPython() {
        client.stop()
        if (_status.value !is Status.Failed) _status.value = Status.Starting
    }

    override fun onPythonReady(version: String) {
        _status.value = Status.Ready(version)
        pending?.let { (user, request) ->
            pending = null
            launch(user, request)
        }
    }

    override fun onPythonStartFailed(reason: String) {
        _status.value = Status.Failed(reason)
        pending?.let { (user, _) ->
            pending = null
            user.onInterrupted(Interruption.Crashed)
        }
    }

    override fun onOutput(text: String, isError: Boolean) {
        owner?.onOutput(text, isError)
    }

    override fun onDraw(shapes: String) {
        owner?.onDraw(shapes)
    }

    override fun onInputRequested() {
        owner?.onInputRequested()
    }

    override fun onFinished(error: PythonError?) {
        val user = owner ?: return
        owner = null
        user.onFinished(error)
    }

    override fun onCheckFinished(result: CheckRun) {
        val user = owner ?: return
        owner = null
        user.onCheckFinished(result)
    }

    override fun onPythonCrashed() {
        _status.value = Status.Starting
        val user = owner ?: return
        owner = null
        user.onInterrupted(Interruption.Crashed)
    }

    private fun checkMainThread() {
        check(Looper.myLooper() == Looper.getMainLooper()) { "PythonHost вызывают только из главного потока" }
    }
}
