package am.samsoft.handcode.editor

/** Вид слова в коде: от него зависит цвет подсветки. */
enum class TokenKind { Keyword, Builtin, Text, Comment, Number, Definition }

/** Кусок кода [start, end) одного вида. */
data class Token(val kind: TokenKind, val start: Int, val end: Int)

/**
 * Простой разбор кода Python для подсветки: служебные слова, встроенные функции,
 * строки, комментарии, числа и имена после def и class.
 *
 * Это не полноценный разбор языка, а быстрый проход по тексту: программы учеников
 * короткие, и подсветке достаточно узнавать слова. Ошибки в коде (например,
 * незакрытая кавычка) разбор не ломают — подсветка просто продолжается дальше.
 */
object PythonHighlighter {

    fun tokenize(text: CharSequence): List<Token> {
        val tokens = ArrayList<Token>()
        val length = text.length
        var index = 0
        // Следующее имя — название функции или класса (после def или class).
        var expectDefinition = false

        while (index < length) {
            val char = text[index]
            when {
                char == '#' -> {
                    val end = lineEnd(text, index)
                    tokens += Token(TokenKind.Comment, index, end)
                    index = end
                }
                char == '"' || char == '\'' -> {
                    val end = stringEnd(text, index)
                    tokens += Token(TokenKind.Text, index, end)
                    index = end
                    expectDefinition = false
                }
                char.isDigit() || (char == '.' && index + 1 < length && text[index + 1].isDigit()) -> {
                    val end = numberEnd(text, index)
                    tokens += Token(TokenKind.Number, index, end)
                    index = end
                    expectDefinition = false
                }
                isIdentifierStart(char) -> {
                    val end = identifierEnd(text, index)
                    // Строка с приставкой: f"...", r'...', rb"..." и т. п.
                    if (end < length && (text[end] == '"' || text[end] == '\'') &&
                        text.substring(index, end).lowercase() in STRING_PREFIXES
                    ) {
                        val stringEnd = stringEnd(text, end)
                        tokens += Token(TokenKind.Text, index, stringEnd)
                        index = stringEnd
                        expectDefinition = false
                        continue
                    }
                    val word = text.substring(index, end)
                    when {
                        expectDefinition -> {
                            tokens += Token(TokenKind.Definition, index, end)
                            expectDefinition = false
                        }
                        word in KEYWORDS -> {
                            tokens += Token(TokenKind.Keyword, index, end)
                            expectDefinition = word == "def" || word == "class"
                        }
                        // obj.print — это не встроенная функция print, а свойство объекта.
                        word in BUILTINS && !isAfterDot(text, index) ->
                            tokens += Token(TokenKind.Builtin, index, end)
                    }
                    index = end
                }
                else -> {
                    if (!char.isWhitespace()) expectDefinition = false
                    index++
                }
            }
        }
        return tokens
    }

    private fun lineEnd(text: CharSequence, from: Int): Int {
        var index = from
        while (index < text.length && text[index] != '\n') index++
        return index
    }

    /** Конец строки-текста, которая начинается кавычкой в [quoteAt]. */
    private fun stringEnd(text: CharSequence, quoteAt: Int): Int {
        val quote = text[quoteAt]
        val length = text.length
        val triple = quoteAt + 2 < length && text[quoteAt + 1] == quote && text[quoteAt + 2] == quote
        var index = quoteAt + if (triple) 3 else 1
        while (index < length) {
            val char = text[index]
            when {
                // Обратная косая черта защищает следующий символ, в том числе кавычку.
                char == '\\' -> index += 2
                triple && char == quote && index + 2 < length &&
                    text[index + 1] == quote && text[index + 2] == quote -> return index + 3
                !triple && char == quote -> return index + 1
                // Незакрытая обычная строка заканчивается вместе со строкой кода.
                !triple && char == '\n' -> return index
                else -> index++
            }
        }
        return length
    }

    private fun numberEnd(text: CharSequence, from: Int): Int {
        val hex = from + 1 < text.length && text[from] == '0' && (text[from + 1] == 'x' || text[from + 1] == 'X')
        var index = from
        while (index < text.length) {
            val char = text[index]
            val exponentSign = (char == '+' || char == '-') && !hex &&
                (text[index - 1] == 'e' || text[index - 1] == 'E')
            if (char.isLetterOrDigit() || char == '_' || char == '.' || exponentSign) index++ else break
        }
        return index
    }

    private fun isIdentifierStart(char: Char) = char == '_' || char.isLetter()

    private fun identifierEnd(text: CharSequence, from: Int): Int {
        var index = from
        while (index < text.length && (text[index] == '_' || text[index].isLetterOrDigit())) index++
        return index
    }

    private fun isAfterDot(text: CharSequence, index: Int): Boolean {
        var before = index - 1
        while (before >= 0 && (text[before] == ' ' || text[before] == '\t')) before--
        return before >= 0 && text[before] == '.'
    }

    private val STRING_PREFIXES = setOf("r", "u", "b", "f", "rb", "br", "fr", "rf")

    // Служебные слова Python 3.11 (модуль keyword).
    private val KEYWORDS = setOf(
        "False", "None", "True", "and", "as", "assert", "async", "await", "break", "class",
        "continue", "def", "del", "elif", "else", "except", "finally", "for", "from", "global",
        "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise",
        "return", "try", "while", "with", "yield",
    )

    // Встроенные функции и самые частые ошибки — то, что встречается в уроках.
    private val BUILTINS = setOf(
        "abs", "all", "any", "bin", "bool", "chr", "dict", "dir", "divmod", "enumerate",
        "filter", "float", "format", "hex", "id", "input", "int", "isinstance", "iter", "len",
        "list", "map", "max", "min", "next", "object", "oct", "open", "ord", "pow", "print",
        "range", "repr", "reversed", "round", "set", "sorted", "str", "sum", "super", "tuple",
        "type", "zip", "help",
        "Exception", "ValueError", "TypeError", "NameError", "ZeroDivisionError", "IndexError",
        "KeyError", "AttributeError", "FileNotFoundError", "RuntimeError",
    )
}
