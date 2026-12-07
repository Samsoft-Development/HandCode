package am.samsoft.handcode.ui.sandbox

import am.samsoft.handcode.R
import am.samsoft.handcode.editor.CodeEditor
import am.samsoft.handcode.editor.SymbolBar
import am.samsoft.handcode.editor.insertAtCursor
import am.samsoft.handcode.ui.console.ConsolePanel
import am.samsoft.handcode.ui.console.ConsoleState
import am.samsoft.handcode.ui.console.consoleStatusText
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Песочница: свободный редактор, консоль и список своих программ. */
@Composable
fun SandboxScreen(viewModel: SandboxViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val console by viewModel.console.state.collectAsStateWithLifecycle()

    // Приложение свернули — сохраняем сразу: Android может закрыть его в фоне.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNow() }
    // Системная кнопка «Назад» из консоли и списка программ возвращает к коду.
    BackHandler(enabled = state.mode != SandboxMode.Editor) { viewModel.backToEditor() }

    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                // Отступы от системных панелей и от клавиатуры: строка символов
                // и поле ввода всегда остаются над клавиатурой.
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            when (state.mode) {
                SandboxMode.Editor -> EditorPane(
                    editor = viewModel.editor,
                    state = state,
                    onShowFiles = viewModel::showFiles,
                    onRun = viewModel::run,
                )
                SandboxMode.Console -> ConsolePane(
                    fileName = state.fileName,
                    console = console,
                    onBack = viewModel::backToEditor,
                    onStop = viewModel.console::stop,
                    onRunAgain = viewModel::run,
                    onInputChange = viewModel.console::onInputChange,
                    onSubmitInput = viewModel.console::submitInput,
                    onGoToLine = viewModel::goToLine,
                )
                SandboxMode.Files -> FilesPane(
                    state = state,
                    onBack = viewModel::backToEditor,
                    onOpen = viewModel::openFile,
                    onNew = viewModel::newFile,
                    onCheckName = viewModel::checkName,
                    onRename = viewModel::rename,
                    onDelete = viewModel::delete,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.EditorPane(
    editor: TextFieldState,
    state: SandboxUiState,
    onShowFiles: () -> Unit,
    onRun: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.focusRequests) {
        if (state.focusRequests > 0) focusRequester.requestFocus()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onShowFiles, modifier = Modifier.weight(1f)) {
            Icon(painterResource(R.drawable.ic_folder), contentDescription = stringResource(R.string.action_files))
            Spacer(Modifier.width(8.dp))
            Text(
                state.fileName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        IconButton(onClick = { editor.undoState.undo() }, enabled = editor.undoState.canUndo) {
            Icon(painterResource(R.drawable.ic_undo), contentDescription = stringResource(R.string.action_undo))
        }
        IconButton(onClick = { editor.undoState.redo() }, enabled = editor.undoState.canRedo) {
            Icon(painterResource(R.drawable.ic_redo), contentDescription = stringResource(R.string.action_redo))
        }
        Button(onClick = onRun) {
            Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.action_run))
        }
    }
    if (state.saveFailed) {
        Text(
            stringResource(R.string.sandbox_save_failed),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
    }
    HorizontalDivider()
    // Редактор занимает всё место между верхней строкой и строкой символов.
    CodeEditor(editor, Modifier.fillMaxWidth().weight(1f), focusRequester)
    SymbolBar(onInsert = { editor.insertAtCursor(it) })
}

@Composable
private fun ColumnScope.ConsolePane(
    fileName: String,
    console: ConsoleState,
    onBack: () -> Unit,
    onStop: () -> Unit,
    onRunAgain: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onGoToLine: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_back_to_code))
        }
        Text(
            fileName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (console.canStop) {
            OutlinedButton(onClick = onStop) {
                Icon(painterResource(R.drawable.ic_stop), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_stop))
            }
        } else {
            Button(onClick = onRunAgain, enabled = console.canRun) {
                Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_run_again))
            }
        }
    }
    Text(
        consoleStatusText(console),
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    ConsolePanel(
        state = console,
        onInputChange = onInputChange,
        onSubmitInput = onSubmitInput,
        onGoToLine = onGoToLine,
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(8.dp),
    )
}
