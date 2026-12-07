package am.samsoft.handcode.course

/** Весь курс: модули по порядку. */
data class Course(val modules: List<CourseModule>) {

    /** Все уроки курса подряд, от первого модуля к последнему. */
    val lessons: List<Lesson> = modules.flatMap { it.lessons }

    fun module(id: String): CourseModule? = modules.find { it.id == id }

    fun lesson(key: String): Lesson? = lessons.find { it.key == key }

    fun task(key: String): Task? = lessons.firstNotNullOfOrNull { lesson -> lesson.tasks.find { it.key == key } }

    /** Урок, который идёт после [lesson], или null, если это последний урок курса. */
    fun nextLesson(lesson: Lesson): Lesson? = lessons.getOrNull(lessons.indexOf(lesson) + 1)
}

/**
 * Модуль курса. [number] — номер на экране: модули считаем с нуля,
 * как в плане курса («Модуль 0. Знакомство»).
 */
data class CourseModule(
    val id: String,
    val number: Int,
    val title: String,
    val lessons: List<Lesson>,
)

/**
 * Урок: теория в Markdown ([body]) и задачи.
 * [key] — «модуль/урок», например "intro/hello": по нему хранится прогресс,
 * поэтому id модулей и уроков после выпуска не меняют.
 */
data class Lesson(
    val moduleId: String,
    val id: String,
    /** Номер урока внутри модуля, с единицы. */
    val number: Int,
    val title: String,
    val body: String,
    val tasks: List<Task>,
) {
    val key: String get() = "$moduleId/$id"
}

/** Задача урока: условие, заготовка кода, тесты, подсказки и решение. */
data class Task(
    val lessonKey: String,
    val id: String,
    /** Номер задачи внутри урока, с единицы. */
    val number: Int,
    val title: String,
    /** Условие в Markdown. */
    val text: String,
    /** Код, который уже стоит в редакторе, когда задачу открывают впервые. */
    val starter: String,
    val tests: List<TaskTest>,
    val hints: List<String>,
    val solution: String,
    /** Заведомо неверные решения. Ученик их не видит: автотест курса проверяет, что они не проходят. */
    val wrong: List<String> = emptyList(),
) {
    val key: String get() = "$lessonKey/$id"
}

/**
 * Один тест задачи. Программа получает [input] (строки для input()) и должна:
 * - вывести ровно [output], если он задан;
 * - пройти проверку [check] — код на Python с assert, который выполняется после программы
 *   и видит её переменные и функции, а в переменной _output — всё, что она вывела.
 * Должно быть задано хотя бы одно из двух.
 *
 * [setup] выполняется перед программой и готовит тест: например, чтобы «случайное» число
 * было известно заранее, — random.randint = lambda a, b: 7. Переменные из [setup] программа
 * не видит, а модуль random после теста возвращается в исходное состояние.
 */
data class TaskTest(
    val input: String = "",
    val output: String? = null,
    val check: String? = null,
    val setup: String? = null,
)
