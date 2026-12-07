// Откуда Gradle берёт плагины сборки (сам плагин Android, плагин Compose).
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    // Позволяет Gradle самому найти нужную версию JDK (она указана в gradle/gradle-daemon-jvm.properties).
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
// Откуда берутся библиотеки приложения. Репозитории заданы только здесь,
// чтобы ни один модуль не подтянул библиотеку из непроверенного источника.
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HandCode"
include(":app")
