package am.samsoft.handcode.python

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawingBufferTest {

    private val sep = DrawingBuffer.RECORD.toString()

    @Test
    fun drainTakesEverythingOnce() {
        val buffer = DrawingBuffer()
        buffer.add("a")
        buffer.add("b")
        assertEquals(listOf("a", "b"), buffer.drain())
        assertTrue(buffer.drain().isEmpty())
    }

    @Test
    fun smallShapesGoInOneMessage() {
        assertEquals(listOf("a${sep}b${sep}c"), DrawingBuffer.batches(listOf("a", "b", "c"), maxChars = 100))
    }

    @Test
    fun messagesStayUnderTheLimit() {
        val shapes = List(10) { "x".repeat(10) }
        val batches = DrawingBuffer.batches(shapes, maxChars = 32)
        // В 32 символа помещаются ровно три фигуры по 10 символов и два разделителя.
        assertEquals(listOf(32, 32, 32, 10), batches.map { it.length })
        assertTrue(batches.all { it.length <= 32 })
        assertEquals(shapes, batches.flatMap { it.split(sep) })
    }

    @Test
    fun longShapeGoesAlone() {
        val long = "y".repeat(50)
        assertEquals(listOf("a", long, "b"), DrawingBuffer.batches(listOf("a", long, "b"), maxChars = 10))
    }

    @Test
    fun nothingToSend() {
        assertTrue(DrawingBuffer.batches(emptyList(), maxChars = 10).isEmpty())
    }

    @Test(timeout = 5_000)
    fun programWaitsWhenTheBufferIsFull() {
        val buffer = DrawingBuffer(limit = 2)
        buffer.add("1")
        buffer.add("2")
        val writer = Thread { buffer.add("3") }.apply { start() }
        writer.join(200)
        assertTrue("третья фигура ждёт, пока заберут первые", writer.isAlive)
        assertEquals(listOf("1", "2"), buffer.drain())
        writer.join()
        assertEquals(listOf("3"), buffer.drain())
    }
}
