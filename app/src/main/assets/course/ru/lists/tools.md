---
title: Помощники для списков
tasks:
  - id: marks
    title: Оценки за четверть
    text: |
      Программа спрашивает оценки в одной строке через пробел и выводит среднюю оценку (округлённую до десятых), лучшую и худшую. Например, для `5 4 5 3 4`:

      ```
      Средняя: 4.2
      Лучшая: 5
      Худшая: 3
      ```
    tests:
      - input: "5 4 5 3 4"
        output: |
          Средняя: 4.2
          Лучшая: 5
          Худшая: 3
      - input: "5 4 4"
        output: |
          Средняя: 4.3
          Лучшая: 5
          Худшая: 4
      - input: "3"
        output: |
          Средняя: 3.0
          Лучшая: 3
          Худшая: 3
    hints:
      - 'Сначала соберите оценки в список чисел: переберите `input().split()` и добавляйте `int(part)`.'
      - 'Средняя — это `sum(marks) / len(marks)`, округлить до десятых: `round(..., 1)`.'
      - 'Лучшую и худшую найдут `max` и `min`.'
    solution: |
      marks = []
      for part in input("Оценки: ").split():
          marks.append(int(part))
      average = round(sum(marks) / len(marks), 1)
      print(f"Средняя: {average}")
      print(f"Лучшая: {max(marks)}")
      print(f"Худшая: {min(marks)}")
    wrong:
      - |
        marks = []
        for part in input("Оценки: ").split():
            marks.append(int(part))
        average = sum(marks) / len(marks)
        print(f"Средняя: {average}")
        print(f"Лучшая: {max(marks)}")
        print(f"Худшая: {min(marks)}")
      - |
        marks = []
        for part in input("Оценки: ").split():
            marks.append(int(part))
        average = round(sum(marks) / len(marks), 1)
        print(f"Средняя: {average}")
        print(f"Лучшая: {min(marks)}")
        print(f"Худшая: {max(marks)}")
  - id: top3
    title: Три лучших результата
    text: |
      Программа спрашивает целые числа в одной строке через пробел — результаты игроков. Выведите три самых больших, от большего к меньшему, каждое на своей строке. Чисел всегда не меньше трёх.

      Например, для `5 9 1 7 3`:

      ```
      9
      7
      5
      ```
    tests:
      - input: "5 9 1 7 3"
        output: |
          9
          7
          5
      - input: "10 9 8 100"
        output: |
          100
          10
          9
      - input: "4 4 2 4"
        output: |
          4
          4
          4
    hints:
      - 'Соберите числа в список. Обязательно превращайте их в `int`: строки сортируются как слова, и `"100"` окажется меньше `"9"`.'
      - '`sorted(scores, reverse=True)` даёт новый список от большего к меньшему.'
      - 'Первые три элемента — срез `[:3]`. Выведите их циклом.'
    solution: |
      scores = []
      for part in input("Результаты: ").split():
          scores.append(int(part))
      for score in sorted(scores, reverse=True)[:3]:
          print(score)
    wrong:
      - |
        scores = input("Результаты: ").split()
        for score in sorted(scores, reverse=True)[:3]:
            print(score)
      - |
        scores = []
        for part in input("Результаты: ").split():
            scores.append(int(part))
        for score in sorted(scores)[:3]:
            print(score)
---

Для списков чисел в Python есть готовые помощники. Многое, что раньше считали циклом, они делают одной строкой.

## Сумма, наименьшее, наибольшее

```python
marks = [5, 4, 5, 3, 4]
print(sum(marks))
print(min(marks))
print(max(marks))
print(sum(marks) / len(marks))
```

Последняя строка — среднее: сумма, делённая на количество.

Дробное число часто нужно округлить. `round` округляет до нужного числа знаков после точки:

```python
average = 21 / 5
print(round(average))
print(round(10 / 3, 1))
print(round(10 / 3, 2))
```

## Сортировка

`sorted` возвращает новый список, отсортированный по возрастанию. С `reverse=True` — по убыванию:

```python
numbers = [5, 1, 4, 2, 3]
print(sorted(numbers))
print(sorted(numbers, reverse=True))
print(numbers)
```

Исходный список при этом не меняется. А метод `sort` сортирует сам список:

```python
numbers = [5, 1, 4, 2, 3]
numbers.sort()
print(numbers)
```

Строки сортируются по алфавиту:

```python
print(sorted(["груша", "яблоко", "банан"]))
```

## Убрать элемент

`remove` убирает элемент по значению, а `pop` — по номеру и возвращает его. Без номера `pop` забирает последний элемент:

```python
fruits = ["яблоко", "банан", "груша", "киви"]
fruits.remove("банан")
print(fruits)
last = fruits.pop()
print(last)
print(fruits)
```

Если убрать то, чего нет, Python сообщит об ошибке:

```python error
fruits = ["яблоко", "груша"]
fruits.remove("банан")
```

Поэтому сначала проверяют: `if "банан" in fruits:`.

## Сколько раз и где

`count` считает, сколько раз значение встречается в списке, а `index` находит его номер:

```python
marks = [5, 4, 5, 3, 5]
print(marks.count(5))
print(marks.index(3))
```

**Справочник:** [sum](docs:library/functions.html#sum), [min](docs:library/functions.html#min), [max](docs:library/functions.html#max), [round](docs:library/functions.html#round) и [sorted](docs:library/functions.html#sorted).
