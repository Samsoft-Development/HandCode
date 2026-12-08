package am.samsoft.handcode.python

import am.samsoft.handcode.R
import org.junit.Assert.assertEquals
import org.junit.Test

// Тексты ошибок взяты из Python 3.11: именно их получает ErrorExplainer на телефоне.
class ErrorExplainerTest {

    private fun explain(kind: String, message: String, name: String? = null) =
        ErrorExplainer.explain(PythonError(kind = kind, message = message, name = name))

    @Test
    fun unclosedQuote() {
        val result = explain("SyntaxError", "unterminated string literal (detected at line 1)")
        assertEquals(R.string.error_title_syntax, result.title)
        assertEquals(R.string.error_hint_syntax_string, result.hint)
    }

    @Test
    fun unclosedBracket() {
        assertEquals(R.string.error_hint_syntax_bracket_open, explain("SyntaxError", "'(' was never closed").hint)
    }

    @Test
    fun missingColon() {
        assertEquals(R.string.error_hint_syntax_colon, explain("SyntaxError", "expected ':'").hint)
    }

    @Test
    fun typographicQuotes() {
        assertEquals(R.string.error_hint_syntax_quotes, explain("SyntaxError", "invalid character '«' (U+00AB)").hint)
        assertEquals(R.string.error_hint_syntax_quotes, explain("SyntaxError", "invalid character '“' (U+201C)").hint)
        // Другой странный символ — не про кавычки.
        assertEquals(R.string.error_hint_syntax_generic, explain("SyntaxError", "invalid character '—' (U+2014)").hint)
    }

    @Test
    fun unknownSyntaxErrorGetsGeneralHint() {
        assertEquals(R.string.error_hint_syntax_generic, explain("SyntaxError", "invalid syntax").hint)
    }

    @Test
    fun missingIndent() {
        val result = explain("IndentationError", "expected an indented block after 'if' statement on line 1")
        assertEquals(R.string.error_title_indent, result.title)
        assertEquals(R.string.error_hint_indent_expected, result.hint)
    }

    @Test
    fun unknownNameUsesNameFromPython() {
        val result = explain("NameError", "name 'nmae' is not defined", name = "nmae")
        assertEquals(R.string.error_title_name, result.title)
        assertEquals("nmae", result.titleArg)
        assertEquals("nmae", result.hintArg)
    }

    @Test
    fun unknownNameFallsBackToMessage() {
        assertEquals("x", explain("NameError", "name 'x' is not defined").titleArg)
    }

    @Test
    fun textPlusNumber() {
        val result = explain("TypeError", "can only concatenate str (not \"int\") to str")
        assertEquals(R.string.error_hint_type_concat, result.hint)
    }

    @Test
    fun numberPlusText() {
        val result = explain("TypeError", "unsupported operand type(s) for +: 'int' and 'str'")
        assertEquals(R.string.error_hint_type_concat, result.hint)
    }

    @Test
    fun wrongNumberOfArguments() {
        val result = explain("TypeError", "greet() takes 1 positional argument but 2 were given")
        assertEquals(R.string.error_hint_type_arguments, result.hint)
    }

    @Test
    fun textThatIsNotANumberIsShownInHint() {
        val result = explain("ValueError", "invalid literal for int() with base 10: 'abc'")
        assertEquals(R.string.error_hint_value_int, result.hint)
        assertEquals("'abc'", result.hintArg)
    }

    @Test
    fun divisionByZero() {
        assertEquals(R.string.error_title_zero, explain("ZeroDivisionError", "division by zero").title)
    }

    @Test
    fun missingAttributeFoundInMessage() {
        val result = explain("AttributeError", "'str' object has no attribute 'uper'")
        assertEquals("uper", result.hintArg)
    }

    @Test
    fun missingModule() {
        val result = explain("ModuleNotFoundError", "No module named 'numpy'", name = "numpy")
        assertEquals(R.string.error_title_module, result.title)
        assertEquals("numpy", result.titleArg)
    }

    @Test
    fun unknownErrorShowsItsType() {
        val result = explain("OverflowError", "math range error")
        assertEquals(R.string.error_title_other, result.title)
        assertEquals("OverflowError", result.titleArg)
    }

    // Тексты ошибок модуля draw — из app/src/main/python/draw.py.
    @Test
    fun drawUnknownColor() {
        val result = explain("ValueError", "unknown color: 'redd'")
        assertEquals(R.string.error_title_color, result.title)
        assertEquals("'redd'", result.titleArg)
        assertEquals(R.string.error_hint_color, result.hint)
    }

    @Test
    fun drawNeedsANumber() {
        val result = explain("TypeError", "forward(): distance must be a number, not str '10'")
        assertEquals(R.string.error_hint_type_draw_number, result.hint)
    }

    @Test
    fun drawColorNotText() {
        val result = explain("TypeError", "color(): color must be a string like 'red' or '#ff8800', not int 5")
        assertEquals(R.string.error_hint_type_draw_color, result.hint)
    }
}
