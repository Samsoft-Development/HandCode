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
    fun onlyPythonFilesAreListed() {
        files.write("a.py", "")
        File(dir, "notes.txt").writeText("")
        assertEquals(listOf("a.py"), files.list().map { it.name })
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
