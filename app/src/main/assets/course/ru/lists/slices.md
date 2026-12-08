---
title: Индексы и срезы
tasks:
  - id: initials
    title: Инициал и фамилия
    text: |
      Программа спрашивает имя, потом фамилию и выводит первую букву имени с точкой и фамилию. Например, для `Александр` и `Пушкин`:

      ```
      А. Пушкин
      ```
    tests:
      - input: |
          Александр
          Пушкин
        output: "А. Пушкин"
      - input: |
          Анна
          Ахматова
        output: "А. Ахматова"
      - input: |
          Лев
          Толстой
        output: "Л. Толстой"
    hints:
      - 'Первая буква строки `name` — `name[0]`.'
      - 'Соберите ответ f-строкой: `f"{name[0]}. {surname}"`.'
    solution: |
      name = input("Имя: ")
      surname = input("Фамилия: ")
      print(f"{name[0]}. {surname}")
    wrong:
      - |
        name = input("Имя: ")
        surname = input("Фамилия: ")
        print(f"{name[1]}. {surname}")
      - |
        name = input("Имя: ")
        surname = input("Фамилия: ")
        print(f"{name[:2]}. {surname}")
  - id: palindrome
    title: Перевёртыш
    text: |
      Программа спрашивает слово и выводит его задом наперёд. На следующей строке — `Палиндром`, если слово читается одинаково с обеих сторон, и `Не палиндром`, если нет.

      ```
      ток
      Не палиндром
      ```

      Это ответ для слова `кот`. А для слова `шалаш` будет `шалаш` и `Палиндром`.
    tests:
      - input: "кот"
        output: |
          ток
          Не палиндром
      - input: "шалаш"
        output: |
          шалаш
          Палиндром
      - input: "топот"
        output: |
          топот
          Палиндром
      - input: "дом"
        output: |
          мод
          Не палиндром
    hints:
      - 'Строку задом наперёд даёт срез с шагом -1: `word[::-1]`.'
      - 'Сравните перевёрнутое слово с исходным: `if word == word[::-1]:`.'
    solution: |
      word = input("Слово: ")
      reverse = word[::-1]
      print(reverse)
      if word == reverse:
          print("Палиндром")
      else:
          print("Не палиндром")
    wrong:
      - |
        word = input("Слово: ")
        print(word[::-1])
        if word == word:
            print("Палиндром")
        else:
            print("Не палиндром")
      - |
        word = input("Слово: ")
        print(word)
        if word == word[::-1]:
            print("Палиндром")
        else:
            print("Не палиндром")
---

Номера есть не только у элементов списка, но и у букв строки. Работают они так же:

```python
word = "Python"
print(word[0])
print(word[1])
print(word[-1])
```

## Срезы

Можно взять не один элемент, а кусок подряд — **срез**. В скобках пишут, с какого номера начать и на каком остановиться. Как и в `range`, второй номер в срез **не входит**:

```python
word = "Python"
print(word[0:2])
print(word[2:6])
```

Если начало или конец не указать, срез пойдёт от самого начала или до самого конца:

```python
word = "Python"
print(word[:3])
print(word[3:])
print(word[-2:])
```

Срезы работают и со списками. Получается новый список:

```python
numbers = [10, 20, 30, 40, 50]
print(numbers[1:3])
print(numbers[:2])
print(numbers[-2:])
```

## Шаг

Третье число в срезе — шаг, как в `range`. Шаг `2` берёт каждый второй элемент, а шаг `-1` идёт задом наперёд:

```python
word = "Python"
print(word[::2])
print(word[::-1])
```

## Строку не изменить

Элемент списка можно заменить. А букву в строке — нельзя:

```python error
word = "кот"
word[0] = "р"
```

Вместо этого собирают новую строку из кусочков старой:

```python
word = "кот"
word = "р" + word[1:]
print(word)
```

**Справочник:** [операции со списками и строками](docs:library/stdtypes.html#common-sequence-operations).
