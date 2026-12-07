package am.samsoft.handcode.editor

import am.samsoft.handcode.editor.TokenKind.Builtin
import am.samsoft.handcode.editor.TokenKind.Comment
import am.samsoft.handcode.editor.TokenKind.Definition
import am.samsoft.handcode.editor.TokenKind.Keyword
import am.samsoft.handcode.editor.TokenKind.Number
import am.samsoft.handcode.editor.TokenKind.Text
import org.junit.Assert.assertEquals
import org.junit.Test

class PythonHighlighterTest {

    /** Пары «вид — кусок текста», чтобы тесты читались легко. */
    private fun parts(code: String): List<Pair<TokenKind, String>> =
        PythonHighlighter.tokenize(code).map { it.kind to code.substring(it.start, it.end) }

    @Test
    fun printWithString() {
        assertEquals(listOf(Builtin to "print", Text to "\"Привет\""), parts("print(\"Привет\")"))
    }

    @Test
    fun keywordsAndNumbers() {
        assertEquals(
            listOf(Keyword to "if", Number to "10", Keyword to "and", Keyword to "True"),
            parts("if x > 10 and True:"),
        )
    }

    @Test
    fun commentGoesToLineEnd() {
        assertEquals(listOf(Comment to "# print(1)", Builtin to "print"), parts("# print(1)\nprint"))
    }

    @Test
    fun hashInsideStringIsNotComment() {
        assertEquals(listOf(Text to "\"#1\""), parts("s = \"#1\""))
    }

    @Test
    fun escapedQuoteDoesNotEndString() {
        assertEquals(listOf(Text to "'it\\'s'"), parts("'it\\'s'"))
    }

    @Test
    fun tripleQuotedStringSpansLines() {
        assertEquals(listOf(Text to "\"\"\"a\n'b'\"\"\""), parts("\"\"\"a\n'b'\"\"\""))
    }

    @Test
    fun unclosedStringEndsAtLineEnd() {
        assertEquals(listOf(Text to "\"abc", Builtin to "print"), parts("\"abc\nprint"))
    }

    @Test
    fun stringPrefixes() {
        assertEquals(listOf(Text to "f\"{x}\"", Text to "rb'\\d'"), parts("f\"{x}\" rb'\\d'"))
    }

    @Test
    fun functionAndClassNames() {
        assertEquals(
            listOf(Keyword to "def", Definition to "greet", Keyword to "class", Definition to "Кот"),
            parts("def greet(name):\nclass Кот:"),
        )
    }

    @Test
    fun attributeIsNotBuiltin() {
        assertEquals(emptyList<Pair<TokenKind, String>>(), parts("obj.print"))
    }

    @Test
    fun numberForms() {
        assertEquals(
            listOf(Number to "3.14", Number to "1e-5", Number to "0xFF", Number to "1_000", Number to ".5"),
            parts("3.14 1e-5 0xFF 1_000 .5"),
        )
    }

    @Test
    fun identifiersWithDigitsAreNotNumbers() {
        assertEquals(emptyList<Pair<TokenKind, String>>(), parts("x1 = y2"))
    }
}
