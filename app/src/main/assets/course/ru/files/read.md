---
title: Чтение файла
tasks:
  - id: poem
    title: Строки и слова
    text: |
      В файле `стихи.txt` записано стихотворение. Выведите, сколько в нём строк и сколько слов. Например, если в файле считалка

      ```
      Раз два три четыре пять
      Вышел зайчик погулять
      ```

      программа выводит:

      ```
      Строк: 2
      Слов: 8
      ```

      Пустых строк в файле нет. Словом считается всё, что разделено пробелами.
    tests:
      - setup: |
          with open("стихи.txt", "w", encoding="utf-8") as file:
              file.write("Белеет парус одинокий\nВ тумане моря голубом\nЧто ищет он в стране далёкой\nЧто кинул он в краю родном\n")
        output: |
          Строк: 4
          Слов: 19
      - setup: |
          with open("стихи.txt", "w", encoding="utf-8") as file:
              file.write("Раз два три четыре пять\nВышел зайчик погулять\n")
        output: |
          Строк: 2
          Слов: 8
    hints:
      - 'Перебирайте файл по строкам: `for line in file:` — и считайте строки копилкой.'
      - 'Слова в строке — `line.split()`, их число — `len(line.split())`.'
    solution: |
      lines = 0
      words = 0
      with open("стихи.txt", encoding="utf-8") as file:
          for line in file:
              lines += 1
              words += len(line.split())
      print(f"Строк: {lines}")
      print(f"Слов: {words}")
    wrong:
      - |
        with open("стихи.txt", encoding="utf-8") as file:
            text = file.read()
        print(f"Строк: {len(text.split(chr(10)))}")
        print(f"Слов: {len(text.split())}")
      - |
        lines = 0
        words = 0
        with open("стихи.txt", encoding="utf-8") as file:
            for line in file:
                lines += 1
                words += len(line)
        print(f"Строк: {lines}")
        print(f"Слов: {words}")
  - id: marks
    title: Средняя оценка
    text: |
      В файле `оценки.txt` записаны оценки — по одной на строке. Пустые строки пропускайте. Выведите среднюю оценку, округлённую до двух знаков: `Средняя: 4.25`.

      Если файла нет, выведите `Файл с оценками не найден`.
    tests:
      - setup: |
          with open("оценки.txt", "w", encoding="utf-8") as file:
              file.write("5\n4\n4\n4\n")
        output: "Средняя: 4.25"
      - setup: |
          with open("оценки.txt", "w", encoding="utf-8") as file:
              file.write("5\n\n3\n4\n\n")
        output: "Средняя: 4.0"
      - output: "Файл с оценками не найден"
    hints:
      - 'Открытие и чтение файла поставьте внутрь `try`, а в `except FileNotFoundError:` выведите сообщение.'
      - 'У каждой строки уберите перевод строки и пробелы: `line.strip()`. В список добавляйте только непустые строки: `if line != "":`.'
      - 'Числа соберите в список, а среднее — `round(sum(marks) / len(marks), 2)`.'
    solution: |
      try:
          marks = []
          with open("оценки.txt", encoding="utf-8") as file:
              for line in file:
                  line = line.strip()
                  if line != "":
                      marks.append(int(line))
          print(f"Средняя: {round(sum(marks) / len(marks), 2)}")
      except FileNotFoundError:
          print("Файл с оценками не найден")
    wrong:
      - |
        marks = []
        with open("оценки.txt", encoding="utf-8") as file:
            for line in file:
                line = line.strip()
                if line != "":
                    marks.append(int(line))
        print(f"Средняя: {round(sum(marks) / len(marks), 2)}")
      - |
        try:
            marks = []
            with open("оценки.txt", encoding="utf-8") as file:
                for line in file:
                    marks.append(int(line))
            print(f"Средняя: {round(sum(marks) / len(marks), 2)}")
        except FileNotFoundError:
            print("Файл с оценками не найден")
---

Записанный файл можно прочитать — в этой же программе, завтра или через год.

## Прочитать весь текст

Режим чтения — `"r"` (от read), но его можно не писать: он стоит по умолчанию. `read()` возвращает весь текст файла одной строкой:

```python
with open("заметка.txt", "w", encoding="utf-8") as file:
    file.write("Купить хлеб\nПозвонить бабушке\n")

with open("заметка.txt", encoding="utf-8") as file:
    text = file.read()
print(text)
print("Символов:", len(text))
```

Сначала пример создаёт файл, а потом читает его. Так все примеры в этом уроке работают сами по себе.

## По строкам

Файл можно перебрать циклом `for` — по строкам, как список:

```python
with open("дела.txt", "w", encoding="utf-8") as file:
    file.write("Купить хлеб\nПозвонить бабушке\nСделать уроки\n")

with open("дела.txt", encoding="utf-8") as file:
    for line in file:
        print("-", line.strip())
```

У каждой строки в конце остаётся перевод строки `\n`. Без `strip()` `print` добавил бы второй, и между строками появились бы пустые.

## Числа из файла

В файле всё хранится текстом. Число из строки получают, как из `input()`, — через `int` или `float`:

```python
with open("числа.txt", "w", encoding="utf-8") as file:
    file.write("10\n20\n30\n")

total = 0
with open("числа.txt", encoding="utf-8") as file:
    for line in file:
        total += int(line)
print("Сумма:", total)
```

`int` сам не обращает внимания на пробелы и перевод строки по краям: `int("20\n")` — это 20. А вот пустую строку `int` не поймёт — её нужно пропустить.

## Если файла нет

Прочитать файл, которого нет, нельзя: Python выбросит `FileNotFoundError`. Например, в первый запуск дневника, когда записей ещё нет. Эту ошибку ловят, как любую другую:

```python
try:
    with open("рекорд.txt", encoding="utf-8") as file:
        record = int(file.read())
except FileNotFoundError:
    record = 0
print("Рекорд:", record)
```

**Справочник:** [методы файлов](docs:tutorial/inputoutput.html#methods-of-file-objects).
