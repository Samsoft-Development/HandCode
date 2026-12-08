import com.android.build.api.artifact.SingleArtifact
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Chaquopy кладёт Python внутрь APK и даёт мост Kotlin↔Python.
    alias(libs.plugins.chaquopy)
}

// Ключ подписи релиза описан в файле keystore.properties в корне проекта. Ни этот файл,
// ни сам ключ в git не попадают (см. .gitignore): ключ хранится только у студии.
// Файла нет — релиз собирается неподписанным. Такой APK не установить, но его можно
// проверить и подписать позже. Так проект собирается у любого, кто скачал исходный код.
// Файл читаем в UTF-8: иначе путь с русскими буквами (C:/Users/Иван/...) превратится в кракозябры.
val keystoreProperties: Properties? = rootProject.file("keystore.properties")
    .takeIf { it.isFile }
    ?.let { file -> Properties().apply { file.reader(Charsets.UTF_8).use { load(it) } } }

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
        // Ниже нельзя: это минимум для Chaquopy.
        minSdk = 24
        // Версия Android, под поведение которой приложение проверено.
        targetSdk = 37
        // versionCode — счётчик выпусков (по нему Android понимает, что версия новее),
        // versionName — версия, которую видит человек.
        versionCode = 1
        versionName = "0.1"
        // Запускает тесты из app/src/androidTest на эмуляторе или телефоне.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            // Под какие процессоры собирать Python. ABI (Application Binary Interface) —
            // «язык» машинного кода процессора:
            // arm64-v8a — почти все современные телефоны;
            // armeabi-v7a — старые и дешёвые 32-битные телефоны (ради них выбран Python 3.11);
            // x86_64 — эмулятор на компьютере.
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    signingConfigs {
        if (keystoreProperties != null) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            // R8 убирает из релизной сборки код, который не используется.
            // Свои правила для R8 лежат в src/main/keepRules.
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        // Класс BuildConfig с номером версии: его показывает экран «О приложении».
        buildConfig = true
    }
    androidResources {
        // По умолчанию Android не кладёт в APK папки assets, имена которых начинаются с «_».
        // А у справочника (собран Sphinx) стили, поиск и картинки лежат как раз в _static и _images.
        // Поэтому правила те же, что по умолчанию, но без «<dir>_*».
        ignoreAssetsPatterns.clear()
        ignoreAssetsPatterns += listOf(
            "!.svn", "!.git", "!.ds_store", "!*.scc", ".*", "!CVS", "!thumbs.db", "!picasa.ini", "!*~",
        )
    }
    dependenciesInfo {
        // Не вкладывать в APK зашифрованный список библиотек. Он нужен только Google Play,
        // а F-Droid требует, чтобы в APK не было ничего, что нельзя прочитать и проверить.
        includeInApk = false
        includeInBundle = false
    }
}

chaquopy {
    defaultConfig {
        // Python 3.11 — последняя версия, которую Chaquopy собирает и для 32-битных телефонов.
        version = "3.11"
        pyc {
            // Наши .py-файлы не компилируем в .pyc при сборке: для этого на компьютере
            // нужен Python ровно той же версии (3.11). Файлов мало, телефон скомпилирует их сам.
            src = false
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // ViewModel: хранит состояние экрана так, что оно переживает поворот телефона.
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Переходы между экранами; у каждого экрана в стеке свой ViewModel.
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    // Прогресс ученика: что пройдено, черновики решений.
    implementation(libs.androidx.datastore.preferences)
    // Уроки: Markdown-текст и YAML-шапка с задачами.
    implementation(libs.commonmark)
    implementation(libs.snakeyaml.engine)
    // Справочник: страницы документации Python во встроенном окне браузера, без интернета.
    implementation(libs.androidx.webkit)
    // Только для тестов: в готовое приложение JUnit не попадает.
    testImplementation(libs.junit)
    // Только для тестов на эмуляторе (автотест курса): в готовое приложение не попадают.
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    // Только для отладочной сборки: нужно, чтобы Android Studio показывала превью экранов.
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Правило студии: у приложения нет разрешения на интернет. Эта задача читает итоговый
// манифест (уже слитый с манифестами всех библиотек) и останавливает сборку,
// если запрещённое разрешение всё же туда попало.
abstract class CheckForbiddenPermissionsTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val forbiddenPermissions: ListProperty<String>

    // Файл-отметка «проверено»: благодаря ему Gradle не повторяет проверку, если манифест не менялся.
    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        // Разбираем XML и смотрим только на элементы <uses-permission>: простой поиск по тексту
        // сработал бы и на упоминание разрешения в комментарии.
        val factory = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val manifest = factory.newDocumentBuilder().parse(mergedManifest.get().asFile)
        val requested = listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            val elements = manifest.getElementsByTagName(tag)
            (0 until elements.length).map { index ->
                (elements.item(index) as org.w3c.dom.Element).getAttributeNS(ANDROID_NAMESPACE, "name")
            }
        }
        val found = forbiddenPermissions.get().filter { it in requested }
        if (found.isNotEmpty()) {
            throw GradleException(
                "В итоговом манифесте есть запрещённые разрешения: ${found.joinToString()}. " +
                    "Уберите их в app/src/main/AndroidManifest.xml через tools:node=\"remove\"."
            )
        }
        report.get().asFile.writeText("Запрещённых разрешений нет.\n")
    }

    private companion object {
        const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
    }
}

androidComponents {
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar { it.uppercase() }
        val checkPermissions = tasks.register<CheckForbiddenPermissionsTask>("check${variantName}Permissions") {
            mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
            forbiddenPermissions.set(listOf("android.permission.INTERNET"))
            report.set(layout.buildDirectory.file("reports/permissions/${variant.name}.txt"))
        }
        // Проверка входит в каждую сборку APK и в общую проверку проекта (gradlew check).
        tasks.matching { it.name == "assemble$variantName" || it.name == "check" }
            .configureEach { dependsOn(checkPermissions) }
    }
}
