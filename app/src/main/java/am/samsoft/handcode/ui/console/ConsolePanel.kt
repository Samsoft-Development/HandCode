package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.draw.Drawing
import am.samsoft.handcode.draw.Shape
import am.samsoft.handcode.editor.CodeKeyboard
import am.samsoft.handcode.python.ErrorExplainer
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.ui.draw.DrawingPanel
import am.samsoft.handcode.ui.theme.HandCodeTheme
import am.samsoft.handcode.ui.theme.codeTextStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Консоль: рисунок программы (если она рисовала), что она вывела, карточка ошибки
 * и поле ввода для input(). [onGoToLine] — показать строку с ошибкой в коде (номер строки с единицы).
 */
@Composable
fun ConsolePanel(
    state: ConsoleState,
    onInputChange: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onGoToLine: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Рисунку — больше места, чем тексту: он квадратный, и мелкие детали должны быть видны.
        state.drawing?.let { DrawingPanel(it, Modifier.weight(1.4f).fillMaxWidth()) }
        ConsoleOutput(state, onGoToLine, Modifier.weight(1f).fillMaxWidth())
        if (state.status == RunnerStatus.WaitingForInput) {
            InputRow(state.input, onInputChange, onSubmitInput)
        }
    }
}

/** Что сейчас происходит, одной строкой: «Python 3.11.17 готов», «Программа ждёт ввод»… */
@Composable
fun consoleStatusText(state: ConsoleState): String = when {
    state.waitingToRun -> stringResource(R.string.status_waiting_python)
    else -> when (state.status) {
        RunnerStatus.Starting -> stringResource(R.string.status_starting)
        RunnerStatus.Ready -> stringResource(R.string.status_ready, state.pythonVersion.orEmpty())
        RunnerStatus.Running -> stringResource(R.string.status_running)
        RunnerStatus.WaitingForInput -> stringResource(R.string.status_waiting_input)
        RunnerStatus.Failed -> stringResource(R.string.status_failed, state.startError.orEmpty())
    }
}

@Composable
private fun ConsoleOutput(
    state: ConsoleState,
    onGoToLine: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val textStyle = codeTextStyle()
    val context = LocalContext.current
    val styles = ConsoleLines.Styles(
        error = SpanStyle(color = MaterialTheme.colorScheme.error),
        input = SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold),
        note = SpanStyle(fontStyle = FontStyle.Italic),
    )
    val lines = remember(state.console, styles.error, styles.input) {
        ConsoleLines.build(state.console, styles) { context.getString(it) }
    }
    val listState = rememberLazyListState()
    // Консоль всегда прокручена к последней строке, как терминал.
    LaunchedEffect(lines, state.error) {
        val itemCount = lines.size + if (state.error != null) 1 else 0
        if (itemCount > 0) listState.scrollToItem(itemCount - 1)
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        if (lines.isEmpty() && state.error == null) {
            Text(
                stringResource(R.string.console_empty),
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(12.dp),
            )
        } else {
            LazyColumn(state = listState, contentPadding = PaddingValues(12.dp)) {
                items(lines.size) { index -> Text(lines[index], style = textStyle) }
                state.error?.let { error -> item { PythonErrorCard(error, onGoToLine, Modifier.padding(top = 12.dp)) } }
            }
        }
    }
}

/** Карточка ошибки: что случилось по-русски, строка с ошибкой и кнопка «Показать строку в коде». */
@Composable
fun PythonErrorCard(error: PythonError, onGoToLine: ((Int) -> Unit)?, modifier: Modifier = Modifier) {
    val explanation = remember(error) { ErrorExplainer.explain(error) }
    val codeFont = codeTextStyle()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val textColor = MaterialTheme.colorScheme.onErrorContainer
        Text(
            stringResource(explanation.title, explanation.titleArg.orEmpty()),
            style = MaterialTheme.typography.titleMedium,
            color = textColor,
        )
        Text(
            stringResource(explanation.hint, explanation.hintArg.orEmpty()),
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
        )
        error.line?.let { line ->
            val text = error.lineText
                ?.let { stringResource(R.string.error_line_with_code, line, it) }
                ?: stringResource(R.string.error_line, line)
            Text(text, style = codeFont, color = textColor)
        }
        error.suggestion?.let {
            Text(stringResource(R.string.error_suggestion, it), style = MaterialTheme.typography.bodyMedium, color = textColor)
        }
        Text(
            stringResource(R.string.error_details, error.details),
            style = MaterialTheme.typography.bodySmall,
            color = textColor.copy(alpha = 0.7f),
        )
        val line = error.line
        if (line != null && onGoToLine != null) {
            TextButton(onClick = { onGoToLine(line) }) {
                Text(stringResource(R.string.error_go_to_line, line), color = textColor)
            }
        }
    }
}

@Composable
private fun InputRow(
    input: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    // Когда программа просит ввод, сразу ставим курсор в поле, чтобы открылась клавиатура.
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            label = { Text(stringResource(R.string.console_input_label)) },
            singleLine = true,
            textStyle = codeTextStyle(MaterialTheme.typography.bodyLarge),
            keyboardOptions = CodeKeyboard.copy(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSubmit() }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus),
        )
        Button(onClick = onSubmit) {
            Text(stringResource(R.string.console_send))
        }
    }
}

// Превью: Android Studio рисует консоль прямо в редакторе, без запуска на телефоне.
@Preview(showBackground = true)
@Composable
private fun ConsolePanelPreview() {
    HandCodeTheme {
        ConsolePanel(
            state = ConsoleState(
                status = RunnerStatus.Ready,
                pythonVersion = "3.11",
                console = listOf(ConsoleSegment.Output("Привет\n", isError = false)),
                drawing = Drawing(
                    shapes = listOf(
                        Shape.Circle(0f, 0f, 80f, color = 0xFF0000, fill = 0xFFFF00, width = 3f),
                        Shape.Line(-150f, -150f, 150f, 150f, color = 0x0000FF, width = 2f),
                    ),
                ),
                error = PythonError(
                    kind = "NameError",
                    message = "name 'nmae' is not defined",
                    line = 2,
                    lineText = "print(\"Привет,\", nmae)",
                    name = "nmae",
                    suggestion = "name",
                ),
            ),
            onInputChange = {},
            onSubmitInput = {},
            onGoToLine = {},
            modifier = Modifier.fillMaxSize().padding(8.dp),
        )
    }
}
