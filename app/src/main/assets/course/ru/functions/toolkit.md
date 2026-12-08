---
title: Проект «Свой набор функций»
tasks:
  - id: helpers
    title: Три помощника
    text: |
      Напишите три функции. Каждая возвращает ответ, а не печатает его:

      1. `average(numbers)` — среднее арифметическое списка чисел, округлённое до десятых: `average([5, 4, 4])` возвращает `4.3`.
      2. `longest(words)` — самое длинное слово из списка. Если таких несколько — то, что встретилось первым: `longest(["кот", "собака", "ёж"])` возвращает `"собака"`.
      3. `count_vowels(text)` — сколько в тексте русских гласных (а, е, ё, и, о, у, ы, э, ю, я), и маленьких, и больших: `count_vowels("Мама")` возвращает `2`.

      Программа может ничего не выводить: проверка сама вызовет функции.
    starter: |
      # average(numbers) — среднее, округлённое до десятых


      # longest(words) — самое длинное слово


      # count_vowels(text) — сколько русских гласных
    tests:
      - check: |
          assert average([5, 4, 4]) == 4.3, "average([5, 4, 4]) должна вернуть 4.3"
          assert average([2, 4]) == 3, "average([2, 4]) должна вернуть 3.0"
          assert average([7]) == 7, "average([7]) должна вернуть 7.0"
      - check: |
          assert longest(["кот", "собака", "ёж"]) == "собака", 'longest(["кот", "собака", "ёж"]) должна вернуть "собака"'
          assert longest(["да", "нет", "дом"]) == "нет", 'longest(["да", "нет", "дом"]) должна вернуть первое из самых длинных — "нет"'
          assert longest(["Python"]) == "Python", 'longest(["Python"]) должна вернуть "Python"'
      - check: |
          assert count_vowels("Мама") == 2, 'count_vowels("Мама") должна вернуть 2'
          assert count_vowels("ОБЛАКО") == 3, 'count_vowels("ОБЛАКО") должна вернуть 3: большие буквы тоже считаются'
          assert count_vowels("ёлка и ель") == 4, 'count_vowels("ёлка и ель") должна вернуть 4'
          assert count_vowels("Python 3") == 0, 'count_vowels("Python 3") должна вернуть 0'
    hints:
      - '`average`: `return round(sum(numbers) / len(numbers), 1)`.'
      - '`longest`: возьмите первое слово как лучшее и переберите список. Меняйте лучшее, только если новое слово **длиннее** — `len(word) > len(best)`, а не `>=`.'
      - '`count_vowels`: переберите `text.lower()` по буквам и считайте те, что `in "аеёиоуыэюя"`.'
    solution: |
      def average(numbers):
          return round(sum(numbers) / len(numbers), 1)


      def longest(words):
          best = words[0]
          for word in words:
              if len(word) > len(best):
                  best = word
          return best


      def count_vowels(text):
          count = 0
          for letter in text.lower():
              if letter in "аеёиоуыэюя":
                  count += 1
          return count
    wrong:
      - |
        def average(numbers):
            return sum(numbers) / len(numbers)


        def longest(words):
            best = words[0]
            for word in words:
                if len(word) > len(best):
                    best = word
            return best


        def count_vowels(text):
            count = 0
            for letter in text.lower():
                if letter in "аеёиоуыэюя":
                    count += 1
            return count
      - |
        def average(numbers):
            return round(sum(numbers) / len(numbers), 1)


        def longest(words):
            best = words[0]
            for word in words:
                if len(word) >= len(best):
                    best = word
            return best


        def count_vowels(text):
            count = 0
            for letter in text.lower():
                if letter in "аеёиоуыэюя":
                    count += 1
            return count
      - |
        def average(numbers):
            return round(sum(numbers) / len(numbers), 1)


        def longest(words):
            best = words[0]
            for word in words:
                if len(word) > len(best):
                    best = word
            return best


        def count_vowels(text):
            count = 0
            for letter in text:
                if letter in "аеиоуыэюя":
                    count += 1
            return count
  - id: report
    title: Отчёт об оценках
    text: |
      Соберём программу из функций. Напишите:

      - `read_marks()` — спрашивает оценки в одной строке через пробел и возвращает список чисел;
      - `grade_word(avg)` — возвращает слово для средней оценки: от 4.5 — `отлично`, от 3.5 — `хорошо`, от 2.5 — `удовлетворительно`, ниже — `плохо`.

      Главная программа вызывает `read_marks()`, считает среднюю, округлённую до десятых, и выводит:

      ```
      Средняя: 4.2
      Итог: хорошо
      ```

      Это ответ для оценок `5 4 5 3 4`.
    tests:
      - input: "5 4 5 3 4"
        output: |
          Средняя: 4.2
          Итог: хорошо
      - input: "5 5 4 5"
        output: |
          Средняя: 4.8
          Итог: отлично
      - input: "3 2 3"
        output: |
          Средняя: 2.7
          Итог: удовлетворительно
        check: |
          assert grade_word(4.5) == "отлично", 'grade_word(4.5) должна вернуть "отлично"'
          assert grade_word(3.5) == "хорошо", 'grade_word(3.5) должна вернуть "хорошо"'
          assert grade_word(2.5) == "удовлетворительно", 'grade_word(2.5) должна вернуть "удовлетворительно"'
          assert grade_word(2.4) == "плохо", 'grade_word(2.4) должна вернуть "плохо"'
    hints:
      - '`read_marks`: пустой список, цикл по `input("Оценки: ").split()` с `append(int(part))` и `return marks`.'
      - '`grade_word`: цепочка `if avg >= 4.5: return "отлично"`, потом `if avg >= 3.5:` и так далее. Последняя строка — `return "плохо"`.'
      - 'Главная программа: `marks = read_marks()`, `avg = round(sum(marks) / len(marks), 1)`, два `print`.'
    solution: |
      def read_marks():
          marks = []
          for part in input("Оценки: ").split():
              marks.append(int(part))
          return marks


      def grade_word(avg):
          if avg >= 4.5:
              return "отлично"
          if avg >= 3.5:
              return "хорошо"
          if avg >= 2.5:
              return "удовлетворительно"
          return "плохо"


      marks = read_marks()
      avg = round(sum(marks) / len(marks), 1)
      print(f"Средняя: {avg}")
      print(f"Итог: {grade_word(avg)}")
    wrong:
      - |
        def read_marks():
            marks = []
            for part in input("Оценки: ").split():
                marks.append(int(part))
            return marks


        def grade_word(avg):
            if avg > 4.5:
                return "отлично"
            if avg > 3.5:
                return "хорошо"
            if avg > 2.5:
                return "удовлетворительно"
            return "плохо"


        marks = read_marks()
        avg = round(sum(marks) / len(marks), 1)
        print(f"Средняя: {avg}")
        print(f"Итог: {grade_word(avg)}")
      - |
        def read_marks():
            marks = []
            for part in input("Оценки: ").split():
                marks.append(int(part))
            return marks


        def grade_word(avg):
            if avg >= 2.5:
                return "удовлетворительно"
            if avg >= 3.5:
                return "хорошо"
            if avg >= 4.5:
                return "отлично"
            return "плохо"


        marks = read_marks()
        avg = round(sum(marks) / len(marks), 1)
        print(f"Средняя: {avg}")
        print(f"Итог: {grade_word(avg)}")
---

Вы научились писать функции: с параметрами, с ответом через `return`, со своими переменными. Настоящие программы так и устроены — из многих небольших функций, каждая из которых делает одно дело.

## Как устроен файл

Обычно сверху пишут функции, а внизу — главную программу, которая ими пользуется:

```python
def ask_number(question):
    return int(input(question))


def is_even(n):
    return n % 2 == 0


# Главная программа
number = ask_number("Введите число: ")
if is_even(number):
    print("Чётное")
else:
    print("Нечётное")
```

Две пустые строки между функциями — не обязательны, но так их легче различать.

## Функции зовут функции

Одна функция может вызывать другую. Так из маленьких деталей собирается большая:

```python
def square(n):
    return n * n


def sum_of_squares(numbers):
    total = 0
    for n in numbers:
        total += square(n)
    return total


print(sum_of_squares([1, 2, 3]))
```

## Функции со списками

Параметром может быть и список. Функция перебирает его и возвращает ответ:

```python
def count_big(numbers, limit):
    count = 0
    for n in numbers:
        if n > limit:
            count += 1
    return count


print(count_big([3, 15, 8, 21, 40], 10))
```

## Как писать по шагам

1. Напишите одну функцию.
2. Проверьте её: вызовите с разными значениями и выведите ответ через `print`.
3. Только потом беритесь за следующую.

Проверочные `print` перед кнопкой «Проверить» можно оставить: в первой задаче проверка смотрит только на функции.

> Хорошее имя функции отвечает на вопрос «что она делает». Если имя придумать трудно, возможно, функция делает слишком много и её стоит разбить на две.
