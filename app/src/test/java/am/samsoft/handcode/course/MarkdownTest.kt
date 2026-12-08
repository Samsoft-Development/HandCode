package am.samsoft.handcode.course

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTest {

    @Test
    fun headingAndParagraph() {
        val blocks = Markdown.parse("# Урок\n\nПросто текст.")
        assertEquals(
            listOf(
                MarkdownBlock.Heading(1, StyledText("Урок")),
                MarkdownBlock.Paragraph(StyledText("Просто текст.")),
            ),
            blocks,
        )
    }

    @Test
    fun inlineStyles() {
        val paragraph = Markdown.parse("Это **жирный**, *курсив* и `print`.").single() as MarkdownBlock.Paragraph
        assertEquals("Это жирный, курсив и print.", paragraph.text.text)
        assertEquals(
            listOf(
                StyledRange(4, 10, InlineStyle.Bold),
                StyledRange(12, 18, InlineStyle.Italic),
                StyledRange(21, 26, InlineStyle.Code),
            ),
            paragraph.text.styles,
        )
    }

    @Test
    fun lineBreakInsideParagraphIsSpace() {
        val paragraph = Markdown.parse("Первая строка\nвторая строка").single() as MarkdownBlock.Paragraph
        assertEquals("Первая строка вторая строка", paragraph.text.text)
    }

    @Test
    fun linkKeepsItsAddress() {
        val paragraph = Markdown.parse("См. [документацию](https://docs.python.org).").single() as MarkdownBlock.Paragraph
        assertEquals("См. документацию.", paragraph.text.text)
        assertEquals(
            listOf(StyledRange(4, 16, InlineStyle.Link, url = "https://docs.python.org")),
            paragraph.text.styles,
        )
    }

    @Test
    fun onlyWebLinksOpen() {
        assertEquals(true, isWebLink("https://docs.python.org/3/"))
        assertEquals(true, isWebLink("HTTPS://samsoft.am"))
        assertEquals(false, isWebLink("javascript:alert(1)"))
        assertEquals(false, isWebLink("intent://scan/#Intent;end"))
        assertEquals(false, isWebLink("file:///sdcard/a.txt"))
        assertEquals(false, isWebLink(""))
    }

    @Test
    fun pythonCodeCanRun() {
        val code = Markdown.parse("```python\nprint(1)\nprint(2)\n```").single() as MarkdownBlock.Code
        assertEquals("print(1)\nprint(2)", code.code)
        assertEquals("python", code.language)
        assertTrue(code.runnable)
    }

    @Test
    fun exampleWithIntendedError() {
        val code = Markdown.parse("```python error\nprint(x)\n```").single() as MarkdownBlock.Code
        assertEquals("python", code.language)
        assertTrue(code.runnable)
        assertTrue(code.expectsError)
        val plain = Markdown.parse("```python\nprint(1)\n```").single() as MarkdownBlock.Code
        assertFalse(plain.expectsError)
    }

    @Test
    fun inlineHint() {
        val hint = Markdown.parseInline("Нужна функция `print`.")
        assertEquals(StyledText("Нужна функция print.", listOf(StyledRange(14, 19, InlineStyle.Code))), hint)
    }

    @Test
    fun otherCodeCannotRun() {
        val output = Markdown.parse("```\nПривет\n```").single() as MarkdownBlock.Code
        assertFalse(output.runnable)
        val text = Markdown.parse("```text\nПривет\n```").single() as MarkdownBlock.Code
        assertEquals("text", text.language)
        assertFalse(text.runnable)
    }

    @Test
    fun orderedListKeepsStartNumber() {
        val list = Markdown.parse("3. три\n4. четыре").single() as MarkdownBlock.ListBlock
        assertTrue(list.ordered)
        assertEquals(3, list.start)
        assertEquals(
            listOf(
                listOf(MarkdownBlock.Paragraph(StyledText("три"))),
                listOf(MarkdownBlock.Paragraph(StyledText("четыре"))),
            ),
            list.items,
        )
    }

    @Test
    fun bulletList() {
        val list = Markdown.parse("- раз\n- два").single() as MarkdownBlock.ListBlock
        assertFalse(list.ordered)
        assertEquals(2, list.items.size)
    }

    @Test
    fun quoteAndDivider() {
        val blocks = Markdown.parse("> Внимание!\n\n---\n")
        assertEquals(
            listOf(
                MarkdownBlock.Quote(listOf(MarkdownBlock.Paragraph(StyledText("Внимание!")))),
                MarkdownBlock.Divider,
            ),
            blocks,
        )
    }
}
