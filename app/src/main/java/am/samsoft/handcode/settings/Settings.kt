package am.samsoft.handcode.settings

/** Светлая или тёмная тема. [System] — как настроено в телефоне. */
enum class ThemeMode { System, Light, Dark }

/** Размер шрифта кода в редакторе, консоли и примерах уроков. */
enum class CodeFontSize(val sp: Int) { Small(13), Medium(15), Large(18) }

/** Настройки приложения. Хранятся только на телефоне (см. [SettingsStore]). */
data class Settings(
    val theme: ThemeMode = ThemeMode.System,
    val codeFontSize: CodeFontSize = CodeFontSize.Medium,
)
