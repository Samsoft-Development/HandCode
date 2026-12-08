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
import am.samsoft.handcode.sandbox.SandboxFiles
import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue

/**
 * Служба, в которой работает Python. В манифесте она вынесена в отдельный процесс
 * (android:process=":python"), поэтому зависшая программа ученика не вешает интерфейс,
 * а кнопка «Стоп» просто завершает этот процесс.
 *
 * Все сообщения обрабатываются в главном потоке процесса, а сама программа — в потоке Python.
 */
class PythonRunnerService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val incoming = Messenger(Handler(Looper.getMainLooper(), ::handleMessage))

    // Один поток для Python с большим стеком: глубокая рекурсия в программе ученика
    // должна заканчиваться понятной RecursionError, а не падением процесса.
    private val pythonThread: ExecutorService = Executors.newSingleThreadExecutor { task ->
        Thread(null, task, "python", PYTHON_STACK_SIZE)
    }

    private val output = OutputBuffer()
    private val drawing = DrawingBuffer()
    private val inputLines = LinkedBlockingQueue<String>()
    private val bridge = PythonBridge(output, drawing, inputLines) {
        // Сначала отправляем всё напечатанное (например, вопрос из input("Имя? ")), потом просьбу о вводе.
        mainHandler.post {
            flushOutput()
            send(MSG_INPUT_REQUEST, currentRunId)
        }
    }

    private var client: Messenger? = null
    private var pythonVersion: String? = null
    private var startError: String? = null
    private var currentRunId = 0
    private var running = false

    // Отправляет накопленный вывод и рисунок в приложение раз в FLUSH_INTERVAL_MS, пока идёт программа.
    private val flushTicker = object : Runnable {
        override fun run() {
            flushOutput()
            mainHandler.postDelayed(this, FLUSH_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        // Python запускаем сразу, заранее: к нажатию «Запустить» он уже готов.
        pythonThread.execute(::startPython)
    }

    override fun onBind(intent: Intent): IBinder = incoming.binder

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        pythonThread.shutdownNow()
        super.onDestroy()
    }

    private fun startPython() {
        try {
            if (!Python.isStarted()) {
                Python.start(AndroidPlatform(applicationContext))
            }
            val python = Python.getInstance()
            // Файлы программ: обычный запуск — в папке песочницы, проверки задач — во временной папке.
            python.getModule("handcode_runner").callAttr(
                "configure",
                File(filesDir, SandboxFiles.FOLDER).path,
                File(cacheDir, CHECK_FOLDER).path,
            )
            val version = python.getModule("platform")
                .callAttr("python_version").toString()
            mainHandler.post {
                pythonVersion = version
                sendReadyIfPossible()
            }
        } catch (e: Throwable) {
            mainHandler.post {
                startError = e.message ?: e.toString()
                sendReadyIfPossible()
            }
        }
    }

    private fun handleMessage(msg: Message): Boolean {
        when (msg.what) {
            MSG_REGISTER -> {
                client = msg.replyTo
                sendReadyIfPossible()
            }
            MSG_RUN -> startRun(msg.arg1, msg.data.getString(KEY_CODE).orEmpty())
            MSG_CHECK -> startCheck(
                runId = msg.arg1,
                code = msg.data.getString(KEY_CODE).orEmpty(),
                input = msg.data.getString(KEY_INPUT).orEmpty(),
                check = msg.data.getString(KEY_CHECK).orEmpty(),
                setup = msg.data.getString(KEY_SETUP).orEmpty(),
            )
            MSG_INPUT -> if (running && msg.arg1 == currentRunId) {
                inputLines.offer(msg.data.getString(KEY_TEXT).orEmpty())
            }
        }
        return true
    }

    private fun sendReadyIfPossible() {
        if (client == null) return
        val error = startError
        if (error != null) {
            send(MSG_START_FAILED) { putString(KEY_TEXT, error) }
            return
        }
        val version = pythonVersion ?: return
        send(MSG_READY, Process.myPid()) { putString(KEY_VERSION, version) }
    }

    private fun startRun(runId: Int, code: String) {
        if (running || pythonVersion == null) return
        running = true
        currentRunId = runId
        inputLines.clear()
        mainHandler.postDelayed(flushTicker, FLUSH_INTERVAL_MS)
        pythonThread.execute {
            val errorJson = runCode(code)
            mainHandler.post {
                mainHandler.removeCallbacks(flushTicker)
                flushOutput()
                running = false
                send(MSG_FINISHED, runId) { putString(KEY_ERROR, errorJson) }
            }
        }
    }

    /** Проверочный запуск: вывод не идёт на экран, а возвращается целиком в конце. */
    private fun startCheck(runId: Int, code: String, input: String, check: String, setup: String) {
        if (running || pythonVersion == null) return
        running = true
        currentRunId = runId
        pythonThread.execute {
            val result = try {
                Python.getInstance().getModule("handcode_runner")
                    .callAttr("check", code, input, check, setup)
                    .toString()
            } catch (e: Throwable) {
                // Сломался сам запуск, а не программа ученика.
                JSONObject()
                    .put("output", "")
                    .put("error", JSONObject().put("kind", "InternalError").put("message", e.toString()).put("details", e.toString()))
                    .toString()
            }
            mainHandler.post {
                running = false
                send(MSG_CHECK_RESULT, runId) { putString(KEY_RESULT, result) }
            }
        }
    }

    /** Выполняет программу. Возвращает "" или JSON с описанием ошибки (см. handcode_runner.py). */
    private fun runCode(code: String): String = try {
        Python.getInstance().getModule("handcode_runner")
            .callAttr("run", code, bridge)
            .toString()
    } catch (e: Throwable) {
        // Сюда попадаем, только если сломался сам запуск, а не программа ученика.
        JSONObject()
            .put("kind", "InternalError")
            .put("message", e.toString())
            .put("details", e.toString())
            .toString()
    }

    private fun flushOutput() {
        for (chunk in output.drain()) {
            // Большой вывод режем на части: у одного сообщения Binder есть предел размера.
            for (part in chunk.text.chunked(MAX_MESSAGE_CHARS)) {
                send(MSG_OUTPUT, currentRunId, if (chunk.isError) 1 else 0) { putString(KEY_TEXT, part) }
            }
        }
        for (batch in DrawingBuffer.batches(drawing.drain(), MAX_MESSAGE_CHARS)) {
            send(MSG_DRAW, currentRunId) { putString(KEY_TEXT, batch) }
        }
    }

    private fun send(what: Int, arg1: Int = 0, arg2: Int = 0, fill: Bundle.() -> Unit = {}) {
        val target = client ?: return
        val message = Message.obtain(null, what, arg1, arg2).apply { data = Bundle().apply(fill) }
        try {
            target.send(message)
        } catch (_: RemoteException) {
            // Приложение закрылось: отвечать больше некому.
            client = null
        }
    }

    private companion object {
        const val PYTHON_STACK_SIZE = 16L * 1024 * 1024
        const val FLUSH_INTERVAL_MS = 100L
        // Обычно весь вывод за один такт помещается в одно сообщение (см. OutputBuffer.DEFAULT_LIMIT).
        const val MAX_MESSAGE_CHARS = 32 * 1024
        // Временная папка проверок задач (внутри кэша приложения).
        const val CHECK_FOLDER = "check"
    }
}
