package am.samsoft.handcode.ui.console

import am.samsoft.handcode.draw.Drawing
import am.samsoft.handcode.python.PythonError
import androidx.annotation.StringRes

/** Что сейчас делает Python. */
enum class RunnerStatus { Starting, Ready, Running, WaitingForInput, Failed }

/** Кусок текста в консоли. */
sealed interface ConsoleSegment {
    /** То, что напечатала программа. isError — поток ошибок (sys.stderr). */
    data class Output(val text: String, val isError: Boolean) : ConsoleSegment

    /** То, что ввёл человек в ответ на input(). */
    data class UserInput(val text: String) : ConsoleSegment

    /** Служебная строка приложения: «Программа завершилась.» и т. п. */
    data class Note(@StringRes val text: Int) : ConsoleSegment
}

/**
 * Состояние консоли.
 * [waitingToRun] — программу уже запустили, но Python ещё не готов (например, сразу
 * после «Стоп»): она начнётся сама, как только Python запустится.
 * [drawing] — рисунок программы (модуль draw); null, если она ничего не рисовала.
 */
data class ConsoleState(
    val status: RunnerStatus = RunnerStatus.Starting,
    val pythonVersion: String? = null,
    val startError: String? = null,
    val console: List<ConsoleSegment> = emptyList(),
    val input: String = "",
    val error: PythonError? = null,
    val waitingToRun: Boolean = false,
    val drawing: Drawing? = null,
) {
    val canRun: Boolean get() = !waitingToRun && (status == RunnerStatus.Ready || status == RunnerStatus.Starting)
    val canStop: Boolean
        get() = waitingToRun || status == RunnerStatus.Running || status == RunnerStatus.WaitingForInput
}
