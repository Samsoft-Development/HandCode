package am.samsoft.handcode.editor

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange

/**
 * Подсветка кода. OutputTransformation меняет только то, как текст выглядит на экране:
 * сам текст программы в TextFieldState остаётся без изменений.
 */
class PythonHighlighting(private val colors: CodeColors) : OutputTransformation {

    /**
     * Какие строки программы раскрашивать (номера с нуля). Цвет получают только строки
     * на экране и примерно по экрану выше и ниже: каждый добавленный цвет замедляет поле,
     * и в длинной программе раскраска целиком тормозила набор. Это состояние Compose:
     * когда редактор меняет диапазон при прокрутке, раскраска применяется заново.
     */
    var lines: IntRange by mutableStateOf(0 until INITIAL_LINES)

    // Разбор запоминаем: если текст не менялся, повторно его не разбираем.
    private var lastText: String? = null
    private var lastTokens: List<Token> = emptyList()
    private var lineStarts = IntArray(1)

    override fun TextFieldBuffer.transformOutput() {
        val text = asCharSequence().toString()
        if (text != lastText) {
            lastTokens = PythonHighlighter.tokenize(text)
            lineStarts = lineStartsOf(text)
            lastText = text
        }
        val window = lines
        val from = lineStarts.getOrElse(window.first) { text.length }
        val to = lineStarts.getOrElse(window.last + 1) { text.length }
        // Слова идут в порядке текста: пропускаем те, что выше, и останавливаемся после нижних.
        for (token in lastTokens) {
            if (token.start >= to) break
            if (token.end > from) addStyle(colors.styleFor(token.kind), token.start, token.end)
        }
    }

    private companion object {
        /** Сколько строк раскрасить, пока редактор ещё не знает, что видно на экране. */
        const val INITIAL_LINES = 100

        fun lineStartsOf(text: String): IntArray {
            val starts = IntArray(text.count { it == '\n' } + 1)
            var line = 1
            text.forEachIndexed { index, char -> if (char == '\n') starts[line++] = index + 1 }
            return starts
        }
    }
}

/**
 * Помощь при наборе кода. InputTransformation видит каждое изменение текста
 * от клавиатуры (и вставку из буфера обмена) и может его поправить:
 * - табуляция заменяется на 4 пробела;
 * - после Enter новая строка получает нужный отступ (см. [AutoIndent]);
 * - Backspace в отступе стирает сразу целый уровень.
 */
class PythonInputTransformation : InputTransformation {

    override fun TextFieldBuffer.transformInput() {
        replaceTabs()
        if (!indentNewLine()) smartBackspace()
    }

    private fun TextFieldBuffer.replaceTabs() {
        val ranges = (0 until changes.changeCount).map { changes.getRange(it) }
        // Идём с конца, чтобы замены не сдвигали ещё не обработанные места.
        for (range in ranges.asReversed()) {
            for (index in range.max - 1 downTo range.min) {
                if (charAt(index) == '\t') replace(index, index + 1, AutoIndent.INDENT)
            }
        }
    }

    /** Возвращает true, если это было нажатие Enter. */
    private fun TextFieldBuffer.indentNewLine(): Boolean {
        if (changes.changeCount == 0 || !selection.collapsed) return false
        val cursor = selection.start
        if (cursor == 0 || charAt(cursor - 1) != '\n') return false
        // Enter — это вставка с одним переводом строки, которая кончается у курсора.
        // Вставку многострочного кода из буфера обмена не трогаем.
        val typedNewline = (0 until changes.changeCount).any { change ->
            val range = changes.getRange(change)
            range.max == cursor && (range.min until range.max).count { charAt(it) == '\n' } == 1
        }
        if (!typedNewline) return false
        val indent = AutoIndent.indentAfterNewline(asCharSequence(), cursor - 1)
        if (indent.isNotEmpty()) {
            insert(cursor, indent)
            selection = TextRange(cursor + indent.length)
        }
        return true
    }

    private fun TextFieldBuffer.smartBackspace() {
        if (changes.changeCount != 1 || !selection.collapsed) return
        val range = changes.getRange(0)
        val original = changes.getOriginalRange(0)
        // Стёрт ровно один пробел, и курсор стоит на месте стёртого символа.
        if (range.length != 0 || original.length != 1) return
        if (originalText[original.min] != ' ' || selection.start != range.min) return
        val extra = AutoIndent.extraSpacesToDelete(asCharSequence(), range.min)
        if (extra == 0) return
        delete(range.min - extra, range.min)
        selection = TextRange(range.min - extra)
    }
}

/** Вставляет текст на место курсора (или вместо выделенного) — для строки символов. */
fun TextFieldState.insertAtCursor(text: String) = edit {
    val start = selection.min
    replace(start, selection.max, text)
    selection = TextRange(start + text.length)
}

/** Ставит курсор в начало строки с номером [line] (с единицы). */
fun TextFieldState.moveCursorToLine(line: Int) = edit {
    var offset = 0
    var current = 1
    while (current < line) {
        val next = asCharSequence().indexOf('\n', offset)
        if (next < 0) break
        offset = next + 1
        current++
    }
    selection = TextRange(offset)
}
