// Общий файл сборки всего проекта. Здесь плагины только объявляются (apply false),
// а включаются в модуле app: так версия каждого плагина задана в одном месте.
plugins {
    alias(libs.plugins.android.application) apply false
    // Плагин Compose заодно задаёт версию Kotlin для всего проекта: Gradle подстраивает под неё Kotlin внутри AGP.
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.chaquopy) apply false
}
