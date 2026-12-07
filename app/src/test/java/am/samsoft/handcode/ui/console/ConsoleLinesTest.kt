package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.ui.console.ConsoleSegment.Note
import am.samsoft.handcode.ui.console.ConsoleSegment.Output
import am.samsoft.handcode.ui.console.ConsoleSegment.UserInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsoleLinesTest {

    private val styles = ConsoleLines.Styles(
        error = SpanStyle(color = Color.Red),
        input = SpanStyle(color = Color.Blue),
        note = SpanStyle(color = Color.Gray),
    )

    private fun texts(vararg console: ConsoleSegment): List<String> =
        ConsoleLines.build(console.toList(), styles) { "<note>" }.map { it.text }

    @Test
    fun outputIsSplitIntoLines() {
        assertEquals(listOf("1", "2"), texts(Output("1\n2\n", isError = false)))
    }

    @Test
    fun emptyLinesStay() {
        assertEquals(listOf("a", "", "b"), texts(Output("a\n\nb\n", isError = false)))
    }

    @Test
    fun inputContinuesQuestionLine() {
        val lines = texts(
            Output("Имя? ", isError = false),
            UserInput("Аня\n"),
            Output("Привет, Аня!\n", isError = false),
        )
        assertEquals(listOf("Имя? Аня", "Привет, Аня!"), lines)
    }

    @Test
    fun noteStartsOnNewLine() {
        val lines = texts(Output("без перевода строки", isError = false), Note(R.string.console_finished))
        assertEquals(listOf("без перевода строки", "<note>"), lines)
    }

    @Test
    fun unfinishedLineIsShown() {
        assertEquals(listOf("1", "Имя? "), texts(Output("1\nИмя? ", isError = false)))
    }

    @Test
    fun errorTextIsColored() {
        val line = ConsoleLines.build(listOf(Output("ой\n", isError = true)), styles) { "" }.single()
        assertEquals(styles.error, line.spanStyles.single().item)
    }
}
