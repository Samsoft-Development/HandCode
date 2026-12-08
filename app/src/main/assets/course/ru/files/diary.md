---
title: Проект «Дневник»
tasks:
  - id: diary
    title: Дневник
    text: |
      Дневник хранит записи в файле `дневник.txt` — по одной на строке, — поэтому они не пропадают между запусками. Программа снова и снова спрашивает команду:

      - `запись Купил хлеб` — дописать в конец файла строку `Купил хлеб` и вывести `Записано`.
      - `показать` — вывести все записи с номерами: `1. Купил хлеб`. Если записей нет (или файла ещё нет) — `Дневник пуст`.
      - `стоп` — вывести `Пока!` и закончить.

      На любую другую команду ответьте `Не понял команду`.
    starter: |
      while True:
          command = input("> ")
    tests:
      - input: |
          показать
          запись Купил хлеб
          запись Ходил в кино
          показать
          стоп
        output: |
          Дневник пуст
          Записано
          Записано
          1. Купил хлеб
          2. Ходил в кино
          Пока!
        check: |
          with open("дневник.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["Купил хлеб", "Ходил в кино"], f"В файле дневник.txt должны быть строки ['Купил хлеб', 'Ходил в кино'], а там {lines}"
      - setup: |
          with open("дневник.txt", "w", encoding="utf-8") as file:
              file.write("Первая запись\n")
        input: |
          показать
          запись Вторая запись
          показать
          стоп
        output: |
          1. Первая запись
          Записано
          1. Первая запись
          2. Вторая запись
          Пока!
      - input: |
          привет
          запись
          стоп
        output: |
          Не понял команду
          Не понял команду
          Пока!
    hints:
      - 'Запись: `command.startswith("запись ")`, а текст — всё после этих семи символов: `command[7:]`. Дописывайте в режиме `"a"`.'
      - 'Показ: прочитайте строки файла — `file.read().splitlines()`. Чтение поставьте в `try`, а в `except FileNotFoundError:` считайте, что записей нет: `entries = []`.'
      - 'Номер записи — копилка: `number += 1` перед каждой строкой.'
    solution: |
      while True:
          command = input("> ")
          if command == "стоп":
              print("Пока!")
              break
          elif command == "показать":
              try:
                  with open("дневник.txt", encoding="utf-8") as file:
                      entries = file.read().splitlines()
              except FileNotFoundError:
                  entries = []
              if len(entries) == 0:
                  print("Дневник пуст")
              number = 0
              for entry in entries:
                  number += 1
                  print(f"{number}. {entry}")
          elif command.startswith("запись "):
              with open("дневник.txt", "a", encoding="utf-8") as file:
                  file.write(command[7:] + "\n")
              print("Записано")
          else:
              print("Не понял команду")
    wrong:
      - |
        while True:
            command = input("> ")
            if command == "стоп":
                print("Пока!")
                break
            elif command == "показать":
                try:
                    with open("дневник.txt", encoding="utf-8") as file:
                        entries = file.read().splitlines()
                except FileNotFoundError:
                    entries = []
                if len(entries) == 0:
                    print("Дневник пуст")
                number = 0
                for entry in entries:
                    number += 1
                    print(f"{number}. {entry}")
            elif command.startswith("запись "):
                with open("дневник.txt", "w", encoding="utf-8") as file:
                    file.write(command[7:] + "\n")
                print("Записано")
            else:
                print("Не понял команду")
      - |
        while True:
            command = input("> ")
            if command == "стоп":
                print("Пока!")
                break
            elif command == "показать":
                with open("дневник.txt", encoding="utf-8") as file:
                    entries = file.read().splitlines()
                if len(entries) == 0:
                    print("Дневник пуст")
                number = 0
                for entry in entries:
                    number += 1
                    print(f"{number}. {entry}")
            elif command.startswith("запись "):
                with open("дневник.txt", "a", encoding="utf-8") as file:
                    file.write(command[7:] + "\n")
                print("Записано")
            else:
                print("Не понял команду")
  - id: search
    title: Поиск по дневнику
    text: |
      Программа спрашивает слово и выводит записи из `дневник.txt`, в которых оно встречается, — с их номерами в дневнике: `2. Ходил в кино`. Большие и маленькие буквы не различаются.

      Если ничего не нашлось или дневника ещё нет, выведите `Ничего не найдено`.
    tests:
      - setup: &diary-file |
          with open("дневник.txt", "w", encoding="utf-8") as file:
              file.write("Купил хлеб\nХодил в кино\nЧитал книгу про кино\nСделал уроки\n")
        input: "кино"
        output: |
          2. Ходил в кино
          3. Читал книгу про кино
      - setup: *diary-file
        input: "ХЛЕБ"
        output: "1. Купил хлеб"
      - setup: *diary-file
        input: "море"
        output: "Ничего не найдено"
      - input: "кино"
        output: "Ничего не найдено"
    hints:
      - 'Сравнивайте в маленьких буквах: `word.lower() in entry.lower()`.'
      - 'Номер записи считайте для каждой строки, а не только для найденных.'
      - 'Сколько записей нашлось, считает ещё одна копилка. Если после цикла в ней 0 — `Ничего не найдено`.'
    solution: |
      word = input("Найти: ").lower()
      try:
          with open("дневник.txt", encoding="utf-8") as file:
              entries = file.read().splitlines()
      except FileNotFoundError:
          entries = []
      found = 0
      number = 0
      for entry in entries:
          number += 1
          if word in entry.lower():
              print(f"{number}. {entry}")
              found += 1
      if found == 0:
          print("Ничего не найдено")
    wrong:
      - |
        word = input("Найти: ")
        try:
            with open("дневник.txt", encoding="utf-8") as file:
                entries = file.read().splitlines()
        except FileNotFoundError:
            entries = []
        found = 0
        number = 0
        for entry in entries:
            number += 1
            if word in entry:
                print(f"{number}. {entry}")
                found += 1
        if found == 0:
            print("Ничего не найдено")
      - |
        word = input("Найти: ").lower()
        try:
            with open("дневник.txt", encoding="utf-8") as file:
                entries = file.read().splitlines()
        except FileNotFoundError:
            entries = []
        found = 0
        for entry in entries:
            if word in entry.lower():
                found += 1
                print(f"{found}. {entry}")
        if found == 0:
            print("Ничего не найдено")
---

В этом проекте вы напишете дневник, который помнит записи. Закройте программу, запустите завтра — все записи на месте, потому что они лежат в файле.

## Как устроен дневник

- Каждая запись — одна строка в файле `дневник.txt`.
- Новая запись дописывается в конец: режим `"a"`.
- Чтобы показать записи, файл читают целиком и делят на строки.
- В первый запуск файла ещё нет — это не ошибка, а пустой дневник.

## Строки файла списком

`read()` даёт весь текст, а `splitlines()` делит его на строки — без переводов строки на концах:

```python
with open("дела.txt", "w", encoding="utf-8") as file:
    file.write("Купить хлеб\nСделать уроки\n")

with open("дела.txt", encoding="utf-8") as file:
    entries = file.read().splitlines()
print(entries)
print("Всего дел:", len(entries))
```

Получился обычный список: его можно перебирать, считать и проверять на пустоту.

## Файла ещё нет

Первый запуск программы — файла нет. Ловим `FileNotFoundError` и считаем, что список пуст:

```python
try:
    with open("мои-дела.txt", encoding="utf-8") as file:
        entries = file.read().splitlines()
except FileNotFoundError:
    entries = []
print("Дел в списке:", len(entries))
```

## Основа программы

Программа с командами — уже знакомая: цикл `while True` и цепочка `if` / `elif`. Вот основа «копилки идей», которая записывает каждую идею в файл:

```python
while True:
    command = input("Идея (или стоп): ")
    if command == "стоп":
        break
    with open("идеи.txt", "a", encoding="utf-8") as file:
        file.write(command + "\n")
    print("Сохранил")
```

## Что понадобится

- `open(..., "a", encoding="utf-8")` и `write` — дописать запись;
- `read().splitlines()` — получить записи списком;
- `try` / `except FileNotFoundError` — пережить первый запуск;
- `startswith` и срезы — разобрать команду.

> Когда дневник заработает, запустите его кнопкой «Запустить», сделайте пару записей, закончите командой `стоп` и запустите снова — записи на месте. А сам файл `дневник.txt` можно открыть в «Песочнице» → «Мои файлы».
