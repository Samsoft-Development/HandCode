package am.samsoft.handcode.python

import am.samsoft.handcode.python.RunnerProtocol.KEY_CHECK
import am.samsoft.handcode.python.RunnerProtocol.KEY_CODE
import am.samsoft.handcode.python.RunnerProtocol.KEY_ERROR
import am.samsoft.handcode.python.RunnerProtocol.KEY_INPUT
import am.samsoft.handcode.python.RunnerProtocol.KEY_RESULT
import am.samsoft.handcode.python.RunnerProtocol.KEY_SETUP
import am.samsoft.handcode.python.RunnerProtocol.KEY_TEXT
import am.samsoft.handcode.python.RunnerProtocol.KEY_VERSION
import am.samsoft.handcode.python.RunnerProtocol.MSG_CHECK
import am.samsoft.handcode.python.RunnerProtocol.MSG_CHECK_RESULT
import am.samsoft.handcode.python.RunnerProtocol.MSG_DRAW
import am.samsoft.handcode.python.RunnerProtocol.MSG_FINISHED
import am.samsoft.handcode.python.RunnerProtocol.MSG_INPUT
import am.samsoft.handcode.python.RunnerProtocol.MSG_INPUT_REQUEST
import am.samsoft.handcode.python.RunnerProtocol.MSG_OUTPUT
import am.samsoft.handcode.python.RunnerProtocol.MSG_READY
import am.samsoft.handcode.python.RunnerProtocol.MSG_REGISTER
import am.samsoft.handcode.python.RunnerProtocol.MSG_RUN
import am.samsoft.handcode.python.RunnerProtocol.MSG_START_FAILED
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException

/**
 * Связь интерфейса с процессом Python ([PythonRunnerService]).
 * Все методы вызываются, а все события приходят в главном потоке.
 */
class PythonRunnerClient(context: Context, private val listener: Listener) {

    /** События от процесса Python. */
    interface Listener {
        fun onPythonReady(version: String)
        fun onPythonStartFailed(reason: String)
        fun onOutput(text: String, isError: Boolean)

        /** Программа нарисовала фигуры: [shapes] — пачка в формате draw._encode, через [DrawingBuffer.RECORD]. */
        fun onDraw(shapes: String)
        fun onInputRequested()
        fun onFinished(error: PythonError?)

        /** Проверочный запуск завершился. [result] — что вернул Python (см. [CheckRun.parse]). */
        fun onCheckFinished(result: CheckRun)

        /** Процесс Python завершился сам (например, программе не хватило памяти). */
        fun onPythonCrashed()
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val replies = Messenger(Handler(Looper.getMainLooper(), ::handleReply))

    private var connection: ServiceConnection? = null
    private var service: Messenger? = null
    private var servicePid = 0
    private var runId = 0
    private var running = false
    private var closed = false

    // Процесс, остановленный кнопкой «Стоп», и получатель сигнала о его завершении.
    // Ссылки держим, пока сигнал не придёт: иначе сборщик мусора может удалить их раньше,
    // сигнал потеряется и новый Python не запустится (так было на Android 7).
    private var stoppedBinder: IBinder? = null
    private var stoppedRecipient: IBinder.DeathRecipient? = null

    // Поднимает новый процесс Python после «Стоп». Вызывается по сигналу о завершении
    // старого процесса или, если сигнал почему-то не пришёл, через RESTART_FALLBACK_MS.
    private val restartAfterStop: Runnable = object : Runnable {
        override fun run() {
            mainHandler.removeCallbacks(this)
            stoppedBinder = null
            stoppedRecipient = null
            if (!closed && connection == null) bind()
        }
    }

    fun connect() {
        if (connection == null && !closed) bind()
    }

    fun run(code: String) {
        if (running || service == null) return
        running = true
        runId++
        send(MSG_RUN, runId) { putString(KEY_CODE, code) }
    }

    /** Проверочный запуск для теста задачи: ввод берётся из теста, вывод на экран не идёт. */
    fun check(code: String, input: String, checkCode: String, setup: String) {
        if (running || service == null) return
        running = true
        runId++
        send(MSG_CHECK, runId) {
            putString(KEY_CODE, code)
            putString(KEY_INPUT, input)
            putString(KEY_CHECK, checkCode)
            putString(KEY_SETUP, setup)
        }
    }

    fun sendInput(line: String) {
        if (running) send(MSG_INPUT, runId) { putString(KEY_TEXT, line) }
    }

    /** «Стоп»: завершаем процесс Python целиком и сразу поднимаем новый. */
    fun stop() {
        val oldConnection = connection ?: return
        val oldBinder = service?.binder
        val pid = servicePid
        running = false
        runId++
        service = null
        servicePid = 0
        connection = null
        appContext.unbindService(oldConnection)
        if (pid != 0) Process.killProcess(pid)
        // Новый процесс поднимаем, когда старый точно завершился: иначе Android может
        // попытаться подключиться к ещё не умершему процессу.
        if (oldBinder == null) {
            restartAfterStop.run()
            return
        }
        val recipient = IBinder.DeathRecipient { mainHandler.post(restartAfterStop) }
        stoppedBinder = oldBinder
        stoppedRecipient = recipient
        try {
            oldBinder.linkToDeath(recipient, 0)
            mainHandler.postDelayed(restartAfterStop, RESTART_FALLBACK_MS)
        } catch (_: RemoteException) {
            // Процесс уже завершился.
            restartAfterStop.run()
        }
    }

    /** Экран закрыт навсегда: отключаемся и не оставляем программу работать в фоне. */
    fun close() {
        closed = true
        mainHandler.removeCallbacks(restartAfterStop)
        if (running && servicePid != 0) Process.killProcess(servicePid)
        connection?.let { appContext.unbindService(it) }
        connection = null
        service = null
        running = false
    }

    private fun bind() {
        val newConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                if (connection !== this) return
                service = Messenger(binder)
                send(MSG_REGISTER)
            }

            override fun onServiceDisconnected(name: ComponentName) {
                if (connection !== this) return
                // Процесс завершился не по кнопке «Стоп». Привязка осталась, поэтому
                // Android сам запустит его заново и снова вызовет onServiceConnected.
                service = null
                servicePid = 0
                if (running) {
                    running = false
                    runId++
                }
                listener.onPythonCrashed()
            }
        }
        connection = newConnection
        appContext.bindService(
            Intent(appContext, PythonRunnerService::class.java),
            newConnection,
            Context.BIND_AUTO_CREATE,
        )
    }

    private fun handleReply(msg: Message): Boolean {
        // Сообщения о программе с другим номером запуска — от уже остановленной программы.
        val current = running && msg.arg1 == runId
        when (msg.what) {
            MSG_READY -> if (service != null) {
                servicePid = msg.arg1
                listener.onPythonReady(msg.data.getString(KEY_VERSION).orEmpty())
            }
            MSG_START_FAILED -> listener.onPythonStartFailed(msg.data.getString(KEY_TEXT).orEmpty())
            MSG_OUTPUT -> if (current) {
                listener.onOutput(msg.data.getString(KEY_TEXT).orEmpty(), isError = msg.arg2 == 1)
            }
            MSG_DRAW -> if (current) listener.onDraw(msg.data.getString(KEY_TEXT).orEmpty())
            MSG_INPUT_REQUEST -> if (current) listener.onInputRequested()
            MSG_FINISHED -> if (current) {
                running = false
                listener.onFinished(PythonError.parse(msg.data.getString(KEY_ERROR).orEmpty()))
            }
            MSG_CHECK_RESULT -> if (current) {
                running = false
                listener.onCheckFinished(CheckRun.parse(msg.data.getString(KEY_RESULT).orEmpty()))
            }
        }
        return true
    }

    private fun send(what: Int, arg1: Int = 0, fill: Bundle.() -> Unit = {}) {
        val target = service ?: return
        val message = Message.obtain(null, what, arg1, 0).apply {
            data = Bundle().apply(fill)
            replyTo = replies
        }
        try {
            target.send(message)
        } catch (_: RemoteException) {
            // Процесс Python только что завершился; onServiceDisconnected сообщит об этом.
        }
    }

    private companion object {
        const val RESTART_FALLBACK_MS = 3_000L
    }
}
