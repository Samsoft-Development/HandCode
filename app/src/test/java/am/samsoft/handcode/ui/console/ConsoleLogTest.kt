package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.ui.console.ConsoleSegment.Note
import am.samsoft.handcode.ui.console.ConsoleSegment.Output
import am.samsoft.handcode.ui.console.ConsoleSegment.UserInput
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsoleLogTest {

    @Test
    fun outputOfOneStreamIsJoined() {
        val console = ConsoleLog.append(listOf(Output("1\n", isError = false)), Output("2\n", isError = false))
        assertEquals(listOf(Output("1\n2\n", isError = false)), console)
    }

    @Test
    fun inputAndNotesStaySeparate() {
        var console = ConsoleLog.append(emptyList(), Output("Имя? ", isError = false))
        console = ConsoleLog.append(console, UserInput("Аня\n"))
        console = ConsoleLog.append(console, Note(R.string.console_finished))
        assertEquals(3, console.size)
    }

    @Test
    fun oldTextIsDroppedWhenConsoleIsFull() {
        var console = ConsoleLog.append(emptyList(), Output("abcdef", isError = false), maxChars = 10)
        console = ConsoleLog.append(console, UserInput("12\n"), maxChars = 10)
        console = ConsoleLog.append(console, Output("XYZ", isError = true), maxChars = 10)
        // Было 6 + 3 + 3 = 12 символов: с начала отброшены два — «ab».
        assertEquals(listOf(Output("cdef", isError = false), UserInput("12\n"), Output("XYZ", isError = true)), console)
    }

    @Test
    fun textIsCutAtLineStart() {
        val console = ConsoleLog.append(emptyList(), Output("1\n22\n333\n", isError = false), maxChars = 8)
        // Нужно отбросить 1 символ, но режем до конца строки: остаётся с «22».
        assertEquals(listOf(Output("22\n333\n", isError = false)), console)
    }

    @Test
    fun wholeSegmentsAreDroppedFirst() {
        var console = ConsoleLog.append(emptyList(), UserInput("123\n"), maxChars = 5)
        console = ConsoleLog.append(console, Output("abcd", isError = false), maxChars = 5)
        assertEquals(listOf(Output("abcd", isError = false)), console)
    }
}
