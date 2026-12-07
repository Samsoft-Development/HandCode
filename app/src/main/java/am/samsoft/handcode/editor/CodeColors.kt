package am.samsoft.handcode.editor

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Цвета редактора кода. Приложение чёрно-белое, но в коде цвета помогают
 * сразу отличить слова Python, текст в кавычках и комментарии.
 * Все цвета подобраны так, чтобы читаться и на белом, и на чёрном фоне.
 */
@Immutable
data class CodeColors(
    val keyword: Color,
    val builtin: Color,
    val text: Color,
    val comment: Color,
    val number: Color,
    val definition: Color,
    val lineNumber: Color,
    val currentLineNumber: Color,
    val gutter: Color,
) {
    fun styleFor(kind: TokenKind): SpanStyle = when (kind) {
        TokenKind.Keyword -> SpanStyle(color = keyword, fontWeight = FontWeight.Bold)
        TokenKind.Builtin -> SpanStyle(color = builtin)
        TokenKind.Text -> SpanStyle(color = text)
        TokenKind.Comment -> SpanStyle(color = comment, fontStyle = FontStyle.Italic)
        TokenKind.Number -> SpanStyle(color = number)
        TokenKind.Definition -> SpanStyle(color = definition, fontWeight = FontWeight.Bold)
    }

    companion object {
        val Light = CodeColors(
            keyword = Color(0xFF7B1FA2),
            builtin = Color(0xFF00796B),
            text = Color(0xFF2E7D32),
            comment = Color(0xFF757575),
            number = Color(0xFF1565C0),
            definition = Color(0xFFBF360C),
            lineNumber = Color(0xFF9E9E9E),
            currentLineNumber = Color.Black,
            gutter = Color(0xFFF2F2F2),
        )

        val Dark = CodeColors(
            keyword = Color(0xFFCE93D8),
            builtin = Color(0xFF80CBC4),
            text = Color(0xFFA5D6A7),
            comment = Color(0xFF9E9E9E),
            number = Color(0xFF90CAF9),
            definition = Color(0xFFFFCC80),
            lineNumber = Color(0xFF6E6E6E),
            currentLineNumber = Color.White,
            gutter = Color(0xFF141414),
        )

        /** Цвета под текущую тему: тёмный фон — тёмная палитра. */
        @Composable
        fun current(): CodeColors =
            if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Dark else Light
    }
}
