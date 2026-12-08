package am.samsoft.handcode.python

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Копит фигуры модуля draw между отправками в приложение — как [OutputBuffer] копит текст.
 *
 * Python добавляет фигуры из своего потока, главный поток процесса регулярно забирает
 * их ([drain]). Если фигур набралось больше [limit], программа ждёт: бесконечный цикл
 * с рисованием не съест всю память.
 */
internal class DrawingBuffer(private val limit: Int = DEFAULT_LIMIT) {

    companion object {
        // 2000 фигур за 100 мс — больше, чем глаз успевает заметить, а слабый телефон
        // успевает их разобрать и нарисовать.
        const val DEFAULT_LIMIT = 2_000

        /** Разделитель фигур в одном сообщении (поля внутри фигуры делит другой символ, см. draw.py). */
        const val RECORD = '\u001e'

        /**
         * Склеивает фигуры в сообщения не длиннее [maxChars] символов: у одного сообщения
         * Binder есть предел размера. Фигура длиннее предела идёт отдельным сообщением целиком.
         */
        fun batches(shapes: List<String>, maxChars: Int): List<String> {
            val result = ArrayList<String>()
            val batch = StringBuilder()
            for (shape in shapes) {
                if (batch.isNotEmpty() && batch.length + 1 + shape.length > maxChars) {
                    result += batch.toString()
                    batch.clear()
                }
                if (batch.isNotEmpty()) batch.append(RECORD)
                batch.append(shape)
            }
            if (batch.isNotEmpty()) result += batch.toString()
            return result
        }
    }

    private val lock = ReentrantLock()
    private val drained = lock.newCondition()
    private val shapes = ArrayList<String>()

    fun add(shape: String) {
        lock.withLock {
            while (shapes.size >= limit) drained.await()
            shapes += shape
        }
    }

    /** Забирает все накопленные фигуры и будит программу, если она ждала. */
    fun drain(): List<String> = lock.withLock {
        val result = ArrayList(shapes)
        shapes.clear()
        drained.signalAll()
        result
    }
}
