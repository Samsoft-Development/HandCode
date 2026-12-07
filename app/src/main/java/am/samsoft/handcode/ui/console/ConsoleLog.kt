package am.samsoft.handcode.ui.console

/**
 * Добавление текста в консоль. Чистые функции без Android: их легко проверить тестами.
 *
 * Консоль хранит не больше [MAX_CHARS] символов: если программа печатает без конца,
 * старый текст отбрасывается, и телефон не тормозит.
 */
object ConsoleLog {
    const val MAX_CHARS = 20_000

    fun append(
        console: List<ConsoleSegment>,
        segment: ConsoleSegment,
        maxChars: Int = MAX_CHARS,
    ): List<ConsoleSegment> {
        val last = console.lastOrNull()
        // Подряд идущий вывод одного потока склеиваем в один кусок.
        val joined = if (last is ConsoleSegment.Output && segment is ConsoleSegment.Output &&
            last.isError == segment.isError
        ) {
            console.dropLast(1) + last.copy(text = last.text + segment.text)
        } else {
            console + segment
        }
        return trim(joined, maxChars)
    }

    private fun trim(console: List<ConsoleSegment>, maxChars: Int): List<ConsoleSegment> {
        var excess = console.sumOf { it.length() } - maxChars
        if (excess <= 0) return console
        val result = ArrayDeque(console)
        while (excess > 0 && result.isNotEmpty()) {
            val first = result.first()
            val length = first.length()
            if (first is ConsoleSegment.Output && length > excess) {
                // Обрезаем начало первого куска по границе строки, чтобы сверху
                // не остался обрывок строки. Если перевода строки нет — режем ровно.
                val newline = first.text.indexOf('\n', excess)
                val cut = if (newline in excess until length - 1) newline + 1 else excess
                result[0] = first.copy(text = first.text.substring(cut))
                excess = 0
            } else {
                result.removeAt(0)
                excess -= length
            }
        }
        return result.toList()
    }

    private fun ConsoleSegment.length(): Int = when (this) {
        is ConsoleSegment.Output -> text.length
        is ConsoleSegment.UserInput -> text.length
        is ConsoleSegment.Note -> 0
    }
}
