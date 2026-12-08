package am.samsoft.handcode.course

import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.HtmlBlock
import org.commonmark.node.HtmlInline
import org.commonmark.node.Image
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

/** Как выделен кусок текста. */
enum class InlineStyle { Bold, Italic, Code, Link }

/** Выделение в тексте: символы с [start] по [end] (не включая). У ссылки есть адрес [url]. */
data class StyledRange(val start: Int, val end: Int, val style: InlineStyle, val url: String? = null)

/**
 * Ссылку из урока открываем, только если это обычный адрес сайта (https или http).
 * Другие схемы — javascript:, intent:, file: — урок открывать не должен.
 */
fun isWebLink(url: String): Boolean {
    val lower = url.trim().lowercase()
    return lower.startsWith("https://") || lower.startsWith("http://")
}

/** Строка текста с выделениями (жирный, курсив, код). */
data class StyledText(val text: String, val styles: List<StyledRange> = emptyList())

/**
 * Часть текста урока. Markdown разбирает библиотека commonmark, а мы переводим результат
 * в эти простые блоки: их легко нарисовать в Compose и проверить в тестах.
 */
sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: StyledText) : MarkdownBlock
    data class Paragraph(val text: StyledText) : MarkdownBlock

    /**
     * Блок кода. Код на Python ([language] = "python") можно запустить кнопкой.
     * [expectsError] — пример специально с ошибкой (```python error): автотест курса
     * проверяет, что он действительно не выполняется без ошибки.
     */
    data class Code(val code: String, val language: String, val expectsError: Boolean = false) : MarkdownBlock {
        val runnable: Boolean get() = language == "python"
    }

    /** Список. Каждый пункт — несколько блоков. [start] — номер первого пункта нумерованного списка. */
    data class ListBlock(val ordered: Boolean, val start: Int, val items: List<List<MarkdownBlock>>) : MarkdownBlock
    data class Quote(val blocks: List<MarkdownBlock>) : MarkdownBlock
    data object Divider : MarkdownBlock
}

object Markdown {

    private val parser = Parser.builder().build()

    fun parse(markdown: String): List<MarkdownBlock> = blocks(parser.parse(markdown))

    /** Короткий текст в одну строку (подсказка задачи): только выделения, без блоков. */
    fun parseInline(markdown: String): StyledText = inline(parser.parse(markdown))

    private fun blocks(parent: Node): List<MarkdownBlock> = children(parent).mapNotNull(::block)

    private fun block(node: Node): MarkdownBlock? = when (node) {
        is Heading -> MarkdownBlock.Heading(node.level, inline(node))
        is Paragraph -> MarkdownBlock.Paragraph(inline(node))
        is FencedCodeBlock -> {
            // Строка после ``` — язык и пометки: «```python» или «```python error».
            val words = node.info.orEmpty().trim().split(Regex("\\s+"))
            MarkdownBlock.Code(
                code = node.literal.removeSuffix("\n"),
                language = words.first().lowercase(),
                expectsError = "error" in words.drop(1),
            )
        }
        is IndentedCodeBlock -> MarkdownBlock.Code(node.literal.removeSuffix("\n"), language = "")
        is BulletList -> MarkdownBlock.ListBlock(false, 1, children(node).map(::blocks))
        is OrderedList -> MarkdownBlock.ListBlock(true, node.markerStartNumber ?: 1, children(node).map(::blocks))
        is BlockQuote -> MarkdownBlock.Quote(blocks(node))
        is ThematicBreak -> MarkdownBlock.Divider
        // HTML в уроках не нужен: показываем его как обычный текст, чтобы ничего не пропало.
        is HtmlBlock -> MarkdownBlock.Paragraph(StyledText(node.literal.trim()))
        else -> null
    }

    private fun inline(parent: Node): StyledText {
        val text = StringBuilder()
        val styles = mutableListOf<StyledRange>()

        fun walk(node: Node) {
            for (child in children(node)) {
                val start = text.length
                when (child) {
                    is Text -> text.append(child.literal)
                    is Code -> {
                        text.append(child.literal)
                        styles += StyledRange(start, text.length, InlineStyle.Code)
                    }
                    is Emphasis -> {
                        walk(child)
                        styles += StyledRange(start, text.length, InlineStyle.Italic)
                    }
                    is StrongEmphasis -> {
                        walk(child)
                        styles += StyledRange(start, text.length, InlineStyle.Bold)
                    }
                    // Ссылку открывает браузер телефона: у самого приложения интернета нет.
                    is Link -> {
                        walk(child)
                        styles += StyledRange(start, text.length, InlineStyle.Link, url = child.destination)
                    }
                    // Картинок в уроках пока нет: показываем их подпись.
                    is Image -> walk(child)
                    is SoftLineBreak -> text.append(' ')
                    is HardLineBreak -> text.append('\n')
                    is HtmlInline -> text.append(child.literal)
                    else -> walk(child)
                }
            }
        }

        walk(parent)
        return StyledText(text.toString(), styles.filter { it.start < it.end })
    }

    private fun children(node: Node): List<Node> = generateSequence(node.firstChild) { it.next }.toList()
}
