package am.samsoft.handcode.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class AutoIndentTest {

    /** Отступ после Enter в конце [line] (перевод строки добавляется в конец). */
    private fun indentAfter(line: String): String {
        val text = "$line\n"
        return AutoIndent.indentAfterNewline(text, text.length - 1)
    }

    @Test
    fun plainLineKeepsIndent() {
        assertEquals("    ", indentAfter("    x = 1"))
    }

    @Test
    fun colonOpensBlock() {
        assertEquals("    ", indentAfter("if x > 0:"))
        assertEquals("        ", indentAfter("    for i in range(3):"))
    }

    @Test
    fun colonBeforeCommentOpensBlock() {
        assertEquals("    ", indentAfter("while True:  # без конца"))
    }

    @Test
    fun colonInsideStringDoesNotOpenBlock() {
        assertEquals("", indentAfter("print(\"Ответ:\")"))
    }

    @Test
    fun returnClosesBlock() {
        assertEquals("    ", indentAfter("        return x"))
        assertEquals("", indentAfter("    break"))
        assertEquals("", indentAfter("pass"))
    }

    @Test
    fun tabBecomesSpaces() {
        assertEquals("    ", indentAfter("\tx = 1"))
    }

    @Test
    fun usesLineBeforeNewlineInMiddleOfText() {
        val text = "a = 1\nif a:\nprint(a)"
        val newlineAt = text.indexOf('\n', 6)
        assertEquals("    ", AutoIndent.indentAfterNewline(text, newlineAt))
    }

    @Test
    fun backspaceInIndentRemovesWholeLevel() {
        // Было 8 пробелов, один стёрт: осталось 7, нужно стереть ещё 3.
        assertEquals(3, AutoIndent.extraSpacesToDelete("x\n       y", 9))
        assertEquals(1, AutoIndent.extraSpacesToDelete("     ", 5))
        assertEquals(0, AutoIndent.extraSpacesToDelete("    ", 4))
    }

    @Test
    fun backspaceAfterTextIsNormal() {
        assertEquals(0, AutoIndent.extraSpacesToDelete("  x  ", 5))
    }
}
