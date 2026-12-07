package am.samsoft.handcode.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Цвета в стиле студии — чёрно-белые. Полное оформление (шрифты Montserrat
// и JetBrains Mono, остальные цвета) сделаем на этапе 6.
// surfaceVariant — серый фон консоли, outline — рамки полей ввода.
private val LightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = Color(0xFF222222),
    outline = Color(0xFF757575)
)

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFE0E0E0),
    outline = Color(0xFF9E9E9E)
)

// Тема приложения. По умолчанию повторяет настройку телефона: светлая или тёмная.
@Composable
fun HandCodeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Динамические цвета Android 12+ (под обои телефона) намеренно не используем:
    // стиль студии должен выглядеть одинаково на всех телефонах.
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
