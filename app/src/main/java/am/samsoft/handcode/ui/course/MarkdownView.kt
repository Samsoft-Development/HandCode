package am.samsoft.handcode.ui.course

import am.samsoft.handcode.R
import am.samsoft.handcode.course.InlineStyle
import am.samsoft.handcode.course.MarkdownBlock
import am.samsoft.handcode.course.StyledText
import am.samsoft.handcode.course.isWebLink
import am.samsoft.handcode.docs.Docs
import am.samsoft.handcode.editor.CodeColors
import am.samsoft.handcode.editor.highlightPython
import am.samsoft.handcode.ui.docs.LocalOpenDocs
import am.samsoft.handcode.ui.theme.JetBrainsMono
import am.samsoft.handcode.ui.theme.codeTextStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

/**
 * Один блок текста урока. У примера кода на Python есть кнопка «Запустить» —
 * если передан [onRunCode].
 */
@Composable
fun MarkdownBlockView(
    block: MarkdownBlock,
    onRunCode: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    when (block) {
        is MarkdownBlock.Heading -> Text(
            styled(block.text),
            style = when (block.level) {
                1 -> MaterialTheme.typography.headlineSmall
                2 -> MaterialTheme.typography.titleLarge
                else -> MaterialTheme.typography.titleMedium
            },
            modifier = modifier.padding(top = 8.dp),
        )
        is MarkdownBlock.Paragraph -> Text(styled(block.text), style = MaterialTheme.typography.bodyLarge, modifier = modifier)
        is MarkdownBlock.Code -> CodeBlock(block, onRunCode, modifier)
        is MarkdownBlock.ListBlock -> Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            block.items.forEachIndexed { index, item ->
                Row {
                    Text(
                        if (block.ordered) "${block.start + index}." else "•",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.widthIn(min = 24.dp).padding(end = 6.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.forEach { MarkdownBlockView(it, onRunCode) }
                    }
                }
            }
        }
        is MarkdownBlock.Quote -> Row(modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline),
            )
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.blocks.forEach { MarkdownBlockView(it, onRunCode) }
            }
        }
        MarkdownBlock.Divider -> HorizontalDivider(modifier.padding(vertical = 4.dp))
    }
}

/** Блок кода. Python подсвечивается так же, как в редакторе. */
@Composable
fun CodeBlock(block: MarkdownBlock.Code, onRunCode: ((String) -> Unit)?, modifier: Modifier = Modifier) {
    val colors = CodeColors.current()
    val isPython = block.language == "python" || block.language == "py"
    val text = remember(block.code, colors, isPython) {
        if (isPython) highlightPython(block.code, colors) else AnnotatedString(block.code)
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Text(
                text,
                style = codeTextStyle(),
                // Длинные строки кода не переносим, а прокручиваем: перенос путает отступы.
                softWrap = false,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
            )
            if (block.runnable && onRunCode != null) {
                TextButton(
                    onClick = { onRunCode(block.code) },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_run))
                }
            }
        }
    }
}

/**
 * Текст с выделениями из Markdown → текст Compose. Ссылка на сайт нажимается:
 * Compose передаёт адрес браузеру телефона (как на экране «О приложении»).
 * Ссылка «docs:…» открывает справочник на нужной странице.
 */
@Composable
fun styled(text: StyledText): AnnotatedString {
    // Фон кода — полупрозрачный цвет текста: заметен и на белом, и на чёрном, и на сером фоне подсказки.
    val codeBackground = LocalContentColor.current.copy(alpha = 0.1f)
    val linkColor = MaterialTheme.colorScheme.primary
    val openDocs = LocalOpenDocs.current
    return remember(text, codeBackground, linkColor, openDocs) {
        buildAnnotatedString {
            append(text.text)
            for (range in text.styles) {
                val style = spanStyle(range.style, codeBackground, linkColor)
                val url = range.url
                val docsPage = url?.let(Docs::linkPage)
                when {
                    range.style != InlineStyle.Link || url == null -> addStyle(style, range.start, range.end)
                    isWebLink(url) ->
                        addLink(LinkAnnotation.Url(url.trim(), TextLinkStyles(style = style)), range.start, range.end)
                    docsPage != null -> addLink(
                        LinkAnnotation.Clickable(url, TextLinkStyles(style = style)) { openDocs(docsPage) },
                        range.start,
                        range.end,
                    )
                    else -> addStyle(style, range.start, range.end)
                }
            }
        }
    }
}

private fun spanStyle(style: InlineStyle, codeBackground: Color, linkColor: Color): SpanStyle = when (style) {
    InlineStyle.Bold -> SpanStyle(fontWeight = FontWeight.Bold)
    InlineStyle.Italic -> SpanStyle(fontStyle = FontStyle.Italic)
    InlineStyle.Code -> SpanStyle(fontFamily = JetBrainsMono, background = codeBackground)
    InlineStyle.Link -> SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
}
