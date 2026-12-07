package am.samsoft.handcode.progress

import am.samsoft.handcode.course.Lesson
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

// Файл с прогрессом лежит в папке приложения. Его видит только само приложение,
// а при удалении приложения он удаляется вместе с ним.
private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = "progress")

/**
 * Прогресс ученика: пройденные уроки, решённые задачи, неудачные проверки и черновики решений.
 *
 * Запись идёт в своём фоне ([scope]), а не в фоне экрана: черновик сохранится,
 * даже если экран уже закрыли.
 */
class ProgressStore(context: Context) {

    private val store = context.applicationContext.progressDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val progress: Flow<Progress> = store.data
        // Файл не прочитался (например, повреждён) — начинаем с чистого листа, а не падаем.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            Progress(
                completedLessons = prefs[COMPLETED_LESSONS].orEmpty(),
                solvedTasks = prefs[SOLVED_TASKS].orEmpty(),
                failedChecks = prefs.asMap()
                    .filterKeys { it.name.startsWith(FAILED_PREFIX) }
                    .map { (key, value) -> key.name.removePrefix(FAILED_PREFIX) to (value as? Int ?: 0) }
                    .toMap(),
            )
        }

    /** Задача решена. Если решены все задачи урока, урок тоже отмечается пройденным. */
    fun markSolved(taskKey: String, lesson: Lesson) = write { prefs ->
        val solved = prefs[SOLVED_TASKS].orEmpty() + taskKey
        prefs[SOLVED_TASKS] = solved
        if (lesson.tasks.all { it.key in solved }) {
            prefs[COMPLETED_LESSONS] = prefs[COMPLETED_LESSONS].orEmpty() + lesson.key
        }
    }

    /** Урок пройден (для урока без задач — когда его дочитали). */
    fun markLessonCompleted(lessonKey: String) = write { prefs ->
        prefs[COMPLETED_LESSONS] = prefs[COMPLETED_LESSONS].orEmpty() + lessonKey
    }

    fun addFailedCheck(taskKey: String) = write { prefs ->
        val key = intPreferencesKey(FAILED_PREFIX + taskKey)
        prefs[key] = (prefs[key] ?: 0) + 1
    }

    fun saveDraft(taskKey: String, code: String) = write { prefs ->
        prefs[stringPreferencesKey(DRAFT_PREFIX + taskKey)] = code
    }

    /** Черновик решения задачи или null, если задачу ещё не открывали. */
    suspend fun draft(taskKey: String): String? =
        store.data.catch { emit(emptyPreferences()) }.first()[stringPreferencesKey(DRAFT_PREFIX + taskKey)]

    private fun write(change: (MutablePreferences) -> Unit) {
        scope.launch {
            try {
                store.edit(change)
            } catch (_: IOException) {
                // Не удалось записать (например, нет места). Прогресс останется прежним;
                // упасть из-за этого приложение не должно.
            }
        }
    }

    private companion object {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val SOLVED_TASKS = stringSetPreferencesKey("solved_tasks")
        const val FAILED_PREFIX = "failed/"
        const val DRAFT_PREFIX = "draft/"
    }
}
