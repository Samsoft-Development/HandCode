package am.samsoft.handcode.python

import am.samsoft.handcode.python.OutputBuffer.Chunk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class OutputBufferTest {

    @Test
    fun consecutiveWritesOfOneStreamAreJoined() {
        val buffer = OutputBuffer()
        buffer.write(isError = false, "При")
        buffer.write(isError = false, "вет\n")
        assertEquals(listOf(Chunk(false, "Привет\n")), buffer.drain())
    }

    @Test
    fun streamsKeepTheirOrder() {
        val buffer = OutputBuffer()
        buffer.write(isError = false, "a")
        buffer.write(isError = true, "b")
        buffer.write(isError = false, "c")
        assertEquals(listOf(Chunk(false, "a"), Chunk(true, "b"), Chunk(false, "c")), buffer.drain())
    }

    @Test
    fun drainEmptiesTheBuffer() {
        val buffer = OutputBuffer()
        buffer.write(isError = false, "x")
        buffer.drain()
        assertEquals(emptyList<Chunk>(), buffer.drain())
    }

    @Test
    fun fullBufferMakesWriterWaitUntilDrained() {
        val buffer = OutputBuffer(limit = 4)
        buffer.write(isError = false, "1234")
        val written = CountDownLatch(1)
        Thread {
            buffer.write(isError = false, "5")
            written.countDown()
        }.start()
        // Пока буфер полон, вторая запись ждёт.
        assertTrue(!written.await(200, TimeUnit.MILLISECONDS))
        buffer.drain()
        assertTrue(written.await(2, TimeUnit.SECONDS))
        assertEquals(listOf(Chunk(false, "5")), buffer.drain())
    }
}
