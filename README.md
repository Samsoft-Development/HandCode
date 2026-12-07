# HandCode

A free Android app that teaches programming right on your phone, with no internet needed: lessons, exercises with automatic checking, and a real Python interpreter inside.

**Status:** in development, upcoming version 0.1. Stages 1–4 of 9 are done.

- Python 3.11 runs inside the app.
- Sandbox: a custom code editor with syntax highlighting, line numbers, auto-indent, a symbol bar above the keyboard, and undo/redo. Programs are saved automatically and can be created, renamed and deleted. A program can answer `input()`, can be stopped with the Stop button, and errors are explained in plain language, with a jump to the line that caused them.
- Lessons: a home screen to continue the course, modules, lessons with runnable examples, and exercises with automatic checking, hints and a solution (it unlocks after three failed checks). Lessons open in order; progress and solution drafts are stored only on the phone.
- The course currently has two sample lessons. The real modules 0–4 arrive in stage 5.

The app and the course are in Russian for now. English and Armenian are planned for version 1.1.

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

The build verifies that the app has no internet permission: if it ever appears (for example, added by a library), the build stops with an error.

## Project layout

- `app/` — the app: Kotlin and Jetpack Compose code, resources.
- `app/src/main/java/.../python/` — running Python in a separate process, input and output, error explanations.
- `app/src/main/java/.../editor/` — the code editor: highlighting, auto-indent, line numbers, symbol bar.
- `app/src/main/java/.../sandbox/` — saving sandbox programs to files.
- `app/src/main/java/.../course/` — the course: reading lesson files, Markdown text, checking exercises.
- `app/src/main/java/.../progress/` — the learner's progress and the rules for unlocking lessons.
- `app/src/main/java/.../ui/` — screens: home, module, lesson, exercise, sandbox, console, and navigation between them.
- `app/src/main/assets/course/ru/` — the lessons in Russian (see below).
- `app/src/main/python/` — Python code that runs and checks the learner's program.
- `gradle/libs.versions.toml` — versions of all libraries.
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
      - Strings are joined with +.
    solution: |
      name = input("What is your name? ")
      print("Hello, " + name + "!")
---

Lesson text in Markdown.
```

Each test needs at least one of two fields: `output` (the output is compared line by line; trailing spaces don't matter) or `check` (code with `assert` that runs after the program and can see its variables). A program gets 5 seconds per test. `gradlew test` catches mistakes in the course files.

## Third-party software

- [Chaquopy](https://chaquo.com/chaquopy/) — Python for Android (MIT License).
- Python 3.11 (PSF License).
- Jetpack libraries by Google: Compose, Navigation 3, DataStore and others (Apache License 2.0).
- [commonmark-java](https://github.com/commonmark/commonmark-java) — Markdown parsing for lessons (BSD 2-Clause License).
- [SnakeYAML Engine](https://bitbucket.org/snakeyaml/snakeyaml-engine) — reading the lesson YAML headers (Apache License 2.0).
- [Material Icons](https://fonts.google.com/icons) by Google (Apache License 2.0).

## License

© 2026 SamSoft Development

The code is distributed under the GNU General Public License version 3 (GPL-3.0). The full license text is in [LICENSE](LICENSE).
