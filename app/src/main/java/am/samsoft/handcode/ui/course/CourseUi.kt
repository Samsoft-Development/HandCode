package am.samsoft.handcode.ui.course

import am.samsoft.handcode.HandCodeApp
import am.samsoft.handcode.R
import am.samsoft.handcode.course.Course
import am.samsoft.handcode.course.CourseRepository
import am.samsoft.handcode.progress.Progress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Курс и прогресс вместе — то, что нужно почти каждому экрану. */
sealed interface CourseUi {
    data object Loading : CourseUi
    data class Failed(val message: String) : CourseUi
    data class Ready(val course: Course, val progress: Progress) : CourseUi
}

/** Курс и прогресс одним потоком: экран перерисуется, как только изменится одно из них. */
fun courseUi(app: HandCodeApp, scope: CoroutineScope): StateFlow<CourseUi> =
    combine(app.course.state, app.progress.progress) { course, progress ->
        when (course) {
            CourseRepository.State.Loading -> CourseUi.Loading
            is CourseRepository.State.Failed -> CourseUi.Failed(course.message)
            is CourseRepository.State.Loaded -> CourseUi.Ready(course.course, progress)
        }
    }.stateIn(scope, SharingStarted.Eagerly, CourseUi.Loading)

/** ViewModel для экранов, которым нужны только курс и прогресс: главная, модуль. */
class CourseViewModel(app: HandCodeApp) : ViewModel() {
    val ui: StateFlow<CourseUi> = courseUi(app, viewModelScope)
}

/** Наше приложение — оттуда экраны берут общий Python, курс и прогресс. */
@Composable
fun handCodeApp(): HandCodeApp = LocalContext.current.applicationContext as HandCodeApp

/**
 * Показывает [content], когда курс загружен. Пока он грузится — значок ожидания,
 * если не загрузился — сообщение об ошибке.
 */
@Composable
fun ColumnScope.CourseGate(ui: CourseUi, content: @Composable ColumnScope.(CourseUi.Ready) -> Unit) {
    when (ui) {
        CourseUi.Loading -> CenteredMessage(stringResource(R.string.course_loading), showSpinner = true)
        is CourseUi.Failed -> CenteredMessage(stringResource(R.string.course_failed, ui.message))
        is CourseUi.Ready -> content(ui)
    }
}

/** Сообщение посреди экрана: «Загружаю курс…», «Урок не найден» и т. п. */
@Composable
fun ColumnScope.CenteredMessage(text: String, showSpinner: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showSpinner) CircularProgressIndicator()
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
