package am.samsoft.handcode.ui.about

/**
 * Программа или шрифт, которые входят в HandCode, и их лицензия.
 * [file] — текст лицензии в app/src/main/assets/licenses.
 */
data class Component(val name: String, val license: String, val file: String)

/**
 * Всё чужое, что попадает в приложение, и само приложение первым.
 * Добавили библиотеку в app/build.gradle.kts — добавьте её и сюда, вместе с текстом лицензии.
 */
val OpenSourceComponents = listOf(
    Component("HandCode", "GNU GPL 3.0", "gpl-3.0.txt"),
    Component("Курс «Python с нуля»", "CC BY-SA 4.0", "course-cc-by-sa-4.0.txt"),
    Component("Python 3.11", "PSF License", "python.txt"),
    Component("Chaquopy", "MIT", "chaquopy.txt"),
    Component("Montserrat", "SIL Open Font License 1.1", "montserrat-ofl.txt"),
    Component("JetBrains Mono", "SIL Open Font License 1.1", "jetbrains-mono-ofl.txt"),
    Component("Android Jetpack (AndroidX, Compose)", "Apache 2.0", "apache-2.0.txt"),
    Component("Kotlin, kotlinx.coroutines", "Apache 2.0", "apache-2.0.txt"),
    Component("Material Icons", "Apache 2.0", "apache-2.0.txt"),
    Component("SnakeYAML Engine", "Apache 2.0", "apache-2.0.txt"),
    Component("commonmark-java", "BSD 2-Clause", "commonmark-bsd.txt"),
    // Библиотеки, которые Chaquopy собирает вместе с Python.
    Component("OpenSSL", "Apache 2.0", "apache-2.0.txt"),
    Component("SQLite", "Public domain", "sqlite.txt"),
    Component("bzip2", "bzip2 License", "bzip2.txt"),
    Component("XZ Utils (liblzma)", "Public domain", "xz.txt"),
)
