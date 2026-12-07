package am.samsoft.handcode.editor

/**
 * Правила отступов для редактора. Чистые функции без Compose: их легко проверить тестами.
 * В Python отступ — часть программы, поэтому редактор помогает ставить его правильно.
 */
object AutoIndent {

    /** Один уровень отступа — 4 пробела, как принято в Python. */
    const val INDENT = "    "

    // После этих слов блок обычно заканчивается, и следующая строка сдвигается влево.
    private val BLOCK_ENDERS = setOf("return", "pass", "break", "continue", "raise")

    /**
     * Какой отступ поставить в начале новой строки. [newlineAt] — позиция только что
     * вставленного перевода строки; строка перед ним — та, на которой нажали Enter.
     */
    fun indentAfterNewline(text: CharSequence, newlineAt: Int): String {
        var lineStart = newlineAt
        while (lineStart > 0 && text[lineStart - 1] != '\n') lineStart--
        var contentStart = lineStart
        while (contentStart < newlineAt && (text[contentStart] == ' ' || text[contentStart] == '\t')) contentStart++

        val indent = text.substring(lineStart, contentStart).replace("\t", INDENT)
        val content = withoutComment(text.substring(contentStart, newlineAt)).trimEnd()
        val firstWord = content.takeWhile { it == '_' || it.isLetterOrDigit() }
        return when {
            // if x:, for i in range(3):, def f(): — начинается новый блок.
            content.endsWith(':') -> indent + INDENT
            firstWord in BLOCK_ENDERS -> indent.dropLast(INDENT.length)
            else -> indent
        }
    }

    /**
     * Умный Backspace: человек стёр один пробел в отступе, а перед курсором остались
     * только пробелы. Возвращает, сколько пробелов стереть ещё, чтобы отступ стал
     * кратным 4 — так одно нажатие убирает целый уровень отступа.
     */
    fun extraSpacesToDelete(text: CharSequence, cursor: Int): Int {
        var lineStart = cursor
        while (lineStart > 0 && text[lineStart - 1] != '\n') lineStart--
        for (index in lineStart until cursor) {
            if (text[index] != ' ') return 0
        }
        return (cursor - lineStart) % INDENT.length
    }

    /** Строка кода без комментария (# внутри текста в кавычках комментарием не считается). */
    private fun withoutComment(line: String): String {
        val comment = PythonHighlighter.tokenize(line).firstOrNull { it.kind == TokenKind.Comment }
        return if (comment == null) line else line.substring(0, comment.start)
    }
}
