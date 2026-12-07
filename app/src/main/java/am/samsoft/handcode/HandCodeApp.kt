package am.samsoft.handcode

import am.samsoft.handcode.course.CourseRepository
import am.samsoft.handcode.progress.ProgressStore
import am.samsoft.handcode.python.PythonHost
import am.samsoft.handcode.settings.SettingsStore
import android.app.Application

/**
 * Приложение целиком. Здесь живут вещи, которые нужны многим экранам сразу и должны
 * существовать в одном экземпляре: Python, курс и прогресс.
 *
 * Всё создаётся при первом обращении (by lazy). Это важно: процесс Python (":python")
 * тоже создаёт HandCodeApp, но ничего из этого ему не нужно.
 */
class HandCodeApp : Application() {
    val python by lazy { PythonHost(this) }
    val course by lazy { CourseRepository(this) }
    val progress by lazy { ProgressStore(this) }
    val settings by lazy { SettingsStore(this) }
}
