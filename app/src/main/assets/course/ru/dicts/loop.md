---
title: Перебор словаря
tasks:
  - id: receipt
    title: Чек
    text: |
      Покупатель вводит покупки по одной в виде `товар цена`, например `хлеб 300`. Пустая строка — конец ввода. Каждый товар встречается один раз.

      Соберите покупки в словарь, а потом выведите чек: каждый товар на своей строке в виде `хлеб — 300` (в том порядке, в котором вводили) и последней строкой — `Итого: ...`.
    tests:
      - input: "хлеб 300\nмолоко 450\nсыр 1900\n\n"
        output: |
          хлеб — 300
          молоко — 450
          сыр — 1900
          Итого: 2650
      - input: "чай 800\n\n"
        output: |
          чай — 800
          Итого: 800
    hints:
      - 'Строку `хлеб 300` разделит `split()`: `name, price = line.split()`. Цену не забудьте превратить в число.'
      - 'Пополняйте словарь: `cart[name] = int(price)`.'
      - 'Чек — цикл `for name, price in cart.items():`, а итог — `sum(cart.values())`.'
    solution: |
      cart = {}
      while True:
          line = input("Товар и цена: ")
          if line == "":
              break
          name, price = line.split()
          cart[name] = int(price)
      for name, price in cart.items():
          print(f"{name} — {price}")
      print(f"Итого: {sum(cart.values())}")
    wrong:
      - |
        cart = {}
        while True:
            line = input("Товар и цена: ")
            if line == "":
                break
            name, price = line.split()
            cart[name] = price
        for name, price in cart.items():
            print(f"{name} — {price}")
        print(f"Итого: {sum(cart.values())}")
      - |
        cart = {}
        while True:
            line = input("Товар и цена: ")
            if line == "":
                break
            name, price = line.split()
            cart[name] = int(price)
        for name in cart:
            print(f"{name} — {cart[name]}")
  - id: best
    title: Лучший результат
    text: |
      Напишите функцию `best(scores)`. Она получает словарь «имя → очки» и **возвращает** имя того, у кого очков больше всех. Если таких несколько, верните того, кто в словаре раньше.

      Например, `best({"Аня": 5, "Борис": 7, "Вика": 6})` возвращает `"Борис"`.
    starter: |
      def best(scores):
          pass
    tests:
      - check: |
          assert best({"Аня": 5, "Борис": 7, "Вика": 6}) == "Борис", 'best({"Аня": 5, "Борис": 7, "Вика": 6}) должна вернуть "Борис"'
          assert best({"Гоша": 10}) == "Гоша", 'Если в словаре один человек, вернуть нужно его имя'
          assert best({"Аня": 3, "Борис": 9, "Вика": 9}) == "Борис", 'При равных очках побеждает тот, кто в словаре раньше'
          assert best({"Аня": -2, "Борис": -5}) == "Аня", 'Очки бывают и отрицательными: best({"Аня": -2, "Борис": -5}) должна вернуть "Аня"'
    hints:
      - 'Заведите «лучшее имя» `winner = None` и переберите пары: `for name, score in scores.items():`.'
      - 'Имя меняется, если это первый человек или его очки больше: `if winner is None or score > scores[winner]:`.'
      - 'Строгое `>`, а не `>=`: при равных очках остаётся тот, кто раньше.'
    solution: |
      def best(scores):
          winner = None
          for name, score in scores.items():
              if winner is None or score > scores[winner]:
                  winner = name
          return winner
    wrong:
      - |
        def best(scores):
            winner = None
            for name, score in scores.items():
                if winner is None or score >= scores[winner]:
                    winner = name
            return winner
      - |
        def best(scores):
            top = 0
            winner = None
            for name, score in scores.items():
                if score > top:
                    top = score
                    winner = name
            return winner
      - |
        def best(scores):
            return max(scores.values())
  - id: invert
    title: Наоборот
    text: |
      Напишите функцию `invert(words)`. Она получает словарь «слово → перевод» и **возвращает новый** словарь «перевод → слово».

      Например, `invert({"cat": "кошка", "dog": "собака"})` возвращает `{"кошка": "cat", "собака": "dog"}`. Исходный словарь менять не нужно.
    starter: |
      def invert(words):
          pass
    tests:
      - check: |
          assert invert({"cat": "кошка", "dog": "собака"}) == {"кошка": "cat", "собака": "dog"}, 'invert({"cat": "кошка", "dog": "собака"}) должна вернуть {"кошка": "cat", "собака": "dog"}'
          assert invert({}) == {}, 'Для пустого словаря — пустой словарь'
          original = {"один": "one"}
          invert(original)
          assert original == {"один": "one"}, 'Исходный словарь должен остаться прежним'
    hints:
      - 'Заведите пустой словарь `result = {}` и переберите пары исходного: `for word, translation in words.items():`.'
      - 'В новом словаре ключ и значение меняются местами: `result[translation] = word`.'
    solution: |
      def invert(words):
          result = {}
          for word, translation in words.items():
              result[translation] = word
          return result
    wrong:
      - |
        def invert(words):
            result = {}
            for word, translation in words.items():
                result[word] = translation
            return result
      - |
        def invert(words):
            for word in list(words):
                words[words.pop(word)] = word
            return words
---

Словарь можно перебрать циклом `for`, как список. Только перебирает он ключи.

## Цикл по ключам

```python
ages = {"Аня": 14, "Борис": 15, "Вика": 13}
for name in ages:
    print(name, "—", ages[name])
```

Переменная `name` по очереди получает ключи, а значение берём по ключу: `ages[name]`.

## Цикл по парам

Удобнее сразу получать и ключ, и значение. Это делает `items()`, а в цикле пишут **две** переменные через запятую:

```python
ages = {"Аня": 14, "Борис": 15, "Вика": 13}
for name, age in ages.items():
    print(f"{name}: {age} лет")
```

Каждый шаг цикла получает пару, и Python раскладывает её по двум переменным: первая — ключ, вторая — значение.

Так же можно разложить и список из двух частей — это удобно при разборе строк:

```python
name, price = "хлеб 300".split()
print(name)
print(int(price) * 2)
```

## По алфавиту

Пары идут в том порядке, в котором их добавляли. Чтобы перебрать ключи по алфавиту, используйте `sorted`:

```python
ages = {"Вика": 13, "Аня": 14, "Борис": 15}
for name in sorted(ages):
    print(name, ages[name])
```

## Поиск самого большого

Самое большое значение найдёт `max(ages.values())`. А чтобы узнать, **чьё** оно, переберите пары и запоминайте лучшего:

```python
ages = {"Аня": 14, "Борис": 15, "Вика": 13}
oldest = None
for name, age in ages.items():
    if oldest is None or age > ages[oldest]:
        oldest = name
print("Старше всех:", oldest)
```

`None` значит «пока никого». Первый же человек становится лучшим, а дальше его сменит только тот, кто старше.

**Справочник:** [перебор словаря](docs:tutorial/datastructures.html#looping-techniques).
