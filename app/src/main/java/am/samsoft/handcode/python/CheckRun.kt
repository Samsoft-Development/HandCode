package am.samsoft.handcode.python

import org.json.JSONObject

/**
 * Что вернул проверочный запуск (handcode_runner.check).
 *
 * @property output всё, что программа вывела через print.
 * @property error ошибка программы или проверочного кода, если она случилась.
 * @property checkMessage сообщение непрошедшего assert из теста.
 * @property outputLimitReached программа вывела слишком много текста, и её остановили.
 */
data class CheckRun(
    val output: String,
    val error: PythonError? = null,
    val checkMessage: String? = null,
    val outputLimitReached: Boolean = false,
) {
    companion object {
        fun parse(json: String): CheckRun {
            val obj = JSONObject(json)
            return CheckRun(
                output = obj.optString("output"),
                error = obj.optJSONObject("error")?.let { PythonError.parse(it.toString()) },
                checkMessage = if (obj.isNull("checkMessage")) null else obj.optString("checkMessage"),
                outputLimitReached = obj.optBoolean("outputLimit"),
            )
        }
    }
}
