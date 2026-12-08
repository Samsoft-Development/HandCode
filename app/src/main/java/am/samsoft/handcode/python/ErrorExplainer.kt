package am.samsoft.handcode.python

import am.samsoft.handcode.R
import androidx.annotation.StringRes

/**
 * Объяснение ошибки для человека. Тексты лежат в strings.xml, чтобы их можно было
 * переводить; [titleArg] и [hintArg] подставляются в них на место %1$s.
 */
data class ErrorExplanation(
    @StringRes val title: Int,
    @StringRes val hint: Int,
    val titleArg: String? = null,
    val hintArg: String? = null,
)

/**
 * Превращает ошибку Python в объяснение по-русски. Выбор делается по типу ошибки
 * и по английскому тексту Python 3.11: для частых ошибок новичков есть точные подсказки,
 * для остальных — общая.
 */
object ErrorExplainer {

    fun explain(error: PythonError): ErrorExplanation {
        val message = error.message
        return when (error.kind) {
            "SyntaxError" -> ErrorExplanation(R.string.error_title_syntax, syntaxHint(message))
            "IndentationError" -> ErrorExplanation(R.string.error_title_indent, indentHint(message))
            "TabError" -> ErrorExplanation(R.string.error_title_indent, R.string.error_hint_indent_tab)
            "UnboundLocalError" -> ErrorExplanation(
                R.string.error_title_unbound,
                R.string.error_hint_unbound,
                titleArg = error.name ?: firstQuoted(message) ?: UNKNOWN,
            )
            "NameError" -> {
                val name = error.name ?: firstQuoted(message) ?: UNKNOWN
                ErrorExplanation(R.string.error_title_name, R.string.error_hint_name, name, name)
            }
            "TypeError" -> ErrorExplanation(R.string.error_title_type, typeHint(message))
            "ValueError" -> valueExplanation(message)
            "ZeroDivisionError" -> ErrorExplanation(R.string.error_title_zero, R.string.error_hint_zero)
            "IndexError" -> ErrorExplanation(R.string.error_title_index, R.string.error_hint_index)
            "KeyError" -> ErrorExplanation(R.string.error_title_key, R.string.error_hint_key, titleArg = message)
            "AttributeError" -> ErrorExplanation(
                R.string.error_title_attribute,
                R.string.error_hint_attribute,
                hintArg = error.name ?: ATTRIBUTE.find(message)?.groupValues?.get(1) ?: UNKNOWN,
            )
            "ModuleNotFoundError" -> ErrorExplanation(
                R.string.error_title_module,
                R.string.error_hint_module,
                titleArg = error.name ?: firstQuoted(message) ?: UNKNOWN,
            )
            "RecursionError" -> ErrorExplanation(R.string.error_title_recursion, R.string.error_hint_recursion)
            "EOFError" -> ErrorExplanation(R.string.error_title_eof, R.string.error_hint_eof)
            "FileNotFoundError" -> ErrorExplanation(R.string.error_title_file, R.string.error_hint_file)
            "AssertionError" -> ErrorExplanation(R.string.error_title_assertion, R.string.error_hint_assertion)
            else -> ErrorExplanation(R.string.error_title_other, R.string.error_hint_other, titleArg = error.kind)
        }
    }

    @StringRes
    private fun syntaxHint(message: String): Int = when {
        message.startsWith("unterminated string literal") ||
            message.startsWith("unterminated triple-quoted string literal") -> R.string.error_hint_syntax_string
        "was never closed" in message -> R.string.error_hint_syntax_bracket_open
        message.startsWith("unmatched") || "does not match opening parenthesis" in message ->
            R.string.error_hint_syntax_bracket_extra
        "expected ':'" in message -> R.string.error_hint_syntax_colon
        "Missing parentheses in call to 'print'" in message -> R.string.error_hint_syntax_print
        "forgot a comma" in message -> R.string.error_hint_syntax_comma
        "Maybe you meant '=='" in message -> R.string.error_hint_syntax_equals
        // Клавиатура телефона часто ставит «ёлочки» или “лапки” вместо прямых кавычек.
        message.startsWith("invalid character") && TYPOGRAPHIC_QUOTES.any { "'$it'" in message } ->
            R.string.error_hint_syntax_quotes
        else -> R.string.error_hint_syntax_generic
    }

    private const val TYPOGRAPHIC_QUOTES = "«»“”„‘’‚"

    @StringRes
    private fun indentHint(message: String): Int = when {
        message.startsWith("expected an indented block") -> R.string.error_hint_indent_expected
        message.startsWith("unexpected indent") -> R.string.error_hint_indent_unexpected
        message.startsWith("unindent does not match") -> R.string.error_hint_indent_mismatch
        else -> R.string.error_hint_indent_generic
    }

    @StringRes
    private fun typeHint(message: String): Int = when {
        "can only concatenate str" in message ||
            ("unsupported operand type" in message && "'str'" in message) -> R.string.error_hint_type_concat
        "positional argument" in message || "keyword argument" in message -> R.string.error_hint_type_arguments
        "is not callable" in message -> R.string.error_hint_type_not_callable
        // Ошибки модуля draw (см. draw.py): цвет не текстом и текст вместо числа.
        "color must be a string" in message -> R.string.error_hint_type_draw_color
        "must be a number" in message -> R.string.error_hint_type_draw_number
        else -> R.string.error_hint_type_generic
    }

    private fun valueExplanation(message: String): ErrorExplanation {
        // В тексте Python неудачное значение стоит после двоеточия: "...: 'abc'".
        val value = message.substringAfter(": ", missingDelimiterValue = UNKNOWN)
        return when {
            message.startsWith("invalid literal for int()") ->
                ErrorExplanation(R.string.error_title_value, R.string.error_hint_value_int, hintArg = value)
            message.startsWith("could not convert string to float") ->
                ErrorExplanation(R.string.error_title_value, R.string.error_hint_value_float, hintArg = value)
            // Модуль draw: draw.color("redd").
            message.startsWith("unknown color") ->
                ErrorExplanation(R.string.error_title_color, R.string.error_hint_color, titleArg = value)
            else -> ErrorExplanation(R.string.error_title_value, R.string.error_hint_value_generic)
        }
    }

    private fun firstQuoted(text: String): String? = QUOTED.find(text)?.groupValues?.get(1)

    private val QUOTED = Regex("'([^']*)'")
    private val ATTRIBUTE = Regex("attribute '([^']*)'")
    private const val UNKNOWN = "?"
}
