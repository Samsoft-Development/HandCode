package am.samsoft.handcode.python

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Копит вывод программы между отправками в приложение.
 *
 * Python пишет сюда из своего потока, а главный поток процесса регулярно забирает
 * накопленное ([drain]). Если приложение не успевает забирать текст и его набралось
 * больше [limit] символов, программа ждёт: так бесконечный print() не съест всю память.
 */
internal class OutputBuffer(private val limit: Int = DEFAULT_LIMIT) {

    companion object {
        // 16 тысяч символов за 100 мс — куда больше, чем человек успевает прочитать,
        // и при этом интерфейс на слабом телефоне не захлёбывается от вывода.
        const val DEFAULT_LIMIT = 16 * 1024
    }

    /** Кусок вывода: подряд идущий текст одного потока (обычного или потока ошибок). */
    data class Chunk(val isError: Boolean, val text: String)

    private val lock = ReentrantLock()
    private val drained = lock.newCondition()
    private val chunks = ArrayList<Pair<Boolean, StringBuilder>>()
    private var size = 0

    fun write(isError: Boolean, text: String) {
        lock.withLock {
            while (size >= limit) drained.await()
            val last = chunks.lastOrNull()
            if (last != null && last.first == isError) {
                last.second.append(text)
            } else {
                chunks += isError to StringBuilder(text)
            }
            size += text.length
        }
    }

    /** Забирает всё накопленное и будит программу, если она ждала. */
    fun drain(): List<Chunk> = lock.withLock {
        val result = chunks.map { (isError, text) -> Chunk(isError, text.toString()) }
        chunks.clear()
        size = 0
        drained.signalAll()
        result
    }
}
