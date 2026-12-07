package am.samsoft.handcode.course

import am.samsoft.handcode.python.CheckRun
import am.samsoft.handcode.python.PythonHost
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Итог проверки задачи. [failedIndex] — номер непрошедшего теста (с нуля) или null,
 * если прошли все; [test] — этот тест.
 */
data class CheckReport(
    val total: Int,
    val failedIndex: Int?,
    val result: TestResult,
    val test: TaskTest?,
) {
    val passed: Boolean get() = failedIndex == null
}

/**
 * Проверяет решение: запускает программу на тестах задачи по очереди
 * и останавливается на первом непрошедшем — новичку проще исправлять одну ошибку за раз.
 *
 * Вызывается из главного потока (из фона ViewModel).
 */
class TaskChecker(private val python: PythonHost) {

    /** [onProgress] сообщает, какой тест идёт (с нуля) и ждём ли мы, пока запустится Python. */
    suspend fun check(task: Task, code: String, onProgress: (test: Int, waitingForPython: Boolean) -> Unit): CheckReport {
        for ((index, test) in task.tests.withIndex()) {
            onProgress(index, false)
            val result = runTest(code, test) { waiting -> onProgress(index, waiting) }
            if (result != TestResult.Passed) return CheckReport(task.tests.size, index, result, test)
        }
        return CheckReport(task.tests.size, null, TestResult.Passed, null)
    }

    /** Один запуск программы на тесте — без подсчёта тестов. Нужен автотесту курса для примеров из уроков. */
    suspend fun run(code: String, test: TaskTest): TestResult = runTest(code, test) {}

    private sealed interface Outcome {
        data class Finished(val run: CheckRun) : Outcome
        data class Interrupted(val reason: PythonHost.Interruption) : Outcome
    }

    private suspend fun runTest(code: String, test: TaskTest, onWaiting: (Boolean) -> Unit): TestResult {
        if (python.status.value is PythonHost.Status.Failed) return TestResult.PythonCrashed
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Outcome>()
        val user = object : PythonHost.User {
            override fun onStarted() {
                started.complete(Unit)
            }

            override fun onCheckFinished(result: CheckRun) = finish(Outcome.Finished(result))

            override fun onInterrupted(reason: PythonHost.Interruption) = finish(Outcome.Interrupted(reason))

            private fun finish(outcome: Outcome) {
                started.complete(Unit)
                finished.complete(outcome)
            }
        }
        try {
            python.check(user, code, test.input, test.check.orEmpty(), test.setup.orEmpty())
            // Python ещё запускается (например, после зависшей программы): это время не считаем.
            if (!started.isCompleted) {
                onWaiting(true)
                started.await()
                onWaiting(false)
            }
            val outcome = withTimeoutOrNull(TIME_LIMIT_MS) { finished.await() } ?: return TestResult.TimedOut
            return when (outcome) {
                is Outcome.Finished -> TaskJudge.judge(test, outcome.run)
                is Outcome.Interrupted -> TestResult.PythonCrashed
            }
        } finally {
            // Время вышло или экран закрыли — останавливаем программу (вместе с процессом Python).
            if (!finished.isCompleted) python.stop(user)
        }
    }

    companion object {
        /** Сколько может работать программа на одном тесте. */
        const val TIME_LIMIT_MS = 5_000L
    }
}
