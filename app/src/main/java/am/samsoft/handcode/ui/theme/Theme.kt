package am.samsoft.handcode.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Цвета в стиле студии — чёрно-белые, с оттенками серого. Цветными остаются только
// ошибки (красный: это сигнал) и подсветка кода (см. editor/CodeColors.kt).
// Все роли Material заданы явно: иначе Material подставит свои фиолетовые цвета.
private val LightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    // Карточка «Продолжить урок» — чёрная на белом фоне.
    primaryContainer = Color.Black,
    onPrimaryContainer = Color.White,
    inversePrimary = Color.White,
    secondary = Color(0xFF3C3C3C),
    onSecondary = Color.White,
    // Фон подсказок — светло-серый.
    secondaryContainer = Color(0xFFE8E8E8),
    onSecondaryContainer = Color(0xFF1A1A1A),
    tertiary = Color(0xFF3C3C3C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE8E8E8),
    onTertiaryContainer = Color(0xFF1A1A1A),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    // surfaceVariant — серый фон консоли и блоков кода.
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = Color(0xFF444444),
    surfaceTint = Color.Black,
    inverseSurface = Color(0xFF1A1A1A),
    inverseOnSurface = Color(0xFFF2F2F2),
    outline = Color(0xFF757575),
    outlineVariant = Color(0xFFCCCCCC),
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFDDDDDD),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color(0xFFF1F1F1),
    surfaceContainerHigh = Color(0xFFEBEBEB),
    surfaceContainerHighest = Color(0xFFE5E5E5),
)

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    // В тёмной теме карточка «Продолжить урок» — светлая на чёрном фоне.
    primaryContainer = Color(0xFFEDEDED),
    onPrimaryContainer = Color.Black,
    inversePrimary = Color.Black,
    secondary = Color(0xFFC8C8C8),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF2A2A2A),
    onSecondaryContainer = Color(0xFFEDEDED),
    tertiary = Color(0xFFC8C8C8),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF2A2A2A),
    onTertiaryContainer = Color(0xFFEDEDED),
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFBDBDBD),
    surfaceTint = Color.White,
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF1A1A1A),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF3A3A3A),
    surfaceBright = Color(0xFF2C2C2C),
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E0E),
    surfaceContainer = Color(0xFF161616),
    surfaceContainerHigh = Color(0xFF1E1E1E),
    surfaceContainerHighest = Color(0xFF262626),
)

/**
 * Тема приложения: чёрно-белые цвета, шрифт Montserrat и размер шрифта кода.
 * [darkTheme] по умолчанию повторяет настройку телефона; в настройках HandCode его можно выбрать.
 */
@Composable
fun HandCodeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    codeFontSize: TextUnit = 15.sp,
    content: @Composable () -> Unit,
) {
    // Динамические цвета Android 12+ (под обои телефона) намеренно не используем:
    // стиль студии должен выглядеть одинаково на всех телефонах.
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HandCodeTypography,
    ) {
        CompositionLocalProvider(LocalCodeFontSize provides codeFontSize, content = content)
    }
}
