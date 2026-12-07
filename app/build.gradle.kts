plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    // Пакет для кода и ресурсов (класс R). Совпадает с applicationId.
    namespace = "am.samsoft.handcode"
    // Версия Android SDK, по которой компилируется код: 37.2. Её требует Compose 1.13.
    // На то, на каких телефонах запустится приложение, она не влияет (это minSdk ниже).
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        // Уникальное имя приложения на телефоне. После выпуска 0.1 его не менять:
        // иначе Android сочтёт новую версию другим приложением и не поставит её поверх старой.
        applicationId = "am.samsoft.handcode"
        // Самая старая версия Android, на которой запустится приложение: 24 — это Android 7.0.
        // Значение временное: окончательно выберем на этапе 2, вместе со способом встроить Python.
        minSdk = 24
        // Версия Android, под поведение которой приложение проверено.
        targetSdk = 37
        // versionCode — счётчик выпусков (по нему Android понимает, что версия новее),
        // versionName — версия, которую видит человек.
        versionCode = 1
        versionName = "0.1"
    }

    buildTypes {
        release {
            // Сжатие кода пока выключено: включим и проверим перед выпуском 0.1.
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Только для отладочной сборки: нужно, чтобы Android Studio показывала превью экранов.
    debugImplementation(libs.androidx.compose.ui.tooling)
}
