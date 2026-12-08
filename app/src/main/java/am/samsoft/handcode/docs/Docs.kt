package am.samsoft.handcode.docs

/**
 * Справочник — официальная документация Python 3.11, собранная в app/src/main/assets/docs
 * скриптом tools/docs/build_docs.py.
 *
 * Страницы открываются во встроенном окне браузера по адресу
 * https://appassets.androidplatform.net/assets/docs/… Этот адрес не уходит в интернет:
 * его обслуживает само приложение (WebViewAssetLoader), поэтому разрешение на интернет не нужно.
 */
object Docs {
    /** Особый адрес, который WebViewAssetLoader отдаёт из файлов приложения. */
    const val HOST = "appassets.androidplatform.net"

    /** Папка справочника в assets. */
    const val FOLDER = "docs"

    const val INDEX = "index.html"
    const val SEARCH = "search.html"

    /** Ссылка на справочник в тексте урока: `[print](docs:library/functions.html#print)`. */
    const val LINK_PREFIX = "docs:"

    private const val BASE = "https://$HOST/assets/$FOLDER/"

    /** Адрес страницы во встроенном окне: «library/functions.html#print» → https://…/assets/docs/library/functions.html#print. */
    fun url(page: String): String = BASE + page.trim().trimStart('/')

    /** Страница справочника по адресу из окна; null — адрес не из справочника. */
    fun pageOf(url: String): String? = if (url.startsWith(BASE)) url.removePrefix(BASE) else null

    /** Страница из ссылки урока «docs:…»; null — это не ссылка на справочник. */
    fun linkPage(link: String): String? {
        val text = link.trim()
        if (!text.startsWith(LINK_PREFIX)) return null
        return text.removePrefix(LINK_PREFIX).trimStart('/').ifEmpty { null }
    }

    /** Файл страницы в assets, без «#якоря» и «?запроса»: «library/functions.html#print» → «docs/library/functions.html». */
    fun assetPath(page: String): String = "$FOLDER/" + page.substringBefore('#').substringBefore('?')

    /** Якорь внутри страницы: «library/functions.html#print» → «print»; null — без якоря. */
    fun anchor(page: String): String? = page.substringAfter('#', "").ifEmpty { null }

    /** Заголовок для верхней строки: «Встроенные функции — документация Python 3.11.17» → «Встроенные функции». */
    fun shortTitle(title: String): String = title.substringBefore(" — ").trim()
}
