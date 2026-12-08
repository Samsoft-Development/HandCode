package am.samsoft.handcode.docs

import am.samsoft.handcode.ui.docs.DocsWebView
import am.samsoft.handcode.ui.docs.docsAssetLoader
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Справочник попал в APK целиком и открывается так же, как в приложении.
 * Главная опасность — папки _static и _images: по умолчанию Android их в APK не кладёт
 * (см. androidResources в app/build.gradle.kts), и тогда страницы остаются без стилей и поиска.
 */
@RunWith(AndroidJUnit4::class)
class DocsAssetsTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun keyFilesArePacked() {
        val files = listOf(
            Docs.INDEX,
            Docs.SEARCH,
            "genindex.html",
            "searchindex.js",
            "license.html",
            "_static/handcode.css",
            "_static/basic.css",
            "_static/searchtools.js",
            "_static/language_data.js",
            "_static/russian-stemmer.js",
            "_static/fonts/montserrat_regular.ttf",
            "_static/fonts/jetbrains_mono_regular.ttf",
        )
        val missing = files.filter { file ->
            runCatching { context.assets.open("${Docs.FOLDER}/$file").close() }.isFailure
        }
        assertTrue("Нет файлов справочника: $missing", missing.isEmpty())
    }

    @Test
    fun loaderServesPages() {
        val loader = docsAssetLoader(context)
        val response = loader.shouldInterceptRequest(Uri.parse(Docs.url("library/functions.html#print")))
        assertNotNull(response)
        assertEquals("text/html", response!!.mimeType)
        val html = response.data.bufferedReader().use { it.readText() }
        assertTrue("id=\"print\"" in html)
        assertTrue("_static/handcode.css" in html)
    }

    @Test
    fun loaderIgnoresOtherSites() {
        val loader = docsAssetLoader(context)
        assertNull(loader.shouldInterceptRequest(Uri.parse("https://docs.python.org/3/index.html")))
    }

    // Поиск — это JavaScript Sphinx внутри страницы. Проверяем его в том же окне, что в приложении:
    // и английское слово, и русское (по-русски ищет с учётом окончаний).
    @Test
    fun searchFindsPages() {
        assertTrue("print", searchResults("print") > 0)
        assertTrue("строки", searchResults("строки") > 0)
    }

    /** Сколько результатов нашёл поиск справочника; ждёт до 30 секунд. */
    private fun searchResults(query: String): Int {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        lateinit var view: DocsWebView
        instrumentation.runOnMainSync {
            view = DocsWebView(context, onHistory = { _, _ -> }, onTitle = {})
            view.loadUrl(Docs.url("${Docs.SEARCH}?q=${Uri.encode(query)}"))
        }
        var count = 0
        val deadline = System.currentTimeMillis() + 30_000
        while (count == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(500)
            val answer = CountDownLatch(1)
            instrumentation.runOnMainSync {
                view.evaluateJavascript("document.querySelectorAll('#search-results li').length") {
                    count = it.toIntOrNull() ?: 0
                    answer.countDown()
                }
            }
            answer.await(5, TimeUnit.SECONDS)
        }
        instrumentation.runOnMainSync { view.destroy() }
        return count
    }
}
