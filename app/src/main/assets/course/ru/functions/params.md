---
title: Параметры
tasks:
  - id: line
    title: Линия любой длины
    text: |
      Напишите функцию `line(n, symbol)`, которая выводит символ `symbol`, повторённый `n` раз. С её помощью выведите три линии:

      ```
      *****
      ---
      =========
      ```
    tests:
      - output: |
          *****
          ---
          =========
        check: |
          import contextlib, io
          printed = io.StringIO()
          with contextlib.redirect_stdout(printed):
              line(4, "#")
          assert printed.getvalue() == "####\n", 'line(4, "#") должна вывести строку ####'
    hints:
      - 'Заголовок функции: `def line(n, symbol):`.'
      - 'В теле одна строка: `print(symbol * n)`.'
      - 'Линии: `line(5, "*")`, `line(3, "-")`, `line(9, "=")`.'
    solution: |
      def line(n, symbol):
          print(symbol * n)

      line(5, "*")
      line(3, "-")
      line(9, "=")
    wrong:
      - |
        def line(n, symbol):
            print("*" * n)

        line(5, "*")
        print("---")
        print("=========")
      - |
        def line(n, symbol):
            print(symbol * 5)

        line(5, "*")
        print("---")
        print("=========")
  - id: receipt
    title: Строка чека
    text: |
      Напишите функцию `receipt(item, price, count)`. Она выводит строку чека: название, количество, цену за штуку и сумму. Например, `receipt("Хлеб", 35, 2)` выводит:

      ```
      Хлеб: 2 x 35 = 70
      ```

      С её помощью выведите чек из двух строк:

      ```
      Хлеб: 2 x 35 = 70
      Молоко: 1 x 90 = 90
      ```
    tests:
      - output: |
          Хлеб: 2 x 35 = 70
          Молоко: 1 x 90 = 90
        check: |
          import contextlib, io
          printed = io.StringIO()
          with contextlib.redirect_stdout(printed):
              receipt("Сок", 120, 3)
          assert printed.getvalue() == "Сок: 3 x 120 = 360\n", 'receipt("Сок", 120, 3) должна вывести «Сок: 3 x 120 = 360»'
    hints:
      - 'Заголовок: `def receipt(item, price, count):`. Порядок параметров важен.'
      - 'Строка чека — f-строка: `f"{item}: {count} x {price} = {price * count}"`.'
      - 'Вызов: `receipt("Хлеб", 35, 2)` — значения идут в том же порядке, что и параметры.'
    solution: |
      def receipt(item, price, count):
          print(f"{item}: {count} x {price} = {price * count}")

      receipt("Хлеб", 35, 2)
      receipt("Молоко", 90, 1)
    wrong:
      - |
        def receipt(item, price, count):
            print(f"{item}: {price} x {count} = {price * count}")

        receipt("Хлеб", 2, 35)
        receipt("Молоко", 1, 90)
      - |
        def receipt(item, price, count):
            print(f"{item}: {count} x {price} = {price + count}")

        receipt("Хлеб", 35, 2)
        receipt("Молоко", 90, 1)
---

Функция из прошлого урока каждый раз делает одно и то же. Но `print` выводит то, что ему передали, а `len` считает длину той строки, которую дали. Своя функция тоже может получать данные — через **параметры**.

Параметры пишут в скобках заголовка:

```python
def greet(name):
    print(f"Привет, {name}!")

greet("Аня")
greet("Борис")
```

`name` — параметр. При вызове `greet("Аня")` в него кладётся значение `"Аня"`, и тело функции работает с ним как с обычной переменной.

## Несколько параметров

Параметров может быть несколько, через запятую. Значения при вызове раскладываются по ним **по порядку**:

```python
def rectangle(width, height):
    print(f"Площадь: {width * height}")
    print(f"Периметр: {2 * (width + height)}")

rectangle(3, 5)
rectangle(10, 2)
```

Значение для параметра может прийти откуда угодно: из переменной, из `input`, из вычисления:

```python
def greet(name):
    print(f"Привет, {name}!")

user = input("Как тебя зовут? ")
greet(user)
greet(user.upper())
```

## Значение по умолчанию

Параметру можно дать значение по умолчанию. Тогда при вызове его можно не указывать:

```python
def line(n=20):
    print("-" * n)

line()
line(5)
```

## Не хватает значения

Если функция ждёт два значения, а получила одно, Python сообщит об ошибке:

```python error
def rectangle(width, height):
    print(width * height)

rectangle(3)
```

> Параметры живут только внутри функции. Снаружи переменных `width` и `height` нет — подробнее об этом через урок.

**Справочник:** [значения по умолчанию](docs:tutorial/controlflow.html#default-argument-values).
