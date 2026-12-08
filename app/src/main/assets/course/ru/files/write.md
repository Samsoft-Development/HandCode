---
title: Запись в файл
tasks:
  - id: shopping
    title: Покупки в файл
    text: |
      Программа спрашивает покупки по одной, пока не введут пустую строку. Запишите их в файл `покупки.txt` — каждую на своей строке — и выведите `Записано покупок: 3`.
    tests:
      - input: "молоко\nхлеб\nсыр\n\n"
        output: "Записано покупок: 3"
        check: |
          import os
          assert os.path.exists("покупки.txt"), "Файл покупки.txt не создан"
          with open("покупки.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["молоко", "хлеб", "сыр"], f"В файле должны быть строки ['молоко', 'хлеб', 'сыр'], а там {lines}"
      - input: "чай\n\n"
        output: "Записано покупок: 1"
        check: |
          import os
          assert os.path.exists("покупки.txt"), "Файл покупки.txt не создан"
          with open("покупки.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["чай"], f"В файле должна быть строка 'чай', а там {lines}"
    hints:
      - 'Сначала соберите покупки в список, как в проекте «Список покупок».'
      - 'Потом откройте файл один раз: `with open("покупки.txt", "w", encoding="utf-8") as file:` — и в цикле пишите каждую покупку: `file.write(item + "\n")`.'
    solution: |
      items = []
      while True:
          item = input("Покупка: ")
          if item == "":
              break
          items.append(item)
      with open("покупки.txt", "w", encoding="utf-8") as file:
          for item in items:
              file.write(item + "\n")
      print(f"Записано покупок: {len(items)}")
    wrong:
      - |
        items = []
        while True:
            item = input("Покупка: ")
            if item == "":
                break
            items.append(item)
        with open("покупки.txt", "w", encoding="utf-8") as file:
            for item in items:
                file.write(item)
        print(f"Записано покупок: {len(items)}")
      - |
        count = 0
        while True:
            item = input("Покупка: ")
            if item == "":
                break
            with open("покупки.txt", "w", encoding="utf-8") as file:
                file.write(item + "\n")
            count += 1
        print(f"Записано покупок: {count}")
  - id: log
    title: Журнал входов
    text: |
      Программа спрашивает имя и **дописывает** в конец файла `журнал.txt` строку `Вход: Аня`, а на экран выводит `Записано`.

      Если файл уже есть, старые строки должны остаться. Если файла нет, он создаётся.
    tests:
      - input: "Аня"
        setup: |
          with open("журнал.txt", "w", encoding="utf-8") as file:
              file.write("Вход: Гоша\n")
        output: "Записано"
        check: |
          with open("журнал.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["Вход: Гоша", "Вход: Аня"], f"В журнале должны быть строки ['Вход: Гоша', 'Вход: Аня'], а там {lines}. Старые строки нужно сохранить: режим \"a\""
      - input: "Борис"
        output: "Записано"
        check: |
          with open("журнал.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["Вход: Борис"], f"В журнале должна быть строка 'Вход: Борис', а там {lines}"
    hints:
      - 'Дописывать в конец файла — режим `"a"`: `open("журнал.txt", "a", encoding="utf-8")`.'
      - 'Не забудьте перевод строки в конце: `file.write(f"Вход: {name}\n")`.'
    solution: |
      name = input("Имя: ")
      with open("журнал.txt", "a", encoding="utf-8") as file:
          file.write(f"Вход: {name}\n")
      print("Записано")
    wrong:
      - |
        name = input("Имя: ")
        with open("журнал.txt", "w", encoding="utf-8") as file:
            file.write(f"Вход: {name}\n")
        print("Записано")
      - |
        name = input("Имя: ")
        with open("журнал.txt", "a", encoding="utf-8") as file:
            file.write(name + "\n")
        print("Записано")
---

Всё, что программа хранит в переменных, исчезает, когда она заканчивается. Чтобы данные остались — список дел, рекорд в игре, дневник, — их записывают в **файл**.

## Открыть и записать

Файл открывает функция `open`. Ей говорят имя файла, режим и кодировку:

```python
with open("привет.txt", "w", encoding="utf-8") as file:
    file.write("Привет, файл!\n")
    file.write("Вторая строка\n")
print("Готово")
```

- `"привет.txt"` — имя файла. Если файла нет, он появится.
- `"w"` — режим записи (от английского write). **Внимание:** если файл уже был, его старое содержимое сотрётся.
- `encoding="utf-8"` — кодировка: так русские буквы прочитаются правильно на любом компьютере.
- `with ... as file:` — открытый файл попадает в переменную `file`. Когда блок `with` закончится, файл закроется сам, и всё записанное сохранится.

`write` не добавляет перевод строки сам — пишите `"\n"` в конце.

## Где лежит файл

В HandCode файлы программ лежат в «Песочнице». Запустите пример выше, а потом откройте «Песочницу» → «Мои файлы»: там появится `привет.txt`. Его можно открыть и прочитать.

На компьютере файл появится в той же папке, где лежит программа.

## print в файл

Писать в файл умеет и знакомый `print` — с параметром `file`. Он сам ставит перевод строки и пробелы между значениями:

```python
marks = {"Аня": 5, "Борис": 4}
with open("оценки.txt", "w", encoding="utf-8") as file:
    for name, mark in marks.items():
        print(name, mark, file=file)
print("Оценки записаны")
```

## Дописать в конец

Режим `"a"` (от append — «добавить») не стирает файл, а дописывает в конец:

```python
with open("список.txt", "w", encoding="utf-8") as file:
    file.write("хлеб\n")
with open("список.txt", "a", encoding="utf-8") as file:
    file.write("молоко\n")
with open("список.txt", encoding="utf-8") as file:
    print(file.read())
```

Последние строки читают файл — об этом подробно в следующем уроке. В файле две покупки: `"a"` сохранил первую.

> Режим `"w"` стирает старое, `"a"` — дописывает. Перепутать их — частая ошибка: был дневник на сто записей, а осталась одна.

**Справочник:** [чтение и запись файлов](docs:tutorial/inputoutput.html#reading-and-writing-files) и [функция open](docs:library/functions.html#open).
