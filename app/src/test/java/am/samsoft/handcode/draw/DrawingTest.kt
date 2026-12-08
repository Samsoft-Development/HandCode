package am.samsoft.handcode.draw

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

// Строки фигур — ровно такие, какие выдаёт draw._encode (см. app/src/main/python/draw.py).
class DrawingTest {

    private fun batch(vararg shapes: String) =
        shapes.joinToString(Drawing.RECORD.toString()) { it.replace('|', Drawing.FIELD) }

    @Test
    fun everyShapeKind() {
        val drawing = Drawing().withBatch(
            batch(
                "L|0|0|100|0|#ff0000|2",
                "R|-30|-10|20|30|#ff0000|#ffff00|2",
                "C|0|0|80|#000000||3.5",
                "P|#008000|#ffff00|2|0|0|100|0|50|80",
                "T|-190|180|20|#000000|Привет, мир",
            ),
        )
        assertEquals(
            listOf(
                Shape.Line(0f, 0f, 100f, 0f, color = 0xFF0000, width = 2f),
                Shape.Rect(-30f, -10f, 20f, 30f, color = 0xFF0000, fill = 0xFFFF00, width = 2f),
                Shape.Circle(0f, 0f, 80f, color = 0x000000, fill = null, width = 3.5f),
                Shape.Polygon(listOf(0f, 0f, 100f, 0f, 50f, 80f), color = 0x008000, fill = 0xFFFF00, width = 2f),
                Shape.Text(-190f, 180f, 20f, color = 0x000000, text = "Привет, мир"),
            ),
            drawing.shapes,
        )
        assertEquals(Drawing.WHITE, drawing.background)
        assertNull(drawing.pen)
    }

    @Test
    fun batchesAddUp() {
        val first = Drawing().withBatch(batch("L|0|0|1|1|#000000|2"))
        val second = first.withBatch(batch("L|1|1|2|2|#000000|2"))
        assertEquals(1, first.shapes.size)
        assertEquals(2, second.shapes.size)
    }

    @Test
    fun backgroundPenAndClear() {
        val drawing = Drawing()
            .withBatch(batch("B|#000080", "L|0|0|1|1|#ffffff|2", "N|10|20|90|1"))
            .withBatch(batch("X", "N|10|20|180|0"))
        assertEquals(0x000080, drawing.background)
        assertTrue(drawing.shapes.isEmpty())
        assertEquals(Pen(10f, 20f, 180f, down = false), drawing.pen)
    }

    @Test
    fun penOnlyBatchKeepsTheSameShapes() {
        val before = Drawing().withBatch(batch("L|0|0|1|1|#000000|2"))
        assertSame(before.shapes, before.withBatch(batch("N|1|1|0|1")).shapes)
    }

    @Test
    fun brokenShapesAreSkipped() {
        val drawing = Drawing().withBatch(
            batch(
                "L|0|0|100|#ff0000|2",          // не хватает поля
                "C|0|0|abc|#000000||2",          // не число
                "R|0|0|1|1|red||2",              // цвет не в формате #rrggbb
                "P|#000000||2|0|0|1|1",          // меньше трёх точек
                "Q|1|2",                         // незнакомая фигура
                "",                              // пустая строка
                "L|0|0|1|1|#000000|2",
            ),
        )
        assertEquals(listOf(Shape.Line(0f, 0f, 1f, 1f, color = 0, width = 2f)), drawing.shapes)
    }

    @Test
    fun tooManyShapes() {
        val line = "L|0|0|1|1|#000000|2"
        val full = Drawing().withBatch(batch(*Array(Drawing.MAX_SHAPES) { line }))
        assertEquals(Drawing.MAX_SHAPES, full.shapes.size)
        assertFalse(full.truncated)

        val over = full.withBatch(batch(line))
        assertEquals(Drawing.MAX_SHAPES, over.shapes.size)
        assertTrue(over.truncated)

        // clear() стирает всё, и рисовать снова можно.
        val cleared = over.withBatch(batch("X", line))
        assertEquals(1, cleared.shapes.size)
        assertFalse(cleared.truncated)
    }

    @Test
    fun colors() {
        assertEquals(0xFF8800, Drawing.parseColor("#ff8800"))
        assertEquals(0xFF8800, Drawing.parseColor("#FF8800"))
        assertNull(Drawing.parseColor(""))
        assertNull(Drawing.parseColor("#ff880"))
        assertNull(Drawing.parseColor("#-12345"))
        assertNull(Drawing.parseColor("red"))
    }
}
