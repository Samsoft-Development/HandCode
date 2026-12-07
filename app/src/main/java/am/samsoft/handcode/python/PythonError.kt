package am.samsoft.handcode.python

import org.json.JSONObject

/**
 * Ошибка в программе ученика, как её описал handcode_runner.py.
 *
 * @property kind имя класса исключения Python, например "NameError".
 * @property message текст исключения от Python (по-английски).
 * @property line номер строки в программе ученика, если его удалось найти.
 * @property lineText сама эта строка.
 * @property name имя, о котором речь: неизвестная переменная, метод, модуль.
 * @property suggestion похожее имя для подсказки «Возможно, вы имели в виду …?».
 * @property details как ошибку напечатал бы сам Python.
 */
data class PythonError(
    val kind: String,
    val message: String,
    val line: Int? = null,
    val lineText: String? = null,
    val name: String? = null,
    val suggestion: String? = null,
    val details: String = "$kind: $message",
) {
    companion object {
        /** Разбирает JSON от handcode_runner.py. Пустая строка — ошибки нет. */
        fun parse(json: String): PythonError? {
            if (json.isEmpty()) return null
            val obj = JSONObject(json)
            return PythonError(
                kind = obj.getString("kind"),
                message = obj.stringOrNull("message").orEmpty(),
                line = if (obj.isNull("line")) null else obj.optInt("line"),
                lineText = obj.stringOrNull("lineText"),
                name = obj.stringOrNull("name"),
                suggestion = obj.stringOrNull("suggestion"),
                details = obj.stringOrNull("details").orEmpty(),
            )
        }

        // optString превращает JSON null в строку "null", поэтому null проверяем отдельно.
        private fun JSONObject.stringOrNull(key: String): String? =
            if (isNull(key)) null else optString(key)
    }
}
