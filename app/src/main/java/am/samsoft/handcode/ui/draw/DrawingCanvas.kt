package am.samsoft.handcode.ui.draw

import am.samsoft.handcode.R
import am.samsoft.handcode.draw.Drawing
import am.samsoft.handcode.draw.Pen
import am.samsoft.handcode.draw.Shape
import am.samsoft.handcode.ui.theme.HandCodeTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Рисунок программы и, если фигур оказалось слишком много, предупреждение под ним. */
@Composable
fun DrawingPanel(drawing: Drawing, modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DrawingCanvas(drawing, Modifier.weight(1f).fillMaxWidth())
        if (drawing.truncated) {
            Text(
                stringResource(R.string.drawing_truncated, Drawing.MAX_SHAPES),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * Холст модуля draw: квадрат [Drawing.SIZE] шагов, вписанный в доступное место по центру.
 * Холст всегда как бумага — по умолчанию белый и в тёмной теме, чтобы рисунок выглядел
 * одинаково у всех.
 */
@Composable
fun DrawingCanvas(drawing: Drawing, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val border = MaterialTheme.colorScheme.outline
    val description = stringResource(R.string.drawing_description, drawing.shapes.size)
    Canvas(modifier.semantics { contentDescription = description }) {
        val side = min(size.width, size.height)
        if (side <= 0f) return@Canvas
        val view = Viewport(
            left = (size.width - side) / 2f,
            top = (size.height - side) / 2f,
            scale = side / Drawing.SIZE,
        )
        clipRect(view.left, view.top, view.left + side, view.top + side) {
            drawRect(rgb(drawing.background), Offset(view.left, view.top), Size(side, side))
            for (shape in drawing.shapes) drawShape(shape, view, textMeasurer)
            drawing.pen?.let { drawPen(it, view) }
        }
        drawRect(border, Offset(view.left, view.top), Size(side, side), style = Stroke(1.dp.toPx()))
    }
}

/** Пересчёт координат draw (центр, ось y вверх) в точки экрана (левый верхний угол, ось y вниз). */
private class Viewport(val left: Float, val top: Float, val scale: Float) {
    fun x(x: Float) = left + (x + Drawing.HALF) * scale
    fun y(y: Float) = top + (Drawing.HALF - y) * scale
    fun point(x: Float, y: Float) = Offset(x(x), y(y))
    fun length(value: Float) = value * scale

    // Даже самая тонкая линия должна быть видна: не тоньше одной точки экрана.
    fun stroke(width: Float) = Stroke(max(width * scale, 1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
}

private fun DrawScope.drawShape(shape: Shape, view: Viewport, textMeasurer: TextMeasurer) {
    when (shape) {
        is Shape.Line -> drawLine(
            rgb(shape.color),
            view.point(shape.x1, shape.y1),
            view.point(shape.x2, shape.y2),
            strokeWidth = max(view.length(shape.width), 1f),
            cap = StrokeCap.Round,
        )
        is Shape.Rect -> {
            // Левый нижний угол в draw — это левый верхний на экране после подъёма на высоту.
            val topLeft = view.point(shape.x, shape.y + shape.h)
            val size = Size(view.length(shape.w), view.length(shape.h))
            shape.fill?.let { drawRect(rgb(it), topLeft, size) }
            drawRect(rgb(shape.color), topLeft, size, style = view.stroke(shape.width))
        }
        is Shape.Circle -> {
            val center = view.point(shape.x, shape.y)
            val radius = view.length(shape.r)
            shape.fill?.let { drawCircle(rgb(it), radius, center) }
            drawCircle(rgb(shape.color), radius, center, style = view.stroke(shape.width))
        }
        is Shape.Polygon -> {
            val path = Path().apply {
                moveTo(view.x(shape.points[0]), view.y(shape.points[1]))
                for (i in 2 until shape.points.size step 2) {
                    lineTo(view.x(shape.points[i]), view.y(shape.points[i + 1]))
                }
                close()
            }
            shape.fill?.let { drawPath(path, rgb(it)) }
            drawPath(path, rgb(shape.color), style = view.stroke(shape.width))
        }
        is Shape.Text -> {
            val layout = textMeasurer.measure(
                shape.text,
                TextStyle(color = rgb(shape.color), fontSize = view.length(shape.size).toSp()),
            )
            // (x, y) — левый нижний угол текста.
            drawText(layout, topLeft = Offset(view.x(shape.x), view.y(shape.y) - layout.size.height))
        }
    }
}

/** Перо — маленький треугольник, который смотрит туда же, куда перо. Поднятое перо — только контур. */
private fun DrawScope.drawPen(pen: Pen, view: Viewport) {
    val tip = view.length(PEN_LENGTH)
    val half = view.length(PEN_LENGTH / 2.5f)
    val center = view.point(pen.x, pen.y)
    // На экране ось y смотрит вниз, поэтому угол берём с минусом.
    val angle = Math.toRadians(-pen.heading.toDouble())
    val dx = cos(angle).toFloat()
    val dy = sin(angle).toFloat()
    // Острый конец — ровно там, где перо, основание — позади него.
    val baseX = center.x - dx * tip
    val baseY = center.y - dy * tip
    val path = Path().apply {
        moveTo(center.x, center.y)
        lineTo(baseX - dy * half, baseY + dx * half)
        lineTo(baseX + dy * half, baseY - dx * half)
        close()
    }
    if (pen.down) drawPath(path, PEN_COLOR)
    drawPath(path, PEN_COLOR, style = Stroke(max(view.length(1.5f), 1f), join = StrokeJoin.Round))
}

private const val PEN_LENGTH = 14f
private val PEN_COLOR = Color(0xFF455A64)

private fun rgb(color: Int) = Color(0xFF000000.toInt() or color)

// Превью: Android Studio рисует холст прямо в редакторе, без запуска на телефоне.
@Preview(showBackground = true)
@Composable
private fun DrawingCanvasPreview() {
    HandCodeTheme {
        DrawingCanvas(
            Drawing(
                shapes = listOf(
                    Shape.Rect(-150f, -150f, 300f, 120f, color = 0x000000, fill = 0x87CEEB, width = 2f),
                    Shape.Circle(0f, 60f, 70f, color = 0xFF0000, fill = 0xFFFF00, width = 3f),
                    Shape.Polygon(listOf(-60f, -30f, 60f, -30f, 0f, 40f), color = 0x008000, fill = null, width = 4f),
                    Shape.Text(-180f, 170f, 24f, color = 0x000000, text = "Привет!"),
                ),
                pen = Pen(100f, -100f, 45f, down = true),
            ),
            Modifier.size(300.dp),
        )
    }
}
