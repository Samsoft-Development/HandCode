package am.samsoft.handcode.docs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DocsTest {

    @Test
    fun lessonLinkGivesPage() {
        assertEquals("library/functions.html#print", Docs.linkPage("docs:library/functions.html#print"))
        assertEquals("index.html", Docs.linkPage(" docs:/index.html "))
    }

    @Test
    fun otherLinksAreNotDocs() {
        assertNull(Docs.linkPage("https://docs.python.org/ru/3/"))
        assertNull(Docs.linkPage("docs:"))
        assertNull(Docs.linkPage("library/functions.html"))
    }

    @Test
    fun pageAndUrlGoBothWays() {
        val url = Docs.url("library/functions.html#print")
        assertEquals("https://appassets.androidplatform.net/assets/docs/library/functions.html#print", url)
        assertEquals("library/functions.html#print", Docs.pageOf(url))
        assertNull(Docs.pageOf("https://samsoft.am/ru/"))
    }

    @Test
    fun fileAndAnchorOfPage() {
        assertEquals("docs/library/functions.html", Docs.assetPath("library/functions.html#print"))
        assertEquals("docs/search.html", Docs.assetPath("search.html?q=print"))
        assertEquals("print", Docs.anchor("library/functions.html#print"))
        assertNull(Docs.anchor("library/functions.html"))
    }

    @Test
    fun shortTitleDropsDocsName() {
        assertEquals("Встроенные функции", Docs.shortTitle("Встроенные функции — Документация Python 3.11.17"))
        assertEquals("Поиск", Docs.shortTitle("Поиск"))
    }
}
