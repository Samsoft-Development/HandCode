---
title: Свои ошибки
tasks:
  - id: check-age
    title: Проверка возраста
    text: |
      Напишите функцию `check_age(age)`. Если возраст от 0 до 150 включительно, она **возвращает** его. Иначе — выбрасывает ошибку `ValueError` с текстом `Возраст должен быть от 0 до 150`.

      Например, `check_age(15)` возвращает `15`, а `check_age(200)` выбрасывает ошибку.
    starter: |
      def check_age(age):
          pass
    tests:
      - check: |
          assert check_age(15) == 15, "check_age(15) должна вернуть 15"
          assert check_age(0) == 0, "0 лет — правильный возраст: check_age(0) должна вернуть 0"
          assert check_age(150) == 150, "150 лет — ещё правильный возраст: check_age(150) должна вернуть 150"
          for bad in (-1, 151, 1000):
              try:
                  check_age(bad)
              except ValueError as error:
                  assert str(error) == "Возраст должен быть от 0 до 150", "Текст ошибки должен быть таким: Возраст должен быть от 0 до 150"
              else:
                  assert False, f"check_age({bad}) должна выбросить ValueError"
    hints:
      - 'Условие «от 0 до 150 включительно» в Python так и пишется: `0 <= age <= 150`.'
      - 'Ошибку выбрасывает `raise ValueError("Возраст должен быть от 0 до 150")`.'
    solution: |
      def check_age(age):
          if 0 <= age <= 150:
              return age
          raise ValueError("Возраст должен быть от 0 до 150")
    wrong:
      - |
        def check_age(age):
            if 0 <= age <= 150:
                return age
            print("Возраст должен быть от 0 до 150")
      - |
        def check_age(age):
            if 0 < age < 150:
                return age
            raise ValueError("Возраст должен быть от 0 до 150")
  - id: pin
    title: ПИН-код
    text: |
      Напишите функцию `check_pin(pin)`: если строка `pin` — это ровно 4 цифры, функция ничего не делает, иначе выбрасывает `ValueError` с текстом `ПИН — это ровно 4 цифры`.

      Потом программа спрашивает новый ПИН, пока не введут правильный. На каждый неправильный она выводит текст ошибки, а в конце — `ПИН сохранён`.
    starter: |
      def check_pin(pin):
          pass
    tests:
      - input: "1234"
        output: "ПИН сохранён"
      - input: "12\nabcd\n12345\n0042"
        output: |
          ПИН — это ровно 4 цифры
          ПИН — это ровно 4 цифры
          ПИН — это ровно 4 цифры
          ПИН сохранён
      - check: |
          try:
              check_pin("12a4")
          except ValueError:
              pass
          else:
              assert False, 'check_pin("12a4") должна выбросить ValueError: в ПИН-коде только цифры'
          assert check_pin("2024") is None, 'Для правильного ПИН-кода check_pin ничего не делает и не выбрасывает ошибку'
        input: "1111"
    hints:
      - '«Все символы — цифры» проверяет метод `isdigit()`: `"0042".isdigit()` — это `True`.'
      - 'Условие правильного ПИН-кода: `len(pin) == 4 and pin.isdigit()`. Если оно не выполнено — `raise ValueError(...)`.'
      - 'В программе: цикл `while True:`, внутри `try:` с вызовом `check_pin` и `break`, а в `except ValueError as error:` — `print(error)`.'
    solution: |
      def check_pin(pin):
          if not (len(pin) == 4 and pin.isdigit()):
              raise ValueError("ПИН — это ровно 4 цифры")


      while True:
          pin = input("Новый ПИН: ")
          try:
              check_pin(pin)
              break
          except ValueError as error:
              print(error)
      print("ПИН сохранён")
    wrong:
      - |
        def check_pin(pin):
            if len(pin) != 4:
                raise ValueError("ПИН — это ровно 4 цифры")


        while True:
            pin = input("Новый ПИН: ")
            try:
                check_pin(pin)
                break
            except ValueError as error:
                print(error)
        print("ПИН сохранён")
      - |
        def check_pin(pin):
            if not (len(pin) == 4 and pin.isdigit()):
                raise ValueError("ПИН — это ровно 4 цифры")


        pin = input("Новый ПИН: ")
        check_pin(pin)
        print("ПИН сохранён")
---

Python выбрасывает ошибки, когда что-то идёт не так. Ваши функции тоже так могут: если им дали неправильные данные, они сообщают об этом ошибкой.

## raise — выбросить ошибку

Ошибку выбрасывает команда `raise`. В скобках — текст, который объясняет, что не так:

```python error
def set_mark(mark):
    if mark < 1 or mark > 5:
        raise ValueError("Оценка должна быть от 1 до 5")
    return mark


print(set_mark(4))
print(set_mark(7))
```

Первый вызов прошёл, а второй остановил программу — так же, как её останавливает `int("пять")`.

## Зачем это нужно

Функция, которая проверяет данные, не знает, что с ошибкой делать дальше: спросить снова, пропустить, закончить работу? Это решает тот, кто её вызвал. Функция просто сообщает: «так нельзя» — а вызывающий ловит ошибку через `try`.

## except ... as

Чтобы узнать текст пойманной ошибки, после её имени пишут `as` и имя переменной:

```python
def set_mark(mark):
    if mark < 1 or mark > 5:
        raise ValueError("Оценка должна быть от 1 до 5")
    return mark


for mark in [5, 0, 3, 9]:
    try:
        print("Записана оценка", set_mark(mark))
    except ValueError as error:
        print("Ошибка:", error)
```

В переменной `error` лежит пойманная ошибка, а `print` выводит её текст.

## Проверка строки: isdigit

При проверке ввода часто нужно узнать, состоит ли строка только из цифр. Это делает метод `isdigit`:

```python
print("2024".isdigit())
print("20a4".isdigit())
print("".isdigit())
```

Пустая строка — не число, поэтому `False`.

**Справочник:** [инструкция raise](docs:tutorial/errors.html#raising-exceptions).
