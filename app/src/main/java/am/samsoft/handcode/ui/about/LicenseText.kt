package am.samsoft.handcode.ui.about

/**
 * Подготовка текста лицензии для узкого экрана телефона.
 *
 * Тексты лицензий набраны для экрана в 80 символов: каждая строка обрывается переводом строки.
 * На телефоне такие строки рвутся ещё раз и получается «лесенка». Поэтому строки внутри
 * абзаца склеиваем, а переносить их будет уже сам экран. Абзацы разделены пустой строкой.
 *
 * Таблицы (в лицензии Python есть таблица версий) не трогаем: в них колонки выровнены
 * пробелами, и после склейки таблица бы развалилась.
 */
object LicenseText {

    // Три и больше пробела между словами — признак выровненной колонки таблицы.
    // Два пробела не считаются: так в старых текстах отделяют предложения.
    private val COLUMN_GAP = Regex("""\S {3,}\S""")
    private val SPACES = Regex(""" {2,}""")

    fun reflow(text: String): String =
        text.replace("\r\n", "\n")
            .split(Regex("""\n[ \t]*\n"""))
            .map { it.trim('\n') }
            .filter { it.isNotBlank() }
            .joinToString("\n\n") { paragraph ->
                val lines = paragraph.lines()
                if (lines.any { COLUMN_GAP.containsMatchIn(it.trim()) }) {
                    paragraph.trimEnd()
                } else {
                    lines.joinToString(" ") { it.trim() }.replace(SPACES, " ")
                }
            }
}
