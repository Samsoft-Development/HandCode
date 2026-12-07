package am.samsoft.handcode.course

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.exceptions.YamlEngineException
import org.snakeyaml.engine.v2.schema.FailsafeSchema

/** Ошибка в файле курса. Сообщение — для автора уроков: что не так и где. */
class CourseFormatException(file: String, problem: String) : Exception("$file: $problem")

/**
 * Читает файлы курса:
 * - course.yaml — список модулей и их уроков по порядку;
 * - <модуль>/<урок>.md — урок: YAML-шапка между строками «---» и текст в Markdown.
 *
 * [read] отдаёт текст файла по пути относительно папки курса (в приложении — из assets,
 * в тестах — из обычных строк).
 */
class CourseLoader(private val read: (path: String) -> String) {

    fun load(): Course {
        val index = yamlMap(read(INDEX), INDEX)
        val modules = index.list("modules", INDEX).mapIndexed { number, item ->
            val where = "$INDEX, модуль ${number + 1}"
            val module = item.asMap(where)
            val id = module.id(where)
            val lessonIds = module.list("lessons", where).map { it.asText("$where, lessons") }
            CourseModule(
                id = id,
                number = number,
                title = module.text("title", where),
                lessons = lessonIds.mapIndexed { index, lessonId ->
                    checkId(lessonId, where)
                    val path = "$id/$lessonId.md"
                    parseLesson(read(path), path, id, lessonId, index + 1)
                },
            )
        }
        if (modules.isEmpty()) throw CourseFormatException(INDEX, "нет ни одного модуля")
        requireUnique(modules.map { it.id }, INDEX, "модуль")
        modules.forEach { module -> requireUnique(module.lessons.map { it.id }, INDEX, "урок в модуле ${module.id}") }
        return Course(modules)
    }

    companion object {
        const val INDEX = "course.yaml"

        /** Разбирает один урок. [file] нужен только для сообщений об ошибках. */
        fun parseLesson(source: String, file: String, moduleId: String, lessonId: String, number: Int): Lesson {
            val (header, body) = splitFrontMatter(source, file)
            val yaml = yamlMap(header, file)
            val lessonKey = "$moduleId/$lessonId"
            val tasks = yaml.optionalList("tasks", file).mapIndexed { index, item ->
                parseTask(item.asMap("$file, задача ${index + 1}"), "$file, задача ${index + 1}", lessonKey, index + 1)
            }
            requireUnique(tasks.map { it.id }, file, "задача")
            return Lesson(
                moduleId = moduleId,
                id = lessonId,
                number = number,
                title = yaml.text("title", file),
                body = body.trim('\n'),
                tasks = tasks,
            )
        }

        private fun parseTask(task: Map<*, *>, where: String, lessonKey: String, number: Int): Task {
            val tests = task.list("tests", where).mapIndexed { index, item ->
                val testWhere = "$where, тест ${index + 1}"
                val test = item.asMap(testWhere)
                TaskTest(
                    input = test.optionalText("input", testWhere).orEmpty(),
                    output = test.optionalText("output", testWhere),
                    check = test.optionalText("check", testWhere),
                    setup = test.optionalText("setup", testWhere),
                ).also {
                    if (it.output == null && it.check == null) {
                        throw CourseFormatException(testWhere, "нужно поле output или check")
                    }
                }
            }
            if (tests.isEmpty()) throw CourseFormatException(where, "нет ни одного теста")
            return Task(
                lessonKey = lessonKey,
                id = task.id(where),
                number = number,
                title = task.text("title", where),
                text = task.text("text", where).trimEnd(),
                starter = task.optionalText("starter", where).orEmpty(),
                tests = tests,
                hints = task.optionalList("hints", where).map { it.asText("$where, hints").trimEnd() },
                solution = task.text("solution", where),
                wrong = task.optionalList("wrong", where).map { it.asText("$where, wrong") },
            )
        }

        /** Делит файл урока на YAML-шапку и текст. Шапка начинается и кончается строкой «---». */
        private fun splitFrontMatter(source: String, file: String): Pair<String, String> {
            val lines = source.replace("\r\n", "\n").removePrefix("﻿").split('\n')
            if (lines.firstOrNull()?.trimEnd() != "---") {
                throw CourseFormatException(file, "файл должен начинаться со строки «---» (YAML-шапка)")
            }
            val end = lines.drop(1).indexOfFirst { it.trimEnd() == "---" }
            if (end < 0) throw CourseFormatException(file, "шапка не закрыта строкой «---»")
            val header = lines.subList(1, end + 1).joinToString("\n")
            val body = lines.subList(end + 2, lines.size).joinToString("\n")
            return header to body
        }

        private fun yamlMap(text: String, file: String): Map<*, *> {
            // Схема Failsafe: все значения читаются как текст. Иначе YAML сам превратил бы
            // «2.50» в число 2.5, а «007» в 7 — и ожидаемый вывод задачи тихо испортился бы.
            val settings = LoadSettings.builder()
                .setSchema(FailsafeSchema())
                .setAllowDuplicateKeys(false)
                .setLabel(file)
                .build()
            val value = try {
                Load(settings).loadFromString(text)
            } catch (e: YamlEngineException) {
                throw CourseFormatException(file, "ошибка в YAML: ${e.message}")
            }
            return value.asMap(file)
        }

        private fun requireUnique(ids: List<String>, file: String, what: String) {
            val repeated = ids.groupBy { it }.filter { it.value.size > 1 }.keys
            if (repeated.isNotEmpty()) {
                throw CourseFormatException(file, "$what с id «${repeated.first()}» встречается дважды")
            }
        }

        // id попадают в ключи прогресса и в пути файлов, поэтому только латиница, цифры, «-» и «_».
        private val ID = Regex("[a-z0-9][a-z0-9_-]*")

        private fun checkId(id: String, where: String): String {
            if (!ID.matches(id)) {
                throw CourseFormatException(where, "id «$id»: можно только строчные латинские буквы, цифры, «-» и «_»")
            }
            return id
        }

        private fun Map<*, *>.id(where: String): String = checkId(text("id", where), where)

        private fun Any?.asMap(where: String): Map<*, *> =
            this as? Map<*, *> ?: throw CourseFormatException(where, "ожидался набор полей «имя: значение»")

        private fun Any?.asText(where: String): String =
            this as? String ?: throw CourseFormatException(where, "ожидался текст")

        private fun Map<*, *>.text(key: String, where: String): String {
            val value = optionalText(key, where) ?: throw CourseFormatException(where, "нет поля $key")
            if (value.isBlank()) throw CourseFormatException(where, "поле $key пустое")
            return value
        }

        private fun Map<*, *>.optionalText(key: String, where: String): String? =
            this[key]?.asText("$where, $key")

        private fun Map<*, *>.list(key: String, where: String): List<*> =
            this[key] as? List<*> ?: throw CourseFormatException(where, "нет списка $key")

        private fun Map<*, *>.optionalList(key: String, where: String): List<*> = when (val value = this[key]) {
            null -> emptyList<Any>()
            is List<*> -> value
            else -> throw CourseFormatException(where, "$key должен быть списком")
        }
    }
}
