package am.samsoft.handcode.draw

/**
 * Фигура модуля draw в координатах холста: точка (0, 0) в центре, ось y вверх,
 * видно всё от -[Drawing.HALF] до [Drawing.HALF]. Цвета — 0xRRGGBB, null — без заливки.
 */
sealed interface Shape {
    data class Line(
        val x1: Float, val y1: Float, val x2: Float, val y2: Float,
        val color: Int, val width: Float,
    ) : Shape

    /** Прямоугольник: левый нижний угол (x, y), ширина [w] и высота [h]. */
    data class Rect(
        val x: Float, val y: Float, val w: Float, val h: Float,
        val color: Int, val fill: Int?, val width: Float,
    ) : Shape

    data class Circle(
        val x: Float, val y: Float, val r: Float,
        val color: Int, val fill: Int?, val width: Float,
    ) : Shape

    /** Многоугольник: [points] — x и y по очереди. */
    data class Polygon(
        val points: List<Float>,
        val color: Int, val fill: Int?, val width: Float,
    ) : Shape

    /** Текст: левый нижний угол (x, y), [size] — высота букв. */
    data class Text(
        val x: Float, val y: Float, val size: Float,
        val color: Int, val text: String,
    ) : Shape
}

/** Где перо и куда оно смотрит: [heading] в градусах, 0 — вправо, против часовой стрелки. */
data class Pen(val x: Float, val y: Float, val heading: Float, val down: Boolean)

/**
 * Рисунок программы: цвет холста, фигуры и перо (если программа им пользовалась).
 *
 * Обычный класс, а не data class: сравнивать тысячи фигур при каждом обновлении экрана
 * незачем, новый рисунок — всегда новый объект.
 */
class Drawing(
    val background: Int = WHITE,
    val shapes: List<Shape> = emptyList(),
    val pen: Pen? = null,
    /** Фигур было больше [MAX_SHAPES]: лишние не показаны. */
    val truncated: Boolean = false,
) {
    /**
     * Рисунок после пачки команд из Python: [batch] — фигуры через [RECORD],
     * поля фигуры через [FIELD] (формат задаёт draw._encode). Испорченные фигуры пропускаем.
     */
    fun withBatch(batch: String): Drawing {
        var background = background
        var shapes: MutableList<Shape>? = null
        var pen = pen
        var truncated = truncated
        for (record in batch.split(RECORD)) {
            val fields = record.split(FIELD)
            when (fields[0]) {
                "B" -> parseColor(fields.getOrNull(1))?.let { background = it }
                "X" -> {
                    shapes = ArrayList()
                    truncated = false
                }
                "N" -> parsePen(fields)?.let { pen = it }
                else -> {
                    val shape = parseShape(fields) ?: continue
                    val list = shapes ?: ArrayList(this.shapes).also { shapes = it }
                    if (list.size < MAX_SHAPES) list += shape else truncated = true
                }
            }
        }
        return Drawing(background, shapes ?: this.shapes, pen, truncated)
    }

    companion object {
        /** Сторона холста в шагах draw и половина стороны. */
        const val SIZE = 400f
        const val HALF = SIZE / 2

        /** Больше фигур не показываем: слабый телефон не успевал бы перерисовывать экран. */
        const val MAX_SHAPES = 20_000

        const val WHITE = 0xFFFFFF
        const val FIELD = '\u001f'
        const val RECORD = '\u001e'

        private fun parseShape(f: List<String>): Shape? = when (f[0]) {
            "L" -> if (f.size == 7) {
                Shape.Line(
                    x1 = num(f[1]) ?: return null, y1 = num(f[2]) ?: return null,
                    x2 = num(f[3]) ?: return null, y2 = num(f[4]) ?: return null,
                    color = parseColor(f[5]) ?: return null, width = num(f[6]) ?: return null,
                )
            } else null
            "R" -> if (f.size == 8) {
                Shape.Rect(
                    x = num(f[1]) ?: return null, y = num(f[2]) ?: return null,
                    w = num(f[3]) ?: return null, h = num(f[4]) ?: return null,
                    color = parseColor(f[5]) ?: return null, fill = parseColor(f[6]),
                    width = num(f[7]) ?: return null,
                )
            } else null
            "C" -> if (f.size == 7) {
                Shape.Circle(
                    x = num(f[1]) ?: return null, y = num(f[2]) ?: return null, r = num(f[3]) ?: return null,
                    color = parseColor(f[4]) ?: return null, fill = parseColor(f[5]),
                    width = num(f[6]) ?: return null,
                )
            } else null
            "P" -> if (f.size >= 10 && (f.size - 4) % 2 == 0) {
                val points = f.subList(4, f.size).map { num(it) ?: return null }
                Shape.Polygon(
                    points = points,
                    color = parseColor(f[1]) ?: return null, fill = parseColor(f[2]),
                    width = num(f[3]) ?: return null,
                )
            } else null
            "T" -> if (f.size == 6) {
                Shape.Text(
                    x = num(f[1]) ?: return null, y = num(f[2]) ?: return null, size = num(f[3]) ?: return null,
                    color = parseColor(f[4]) ?: return null, text = f[5],
                )
            } else null
            else -> null
        }

        private fun parsePen(f: List<String>): Pen? {
            if (f.size != 5) return null
            return Pen(
                x = num(f[1]) ?: return null,
                y = num(f[2]) ?: return null,
                heading = num(f[3]) ?: return null,
                down = f[4] == "1",
            )
        }

        private fun num(text: String): Float? = text.toFloatOrNull()?.takeIf { it.isFinite() }

        /** "#rrggbb" → 0xRRGGBB; пустая строка и всё непонятное → null. */
        fun parseColor(text: String?): Int? {
            if (text == null || text.length != 7 || text[0] != '#') return null
            val digits = text.substring(1)
            if (!digits.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
            return digits.toInt(16)
        }
    }
}
