package am.samsoft.handcode.ui.home

import am.samsoft.handcode.R
import am.samsoft.handcode.course.CourseModule
import am.samsoft.handcode.progress.CourseRules
import am.samsoft.handcode.ui.Navigator
import am.samsoft.handcode.ui.Route
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.course.CourseUi
import am.samsoft.handcode.ui.course.CourseViewModel
import am.samsoft.handcode.ui.course.handCodeApp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Главный экран: продолжить урок, модули курса и песочница. */
@Composable
fun HomeScreen(navigator: Navigator) {
    val app = handCodeApp()
    val viewModel = viewModel { CourseViewModel(app) }
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    Screen {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(Modifier.padding(vertical = 8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { navigator.open(Route.Settings) }) {
                        Icon(
                            painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.settings_title),
                        )
                    }
                }
            }
            // Песочница доступна всегда, даже если курс почему-то не загрузился.
            when (val state = ui) {
                CourseUi.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.course_loading))
                    }
                }
                is CourseUi.Failed -> item {
                    Text(
                        stringResource(R.string.course_failed, state.message),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                is CourseUi.Ready -> {
                    item { ContinueCard(state, navigator) }
                    item {
                        Text(
                            stringResource(R.string.home_course),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(state.course.modules, key = { it.id }) { module ->
                        ModuleCard(
                            module = module,
                            completed = CourseRules.completedCount(state.progress, module),
                            open = CourseRules.isOpen(state.course, state.progress, module),
                            onClick = { navigator.open(Route.Module(module.id)) },
                        )
                    }
                }
            }
            item { SandboxCard(onClick = { navigator.open(Route.Sandbox) }) }
            item { DocsCard(onClick = { navigator.open(Route.Docs()) }) }
        }
    }
}

@Composable
private fun ContinueCard(state: CourseUi.Ready, navigator: Navigator) {
    val lesson = CourseRules.currentLesson(state.course, state.progress)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lesson == null) {
                Text(stringResource(R.string.home_course_done), style = MaterialTheme.typography.titleMedium)
                return@Column
            }
            val module = state.course.module(lesson.moduleId)
            Text(
                stringResource(R.string.lesson_place, module?.number ?: 0, lesson.number),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(lesson.title, style = MaterialTheme.typography.titleLarge)
            val started = state.progress.completedLessons.isNotEmpty() || state.progress.solvedTasks.isNotEmpty()
            Button(onClick = { navigator.openLesson(lesson) }) {
                Text(stringResource(if (started) R.string.home_continue else R.string.home_start))
            }
        }
    }
}

@Composable
private fun ModuleCard(module: CourseModule, completed: Int, open: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, enabled = open, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.module_title, module.number, module.title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (open) {
                    Text(
                        stringResource(R.string.module_progress, completed, module.lessons.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LinearProgressIndicator(
                        progress = { if (module.lessons.isEmpty()) 0f else completed.toFloat() / module.lessons.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                    )
                } else {
                    Text(
                        stringResource(R.string.module_locked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                painterResource(if (open) R.drawable.ic_chevron_right else R.drawable.ic_lock),
                contentDescription = if (open) null else stringResource(R.string.lesson_locked),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SandboxCard(onClick: () -> Unit) {
    ToolCard(R.drawable.ic_code, R.string.home_sandbox, R.string.home_sandbox_text, onClick, Modifier.padding(top = 8.dp))
}

@Composable
private fun DocsCard(onClick: () -> Unit) {
    ToolCard(R.drawable.ic_book, R.string.home_docs, R.string.home_docs_text, onClick)
}

/** Карточка инструмента на главной: значок, название, пояснение и стрелка. */
@Composable
private fun ToolCard(icon: Int, title: Int, text: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
