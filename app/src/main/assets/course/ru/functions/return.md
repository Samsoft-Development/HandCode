---
title: Функция возвращает ответ
tasks:
  - id: square
    title: Квадрат числа
    text: |
      Напишите функцию `square(n)`, которая **возвращает** квадрат числа: `n * n`. Ниже в заготовке уже есть строка, которая её проверяет.
    starter: |
      # Напишите здесь функцию square(n)

      print(square(5))
    tests:
      - output: "25"
        check: |
          assert square(3) == 9, "square(3) должна вернуть 9"
          assert square(-4) == 16, "square(-4) должна вернуть 16"
          assert square(0) == 0, "square(0) должна вернуть 0"
    hints:
      - 'Заголовок: `def square(n):`.'
      - 'Ответ отдаёт `return`: `return n * n`. Сама функция ничего не печатает — печатает тот, кто её вызвал.'
      - 'Функцию нужно написать выше строки `print(square(5))`.'
    solution: |
      def square(n):
          return n * n

      print(square(5))
    wrong:
      - |
        def square(n):
            print(n * n)

        square(5)
      - |
        def square(n):
            return n * 2

        print(square(5))
  - id: bigger
    title: Большее из двух
    text: |
      Напишите функцию `bigger(a, b)`, которая возвращает большее из двух чисел. Если числа равны — любое из них. Готовую `max` не используйте: решите задачу через `if`.

      Затем спросите у человека два целых числа и выведите большее из них с помощью своей функции.
    tests:
      - input: |
          3
          8
        output: "8"
      - input: |
          10
          -2
        output: "10"
      - input: |
          5
          5
        output: "5"
        check: |
          assert bigger(1, 2) == 2, "bigger(1, 2) должна вернуть 2"
          assert bigger(7, 4) == 7, "bigger(7, 4) должна вернуть 7"
          assert bigger(-1, -5) == -1, "bigger(-1, -5) должна вернуть -1"
    hints:
      - 'Внутри функции: `if a > b:` — вернуть `a`, иначе вернуть `b`.'
      - '`return` можно написать в каждой ветке `if` и `else`.'
      - 'Программа: два раза `int(input())` и `print(bigger(x, y))`.'
    solution: |
      def bigger(a, b):
          if a > b:
              return a
          else:
              return b

      x = int(input("Первое число: "))
      y = int(input("Второе число: "))
      print(bigger(x, y))
    wrong:
      - |
        def bigger(a, b):
            if a > b:
                return b
            else:
                return a

        x = int(input("Первое число: "))
        y = int(input("Второе число: "))
        print(bigger(x, y))
      - |
        def bigger(a, b):
            if a > b:
                return a

        x = int(input("Первое число: "))
        y = int(input("Второе число: "))
        print(bigger(x, y))
  - id: even
    title: Чётное ли
    text: |
      Напишите функцию `is_even(n)`, которая возвращает `True`, если число чётное, и `False`, если нечётное.

      Затем спросите целое число и выведите `Чётное` или `Нечётное`, используя свою функцию в `if`.
    tests:
      - input: "4"
        output: "Чётное"
      - input: "7"
        output: "Нечётное"
      - input: "0"
        output: "Чётное"
        check: |
          assert is_even(10) is True, "is_even(10) должна вернуть True"
          assert is_even(3) is False, "is_even(3) должна вернуть False"
          assert is_even(-2) is True, "is_even(-2) должна вернуть True"
    hints:
      - 'Число чётное, если остаток от деления на 2 равен нулю: `n % 2 == 0`.'
      - 'Само сравнение уже даёт `True` или `False`, поэтому можно написать коротко: `return n % 2 == 0`.'
      - 'В программе: `if is_even(number):` — и дальше `print`.'
    solution: |
      def is_even(n):
          return n % 2 == 0

      number = int(input("Число: "))
      if is_even(number):
          print("Чётное")
      else:
          print("Нечётное")
    wrong:
      - |
        def is_even(n):
            if n % 2 == 0:
                return "да"
            return "нет"

        number = int(input("Число: "))
        if is_even(number) == "да":
            print("Чётное")
        else:
            print("Нечётное")
      - |
        def is_even(n):
            return n % 2 == 1

        number = int(input("Число: "))
        if is_even(number):
            print("Нечётное")
        else:
            print("Чётное")
---

Функции из прошлых уроков что-то **печатают**. Но `len` и `input` ничего не печатают — они **возвращают** ответ, и с ним можно работать дальше: сложить, сравнить, положить в переменную.

Чтобы своя функция вернула ответ, в ней пишут `return`:

```python
def double(n):
    return n * 2

result = double(5)
print(result)
print(double(10) + 1)
```

`double(5)` превращается в то значение, которое вернул `return`, — в `10`. Его можно положить в переменную или сразу использовать в выражении.

## print или return

Разница важная:

- `print` показывает значение человеку на экране. Программа его больше не видит.
- `return` отдаёт значение программе. Она может посчитать с ним что-то ещё.

```python
def double_print(n):
    print(n * 2)

def double_return(n):
    return n * 2

x = double_return(5) + 1
print(x)
y = double_print(5)
print(y)
```

Функция без `return` возвращает особое значение `None` — «ничего». Поэтому `y` оказался `None`.

## return заканчивает функцию

Как только выполнился `return`, функция сразу заканчивается. Строки после него не выполняются. Поэтому `return` удобно ставить в ветки `if`:

```python
def sign(n):
    if n > 0:
        return "плюс"
    if n < 0:
        return "минус"
    return "ноль"

print(sign(5))
print(sign(-3))
print(sign(0))
```

## Функция-вопрос

Функция может отвечать на вопрос «да или нет» — возвращать `True` или `False`. Такие функции удобно ставить прямо в `if`:

```python
def is_adult(age):
    return age >= 18

age = int(input("Сколько вам лет? "))
if is_adult(age):
    print("Добро пожаловать!")
else:
    print("Подрастите немного")
```

> Хорошая функция обычно не печатает, а возвращает ответ. Тогда её можно использовать где угодно: вывести на экран, сравнить, передать в другую функцию.

**Справочник:** [инструкция return](docs:reference/simple_stmts.html#the-return-statement).
