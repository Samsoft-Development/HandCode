---
title: Проект «Угадай число» с попытками
tasks:
  - id: guess-loop
    title: Угадывай, пока не угадаешь
    text: |
      Компьютер загадывает число от 1 до 100. Человек угадывает, пока не угадает. На каждую неудачную попытку программа подсказывает: `Моё число больше` или `Моё число меньше`.

      Когда число угадано, выведите `Угадал! Попыток: 3` — с числом попыток вместо 3.

      Например, если загадано 42, а человек ввёл `50`, `25` и `42`:

      ```
      Моё число меньше
      Моё число больше
      Угадал! Попыток: 3
      ```
    starter: |
      import random

      secret = random.randint(1, 100)
    tests:
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: |
          50
          25
          42
        output: |
          Моё число меньше
          Моё число больше
          Угадал! Попыток: 3
      - setup: |
          import random
          random.randint = lambda a, b: 7
        input: "7"
        output: "Угадал! Попыток: 1"
      - setup: |
          import random
          random.randint = lambda a, b: 100
        input: |
          50
          75
          88
          94
          97
          99
          100
        output: |
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Угадал! Попыток: 7
    hints:
      - 'Заведите счётчик попыток до цикла: `tries = 0`.'
      - 'Внутри `while True:` спросите число и увеличьте `tries`.'
      - 'Если угадал — выведите результат и `break`. Иначе подскажите, больше или меньше.'
    solution: |
      import random

      secret = random.randint(1, 100)
      tries = 0
      while True:
          guess = int(input("Твоё число: "))
          tries += 1
          if guess == secret:
              print(f"Угадал! Попыток: {tries}")
              break
          elif secret > guess:
              print("Моё число больше")
          else:
              print("Моё число меньше")
    wrong:
      - |
        import random

        secret = random.randint(1, 100)
        tries = 0
        while True:
            guess = int(input("Твоё число: "))
            if guess == secret:
                print(f"Угадал! Попыток: {tries}")
                break
            elif secret > guess:
                print("Моё число больше")
            else:
                print("Моё число меньше")
            tries += 1
      - |
        import random

        secret = random.randint(1, 100)
        tries = 0
        while True:
            guess = int(input("Твоё число: "))
            tries += 1
            if guess == secret:
                print(f"Угадал! Попыток: {tries}")
            elif secret > guess:
                print("Моё число больше")
            else:
                print("Моё число меньше")
  - id: limited
    title: Семь попыток
    text: |
      Добавим азарта: попыток только **7**. Всё как в прошлой задаче, но если за 7 попыток число не угадано, выведите `Попытки кончились. Я загадал 42.` — с загаданным числом вместо 42 — и закончите игру.
    starter: |
      import random

      secret = random.randint(1, 100)
    tests:
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: |
          50
          42
        output: |
          Моё число меньше
          Угадал! Попыток: 2
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: |
          1
          2
          3
          4
          5
          6
          7
        output: |
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Моё число больше
          Попытки кончились. Я загадал 42.
      - setup: |
          import random
          random.randint = lambda a, b: 13
        input: |
          50
          25
          12
          18
          15
          14
          13
        output: |
          Моё число меньше
          Моё число меньше
          Моё число больше
          Моё число меньше
          Моё число меньше
          Моё число меньше
          Угадал! Попыток: 7
    hints:
      - 'Можно взять цикл `for tries in range(1, 8):` — ровно 7 попыток, и номер попытки уже в `tries`.'
      - 'Как понять после цикла, угадано ли число? Заведите до цикла переменную `won = False` и поставьте `won = True` перед `break`.'
      - 'После цикла: `if not won:` — тогда попытки кончились.'
    solution: |
      import random

      secret = random.randint(1, 100)
      won = False
      for tries in range(1, 8):
          guess = int(input("Твоё число: "))
          if guess == secret:
              print(f"Угадал! Попыток: {tries}")
              won = True
              break
          elif secret > guess:
              print("Моё число больше")
          else:
              print("Моё число меньше")
      if not won:
          print(f"Попытки кончились. Я загадал {secret}.")
    wrong:
      - |
        import random

        secret = random.randint(1, 100)
        won = False
        for tries in range(1, 7):
            guess = int(input("Твоё число: "))
            if guess == secret:
                print(f"Угадал! Попыток: {tries}")
                won = True
                break
            elif secret > guess:
                print("Моё число больше")
            else:
                print("Моё число меньше")
        if not won:
            print(f"Попытки кончились. Я загадал {secret}.")
      - |
        import random

        secret = random.randint(1, 100)
        for tries in range(1, 8):
            guess = int(input("Твоё число: "))
            if guess == secret:
                print(f"Угадал! Попыток: {tries}")
                break
            elif secret > guess:
                print("Моё число больше")
            else:
                print("Моё число меньше")
        print(f"Попытки кончились. Я загадал {secret}.")
---

В модуле про условия у игры «Угадай число» была всего одна попытка. Теперь вы знаете циклы — и игра может продолжаться, пока число не угадано.

Вот основа игры с кубиком: компьютер «бросает» кубик, пока не выпадет шестёрка, и считает броски:

```python
import random

throws = 0
while True:
    dice = random.randint(1, 6)
    throws += 1
    print(f"Бросок {throws}: {dice}")
    if dice == 6:
        break
print(f"Шестёрка с {throws}-го броска")
```

Запустите несколько раз — бросков каждый раз разное количество.

Для игры «Угадай число» понадобится всё, что вы узнали:

- `random.randint` — загадать число;
- `input` и `int` — получить попытку игрока;
- `if`, `elif`, `else` — сравнить и подсказать;
- `while True` и `break` — повторять, пока не угадано;
- счётчик `+= 1` — посчитать попытки.

## Флажок

Во второй задаче пригодится приём **флажок** — переменная, которая помнит, случилось ли что-то в цикле:

```python
found = False
for i in range(1, 10):
    if i * i == 49:
        found = True
        break
if found:
    print("Нашлось: его квадрат равен 49")
else:
    print("Такого числа нет")
```

До цикла флажок опущен — `False`. Если нужное событие случилось, его поднимают — `True`. После цикла по флажку видно, что произошло.

> Хитрость для игры: если каждый раз называть число посередине оставшегося промежутка, любое число от 1 до 100 можно угадать не больше чем за 7 попыток. Попробуйте!
