package am.samsoft.handcode.sandbox

import am.samsoft.handcode.sandbox.SandboxFiles.NameCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SandboxFilesTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val dir: File by lazy { File(folder.root, "sandbox") }
    private val files by lazy { SandboxFiles(dir) }

    @Test
    fun emptyFolderHasNoFiles() {
        assertEquals(emptyList<SandboxFiles.Entry>(), files.list())
    }

    @Test
    fun writeAndRead() {
        files.write("a.py", "print(1)\n")
        files.write("a.py", "print(2)\n")
        assertEquals("print(2)\n", files.read("a.py"))
        // Временный файл после сохранения не остаётся.
        assertEquals(listOf("a.py"), dir.list()!!.toList())
    }

    @Test
    fun readMissingFileGivesEmptyText() {
        assertEquals("", files.read("нет.py"))
    }

    @Test
    fun createPicksFreeName() {
        assertEquals("программа.py", files.create("программа", ""))
        assertEquals("программа_2.py", files.create("программа", ""))
        assertEquals("программа_3.py", files.create("программа", "x"))
        assertEquals("x", files.read("программа_3.py"))
    }

    @Test
    fun newestFileIsFirst() {
        files.write("old.py", "")
        File(dir, "old.py").setLastModified(1_000_000)
        files.write("new.py", "")
        File(dir, "new.py").setLastModified(2_000_000)
        assertEquals(listOf("new.py", "old.py"), files.list().map { it.name })
    }

    @Test
    fun programsAndTextFilesAreListed() {
        files.write("a.py", "")
        File(dir, "notes.txt").writeText("")
        // Остальное песочница не показывает: картинки, скрытые и временные файлы.
        File(dir, "picture.png").writeText("")
        File(dir, ".hidden.txt").writeText("")
        File(dir, "b.py.tmp").writeText("")
        File(dir, ".txt").writeText("")
        val listed = files.list()
        assertEquals(setOf("a.py", "notes.txt"), listed.map { it.name }.toSet())
        assertEquals(listOf(true, false), listed.sortedBy { it.name }.map { it.isProgram })
    }

    @Test
    fun createTextFile() {
        assertEquals("текст.txt", files.create("текст", "", SandboxFiles.TEXT_EXTENSION))
        assertEquals("текст_2.txt", files.create("текст", "", SandboxFiles.TEXT_EXTENSION))
        // Программа с тем же именем не мешает: это другой файл.
        assertEquals("текст.py", files.create("текст", ""))
    }

    @Test
    fun renameKeepsExtension() {
        files.write("дневник.txt", "")
        assertEquals(NameCheck.Ok("записи.txt"), files.checkName("записи", current = "дневник.txt"))
        assertEquals(NameCheck.Ok("записи.txt"), files.checkName("записи.TXT", current = "дневник.txt"))
        assertEquals(NameCheck.Ok("игра.py"), files.checkName("игра", current = "дневник.py"))
    }

    @Test
    fun extensionAndBaseName() {
        assertEquals(".py", SandboxFiles.extensionOf("игра.py"))
        assertEquals(".txt", SandboxFiles.extensionOf("Notes.TXT"))
        assertEquals(null, SandboxFiles.extensionOf("picture.png"))
        assertEquals("Notes", SandboxFiles.baseName("Notes.TXT"))
        assertTrue(SandboxFiles.isProgram("игра.py"))
        assertFalse(SandboxFiles.isProgram("игра.txt"))
    }

    @Test
    fun checkNameAddsExtension() {
        assertEquals(NameCheck.Ok("угадай.py"), files.checkName("  угадай "))
        assertEquals(NameCheck.Ok("угадай.py"), files.checkName("угадай.PY"))
    }

    @Test
    fun checkNameRejectsBadNames() {
        assertEquals(NameCheck.Empty, files.checkName("   "))
        assertEquals(NameCheck.Empty, files.checkName(".py"))
        assertEquals(NameCheck.Invalid, files.checkName("a/b"))
        assertEquals(NameCheck.Invalid, files.checkName(".hidden"))
        assertEquals(NameCheck.Invalid, files.checkName("x".repeat(61)))
    }

    @Test
    fun checkNameFindsTakenNames() {
        files.write("game.py", "")
        assertEquals(NameCheck.Exists, files.checkName("Game"))
        // Переименовать файл в то же имя (или сменить регистр букв) можно.
        assertEquals(NameCheck.Ok("Game.py"), files.checkName("Game", current = "game.py"))
    }

    @Test
    fun renameAndDelete() {
        files.write("a.py", "1")
        assertTrue(files.rename("a.py", "b.py"))
        assertEquals("1", files.read("b.py"))
        assertTrue(files.delete("b.py"))
        assertFalse(File(dir, "b.py").exists())
    }
}
