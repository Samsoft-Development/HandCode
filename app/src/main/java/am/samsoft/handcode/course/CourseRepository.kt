package am.samsoft.handcode.course

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Курс загружается из файлов приложения (assets/course/<язык>/) один раз, в фоне. */
class CourseRepository(context: Context) {

    sealed interface State {
        data object Loading : State
        data class Loaded(val course: Course) : State

        /** Файлы курса с ошибкой. Такого в выпуске быть не должно: это ловят тесты. */
        data class Failed(val message: String) : State
    }

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state.asStateFlow()

    init {
        val assets = context.applicationContext.assets
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            _state.value = try {
                val loader = CourseLoader { path ->
                    assets.open("$FOLDER/$path").bufferedReader().use { it.readText() }
                }
                State.Loaded(loader.load())
            } catch (e: Exception) {
                State.Failed(e.message ?: e.toString())
            }
        }
    }

    private companion object {
        // Пока курс только на русском. Выбор языка появится в версии 1.1.
        const val FOLDER = "course/ru"
    }
}
