package am.samsoft.handcode.ui.docs

import am.samsoft.handcode.R
import am.samsoft.handcode.docs.Docs
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * Открыть справочник на странице, например «library/functions.html#print».
 * Ссылки «docs:…» в уроках, задачах и подсказках вызывают именно её (см. MarkdownView).
 */
val LocalOpenDocs = staticCompositionLocalOf<(page: String) -> Unit> { {} }

/**
 * Справочник: официальная документация Python во встроенном окне браузера.
 * Стрелка в верхней строке закрывает справочник, а системное «Назад» листает
 * открытые страницы обратно — как в браузере.
 */
@Composable
fun DocsScreen(page: String, onBack: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val background = MaterialTheme.colorScheme.surface.toArgb()
    // Открытая страница переживает поворот телефона; история страниц — нет.
    var current by rememberSaveable { mutableStateOf(Docs.url(page)) }
    var title by remember { mutableStateOf("") }
    var canGoBack by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = canGoBack) { view?.goBack() }

    Screen {
        val topTitle = if (Docs.pageOf(current)?.substringBefore('#') == Docs.INDEX || title.isEmpty()) {
            stringResource(R.string.docs_title)
        } else {
            Docs.shortTitle(title)
        }
        TopBar(title = topTitle, onBack = onBack) {
            IconButton(onClick = { view?.loadUrl(Docs.url(Docs.INDEX)) }) {
                Icon(painterResource(R.drawable.ic_toc), contentDescription = stringResource(R.string.docs_contents))
            }
            IconButton(onClick = { view?.loadUrl(Docs.url(Docs.SEARCH)) }) {
                Icon(painterResource(R.drawable.ic_search), contentDescription = stringResource(R.string.docs_search))
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                DocsWebView(
                    context = context,
                    onHistory = { url, back ->
                        current = url
                        canGoBack = back
                    },
                    onTitle = { title = it },
                ).also {
                    it.setTheme(dark, background)
                    it.loadUrl(current)
                    view = it
                }
            },
            update = { it.setTheme(dark, background) },
            onRelease = {
                view = null
                it.destroy()
            },
        )
    }
}

/** Отдаёт адреса https://appassets.androidplatform.net/assets/… из файлов приложения (assets). */
internal fun docsAssetLoader(context: Context): WebViewAssetLoader = WebViewAssetLoader.Builder()
    .setDomain(Docs.HOST)
    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
    .build()

/**
 * Окно браузера для справочника. Страницы берёт из assets через WebViewAssetLoader,
 * а ссылки на сайты отдаёт браузеру телефона: у HandCode нет доступа в интернет.
 */
@SuppressLint("SetJavaScriptEnabled", "ViewConstructor")
internal class DocsWebView(
    context: Context,
    private val onHistory: (url: String, canGoBack: Boolean) -> Unit,
    private val onTitle: (String) -> Unit,
) : WebView(context) {

    private val assets = docsAssetLoader(context)

    private var dark: Boolean? = null
    private var themeScript: ScriptHandler? = null

    // Старые версии встроенного браузера не умеют скрипт «в начале страницы»: тогда ставим тему по загрузке.
    private var themeOnFinish: String? = null

    init {
        // Поиск по справочнику работает на JavaScript (так устроен Sphinx, которым собрана документация).
        settings.javaScriptEnabled = true
        // Поиск запоминает искомые слова в localStorage, чтобы подсветить их на найденной странице.
        // Без хранилища скрипт поиска падает и результаты не появляются. Хранится оно только на телефоне.
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        // Широкие таблицы можно увеличить пальцами.
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        webViewClient = Client()
        webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView, title: String?) {
                onTitle(title.orEmpty())
            }
        }
    }

    /** Светлая или тёмная тема страниц — как у приложения: класс light или dark на <html> (см. handcode.css). */
    fun setTheme(dark: Boolean, background: Int) {
        if (this.dark == dark) return
        this.dark = dark
        setBackgroundColor(background)
        val script = "document.documentElement.classList.remove('light','dark');" +
            "document.documentElement.classList.add('${if (dark) "dark" else "light"}');"
        // Скрипт в начале каждой страницы: тема ставится до показа, без белой вспышки.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            themeScript?.remove()
            themeScript = WebViewCompat.addDocumentStartJavaScript(this, script, setOf("https://${Docs.HOST}"))
        }
        // Уже открытой странице меняем тему сразу.
        evaluateJavascript(script, null)
        themeOnFinish = script
    }

    private inner class Client : WebViewClient() {
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
            assets.shouldInterceptRequest(request.url)

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val url = request.url
            if (url.host == Docs.HOST) return false
            if (url.scheme in setOf("http", "https", "mailto")) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, url).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: ActivityNotFoundException) {
                    // Браузера на телефоне нет — ссылка просто не откроется.
                }
            }
            return true
        }

        override fun onPageFinished(view: WebView, url: String) {
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                themeOnFinish?.let { view.evaluateJavascript(it, null) }
            }
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
            onHistory(url, view.canGoBack())
        }
    }
}
