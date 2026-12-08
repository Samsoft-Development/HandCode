---
title: Проект «Генератор паролей»
tasks:
  - id: generator
    title: Генератор паролей
    text: |
      Напишите функцию `make_password(length)`. Она **возвращает** случайный пароль длиной `length` из латинских букв и цифр, в котором обязательно есть хотя бы одна маленькая буква, хотя бы одна большая и хотя бы одна цифра. Символы выбирайте модулем `secrets`.

      Если `length` меньше 8, функция выбрасывает `ValueError` с текстом `Пароль должен быть не короче 8 символов`.

      Программа спрашивает длину и выводит `Пароль: aZ3kQ9xT…` или текст ошибки.
    starter: |
      import secrets
      import string

      ALPHABET = string.ascii_letters + string.digits


      def make_password(length):
          pass
    tests:
      - input: "12"
        setup: &no-random |
          import random


          def forbidden(*args, **kwargs):
              raise AssertionError("Для паролей нужен модуль secrets, а не random")


          for name in ("random", "randint", "randrange", "choice", "choices", "sample", "shuffle", "uniform"):
              setattr(random, name, forbidden)
        check: |
          import string
          allowed = set(string.ascii_letters + string.digits)


          def problem(password, length):
              if not isinstance(password, str) or len(password) != length:
                  return f"длина пароля должна быть {length}"
              if not set(password) <= allowed:
                  return "в пароле только латинские буквы и цифры"
              has_lower = has_upper = has_digit = False
              for symbol in password:
                  has_lower = has_lower or symbol.islower()
                  has_upper = has_upper or symbol.isupper()
                  has_digit = has_digit or symbol.isdigit()
              if not (has_lower and has_upper and has_digit):
                  return f"в пароле {password} должны быть маленькая буква, большая буква и цифра"
              return None


          lines = _output.splitlines()
          assert len(lines) == 1 and lines[0].startswith("Пароль: "), "Программа должна вывести одну строку: Пароль: и сам пароль"
          shown_problem = problem(lines[0].removeprefix("Пароль: "), 12)
          assert shown_problem is None, f"Выведенный пароль не подходит: {shown_problem}"
          passwords = [make_password(8) for i in range(50)]
          for password in passwords:
              found = problem(password, 8)
              assert found is None, f"make_password(8) вернула плохой пароль: {found}"
          assert len(set(passwords)) > 1, "make_password() возвращает каждый раз одно и то же"
          try:
              make_password(5)
          except ValueError as error:
              assert str(error) == "Пароль должен быть не короче 8 символов", "Текст ошибки: Пароль должен быть не короче 8 символов"
          else:
              assert False, "make_password(5) должна выбросить ValueError: пароль короче 8 символов"
      - input: "5"
        setup: *no-random
        output: "Пароль должен быть не короче 8 символов"
    hints:
      - 'Сначала проверьте длину: `if length < 8: raise ValueError(...)`.'
      - 'Пароль собирайте, как код в уроке «Секреты». А потом проверьте его: циклом по символам и методами `islower()`, `isupper()`, `isdigit()`.'
      - 'Если пароль не прошёл проверку — сделайте новый. Удобно так: `while True:` → собрать пароль → если он хороший, `return password`.'
    solution: |
      import secrets
      import string

      ALPHABET = string.ascii_letters + string.digits


      def is_strong(password):
          has_lower = False
          has_upper = False
          has_digit = False
          for symbol in password:
              if symbol.islower():
                  has_lower = True
              elif symbol.isupper():
                  has_upper = True
              elif symbol.isdigit():
                  has_digit = True
          return has_lower and has_upper and has_digit


      def make_password(length):
          if length < 8:
              raise ValueError("Пароль должен быть не короче 8 символов")
          while True:
              password = ""
              for i in range(length):
                  password += secrets.choice(ALPHABET)
              if is_strong(password):
                  return password


      length = int(input("Длина пароля: "))
      try:
          print(f"Пароль: {make_password(length)}")
      except ValueError as error:
          print(error)
    wrong:
      - |
        import secrets
        import string

        ALPHABET = string.ascii_letters + string.digits


        def make_password(length):
            if length < 8:
                raise ValueError("Пароль должен быть не короче 8 символов")
            password = ""
            for i in range(length):
                password += secrets.choice(ALPHABET)
            return password


        length = int(input("Длина пароля: "))
        try:
            print(f"Пароль: {make_password(length)}")
        except ValueError as error:
            print(error)
      - |
        import random
        import string

        ALPHABET = string.ascii_letters + string.digits


        def make_password(length):
            if length < 8:
                raise ValueError("Пароль должен быть не короче 8 символов")
            while True:
                password = ""
                for i in range(length):
                    password += random.choice(ALPHABET)
                if password.lower() != password and password.upper() != password:
                    return password


        length = int(input("Длина пароля: "))
        try:
            print(f"Пароль: {make_password(length)}")
        except ValueError as error:
            print(error)
  - id: strength
    title: Надёжность пароля
    text: |
      Напишите функцию `strength(password)`, которая оценивает пароль и **возвращает** одно из слов:

      - `"слабый"` — если пароль короче 8 символов;
      - `"надёжный"` — если в нём 8 символов или больше и есть хотя бы три вида символов из четырёх: маленькие буквы, большие буквы, цифры, другие символы (например, `!` или `_`);
      - `"средний"` — во всех остальных случаях.
    starter: |
      def strength(password):
          pass
    tests:
      - check: |
          cases = {
              "abc": "слабый",
              "Abc1!": "слабый",
              "abcdefgh": "средний",
              "12345678": "средний",
              "abcdEFGH": "средний",
              "abcdEF12": "надёжный",
              "пароль123!": "надёжный",
              "ABC_DEF_123": "надёжный",
          }
          for password, expected in cases.items():
              got = strength(password)
              assert got == expected, f'strength("{password}") должна вернуть "{expected}", а вернула {got!r}'
    hints:
      - 'Короткий пароль сразу слабый: `if len(password) < 8: return "слабый"`.'
      - 'Четыре флажка-переменные `False` и цикл по символам. «Другой символ» — тот, что не буква и не цифра: `not symbol.isalnum()`.'
      - '`True` при сложении считается единицей: `kinds = has_lower + has_upper + has_digit + has_other`.'
    solution: |
      def strength(password):
          if len(password) < 8:
              return "слабый"
          has_lower = False
          has_upper = False
          has_digit = False
          has_other = False
          for symbol in password:
              if symbol.islower():
                  has_lower = True
              elif symbol.isupper():
                  has_upper = True
              elif symbol.isdigit():
                  has_digit = True
              else:
                  has_other = True
          kinds = has_lower + has_upper + has_digit + has_other
          if kinds >= 3:
              return "надёжный"
          return "средний"
    wrong:
      - |
        def strength(password):
            if len(password) <= 8:
                return "слабый"
            has_lower = False
            has_upper = False
            has_digit = False
            has_other = False
            for symbol in password:
                if symbol.islower():
                    has_lower = True
                elif symbol.isupper():
                    has_upper = True
                elif symbol.isdigit():
                    has_digit = True
                else:
                    has_other = True
            kinds = has_lower + has_upper + has_digit + has_other
            if kinds >= 3:
                return "надёжный"
            return "средний"
      - |
        def strength(password):
            if len(password) < 8:
                return "слабый"
            has_letter = False
            has_digit = False
            has_other = False
            for symbol in password:
                if symbol.isalpha():
                    has_letter = True
                elif symbol.isdigit():
                    has_digit = True
                else:
                    has_other = True
            kinds = has_letter + has_digit + has_other
            if kinds >= 3:
                return "надёжный"
            return "средний"
---

В этом проекте вы напишете настоящий генератор надёжных паролей — и программу, которая оценивает пароль. Пригодится всё: функции, циклы, ошибки и модуль `secrets`.

## Каким должен быть пароль

Надёжный пароль:

- длинный — не меньше 8 символов, а лучше 12 и больше;
- из разных видов символов: маленьких и больших букв, цифр;
- случайный: не имя, не дата рождения, не `qwerty`.

Подобрать пароль перебором тем труднее, чем он длиннее и чем больше разных символов в нём может быть.

## Какой это символ

У строки есть методы, которые отвечают «да» или «нет»:

```python
for symbol in "aZ7!":
    print(symbol, symbol.islower(), symbol.isupper(), symbol.isdigit(), symbol.isalnum())
```

- `islower()` — маленькая буква;
- `isupper()` — большая буква;
- `isdigit()` — цифра;
- `isalnum()` — буква или цифра. Если `False` — это «другой» символ: знак препинания, пробел, `_`.

## Флажки

Чтобы узнать, есть ли в пароле цифра, заведите переменную-флажок: сначала `False`, а встретили цифру — `True`:

```python
password = "secret42"
has_digit = False
for symbol in password:
    if symbol.isdigit():
        has_digit = True
print("Есть цифра:", has_digit)
```

## Сделать заново, если не вышло

Случайный пароль может случайно оказаться без цифр. Тогда проще всего сделать новый — и так, пока не получится хороший. Это цикл `while True` с `return` внутри функции:

```python
import secrets


def roll_until_six():
    tries = 0
    while True:
        tries += 1
        if secrets.randbelow(6) + 1 == 6:
            return tries


print("Шестёрка выпала с попытки", roll_until_six())
```

`return` сразу заканчивает и цикл, и функцию.

> Генератор готов? Запустите его в «Песочнице» и сделайте себе пароль. Только не используйте один пароль на разных сайтах.

**Справочник:** [наборы символов в модуле string](docs:library/string.html#string-constants).
