---
title: Перебор и пополнение
tasks:
  - id: numbers
    title: Пять чисел
    text: |
      Программа спрашивает пять целых чисел, по одному в строке, и складывает их в список. Потом выводит сам список и сумму чисел.

      Например, для чисел 3, 1, 4, 1 и 5:

      ```
      [3, 1, 4, 1, 5]
      Сумма: 14
      ```
    tests:
      - input: |
          3
          1
          4
          1
          5
        output: |
          [3, 1, 4, 1, 5]
          Сумма: 14
      - input: |
          10
          -2
          0
          7
          100
        output: |
          [10, -2, 0, 7, 100]
          Сумма: 115
    hints:
      - 'Начните с пустого списка: `numbers = []`.'
      - 'Пять раз спросите число и добавьте его: `numbers.append(int(input()))`. Без `int` в списке окажутся строки.'
      - 'Сумму посчитайте копилкой: переберите список циклом `for` и прибавляйте каждое число.'
    solution: |
      numbers = []
      for i in range(5):
          numbers.append(int(input("Число: ")))
      total = 0
      for number in numbers:
          total += number
      print(numbers)
      print(f"Сумма: {total}")
    wrong:
      - |
        numbers = []
        for i in range(5):
            numbers.append(input("Число: "))
        print(numbers)
        print("Сумма: 14")
      - |
        numbers = []
        for i in range(5):
            numbers.append(int(input("Число: ")))
        total = 0
        for number in numbers:
            total = number
        print(numbers)
        print(f"Сумма: {total}")
  - id: guests
    title: Список гостей
    text: |
      На праздник пускают только тех, кто есть в списке `guests`. Программа спрашивает имя. Если оно в списке, выведите `Проходите, Борис!` — с этим именем. Если нет — `Вас нет в списке`.
    starter: |
      guests = ["Аня", "Борис", "Вика"]
    tests:
      - input: "Борис"
        output: "Проходите, Борис!"
      - input: "Вика"
        output: "Проходите, Вика!"
      - input: "Дима"
        output: "Вас нет в списке"
      - input: "аня"
        output: "Вас нет в списке"
    hints:
      - 'Проверить, есть ли значение в списке, помогает `in`: `name in guests`.'
      - 'Это условие ставят прямо в `if`.'
    solution: |
      guests = ["Аня", "Борис", "Вика"]
      name = input("Ваше имя: ")
      if name in guests:
          print(f"Проходите, {name}!")
      else:
          print("Вас нет в списке")
    wrong:
      - |
        guests = ["Аня", "Борис", "Вика"]
        name = input("Ваше имя: ")
        if name == guests[0]:
            print(f"Проходите, {name}!")
        else:
            print("Вас нет в списке")
      - |
        guests = ["Аня", "Борис", "Вика"]
        name = input("Ваше имя: ")
        if name not in guests:
            print(f"Проходите, {name}!")
        else:
            print("Вас нет в списке")
---

Цикл `for` умеет перебирать строку по буквам. Так же он перебирает и список — по элементам:

```python
fruits = ["яблоко", "банан", "груша"]
for fruit in fruits:
    print(f"Сегодня в меню: {fruit}")
```

На каждом повторе в переменной `fruit` лежит очередной элемент списка.

## Пополнение списка

Список можно начать пустым — `[]` — и добавлять в него элементы по одному. Это делает `append`:

```python
names = []
names.append("Аня")
names.append("Борис")
print(names)
print(len(names))
```

`append` пишут через точку после имени списка. Такие функции, которые принадлежат значению, называют **методами**. Метод `append` добавляет элемент в конец списка.

Чаще всего список пополняют в цикле, например тем, что вводит человек:

```python
words = []
while True:
    word = input("Слово (пустая строка — конец): ")
    if word == "":
        break
    words.append(word)
print(f"Слов в списке: {len(words)}")
print(words)
```

## Есть ли в списке

Слово `in` проверяет, есть ли значение в списке. Получается `True` или `False`:

```python
fruits = ["яблоко", "банан", "груша"]
print("банан" in fruits)
print("киви" in fruits)
```

Обычно `in` ставят в условие. Обратная проверка — `not in`:

```python
fruits = ["яблоко", "банан", "груша"]
if "киви" not in fruits:
    print("Киви нет, добавляю")
    fruits.append("киви")
print(fruits)
```

> `in` сравнивает точно, с учётом больших и маленьких букв: `"Аня"` и `"аня"` для Python — разные строки.

**Справочник:** [ещё о списках](docs:tutorial/datastructures.html#more-on-lists).
