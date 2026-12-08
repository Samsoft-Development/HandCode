---
title: Модули
tasks:
  - id: missing
    title: Чего-то не хватает
    text: |
      Программа в заготовке спрашивает число и выводит его квадратный корень. Но при запуске она падает с ошибкой `NameError`.

      Добавьте одну строку с импортом так, чтобы `sqrt` заработала, а остальной код не меняйте.
    starter: |
      number = float(input("Число: "))
      print(f"Корень: {sqrt(number)}")
    tests:
      - input: "16"
        output: "Корень: 4.0"
      - input: "2"
        output: "Корень: 1.4142135623730951"
    hints:
      - '`sqrt` живёт в модуле `math`.'
      - 'Чтобы писать просто `sqrt(...)`, а не `math.sqrt(...)`, нужен импорт вида `from модуль import функция`.'
    solution: |
      from math import sqrt

      number = float(input("Число: "))
      print(f"Корень: {sqrt(number)}")
    wrong:
      - |
        import math

        number = float(input("Число: "))
        print(f"Корень: {sqrt(number)}")
      - |
        from math import sqrt

        number = float(input("Число: "))
        print(f"Корень: {sqrt(number * number)}")
  - id: dice
    title: Два кубика
    text: |
      Бросьте два игральных кубика: два случайных числа от 1 до 6. Выведите результат в виде `Кубики: 2 и 6, сумма 8`.

      Подключите только функцию `randint`: `from random import randint`.
    tests:
      - setup: |
          import random

          rolls = iter([2, 6])


          def fake_randint(a, b):
              assert (a, b) == (1, 6), "У кубика грани от 1 до 6: randint(1, 6)"
              return next(rolls)


          random.randint = fake_randint
        output: "Кубики: 2 и 6, сумма 8"
      - setup: |
          import random

          rolls = iter([5, 5])


          def fake_randint(a, b):
              assert (a, b) == (1, 6), "У кубика грани от 1 до 6: randint(1, 6)"
              return next(rolls)


          random.randint = fake_randint
        output: "Кубики: 5 и 5, сумма 10"
    hints:
      - 'Первая строка программы: `from random import randint`.'
      - 'Каждый кубик — свой вызов: `first = randint(1, 6)`, `second = randint(1, 6)`.'
    solution: |
      from random import randint

      first = randint(1, 6)
      second = randint(1, 6)
      print(f"Кубики: {first} и {second}, сумма {first + second}")
    wrong:
      - |
        from random import randint

        first = randint(1, 6)
        second = first
        print(f"Кубики: {first} и {second}, сумма {first + second}")
      - |
        from random import randint

        first = randint(0, 6)
        second = randint(0, 6)
        print(f"Кубики: {first} и {second}, сумма {first + second}")
---

Вы уже писали `import random`, чтобы получить случайное число. Пора разобраться, что это за строка и какие ещё готовые инструменты есть в Python.

## Что такое модуль

**Модуль** — это файл с готовыми функциями. Вместе с Python поставляются сотни модулей: для математики, дат, случайных чисел, работы с файлами и многого другого. Их набор называют **стандартной библиотекой**.

Модуль нужно подключить — **импортировать**. После этого его функции доступны через точку:

```python
import math

print(math.sqrt(25))
print(math.pi)
```

`math.sqrt` читается как «функция `sqrt` из модуля `math`».

## from ... import

Если функция нужна часто, её можно подключить по имени — тогда точка не нужна:

```python
from math import sqrt, pi

print(sqrt(81))
print(round(pi, 2))
```

Обратите внимание: здесь подключены только `sqrt` и `pi`, а сам `math` — нет. Строка `math.sqrt(4)` в этой программе дала бы `NameError`.

## Короткое имя

Модулю можно дать короткое имя через `as`:

```python
import random as r

print(r.randint(1, 100))
```

Так делают, когда имя модуля длинное. Но в учебных программах понятнее писать полное.

## Что внутри модуля

Посмотреть, что есть в модуле, помогает функция `dir`:

```python
import math

print(dir(math))
```

Имена с подчёркиваниями по краям — служебные, их можно пропустить. Что делает каждая функция, расскажет справочник Python.

> Импорты принято писать в самом начале программы: так сразу видно, какие модули она использует.

**Справочник:** [модули](docs:tutorial/modules.html#modules).
