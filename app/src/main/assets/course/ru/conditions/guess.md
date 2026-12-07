---
title: Проект «Угадай число»
tasks:
  - id: guess
    title: Одна попытка
    text: |
      Компьютер загадывает случайное число от 1 до 10, а человек пытается угадать его с одной попытки.

      Если угадал, выведите `Угадал!`. Если нет — `Не угадал. Я загадал 7.` (вместо 7 — загаданное число).
    starter: |
      import random

      secret = random.randint(1, 10)
    tests:
      - setup: |
          import random
          random.randint = lambda a, b: 7
        input: "7"
        output: Угадал!
      - setup: |
          import random
          random.randint = lambda a, b: 3
        input: "5"
        output: Не угадал. Я загадал 3.
      - setup: |
          import random
          random.randint = lambda a, b: 10
        input: "1"
        output: Не угадал. Я загадал 10.
    hints:
      - 'Спросите число и превратите его в `int`: `guess = int(input("Твоё число: "))`.'
      - 'Сравните `guess` и `secret` через `==`.'
      - 'Загаданное число подставьте f-строкой: `f"Не угадал. Я загадал {secret}."`.'
    solution: |
      import random

      secret = random.randint(1, 10)
      guess = int(input("Твоё число: "))
      if guess == secret:
          print("Угадал!")
      else:
          print(f"Не угадал. Я загадал {secret}.")
    wrong:
      - |
        import random

        secret = random.randint(1, 10)
        guess = input("Твоё число: ")
        if guess == secret:
            print("Угадал!")
        else:
            print(f"Не угадал. Я загадал {secret}.")
      - |
        secret = 7
        guess = int(input("Твоё число: "))
        if guess == secret:
            print("Угадал!")
        else:
            print(f"Не угадал. Я загадал {secret}.")
  - id: hint
    title: Больше или меньше
    text: |
      Сделаем игру добрее: вместо «не угадал» программа подсказывает. Компьютер загадывает число от 1 до 100. Выведите:

      - `Угадал!`, если число угадано;
      - `Моё число больше`, если загаданное число больше названного;
      - `Моё число меньше`, если загаданное число меньше.
    starter: |
      import random

      secret = random.randint(1, 100)
    tests:
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: "42"
        output: Угадал!
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: "10"
        output: Моё число больше
      - setup: |
          import random
          random.randint = lambda a, b: 42
        input: "90"
        output: Моё число меньше
      - setup: |
          import random
          random.randint = lambda a, b: 5
        input: "6"
        output: Моё число меньше
    hints:
      - 'Три варианта — `if`, `elif` и `else`.'
      - 'Если `secret > guess`, загаданное число больше.'
    solution: |
      import random

      secret = random.randint(1, 100)
      guess = int(input("Твоё число: "))
      if guess == secret:
          print("Угадал!")
      elif secret > guess:
          print("Моё число больше")
      else:
          print("Моё число меньше")
    wrong:
      - |
        import random

        secret = random.randint(1, 100)
        guess = int(input("Твоё число: "))
        if guess == secret:
            print("Угадал!")
        elif guess > secret:
            print("Моё число больше")
        else:
            print("Моё число меньше")
---

Пора сделать первую настоящую игру — **«Угадай число»**. Компьютер загадывает число, а человек угадывает.

## Случайное число

Чтобы компьютер «загадал» число, нужны две строчки:

```python
import random

secret = random.randint(1, 10)
print(secret)
```

Запустите пример несколько раз — число каждый раз новое.

- `import random` подключает **модуль** `random` — набор готовых функций для случайностей. Эту строку пишут в самом начале программы.
- `random.randint(1, 10)` даёт случайное целое число от 1 до 10, включая и 1, и 10.

Подробно о модулях вы узнаете позже. Пока просто запомните эти две строки как готовый рецепт.

## Игра

Вот как может выглядеть игра с броском кубика:

```python
import random

dice = random.randint(1, 6)
guess = int(input("Что выпадет? "))
if guess == dice:
    print("Ты угадал!")
else:
    print(f"Не угадал, выпало {dice}")
```

Теперь сделайте свою игру в задачах ниже.

> Как проверить игру, если число случайное? При проверке HandCode «подсказывает» модулю `random`, какое число загадать. Поэтому `import random` в решении обязателен — без него программа не узнает `random`.
