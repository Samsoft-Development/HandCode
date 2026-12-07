package am.samsoft.handcode.ui.theme

import am.samsoft.handcode.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Шрифты студии лежат в res/font (лицензия SIL OFL 1.1, тексты лицензий — в assets/licenses).
// Курсивных начертаний нет: если где-то нужен курсив, Android наклонит обычные буквы сам.

/** Montserrat — шрифт интерфейса и текстов уроков. */
val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold),
)

/** JetBrains Mono — шрифт кода: все буквы одной ширины, 0 и O, 1 и l легко различить. */
val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold),
)

/**
 * Все стили текста Material, но шрифтом Montserrat. Размеры — стандартные.
 * Разрядку (расстояние между буквами) Material подбирал для узкого Roboto. Montserrat
 * шире, и с ней текст выглядит рыхлым, поэтому положительную разрядку убираем.
 */
internal val HandCodeTypography: Typography = Typography().run {
    fun TextStyle.montserrat() = copy(
        fontFamily = Montserrat,
        letterSpacing = if (letterSpacing.value > 0f) 0.sp else letterSpacing,
    )
    copy(
        displayLarge = displayLarge.montserrat(),
        displayMedium = displayMedium.montserrat(),
        displaySmall = displaySmall.montserrat(),
        headlineLarge = headlineLarge.montserrat(),
        headlineMedium = headlineMedium.montserrat(),
        headlineSmall = headlineSmall.montserrat(),
        titleLarge = titleLarge.montserrat(),
        titleMedium = titleMedium.montserrat(),
        titleSmall = titleSmall.montserrat(),
        bodyLarge = bodyLarge.montserrat(),
        bodyMedium = bodyMedium.montserrat(),
        bodySmall = bodySmall.montserrat(),
        labelLarge = labelLarge.montserrat(),
        labelMedium = labelMedium.montserrat(),
        labelSmall = labelSmall.montserrat(),
    )
}

/** Размер шрифта кода из настроек: им пишут в редакторе, в консоли и в примерах уроков. */
val LocalCodeFontSize = staticCompositionLocalOf { 15.sp }

/**
 * Стиль текста для кода: шрифт JetBrains Mono размера из настроек.
 * Расстояние между строками чуть больше размера букв, чтобы строки не слипались.
 */
@Composable
@ReadOnlyComposable
fun codeTextStyle(base: TextStyle = MaterialTheme.typography.bodyMedium): TextStyle {
    val size: TextUnit = LocalCodeFontSize.current
    return base.copy(fontFamily = JetBrainsMono, fontSize = size, lineHeight = size * 1.4f, letterSpacing = 0.sp)
}
