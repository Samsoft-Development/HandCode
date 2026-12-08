# HandCode

A free Android app that teaches programming right on your phone, with no internet needed: lessons, exercises with automatic checking, and a real Python interpreter inside.

**Status:** version 0.1, the first public release. Stages 1–6 of 9 are done.

- Python 3.11 runs inside the app.
- Sandbox: a custom code editor with syntax highlighting, line numbers, auto-indent, a symbol bar above the keyboard, and undo/redo. Programs are saved automatically and can be created, renamed and deleted. A program can answer `input()`, can be stopped with the Stop button, and errors are explained in plain language, with a jump to the line that caused them.
- Lessons: a home screen to continue the course, modules, lessons with runnable examples, and exercises with automatic checking, hints and a solution (it unlocks after three failed checks). Lessons open in order; progress and solution drafts are stored only on the phone.
- The course "Python from scratch": 13 modules, from the first program to your own text quest, with 66 lessons and 129 exercises. Each module ends with a small project.
- Reference: the official Python 3.11 documentation inside the app, with search, no internet needed. Lessons link to the right pages. Parts that the official Russian translation covers are in Russian, the rest is in English.
- Settings: light or dark theme (or the same as the phone) and the code font size. The About screen lists the licenses of everything inside the app.

The app and the course are in Russian for now. English and Armenian are planned for version 1.1.

## Install

HandCode needs Android 7.0 or newer.

- Download the APK from [GitHub Releases](https://github.com/Samsoft-Development/HandCode/releases) or from [samsoft.am](https://samsoft.am).
- To get updates automatically, install [Obtainium](https://github.com/ImranR98/Obtainium) and add `https://github.com/Samsoft-Development/HandCode` to it.

HandCode is not on Google Play. An F-Droid release is planned for version 1.0.

Every APK is signed by SamSoft Development. To make sure a downloaded APK is genuine, compare the SHA-256 fingerprint of its signing certificate with this one (for example, with the [AppVerifier](https://github.com/soupslurpr/AppVerifier) app or `apksigner verify --print-certs`):

```
30:6E:82:06:79:9F:34:68:D8:94:86:79:D0:89:5C:14:2B:1B:D9:EC:A8:F4:60:01:B1:9F:7B:99:E7:B0:47:8A
```

## How it is made

The app's code is written with the help of the AI assistant Claude. SamSoft Development sets the tasks, reviews and tests the result, and is responsible for it.

## Principles

"For the people, not for corporations."

- Free: no ads, no purchases, no subscriptions, no accounts.
- No data collection. The app has no internet permission and works fully offline.
- Open source.

## Building

You need Android Studio; it already includes the JDK and the Android SDK.

1. Open the project folder in Android Studio and wait for the Gradle sync to finish.
2. Pick an emulator or a connected phone and press Run.

From the command line, in the project folder:

```
gradlew assembleDebug
```

The APK appears in `app/build/outputs/apk/debug/`.

Checks without a phone (tests on your computer):

```
gradlew test
```

Course autotest on an emulator or a phone (it runs on the same Python 3.11 as the app):

```
gradlew connectedDebugAndroidTest
```

For every exercise it checks that the reference solution passes all tests, while the starter code and the known-wrong solutions don't. It also runs every example from the lessons.

The build verifies that the app has no internet permission: if it ever appears (for example, added by a library), the build stops with an error.

### Release build

```
gradlew assembleRelease
```

The release build is shrunk by R8 without obfuscation (rules in `app/src/main/keepRules/`). Without a signing key it produces an unsigned APK in `app/build/outputs/apk/release/`. To sign it, put a `keystore.properties` file into the project folder (it is listed in `.gitignore` and must never be committed):

```
storeFile=C:/Users/name/keys/handcode-release.jks
storePassword=...
keyAlias=handcode
keyPassword=...
```

`storeFile` is the full path to the key, written with forward slashes `/`. The file is read as UTF-8.

## Project layout

- `app/` — the app: Kotlin and Jetpack Compose code, resources.
- `app/src/main/java/.../python/` — running Python in a separate process, input and output, error explanations.
- `app/src/main/java/.../editor/` — the code editor: highlighting, auto-indent, line numbers, symbol bar.
- `app/src/main/java/.../sandbox/` — saving sandbox programs to files.
- `app/src/main/java/.../course/` — the course: reading lesson files, Markdown text, checking exercises.
- `app/src/main/java/.../progress/` — the learner's progress and the rules for unlocking lessons.
- `app/src/main/java/.../ui/` — screens: home, module, lesson, exercise, sandbox, console, and navigation between them.
- `app/src/main/assets/course/ru/` — the lessons in Russian (see below).
- `app/src/main/assets/docs/` — the built Python reference; `tools/docs/` — the script that builds it (see [tools/docs/README.md](tools/docs/README.md)).
- `app/src/main/python/` — Python code that runs and checks the learner's program.
- `app/src/test/` — unit tests; `app/src/androidTest/` — the course autotest.
- `gradle/libs.versions.toml` — versions of all libraries.
- `app/src/main/assets/licenses/` — full texts of the licenses shown in the app.
- `fastlane/metadata/android/` — the app description, changelogs and screenshots for app stores (English and Russian).
- `docs/PLAN.md` — the project plan (in Russian): concept, screens, technical decisions and work stages.

## Lesson format

`course.yaml` lists the modules and their lessons in order. Each lesson is a file `<module>/<lesson>.md`: a YAML header between `---` lines (title and exercises), followed by the lesson text in Markdown. Code in a ` ```python ` block can be run right from the lesson.

```
---
title: A program asks a question
tasks:
  - id: greet
    title: Greeting
    text: Ask for a name and say hello, for example "Hello, Anna!".
    starter: |
      name = input("What is your name? ")
    tests:
      - input: Anna                # lines for input()
        output: Hello, Anna!       # what the program must print
      - input: Python
        check: assert name == "Python", "The name must be stored in the variable name."
    hints:
      - 'Put the name into an f-string: `f"Hello, {name}!"`.'
    solution: |
      name = input("What is your name? ")
      print(f"Hello, {name}!")
    wrong:                         # known-wrong solutions: the autotest makes sure they fail
      - |
        print("Hello, Anna!")
---

Lesson text in Markdown.
```

Each test needs at least one of two fields: `output` (the output is compared line by line; trailing spaces don't matter) or `check` (code with `assert` that runs after the program and can see its variables, and the whole output as `_output`). A test can also have `setup`: code that runs before the program, for example to make a "random" number known in advance (`random.randint = lambda a, b: 7`). The program does not see the variables of `setup`, and the `random` module is restored after each test. A program gets 5 seconds per test.

In the lesson text, ` ```python error ` marks an example that is meant to fail: the autotest checks that it really stops with an error.

Hints are one line each and may use inline Markdown such as `` `print` ``.

Links to websites must use `https://`. A link like `[print](docs:library/functions.html#print)` opens the built-in reference at that page and anchor; the autotest checks that both exist.

`gradlew test` catches mistakes in the course files; `gradlew connectedDebugAndroidTest` checks the exercises and examples themselves.

## Third-party software

- [Chaquopy](https://chaquo.com/chaquopy/) — Python for Android (MIT License).
- Python 3.11 and its documentation (PSF License).
- The Russian translation of the Python documentation by the [python-docs-ru](https://github.com/python/python-docs-ru) project (CC0 1.0).
- [Sphinx](https://www.sphinx-doc.org/) — the reference pages and search (BSD 2-Clause License), with [Snowball](https://snowballstem.org/) stemming for search in Russian (BSD 3-Clause License).
- [AndroidX WebKit](https://developer.android.com/jetpack/androidx/releases/webkit) — showing the reference from the app's files (Apache License 2.0).
- Jetpack libraries by Google: Compose, Navigation 3, DataStore and others (Apache License 2.0).
- [commonmark-java](https://github.com/commonmark/commonmark-java) — Markdown parsing for lessons (BSD 2-Clause License).
- [SnakeYAML Engine](https://bitbucket.org/snakeyaml/snakeyaml-engine) — reading the lesson YAML headers (Apache License 2.0).
- [Material Icons](https://fonts.google.com/icons) by Google (Apache License 2.0).
- Fonts [Montserrat](https://github.com/JulietaUla/Montserrat) and [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono) (SIL Open Font License 1.1).
- Libraries that Chaquopy bundles with Python: OpenSSL (Apache License 2.0), SQLite (public domain), bzip2 (bzip2 License), XZ Utils (public domain).

## License

© 2026 SamSoft Development

The code is distributed under the GNU General Public License version 3 (GPL-3.0). The full license text is in [LICENSE](LICENSE).

The course texts (lessons and exercises in `app/src/main/assets/course/`, including the code examples in them) are licensed under [Creative Commons Attribution-ShareAlike 4.0](https://creativecommons.org/licenses/by-sa/4.0/) (CC BY-SA 4.0).

The fonts Montserrat and JetBrains Mono are distributed under the SIL Open Font License 1.1; the license texts are in `app/src/main/assets/licenses/`.

The Python reference in `app/src/main/assets/docs/` is the Python documentation © Python Software Foundation under the PSF License, with the Russian translation under CC0 1.0. SamSoft Development built it and changed its styling for the app.
