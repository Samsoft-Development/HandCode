package am.samsoft.handcode.ui.console

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle

/**
 * Превращает куски консоли в строки для показа. Каждая строка — отдельный элемент
 * списка (LazyColumn): на экране рисуются только видимые строки, поэтому даже
 * бесконечный вывод не тормозит интерфейс.
 */
object ConsoleLines {

    /** Как выделять разные виды текста. */
    class Styles(val error: SpanStyle, val input: SpanStyle, val note: SpanStyle)

    fun build(
        console: List<ConsoleSegment>,
        styles: Styles,
        noteText: (Int) -> String,
    ): List<AnnotatedString> {
        val lines = ArrayList<AnnotatedString>()
        var current = AnnotatedString.Builder()

        fun finishLine() {
            lines += current.toAnnotatedString()
            current = AnnotatedString.Builder()
        }

        fun appendText(text: String, style: SpanStyle?) {
            text.split('\n').forEachIndexed { index, part ->
                // Каждый перевод строки закрывает текущую строку, даже пустую.
                if (index > 0) finishLine()
                if (part.isNotEmpty()) {
                    if (style == null) current.append(part) else current.withStyle(style) { append(part) }
                }
            }
        }

        for (segment in console) {
            when (segment) {
                is ConsoleSegment.Output -> appendText(segment.text, if (segment.isError) styles.error else null)
                // Ввод человека продолжает строку с вопросом: «Как тебя зовут? Аня».
                is ConsoleSegment.UserInput -> appendText(segment.text, styles.input)
                is ConsoleSegment.Note -> {
                    if (current.length > 0) finishLine()
                    current.withStyle(styles.note) { append(noteText(segment.text)) }
                    finishLine()
                }
            }
        }
        // Незаконченная строка (например, вопрос из input()) тоже видна.
        if (current.length > 0) finishLine()
        return lines
    }
}
