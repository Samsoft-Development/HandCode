package am.samsoft.handcode.ui.course

import am.samsoft.handcode.R
import am.samsoft.handcode.course.Lesson
import am.samsoft.handcode.progress.CourseRules
import am.samsoft.handcode.progress.LessonStatus
import am.samsoft.handcode.ui.Navigator
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Экран модуля: его уроки по порядку, с отметками «пройден», «текущий», «закрыт». */
@Composable
fun ModuleScreen(moduleId: String, navigator: Navigator) {
    val app = handCodeApp()
    val viewModel = viewModel { CourseViewModel(app) }
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    Screen {
        CourseGate(ui) { ready ->
            val module = ready.course.module(moduleId)
            if (module == null) {
                TopBar(title = "", onBack = navigator::back)
                CenteredMessage(stringResource(R.string.course_missing))
                return@CourseGate
            }
            TopBar(
                title = stringResource(R.string.module_title, module.number, module.title),
                onBack = navigator::back,
            )
            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                items(module.lessons, key = { it.key }) { lesson ->
                    LessonRow(
                        lesson = lesson,
                        status = CourseRules.lessonStatus(ready.course, ready.progress, lesson),
                        onClick = { navigator.openLesson(lesson) },
                    )
                    HorizontalDivider(Modifier.padding(start = 56.dp))
                }
            }
        }
    }
}

@Composable
private fun LessonRow(lesson: Lesson, status: LessonStatus, onClick: () -> Unit) {
    val locked = status == LessonStatus.Locked
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !locked, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            // Закрытый урок бледнее: видно, что он есть, но пока недоступен.
            .alpha(if (locked) 0.5f else 1f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(
                when (status) {
                    LessonStatus.Completed -> R.drawable.ic_check_circle
                    LessonStatus.Locked -> R.drawable.ic_lock
                    LessonStatus.Current, LessonStatus.Open -> R.drawable.ic_circle_outline
                },
            ),
            contentDescription = null,
            tint = if (status == LessonStatus.Completed || status == LessonStatus.Current) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.lesson_title, lesson.number, lesson.title),
                style = MaterialTheme.typography.titleMedium,
            )
            val label = when (status) {
                LessonStatus.Completed -> R.string.lesson_completed
                LessonStatus.Current -> R.string.lesson_current
                LessonStatus.Locked -> R.string.lesson_locked
                LessonStatus.Open -> null
            }
            if (label != null) {
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (status == LessonStatus.Current) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        if (!locked) {
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
