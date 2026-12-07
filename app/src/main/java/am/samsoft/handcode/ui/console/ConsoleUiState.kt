package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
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

data class ConsoleUiState(
    val code: String,
    val status: RunnerStatus = RunnerStatus.Starting,
    val pythonVersion: String? = null,
    val startError: String? = null,
    val console: List<ConsoleSegment> = emptyList(),
    val input: String = "",
    val error: PythonError? = null,
) {
    val canRun: Boolean get() = status == RunnerStatus.Ready
    val canStop: Boolean get() = status == RunnerStatus.Running || status == RunnerStatus.WaitingForInput
}

/** Готовые программы для проверки этапа 2: каждая проверяет одно требование. */
enum class Sample(@StringRes val label: Int, val code: String) {
    Hello(R.string.sample_hello, "print(\"Привет\")\n"),
    Input(
        R.string.sample_input,
        """
        name = input("Как тебя зовут? ")
        print("Привет,", name + "!")
        age = int(input("Сколько тебе лет? "))
        print("Через 10 лет тебе будет", age + 10)
        """.trimIndent() + "\n",
    ),
    Loop(
        R.string.sample_loop,
        """
        n = 0
        while True:
            n = n + 1
            print(n)
        """.trimIndent() + "\n",
    ),
    Error(
        R.string.sample_error,
        """
        name = "Мир"
        print("Привет,", nmae)
        """.trimIndent() + "\n",
    ),
}
