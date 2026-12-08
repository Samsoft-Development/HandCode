---
title: Строки
tasks:
  - id: line
    title: Линия
    text: |
      Выведите линию из 30 знаков `=`. Не набирайте их вручную: пусть строку повторит Python.
    tests:
      - output: "=============================="
    hints:
      - 'Строку можно умножить на число: `"ab" * 3` даст `ababab`.'
    solution: |
      print("=" * 30)
    wrong:
      - |
        print("=" * 20)
  - id: glue
    title: Склейка
    text: |
      В заготовке две переменные. Выведите две строки:

      1. обе части, склеенные вместе без пробела;
      2. сколько букв получилось в склеенном слове.

      ```
      HandCode
      8
      ```
    starter: |
      first = "Hand"
      second = "Code"
    tests:
      - output: |
          HandCode
          8
    hints:
      - 'Строки склеивает знак `+`.'
      - 'Длину строки считает `len`: `len("кот")` — это 3.'
      - 'Можно сначала положить склеенное слово в переменную: `word = first + second`.'
    solution: |
      first = "Hand"
      second = "Code"
      word = first + second
      print(word)
      print(len(word))
    wrong:
      - |
        first = "Hand"
        second = "Code"
        print(first, second)
        print(len(first, second))
      - |
        first = "Hand"
        second = "Code"
        print(first + second)
        print(len(first))
---

Текст в Python называется **строкой**. Строку пишут в кавычках: `"кот"` или `'кот'`.

## Склеивание и повтор

Знак `+` склеивает строки. Пробелы он сам не ставит, поэтому их добавляют вручную:

```python
first = "Привет"
second = "мир"
print(first + ", " + second + "!")
```

Знак `*` повторяет строку несколько раз:

```python
print("ха" * 3)
print("-" * 20)
```

## Длина строки

Функция `len` считает, сколько символов в строке. Пробелы и знаки препинания тоже считаются:

```python
print(len("Python"))
print(len("Привет, мир!"))
```

## Текст и число — разные вещи

`"5"` в кавычках — это строка из одного символа. `5` без кавычек — число. Посмотрите на разницу:

```python
print("5" + "5")
print(5 + 5)
```

Строку и число сложить нельзя — Python не знает, склеивать их или складывать:

```python error
age = 13
print("Мне " + age + " лет")
```

Если нужно, число можно превратить в строку функцией `str`:

```python
age = 13
print("Мне " + str(age) + " лет")
```

Или просто перечислить значения через запятую в `print` — он сам выведет и строки, и числа:

```python
age = 13
print("Мне", age, "лет")
```

**Справочник:** [строки](docs:tutorial/introduction.html#text).
