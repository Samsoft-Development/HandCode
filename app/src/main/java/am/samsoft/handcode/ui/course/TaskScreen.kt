package am.samsoft.handcode.ui.course

import am.samsoft.handcode.R
import am.samsoft.handcode.docs.Docs
import am.samsoft.handcode.ui.docs.LocalOpenDocs
import am.samsoft.handcode.course.CheckReport
import am.samsoft.handcode.course.Course
import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.course.Markdown
import am.samsoft.handcode.course.MarkdownBlock
import am.samsoft.handcode.course.OutputMismatch
import am.samsoft.handcode.course.Task
import am.samsoft.handcode.course.TaskChecker
import am.samsoft.handcode.course.TestResult
import am.samsoft.handcode.editor.CodeEditor
import am.samsoft.handcode.editor.SymbolBar
import am.samsoft.handcode.editor.insertAtCursor
import am.samsoft.handcode.progress.CourseRules
import am.samsoft.handcode.progress.Progress
import am.samsoft.handcode.ui.Navigator
import am.samsoft.handcode.ui.Route
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import am.samsoft.handcode.ui.console.ConsolePane
import am.samsoft.handcode.ui.console.PythonErrorCard
import am.samsoft.handcode.ui.theme.codeTextStyle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран задачи: условие, редактор, свой запуск и проверка решения. */
@Composable
fun TaskScreen(taskKey: String, navigator: Navigator) {
    val app = handCodeApp()
    val viewModel = viewModel { TaskViewModel(app, taskKey) }
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val console by viewModel.console.state.collectAsStateWithLifecycle()

    // Приложение свернули — сохраняем черновик сразу: Android может закрыть его в фоне.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.saveNow() }
    // Системная кнопка «Назад» из консоли и результата возвращает к коду.
    BackHandler(enabled = state.mode != TaskMode.Editor) { viewModel.backToEditor() }

    Screen {
        CourseGate(ui) { ready ->
            val task = ready.course.task(taskKey)
            val lesson = task?.let { ready.course.lesson(it.lessonKey) }
            if (task == null || lesson == null) {
                TopBar(title = "", onBack = navigator::back)
                CenteredMessage(stringResource(R.string.course_missing))
                return@CourseGate
            }
            val title = stringResource(R.string.task_title, task.number, task.title)
            val canShowSolution = CourseRules.canShowSolution(ready.progress, task.key)
            when (state.mode) {
                TaskMode.Editor -> EditorPane(
                    title = title,
                    task = task,
                    state = state,
                    editor = viewModel.editor,
                    canShowSolution = canShowSolution,
                    onBack = navigator::back,
                    onRun = viewModel::run,
                    onCheck = { viewModel.check(task, lesson) },
                    onToggleStatement = viewModel::toggleStatement,
                    onShowHint = { viewModel.showNextHint(task) },
                    onShowSolution = { viewModel.showSolution(true) },
                    onEditorFocused = viewModel::onEditorFocused,
                )
                TaskMode.Console -> ConsolePane(
                    title = title,
                    backLabel = stringResource(R.string.action_back_to_code),
                    console = console,
                    onBack = viewModel::backToEditor,
                    onStop = viewModel.console::stop,
                    onRunAgain = viewModel::run,
                    onInputChange = viewModel.console::onInputChange,
                    onSubmitInput = viewModel.console::submitInput,
                    onGoToLine = viewModel::goToLine,
                )
                TaskMode.Result -> ResultPane(
                    title = title,
                    task = task,
                    lesson = lesson,
                    course = ready.course,
                    progress = ready.progress,
                    check = state.check,
                    hintsShown = state.hintsShown,
                    canShowSolution = canShowSolution,
                    onBackToCode = viewModel::backToEditor,
                    onGoToLine = viewModel::goToLine,
                    onShowHint = { viewModel.showNextHint(task) },
                    onShowSolution = { viewModel.showSolution(true) },
                    // Следующая задача заменяет эту: «Назад» из неё ведёт к уроку.
                    onNextTask = { navigator.replaceTop(Route.Task(it.key)) },
                    onNextLesson = navigator::openLesson,
                    onBackToLesson = navigator::back,
                )
            }
            if (state.solutionShown) {
                SolutionDialog(
                    solution = task.solution,
                    onInsert = { viewModel.insertSolution(task.solution) },
                    onDismiss = { viewModel.showSolution(false) },
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.EditorPane(
    title: String,
    task: Task,
    state: TaskUiState,
    editor: TextFieldState,
    canShowSolution: Boolean,
    onBack: () -> Unit,
    onRun: () -> Unit,
    onCheck: () -> Unit,
    onToggleStatement: () -> Unit,
    onShowHint: () -> Unit,
    onShowSolution: () -> Unit,
    onEditorFocused: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.focusEditor, state.loaded) {
        if (state.focusEditor && state.loaded) {
            focusRequester.requestFocus()
            onEditorFocused()
        }
    }
    TopBar(title = title, onBack = onBack) {
        IconButton(onClick = onRun, enabled = state.loaded) {
            Icon(painterResource(R.drawable.ic_play), contentDescription = stringResource(R.string.action_run))
        }
        Button(onClick = onCheck, enabled = state.loaded, modifier = Modifier.padding(end = 4.dp)) {
            Text(stringResource(R.string.action_check))
        }
    }
    StatementPanel(
        task = task,
        expanded = state.statementExpanded,
        hintsShown = state.hintsShown,
        canShowSolution = canShowSolution,
        editor = editor,
        onToggle = onToggleStatement,
        onShowHint = onShowHint,
        onShowSolution = onShowSolution,
    )
    HorizontalDivider()
    if (state.loaded) {
        // Редактор занимает всё место между условием и строкой символов.
        CodeEditor(editor, Modifier.fillMaxWidth().weight(1f), focusRequester)
        SymbolBar(onInsert = { editor.insertAtCursor(it) })
    } else {
        Spacer(Modifier.weight(1f))
    }
}

/**
 * Условие задачи над редактором. Его можно свернуть. Пока открыта клавиатура, условие
 * само сворачивается, чтобы редактору хватило места; заглянуть в него можно тем же заголовком.
 */
@Composable
private fun StatementPanel(
    task: Task,
    expanded: Boolean,
    hintsShown: Int,
    canShowSolution: Boolean,
    editor: TextFieldState,
    onToggle: () -> Unit,
    onShowHint: () -> Unit,
    onShowSolution: () -> Unit,
) {
    val imeVisible = WindowInsets.isImeVisible
    var peek by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible) { if (!imeVisible) peek = false }
    val open = if (imeVisible) peek else expanded

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = { if (imeVisible) peek = !peek else onToggle() }) {
            Text(stringResource(R.string.task_statement))
            Spacer(Modifier.width(4.dp))
            Icon(
                painterResource(if (open) R.drawable.ic_expand_less else R.drawable.ic_expand_more),
                contentDescription = null,
            )
        }
        Spacer(Modifier.weight(1f))
        val openDocs = LocalOpenDocs.current
        IconButton(onClick = { openDocs(Docs.INDEX) }) {
            Icon(painterResource(R.drawable.ic_book), contentDescription = stringResource(R.string.action_open_docs))
        }
        IconButton(onClick = { editor.undoState.undo() }, enabled = editor.undoState.canUndo) {
            Icon(painterResource(R.drawable.ic_undo), contentDescription = stringResource(R.string.action_undo))
        }
        IconButton(onClick = { editor.undoState.redo() }, enabled = editor.undoState.canRedo) {
            Icon(painterResource(R.drawable.ic_redo), contentDescription = stringResource(R.string.action_redo))
        }
    }
    if (!open) return
    val blocks = remember(task.text) { Markdown.parse(task.text) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = if (imeVisible) 100.dp else 260.dp)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        blocks.forEach { MarkdownBlockView(it, onRunCode = null) }
        Hints(task, hintsShown)
        HelpButtons(
            hintsLeft = hintsShown < task.hints.size,
            canShowSolution = canShowSolution,
            onShowHint = onShowHint,
            onShowSolution = onShowSolution,
        )
    }
}

/** Открытые подсказки. */
@Composable
private fun Hints(task: Task, shown: Int) {
    task.hints.take(shown).forEachIndexed { index, hint ->
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(12.dp)) {
                Icon(
                    painterResource(R.drawable.ic_lightbulb),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                // В подсказке можно выделить код: `print`.
                val label = stringResource(R.string.task_hint, index + 1)
                val body = styled(remember(hint) { Markdown.parseInline(hint) })
                Text(
                    buildAnnotatedString {
                        append(label)
                        append(' ')
                        append(body)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** «Подсказка» (пока не открыты все) и «Решение» (когда его можно открыть). */
@Composable
private fun HelpButtons(
    hintsLeft: Boolean,
    canShowSolution: Boolean,
    onShowHint: () -> Unit,
    onShowSolution: () -> Unit,
) {
    if (!hintsLeft && !canShowSolution) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (hintsLeft) {
            OutlinedButton(onClick = onShowHint) {
                Icon(painterResource(R.drawable.ic_lightbulb), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_hint))
            }
        }
        if (canShowSolution) {
            OutlinedButton(onClick = onShowSolution) {
                Icon(painterResource(R.drawable.ic_code), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_solution))
            }
        }
    }
}

@Composable
private fun ColumnScope.ResultPane(
    title: String,
    task: Task,
    lesson: Lesson,
    course: Course,
    progress: Progress,
    check: CheckState,
    hintsShown: Int,
    canShowSolution: Boolean,
    onBackToCode: () -> Unit,
    onGoToLine: (Int) -> Unit,
    onShowHint: () -> Unit,
    onShowSolution: () -> Unit,
    onNextTask: (Task) -> Unit,
    onNextLesson: (Lesson) -> Unit,
    onBackToLesson: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(onClick = onBackToCode) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_back_to_code))
        }
        Text(
            title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
    HorizontalDivider()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (check) {
            CheckState.Idle -> Unit
            is CheckState.Running -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    if (check.waitingForPython) {
                        stringResource(R.string.check_waiting_python)
                    } else {
                        stringResource(R.string.check_running, check.test + 1, check.total)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            is CheckState.Done -> if (check.report.passed) {
                PassedResult(check.report, task, lesson, course, progress, onNextTask, onNextLesson, onBackToLesson)
            } else {
                FailedResult(check.report, onGoToLine)
                Hints(task, hintsShown)
                Button(onClick = onBackToCode, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_fix_code))
                }
                HelpButtons(
                    hintsLeft = hintsShown < task.hints.size,
                    canShowSolution = canShowSolution,
                    onShowHint = onShowHint,
                    onShowSolution = onShowSolution,
                )
                if (!canShowSolution) {
                    Text(
                        stringResource(R.string.solution_locked),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PassedResult(
    report: CheckReport,
    task: Task,
    lesson: Lesson,
    course: Course,
    progress: Progress,
    onNextTask: (Task) -> Unit,
    onNextLesson: (Lesson) -> Unit,
    onBackToLesson: () -> Unit,
) {
    Icon(
        painterResource(R.drawable.ic_check_circle),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(48.dp),
    )
    Text(stringResource(R.string.check_passed), style = MaterialTheme.typography.headlineSmall)
    Text(stringResource(R.string.check_passed_text, report.total, report.total), style = MaterialTheme.typography.bodyLarge)
    // task.number считается с единицы, поэтому это индекс следующей задачи.
    val nextTask = lesson.tasks.getOrNull(task.number)
    // Эта задача могла ещё не успеть записаться в прогресс, поэтому учитываем её отдельно.
    val lessonDone = lesson.tasks.all { it.key == task.key || it.key in progress.solvedTasks }
    val nextLesson = if (lessonDone) course.nextLesson(lesson) else null
    when {
        nextTask != null -> Button(onClick = { onNextTask(nextTask) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_next_task))
        }
        nextLesson != null -> Button(onClick = { onNextLesson(nextLesson) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_next_lesson))
        }
    }
    OutlinedButton(onClick = onBackToLesson, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.action_back_to_lesson))
    }
}

@Composable
private fun FailedResult(report: CheckReport, onGoToLine: (Int) -> Unit) {
    val test = report.test ?: return
    Text(
        stringResource(R.string.check_failed, (report.failedIndex ?: 0) + 1, report.total),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.error,
    )
    if (test.input.isNotEmpty()) {
        Label(stringResource(R.string.check_input))
        CodeBox(test.input.trimEnd('\n'))
    }
    when (val result = report.result) {
        is TestResult.WrongOutput -> {
            WrongOutput(result.mismatch)
            Label(stringResource(R.string.check_all_output))
            CodeBox(result.output.trimEnd('\n'), placeholder = stringResource(R.string.check_no_output))
            if (test.input.isNotEmpty()) {
                Text(
                    stringResource(R.string.check_prompts_ignored),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        is TestResult.Crashed -> PythonErrorCard(result.error, onGoToLine)
        is TestResult.CheckFailed -> {
            Text(stringResource(R.string.check_assert_failed), style = MaterialTheme.typography.titleMedium)
            if (result.message.isNotBlank()) Text(result.message, style = MaterialTheme.typography.bodyLarge)
        }
        TestResult.TimedOut -> Text(
            stringResource(R.string.check_timeout, (TaskChecker.TIME_LIMIT_MS / 1000).toInt()),
            style = MaterialTheme.typography.bodyLarge,
        )
        TestResult.TooMuchOutput -> Text(stringResource(R.string.check_too_much_output), style = MaterialTheme.typography.bodyLarge)
        TestResult.PythonCrashed -> Text(stringResource(R.string.check_python_crashed), style = MaterialTheme.typography.bodyLarge)
        TestResult.Passed -> Unit
    }
}

/** Где вывод разошёлся с ожидаемым: какая строка и что в ней должно быть. */
@Composable
private fun WrongOutput(mismatch: OutputMismatch) {
    val emptyLine = stringResource(R.string.check_empty_line)
    Text(
        when {
            mismatch.actual == null -> stringResource(R.string.check_missing_line, mismatch.line)
            mismatch.expected == null -> stringResource(R.string.check_extra_line, mismatch.line)
            else -> stringResource(R.string.check_line_differs, mismatch.line)
        },
        style = MaterialTheme.typography.titleMedium,
    )
    mismatch.expected?.let {
        Label(stringResource(R.string.check_expected))
        CodeBox(it, placeholder = emptyLine)
    }
    mismatch.actual?.let {
        Label(stringResource(R.string.check_actual))
        CodeBox(it, placeholder = emptyLine)
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Текст программы или её вывода как есть, моноширинным шрифтом. Пустой — показываем [placeholder]. */
@Composable
private fun CodeBox(text: String, placeholder: String = "") {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val empty = text.isEmpty()
        Text(
            if (empty) placeholder else text,
            style = codeTextStyle().copy(fontStyle = if (empty) FontStyle.Italic else FontStyle.Normal),
            color = if (empty) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            softWrap = false,
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
        )
    }
}

@Composable
private fun SolutionDialog(solution: String, onInsert: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_solution)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CodeBlock(MarkdownBlock.Code(solution.trimEnd(), "python"), onRunCode = null)
                Text(stringResource(R.string.solution_insert_note), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = onInsert) { Text(stringResource(R.string.solution_insert)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        },
    )
}
