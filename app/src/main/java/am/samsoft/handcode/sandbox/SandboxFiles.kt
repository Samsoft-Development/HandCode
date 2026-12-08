package am.samsoft.handcode.sandbox

import java.io.File
import java.io.IOException

/**
 * Файлы песочницы во внутренней папке приложения: программы .py и текстовые файлы .txt.
 * Текстовые файлы обычно создают сами программы ученика: open("дневник.txt", "w")
 * пишет именно в эту папку (см. handcode_runner.py), но их можно создать и вручную.
 * Другие приложения эти файлы не видят, разрешения на доступ к памяти не нужны.
 * При удалении приложения файлы удаляются вместе с ним.
 */
class SandboxFiles(private val dir: File) {

    data class Entry(val name: String, val lastModified: Long) {
        /** Программа на Python, а не текстовый файл. */
        val isProgram: Boolean get() = isProgram(name)
    }

    /** Результат проверки имени файла, которое ввёл человек. */
    sealed interface NameCheck {
        data class Ok(val fileName: String) : NameCheck
        data object Empty : NameCheck
        data object Invalid : NameCheck
        data object Exists : NameCheck
    }

    /** Все программы и текстовые файлы, последние изменённые — первыми. */
    fun list(): List<Entry> =
        (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && !it.name.startsWith('.') && extensionOf(it.name) != null }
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

    /**
     * Создаёт новый файл с именем base.py, base_2.py, base_3.py… (или .txt, если так
     * задано в [extension]) и возвращает его имя.
     */
    @Throws(IOException::class)
    fun create(base: String, text: String, extension: String = EXTENSION): String {
        val taken = list().map { it.name.lowercase() }.toSet()
        var number = 1
        var name = "$base$extension"
        while (name.lowercase() in taken) {
            number++
            name = "${base}_$number$extension"
        }
        write(name, text)
        return name
    }

    /**
     * Проверяет имя, которое ввёл человек. Расширение можно не писать — добавим сами.
     * [current] — имя переименовываемого файла: совпадение с ним не считается занятым,
     * а его расширение остаётся прежним (программа не станет текстовым файлом).
     */
    fun checkName(
        input: String,
        current: String? = null,
        extension: String = current?.let(::extensionOf) ?: EXTENSION,
    ): NameCheck {
        val trimmed = input.trim()
        val base = if (trimmed.endsWith(extension, ignoreCase = true)) {
            trimmed.dropLast(extension.length).trimEnd()
        } else {
            trimmed
        }
        if (base.isEmpty()) return NameCheck.Empty
        if (base.length > MAX_NAME_LENGTH || base.startsWith('.') ||
            base.any { it in FORBIDDEN_CHARS || it.isISOControl() }
        ) {
            return NameCheck.Invalid
        }
        val fileName = "$base$extension"
        val taken = list().any { it.name.equals(fileName, ignoreCase = true) && it.name != current }
        return if (taken) NameCheck.Exists else NameCheck.Ok(fileName)
    }

    fun rename(from: String, to: String): Boolean = File(dir, from).renameTo(File(dir, to))

    fun delete(name: String): Boolean = File(dir, name).delete()

    companion object {
        /** Папка песочницы внутри filesDir приложения. */
        const val FOLDER = "sandbox"
        const val EXTENSION = ".py"
        const val TEXT_EXTENSION = ".txt"
        const val MAX_NAME_LENGTH = 60

        private val EXTENSIONS = listOf(EXTENSION, TEXT_EXTENSION)

        // Символы, которые нельзя использовать в именах файлов.
        private const val FORBIDDEN_CHARS = "/\\:*?\"<>|"

        /** Расширение файла песочницы (".py" или ".txt") или null, если файл не её. */
        fun extensionOf(name: String): String? =
            EXTENSIONS.firstOrNull { name.length > it.length && name.endsWith(it, ignoreCase = true) }

        fun isProgram(name: String): Boolean = extensionOf(name) == EXTENSION

        /** Имя без расширения: его показываем в окне переименования. */
        fun baseName(name: String): String = extensionOf(name)?.let { name.dropLast(it.length) } ?: name
    }
}
