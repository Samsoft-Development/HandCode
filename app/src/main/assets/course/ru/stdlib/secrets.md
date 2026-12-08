---
title: Секреты
tasks:
  - id: pin
    title: Случайный ПИН-код
    text: |
      Напишите функцию `make_pin()`: она **возвращает** строку из четырёх случайных цифр, например `"0427"`. Цифры выбирайте модулем `secrets`, а не `random`.

      Программа вызывает функцию и выводит `Ваш ПИН: 0427`.
    starter: |
      import secrets
      import string


      def make_pin():
          pass
    tests:
      - setup: &no-random |
          import random


          def forbidden(*args, **kwargs):
              raise AssertionError("Для секретов нужен модуль secrets, а не random")


          for name in ("random", "randint", "randrange", "choice", "choices", "sample", "shuffle", "uniform"):
              setattr(random, name, forbidden)
        check: |
          lines = _output.splitlines()
          assert len(lines) == 1 and lines[0].startswith("Ваш ПИН: "), "Программа должна вывести одну строку: Ваш ПИН: и четыре цифры"
          shown = lines[0].removeprefix("Ваш ПИН: ")
          assert len(shown) == 4 and shown.isdigit(), f"ПИН-код — это четыре цифры, а выведено: {shown}"
          pins = [make_pin() for i in range(30)]
          assert all(isinstance(pin, str) and len(pin) == 4 and pin.isdigit() for pin in pins), "make_pin() должна возвращать строку ровно из четырёх цифр"
          assert len(set(pins)) > 1, "make_pin() возвращает каждый раз одно и то же: цифры должны быть случайными"
    hints:
      - 'Все цифры собраны в строке `string.digits` — это `"0123456789"`.'
      - 'Одна случайная цифра — `secrets.choice(string.digits)`. Сделайте четыре таких в цикле и склейте в строку.'
    solution: |
      import secrets
      import string


      def make_pin():
          pin = ""
          for i in range(4):
              pin += secrets.choice(string.digits)
          return pin


      print(f"Ваш ПИН: {make_pin()}")
    wrong:
      - |
        import random
        import string


        def make_pin():
            pin = ""
            for i in range(4):
                pin += random.choice(string.digits)
            return pin


        print(f"Ваш ПИН: {make_pin()}")
      - |
        import secrets
        import string

        PIN = ""
        for i in range(4):
            PIN += secrets.choice(string.digits)


        def make_pin():
            return PIN


        print(f"Ваш ПИН: {make_pin()}")
  - id: code
    title: Код подтверждения
    text: |
      Напишите функцию `make_code(length)`: она **возвращает** код из `length` случайных символов — заглавных латинских букв и цифр, например `"7QK2ZD"`. Символы выбирайте модулем `secrets`.

      Программа спрашивает длину кода и выводит `Код: 7QK2ZD`.
    starter: |
      import secrets
      import string


      def make_code(length):
          pass
    tests:
      - input: "6"
        setup: *no-random
        check: |
          import string
          allowed = set(string.ascii_uppercase + string.digits)
          lines = _output.splitlines()
          assert len(lines) == 1 and lines[0].startswith("Код: "), "Программа должна вывести одну строку: Код: и сам код"
          shown = lines[0].removeprefix("Код: ")
          assert len(shown) == 6, f"Для длины 6 код должен быть из 6 символов, а выведено: {shown}"
          for length in (4, 6, 12):
              codes = [make_code(length) for i in range(20)]
              assert all(len(code) == length for code in codes), f"make_code({length}) должна возвращать код длиной {length}"
              assert all(set(code) <= allowed for code in codes), "В коде только заглавные латинские буквы и цифры"
              assert len(set(codes)) > 1, "make_code() возвращает каждый раз одно и то же: символы должны быть случайными"
    hints:
      - 'Нужные символы: `string.ascii_uppercase + string.digits`.'
      - 'Как в задаче про ПИН-код, только символов не 4, а `length`: `for i in range(length):`.'
    solution: |
      import secrets
      import string

      ALPHABET = string.ascii_uppercase + string.digits


      def make_code(length):
          code = ""
          for i in range(length):
              code += secrets.choice(ALPHABET)
          return code


      length = int(input("Длина кода: "))
      print(f"Код: {make_code(length)}")
    wrong:
      - |
        import secrets
        import string

        ALPHABET = string.ascii_uppercase + string.digits


        def make_code(length):
            code = ""
            for i in range(6):
                code += secrets.choice(ALPHABET)
            return code


        length = int(input("Длина кода: "))
        print(f"Код: {make_code(length)}")
      - |
        import secrets
        import string

        ALPHABET = string.ascii_letters + string.digits


        def make_code(length):
            code = ""
            for i in range(length):
                code += secrets.choice(ALPHABET)
            return code


        length = int(input("Длина кода: "))
        print(f"Код: {make_code(length)}")
---

Модуль `random` отлично подходит для игр. Но для паролей, ПИН-кодов и кодов подтверждения он не годится. Для них в Python есть модуль `secrets`.

## Чем плох random для секретов

Вы уже видели: `random` вычисляет числа по формуле. Кто узнает её «зерно», сможет повторить все «случайные» числа — а значит, и ваши пароли. Для игры это не важно, а для пароля — опасно.

`secrets` берёт случайность у самой операционной системы: из шумов железа и событий, которые нельзя предсказать. Повторить такие числа нельзя.

> Правило простое: для игр — `random`, для всего секретного — `secrets`.

## Функции secrets

```python
import secrets

print(secrets.randbelow(10))
print(secrets.choice(["камень", "ножницы", "бумага"]))
print(secrets.token_hex(8))
```

- `randbelow(10)` — случайное целое от 0 до 9;
- `choice` — случайный элемент, как у `random`;
- `token_hex(8)` — случайная строка из 16 шестнадцатеричных символов: годится для секретной ссылки или ключа.

## Наборы символов: string

Чтобы не печатать алфавит вручную, есть модуль `string` с готовыми строками:

```python
import string

print(string.ascii_lowercase)
print(string.ascii_uppercase)
print(string.digits)
print(string.punctuation)
```

`ascii_letters` — большие и маленькие латинские буквы вместе.

## Случайная строка

Случайный код из нескольких символов — это цикл: выбираем символ и приклеиваем к строке:

```python
import secrets
import string

alphabet = string.ascii_lowercase + string.digits
code = ""
for i in range(8):
    code += secrets.choice(alphabet)
print(code)
```

Каждый запуск — новый код, и угадать его нельзя.

**Справочник:** [модуль secrets](docs:library/secrets.html#module-secrets).
