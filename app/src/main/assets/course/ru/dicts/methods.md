---
title: Методы словаря
tasks:
  - id: translator
    title: Переводчик
    text: |
      В заготовке есть словарик: английское слово → русское. Программа спрашивает фразу на английском и переводит её слово за словом. Слова, которых нет в словарике, остаются как есть.

      Например, `my cat and dog` превращается в `my кошка and собака`.
    starter: |
      words = {"cat": "кошка", "dog": "собака", "house": "дом", "sun": "солнце", "big": "большой"}
      phrase = input("Фраза: ")
    tests:
      - input: "cat dog"
        output: "кошка собака"
      - input: "my cat and dog"
        output: "my кошка and собака"
      - input: "the big sun and the big house"
        output: "the большой солнце and the большой дом"
    hints:
      - 'Разделите фразу на слова: `phrase.split()`.'
      - '`words.get(word, word)` вернёт перевод, а если перевода нет — само слово.'
      - 'Переведённые слова соберите в список и склейте через пробел: `" ".join(result)`.'
    solution: |
      words = {"cat": "кошка", "dog": "собака", "house": "дом", "sun": "солнце", "big": "большой"}
      phrase = input("Фраза: ")
      result = []
      for word in phrase.split():
          result.append(words.get(word, word))
      print(" ".join(result))
    wrong:
      - |
        words = {"cat": "кошка", "dog": "собака", "house": "дом", "sun": "солнце", "big": "большой"}
        phrase = input("Фраза: ")
        result = []
        for word in phrase.split():
            result.append(words[word])
        print(" ".join(result))
      - |
        words = {"cat": "кошка", "dog": "собака", "house": "дом", "sun": "солнце", "big": "большой"}
        phrase = input("Фраза: ")
        result = []
        for word in phrase.split():
            if word in words:
                result.append(words[word])
        print(" ".join(result))
  - id: stock
    title: Склад
    text: |
      В заготовке — склад фруктов: название → сколько ящиков осталось. Покупатель называет фрукт и забирает один ящик.

      Если фрукт есть на складе (ящиков больше нуля), уменьшите их число на один и выведите, например, `Продано: яблоки. Осталось: 9`. Иначе — `Нет в наличии`. Фрукта может вовсе не быть в словаре — тогда тоже `Нет в наличии`.
    starter: |
      stock = {"яблоки": 10, "груши": 5, "сливы": 0}
      fruit = input("Фрукт: ")
    tests:
      - input: "яблоки"
        output: "Продано: яблоки. Осталось: 9"
      - input: "груши"
        output: "Продано: груши. Осталось: 4"
      - input: "сливы"
        output: "Нет в наличии"
      - input: "бананы"
        output: "Нет в наличии"
    hints:
      - '`stock.get(fruit, 0)` даёт число ящиков, а для незнакомого фрукта — 0.'
      - 'Продать один ящик: `stock[fruit] -= 1`.'
    solution: |
      stock = {"яблоки": 10, "груши": 5, "сливы": 0}
      fruit = input("Фрукт: ")
      if stock.get(fruit, 0) > 0:
          stock[fruit] -= 1
          print(f"Продано: {fruit}. Осталось: {stock[fruit]}")
      else:
          print("Нет в наличии")
    wrong:
      - |
        stock = {"яблоки": 10, "груши": 5, "сливы": 0}
        fruit = input("Фрукт: ")
        if stock[fruit] > 0:
            stock[fruit] -= 1
            print(f"Продано: {fruit}. Осталось: {stock[fruit]}")
        else:
            print("Нет в наличии")
      - |
        stock = {"яблоки": 10, "груши": 5, "сливы": 0}
        fruit = input("Фрукт: ")
        if fruit in stock:
            stock[fruit] -= 1
            print(f"Продано: {fruit}. Осталось: {stock[fruit]}")
        else:
            print("Нет в наличии")
---

У словаря, как у строки и списка, есть свои методы. Самые нужные — в этом уроке.

## get — достать без ошибки

`get` возвращает значение по ключу, а если ключа нет — `None` или то, что указано вторым:

```python
phones = {"Аня": "555-12-34"}
print(phones.get("Аня"))
print(phones.get("Гоша"))
print(phones.get("Гоша", "нет номера"))
```

Это короче, чем проверка через `if ... in ...`, и программа не падает с `KeyError`.

## Удалить пару

`pop` удаляет ключ и возвращает его значение. А `del` просто удаляет:

```python
phones = {"Аня": "555-12-34", "Борис": "555-56-78", "Вика": "555-00-11"}
number = phones.pop("Аня")
print("Удалили номер", number)
del phones["Борис"]
print(phones)
```

Удалять ключ, которого нет, нельзя: снова будет `KeyError`. Поэтому сначала проверяйте через `in`.

## Ключи, значения, пары

`keys()` даёт все ключи, `values()` — все значения, `items()` — пары:

```python
prices = {"хлеб": 300, "молоко": 450, "сыр": 1900}
print(list(prices.keys()))
print(list(prices.values()))
print(sum(prices.values()))
print(max(prices.values()))
```

`list(...)` здесь нужен только для красивой печати. А `sum`, `max` и `min` работают и без него — как со списком.

Порядок пар в словаре — тот, в котором их добавляли.

**Справочник:** [методы словаря](docs:library/stdtypes.html#typesmapping).
