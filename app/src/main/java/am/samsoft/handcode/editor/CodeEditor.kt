package am.samsoft.handcode.editor

import am.samsoft.handcode.R
import am.samsoft.handcode.ui.theme.HandCodeTheme
import am.samsoft.handcode.ui.theme.JetBrainsMono
import am.samsoft.handcode.ui.theme.LocalCodeFontSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Отступ текста от краёв поля и колонки с номерами строк. */
private val TextPadding = 8.dp
private val GutterPadding = 6.dp

/**
 * Редактор кода Python: подсветка, номера строк, автоотступы.
 * Отмена правок — через [TextFieldState.undoState] (кнопки на экране песочницы).
 */
@Composable
fun CodeEditor(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    fontSize: TextUnit = LocalCodeFontSize.current,
    /** false — обычный текст (файл .txt): без подсветки Python и без автоотступов. */
    python: Boolean = true,
) {
    val colors = CodeColors.current()
    val textStyle = TextStyle(
        fontFamily = JetBrainsMono,
        fontSize = fontSize,
        color = MaterialTheme.colorScheme.onSurface,
    )
    val highlighting = remember(colors) { PythonHighlighting(colors) }
    val inputTransformation = remember { PythonInputTransformation() }
    val scrollState = rememberScrollState()
    val measurer = rememberTextMeasurer(cacheSize = 64)
    // Раскладку текста (где какая строка на экране) запоминаем в обычном объекте,
    // а не в состоянии Compose: она меняется при каждой правке и не должна
    // вызывать лишнюю перерисовку всего экрана.
    val layout = remember { LayoutHolder() }

    // Раскрашиваем только видимые строки: следим за прокруткой и раскладкой текста.
    // snapshotFlow сообщает только о новом диапазоне, а он меняется раз в полэкрана.
    LaunchedEffect(highlighting) {
        snapshotFlow { visibleLines(layout.get(), scrollState) }
            .collect { lines -> if (lines != null) highlighting.lines = lines }
    }

    // Ширина колонки с номерами — под самое длинное число строк, минимум две цифры.
    val digits by remember(state) {
        derivedStateOf { (state.text.count { it == '\n' } + 1).toString().length.coerceAtLeast(2) }
    }
    val density = LocalDensity.current
    val gutterWidth = with(density) {
        measurer.measure("0".repeat(digits), textStyle).size.width.toDp()
    } + GutterPadding * 2

    BasicTextField(
        state = state,
        modifier = modifier.focusRequester(focusRequester),
        inputTransformation = if (python) inputTransformation else null,
        textStyle = textStyle,
        keyboardOptions = CodeKeyboard,
        lineLimits = TextFieldLineLimits.MultiLine(),
        onTextLayout = { getResult -> layout.get = getResult },
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        outputTransformation = if (python) highlighting else null,
        scrollState = scrollState,
        decorator = { innerTextField ->
            Row(Modifier.fillMaxSize()) {
                LineNumbers(
                    state = state,
                    layout = layout,
                    scrollState = scrollState,
                    measurer = measurer,
                    textStyle = textStyle,
                    colors = colors,
                    modifier = Modifier
                        .width(gutterWidth)
                        .fillMaxHeight()
                        .background(colors.gutter),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(TextPadding),
                    propagateMinConstraints = true,
                ) {
                    innerTextField()
                }
            }
        },
    )
}

/**
 * Клавиатура для кода: без автоисправления и без заглавной буквы в начале.
 * Некоторые клавиатуры всё равно показывают подсказки слов — это зависит от них самих.
 */
val CodeKeyboard = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Text,
)

private class LayoutHolder {
    var get: () -> TextLayoutResult? = { null }
}

/**
 * Строки программы (номера с нуля), которые видны на экране, плюс запас примерно в экран
 * сверху и снизу. Верх диапазона меняется шагами по полэкрана, поэтому при обычной
 * прокрутке раскраска пересчитывается редко, а край запаса не успевает показаться.
 */
private fun visibleLines(result: TextLayoutResult?, scroll: ScrollState): IntRange? {
    if (result == null) return null
    val screen = scroll.viewportSize
    if (screen <= 0) return null
    val step = (screen / 2).coerceAtLeast(1)
    val top = scroll.value / step * step
    val text = result.layoutInput.text
    val firstVisual = result.getLineForVerticalPosition((top - screen).coerceAtLeast(0).toFloat())
    val lastVisual = result.getLineForVerticalPosition((top + 2 * screen).toFloat())
    return lineOf(text, result.getLineStart(firstVisual))..lineOf(text, result.getLineEnd(lastVisual))
}

/** Номер строки программы (с нуля), в которой стоит символ [offset]. */
private fun lineOf(text: CharSequence, offset: Int): Int {
    var line = 0
    for (index in 0 until offset.coerceAtMost(text.length)) if (text[index] == '\n') line++
    return line
}

/**
 * Номера строк. Перенесённая на экране длинная строка получает номер только
 * в начале — как настоящая строка программы, о которой говорят ошибки Python.
 */
@Composable
private fun LineNumbers(
    state: TextFieldState,
    layout: LayoutHolder,
    scrollState: ScrollState,
    measurer: TextMeasurer,
    textStyle: TextStyle,
    colors: CodeColors,
    modifier: Modifier = Modifier,
) {
    val numberStyle = textStyle.copy(color = colors.lineNumber)
    val currentStyle = textStyle.copy(color = colors.currentLineNumber, fontWeight = FontWeight.Bold)
    Canvas(modifier.clipToBounds()) {
        val result = layout.get() ?: return@Canvas
        val text = state.text
        val cursor = state.selection.start
        val layoutLength = result.layoutInput.text.length
        val top = TextPadding.toPx() - scrollState.value
        val end = GutterPadding.toPx()

        var lineStart = 0
        var number = 1
        while (lineStart <= layoutLength) {
            val next = text.indexOf('\n', lineStart)
            val lineEnd = if (next < 0) text.length else next
            val visualLine = result.getLineForOffset(lineStart)
            val y = top + result.getLineTop(visualLine)
            if (y > size.height) break
            // Номера строк выше экрана не измеряем и не рисуем: в длинной программе их сотни.
            if (top + result.getLineBottom(visualLine) >= 0) {
                val isCurrent = cursor in lineStart..lineEnd
                val label = measurer.measure(number.toString(), if (isCurrent) currentStyle else numberStyle)
                drawText(label, topLeft = Offset(size.width - label.size.width - end, y))
            }
            if (next < 0) break
            lineStart = next + 1
            number++
        }
    }
}

/** Символы, которых нет на первом экране клавиатуры, но они постоянно нужны в коде. */
private val Symbols = listOf(
    "(", ")", ":", "\"", "=", "'", "[", "]", "+", "-", "*", "/",
    "<", ">", "#", "_", ",", ".", "{", "}", "!", "%",
)

/** Строка символов над клавиатурой. Нажатие вставляет символ туда, где стоит курсор. */
@Composable
fun SymbolBar(onInsert: (String) -> Unit, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SymbolKey("⇥", stringResource(R.string.symbol_tab)) { onInsert(AutoIndent.INDENT) }
            Symbols.forEach { symbol -> SymbolKey(symbol) { onInsert(symbol) } }
        }
    }
}

@Composable
private fun SymbolKey(label: String, description: String? = null, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .padding(horizontal = 8.dp),
    ) {
        Text(label, fontFamily = JetBrainsMono, fontSize = 18.sp)
    }
}

@Preview(showBackground = true, heightDp = 320)
@Composable
private fun CodeEditorPreview() {
    HandCodeTheme {
        val state = rememberTextFieldState(
            "# Угадай число\nimport random\n\nsecret = random.randint(1, 10)\n" +
                "guess = int(input(\"Твоё число: \"))\nif guess == secret:\n    print(\"Угадал!\")\n",
        )
        CodeEditor(state, Modifier.fillMaxSize())
    }
}
