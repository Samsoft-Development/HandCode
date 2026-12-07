package am.samsoft.handcode.sandbox

import java.io.File
import java.io.IOException

/**
 * Программы песочницы — обычные файлы .py во внутренней папке приложения.
 * Другие приложения их не видят, разрешения на доступ к памяти не нужны.
 * При удалении приложения файлы удаляются вместе с ним.
 */
class SandboxFiles(private val dir: File) {

    data class Entry(val name: String, val lastModified: Long)

    /** Результат проверки имени файла, которое ввёл человек. */
    sealed interface NameCheck {
        data class Ok(val fileName: String) : NameCheck
        data object Empty : NameCheck
        data object Invalid : NameCheck
        data object Exists : NameCheck
    }

    /** Все программы, последние изменённые — первыми. */
    fun list(): List<Entry> =
        (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && it.name.endsWith(EXTENSION) }
            .map { Entry(it.name, it.lastModified()) }
            .sortedWith(compareByDescending<Entry> { it.lastModified }.thenBy { it.name })

    fun read(name: String): String {
        val file = File(dir, name)
        return if (file.exists()) file.readText() else ""
    }

    /**
     * Сохраняет текст. Сначала пишем во временный файл, потом подменяем им старый:
     * если телефон выключится посреди записи, старая версия программы останется целой.
     */
    @Throws(IOException::class)
    fun write(name: String, text: String) {
        dir.mkdirs()
        val target = File(dir, name)
        val temp = File(dir, "$name.tmp")
        temp.writeText(text)
        if (!temp.renameTo(target)) {
            // Так бывает только на некоторых системах (например, Windows в тестах).
            target.delete()
            if (!temp.renameTo(target)) throw IOException("Не удалось сохранить $name")
        }
    }

    /** Создаёт новый файл с именем base.py, base_2.py, base_3.py… и возвращает его имя. */
    @Throws(IOException::class)
    fun create(base: String, text: String): String {
        val taken = list().map { it.name.lowercase() }.toSet()
        var number = 1
        var name = "$base$EXTENSION"
        while (name.lowercase() in taken) {
            number++
            name = "${base}_$number$EXTENSION"
        }
        write(name, text)
        return name
    }

    /**
     * Проверяет имя, которое ввёл человек. «.py» можно не писать — добавим сами.
     * [current] — имя переименовываемого файла: совпадение с ним не считается занятым.
     */
    fun checkName(input: String, current: String? = null): NameCheck {
        val trimmed = input.trim()
        val base = if (trimmed.endsWith(EXTENSION, ignoreCase = true)) {
            trimmed.dropLast(EXTENSION.length).trimEnd()
        } else {
            trimmed
        }
        if (base.isEmpty()) return NameCheck.Empty
        if (base.length > MAX_NAME_LENGTH || base.startsWith('.') ||
            base.any { it in FORBIDDEN_CHARS || it.isISOControl() }
        ) {
            return NameCheck.Invalid
        }
        val fileName = "$base$EXTENSION"
        val taken = list().any { it.name.equals(fileName, ignoreCase = true) && it.name != current }
        return if (taken) NameCheck.Exists else NameCheck.Ok(fileName)
    }

    fun rename(from: String, to: String): Boolean = File(dir, from).renameTo(File(dir, to))

    fun delete(name: String): Boolean = File(dir, name).delete()

    companion object {
        const val EXTENSION = ".py"
        const val MAX_NAME_LENGTH = 60

        // Символы, которые нельзя использовать в именах файлов.
        private const val FORBIDDEN_CHARS = "/\\:*?\"<>|"
    }
}
