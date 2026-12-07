package am.samsoft.handcode.ui.about

import org.junit.Assert.assertEquals
import org.junit.Test

class LicenseTextTest {

    @Test
    fun joinsLinesInsideParagraph() {
        val text = "Redistribution and use in source and binary forms,\n  with or without modification,\nare permitted.\n\n" +
            "THIS SOFTWARE IS PROVIDED \"AS IS\".\r\n"
        assertEquals(
            "Redistribution and use in source and binary forms, with or without modification, are permitted.\n\n" +
                "THIS SOFTWARE IS PROVIDED \"AS IS\".",
            LicenseText.reflow(text),
        )
    }

    @Test
    fun twoSpacesAfterSentenceAreNotTable() {
        val text = "  The licenses for most software are designed\nto take away your freedom.  By contrast,\nthe GPL is not."
        assertEquals(
            "The licenses for most software are designed to take away your freedom. By contrast, the GPL is not.",
            LicenseText.reflow(text),
        )
    }

    @Test
    fun keepsTablesAsTheyAre() {
        val table = "    Release         Derived     Year        Owner\n" +
            "    0.9.0 thru 1.2              1991-1995   CWI"
        assertEquals("Before.\n\n$table", LicenseText.reflow("Before.\n\n$table\n"))
    }

    @Test
    fun blankLinesWithSpacesSeparateParagraphs() {
        assertEquals("One.\n\nTwo.", LicenseText.reflow("One.\n   \nTwo.\n\n\n"))
    }

    @Test
    fun everyComponentHasLicenseFile() {
        // Все файлы лицензий из списка лежат в assets (тесты запускаются из папки app).
        val missing = OpenSourceComponents.map { it.file }.distinct()
            .filterNot { java.io.File("src/main/assets/licenses/$it").isFile }
        assertEquals(emptyList<String>(), missing)
    }
}
