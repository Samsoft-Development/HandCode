package am.samsoft.handcode.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

// Отдельный файл, не вместе с прогрессом: настройки и прогресс не зависят друг от друга.
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Настройки приложения: тема и размер шрифта кода. */
class SettingsStore(context: Context) {

    private val store = context.applicationContext.settingsDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val settings: Flow<Settings> = store.data
        // Файл не прочитался — берём настройки по умолчанию, а не падаем.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            Settings(
                theme = enumOrDefault(prefs[THEME], ThemeMode.System),
                codeFontSize = enumOrDefault(prefs[CODE_FONT_SIZE], CodeFontSize.Medium),
            )
        }

    fun setTheme(theme: ThemeMode) = write(THEME, theme.name)

    fun setCodeFontSize(size: CodeFontSize) = write(CODE_FONT_SIZE, size.name)

    private fun write(key: Preferences.Key<String>, value: String) {
        scope.launch {
            try {
                store.edit { it[key] = value }
            } catch (_: IOException) {
                // Не удалось записать (например, нет места): настройка просто не запомнится.
            }
        }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val CODE_FONT_SIZE = stringPreferencesKey("code_font_size")

        // Значения храним по имени. Неизвестное имя (например, из будущей версии) — значение по умолчанию.
        inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
            enumValues<T>().firstOrNull { it.name == name } ?: default
    }
}
