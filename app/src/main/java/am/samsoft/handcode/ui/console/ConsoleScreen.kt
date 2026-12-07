package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import am.samsoft.handcode.python.ErrorExplainer
import am.samsoft.handcode.python.PythonError
import am.samsoft.handcode.ui.theme.HandCodeTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Временный экран этапа 2: проверка Python. Настоящая песочница появится на этапе 3. */
@Composable
fun ConsoleScreen(viewModel: ConsoleViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    ConsoleContent(
        state = state,
        onCodeChange = viewModel::onCodeChange,
        onSampleSelected = viewModel::onSampleSelected,
        onRun = viewModel::run,
        onStop = viewModel::stop,
        onInputChange = viewModel::onInputChange,
        onSubmitInput = viewModel::submitInput,
    )
}

@Composable
private fun ConsoleContent(
    state: ConsoleUiState,
    onCodeChange: (String) -> Unit,
    onSampleSelected: (Sample) -> Unit,
    onRun: () -> Unit,
    onStop: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmitInput: () -> Unit,
) {
    // Шрифт для кода: моноширинный, все буквы одной ширины. Свой шрифт подключим на этапе 6.
    val codeStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
    // Клавиатура для кода: без автоисправления и заглавной буквы в начале.
    val codeKeyboard = KeyboardOptions(
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
    )

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                // Когда открыта клавиатура, экран сжимается, а не прячется под неё.
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.console_title), style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.console_samples), style = MaterialTheme.typography.bodyMedium)
                Sample.entries.forEach { sample ->
                    TextButton(onClick = { onSampleSelected(sample) }, enabled = !state.canStop) {
                        Text(stringResource(sample.label))
                    }
                }
            }

            OutlinedTextField(
                value = state.code,
                onValueChange = onCodeChange,
                label = { Text(stringResource(R.string.console_code_label)) },
                textStyle = codeStyle,
                keyboardOptions = codeKeyboard,
                enabled = !state.canStop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 220.dp),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onRun, enabled = state.canRun) {
                    Text(stringResource(R.string.console_run))
                }
                OutlinedButton(onClick = onStop, enabled = state.canStop) {
                    Text(stringResource(R.string.console_stop))
                }
                Text(statusText(state), style = MaterialTheme.typography.bodySmall)
            }

            ConsoleOutput(
                state = state,
                textStyle = codeStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            if (state.status == RunnerStatus.WaitingForInput) {
                InputRow(state.input, codeKeyboard, onInputChange, onSubmitInput)
            }
        }
    }
}

@Composable
private fun statusText(state: ConsoleUiState): String = when (state.status) {
    RunnerStatus.Starting -> stringResource(R.string.status_starting)
    RunnerStatus.Ready -> stringResource(R.string.status_ready, state.pythonVersion.orEmpty())
    RunnerStatus.Running -> stringResource(R.string.status_running)
    RunnerStatus.WaitingForInput -> stringResource(R.string.status_waiting_input)
    RunnerStatus.Failed -> stringResource(R.string.status_failed, state.startError.orEmpty())
}

@Composable
private fun ConsoleOutput(
    state: ConsoleUiState,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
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
                state.error?.let { error -> item { ErrorCard(error) } }
            }
        }
    }
}

@Composable
private fun ErrorCard(error: PythonError) {
    val explanation = remember(error) { ErrorExplainer.explain(error) }
    val codeFont = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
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
    }
}

@Composable
private fun InputRow(
    input: String,
    keyboard: KeyboardOptions,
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
            keyboardOptions = keyboard.copy(imeAction = ImeAction.Send),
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

// Превью: Android Studio рисует экран прямо в редакторе, без запуска на телефоне.
@Preview(showBackground = true)
@Composable
private fun ConsoleContentPreview() {
    HandCodeTheme {
        ConsoleContent(
            state = ConsoleUiState(
                code = Sample.Error.code,
                status = RunnerStatus.Ready,
                pythonVersion = "3.11",
                error = PythonError(
                    kind = "NameError",
                    message = "name 'nmae' is not defined",
                    line = 2,
                    lineText = "print(\"Привет,\", nmae)",
                    name = "nmae",
                    suggestion = "name",
                ),
            ),
            onCodeChange = {},
            onSampleSelected = {},
            onRun = {},
            onStop = {},
            onInputChange = {},
            onSubmitInput = {},
        )
    }
}
