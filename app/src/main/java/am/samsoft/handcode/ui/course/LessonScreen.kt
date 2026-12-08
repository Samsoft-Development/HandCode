package am.samsoft.handcode.ui.course

import am.samsoft.handcode.R
import am.samsoft.handcode.course.Course
import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.course.Markdown
import am.samsoft.handcode.course.Task
import am.samsoft.handcode.progress.Progress
import am.samsoft.handcode.ui.Navigator
import am.samsoft.handcode.ui.Route
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import am.samsoft.handcode.ui.console.ConsolePane
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран урока: теория с примерами, список задач и переход к следующему уроку. */
@Composable
fun LessonScreen(lessonKey: String, navigator: Navigator) {
    val app = handCodeApp()
    val viewModel = viewModel { LessonViewModel(app, lessonKey) }
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val mode by viewModel.mode.collectAsStateWithLifecycle()
    val console by viewModel.console.state.collectAsStateWithLifecycle()
    // Место прокрутки храним здесь, чтобы после примера вернуться туда же, где читали.
    val listState = rememberLazyListState()

    // Системная кнопка «Назад» из консоли примера возвращает к тексту урока.
    BackHandler(enabled = mode == LessonMode.Example) { viewModel.backToLesson() }

    Screen {
        CourseGate(ui) { ready ->
            val lesson = ready.course.lesson(lessonKey)
            if (lesson == null) {
                TopBar(title = "", onBack = navigator::back)
                CenteredMessage(stringResource(R.string.course_missing))
                return@CourseGate
            }
            when (mode) {
                LessonMode.Reading -> {
                    val module = ready.course.module(lesson.moduleId)
                    TopBar(
                        title = stringResource(R.string.lesson_place, module?.number ?: 0, lesson.number),
                        onBack = navigator::back,
                    ) {
                        IconButton(onClick = { navigator.open(Route.Docs()) }) {
                            Icon(painterResource(R.drawable.ic_book), contentDescription = stringResource(R.string.action_open_docs))
                        }
                    }
                    LessonContent(
                        lesson = lesson,
                        course = ready.course,
                        progress = ready.progress,
                        listState = listState,
                        onRunExample = viewModel::runExample,
                        onOpenTask = { navigator.open(Route.Task(it.key)) },
                        onMarkRead = viewModel::markRead,
                        onNextLesson = navigator::openLesson,
                        onToLessons = navigator::back,
                    )
                }
                LessonMode.Example -> ConsolePane(
                    title = stringResource(R.string.example_title),
                    backLabel = stringResource(R.string.action_back_to_lesson),
                    console = console,
                    onBack = viewModel::backToLesson,
                    onStop = viewModel.console::stop,
                    onRunAgain = viewModel::runAgain,
                    onInputChange = viewModel.console::onInputChange,
                    onSubmitInput = viewModel.console::submitInput,
                    // Пример не редактируется, поэтому «Показать строку в коде» не нужна.
                    onGoToLine = null,
                )
            }
        }
    }
}

@Composable
private fun LessonContent(
    lesson: Lesson,
    course: Course,
    progress: Progress,
    listState: LazyListState,
    onRunExample: (String) -> Unit,
    onOpenTask: (Task) -> Unit,
    onMarkRead: () -> Unit,
    onNextLesson: (Lesson) -> Unit,
    onToLessons: () -> Unit,
) {
    val blocks = remember(lesson.body) { Markdown.parse(lesson.body) }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text(lesson.title, style = MaterialTheme.typography.headlineSmall) }
        items(blocks) { block -> MarkdownBlockView(block, onRunCode = onRunExample) }
        if (lesson.tasks.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.lesson_tasks),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            items(lesson.tasks, key = { it.key }) { task ->
                TaskRow(task, solved = task.key in progress.solvedTasks, onClick = { onOpenTask(task) })
            }
        }
        item {
            LessonFooter(
                completed = lesson.key in progress.completedLessons,
                hasTasks = lesson.tasks.isNotEmpty(),
                nextLesson = course.nextLesson(lesson),
                onMarkRead = onMarkRead,
                onNextLesson = onNextLesson,
                onToLessons = onToLessons,
            )
        }
    }
}

@Composable
private fun TaskRow(task: Task, solved: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(if (solved) R.drawable.ic_check_circle else R.drawable.ic_circle_outline),
                contentDescription = null,
                tint = if (solved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.task_title, task.number, task.title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (solved) {
                    Text(
                        stringResource(R.string.task_solved),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LessonFooter(
    completed: Boolean,
    hasTasks: Boolean,
    nextLesson: Lesson?,
    onMarkRead: () -> Unit,
    onNextLesson: (Lesson) -> Unit,
    onToLessons: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when {
            completed -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.lesson_done),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (nextLesson != null) {
                    Button(onClick = { onNextLesson(nextLesson) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.action_next_lesson))
                    }
                }
                OutlinedButton(onClick = onToLessons, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_to_lessons))
                }
            }
            !hasTasks -> Button(onClick = onMarkRead, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.lesson_mark_read))
            }
            else -> Text(
                stringResource(R.string.lesson_solve_tasks),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
