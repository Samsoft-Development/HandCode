---
title: Методы строк
tasks:
  - id: shout
    title: Громкий ответ
    text: |
      Программа спрашивает фразу и выводит её заглавными буквами с восклицательным знаком в конце. Пробелы по краям фразы нужно убрать. Например, для `  привет  ` ответ такой:

      ```
      ПРИВЕТ!
      ```
    tests:
      - input: "  привет  "
        output: "ПРИВЕТ!"
      - input: "как дела"
        output: "КАК ДЕЛА!"
      - input: "Python  "
        output: "PYTHON!"
    hints:
      - 'Пробелы по краям убирает `strip()`, заглавные буквы делает `upper()`.'
      - 'Методы можно писать один за другим: `phrase.strip().upper()`.'
    solution: |
      phrase = input("Фраза: ")
      print(phrase.strip().upper() + "!")
    wrong:
      - |
        phrase = input("Фраза: ")
        print(phrase.upper() + "!")
      - |
        phrase = input("Фраза: ")
        print(phrase.strip() + "!")
  - id: commas
    title: Через запятую
    text: |
      Программа спрашивает слова через пробел и выводит их через запятую с пробелом. На второй строке — сколько было слов:

      ```
      мама, мыла, раму
      Слов: 3
      ```

      Лишние пробелы между словами и по краям не должны мешать.
    tests:
      - input: "мама мыла раму"
        output: |
          мама, мыла, раму
          Слов: 3
      - input: "   один    два  "
        output: |
          один, два
          Слов: 2
      - input: "Python"
        output: |
          Python
          Слов: 1
    hints:
      - '`split()` без скобок внутри делит строку по любым пробелам и сам выбрасывает лишние.'
      - 'Обратно склеивает `", ".join(words)`.'
      - 'Сколько слов, считает `len(words)`.'
    solution: |
      words = input("Слова: ").split()
      print(", ".join(words))
      print(f"Слов: {len(words)}")
    wrong:
      - |
        words = input("Слова: ").split(" ")
        print(", ".join(words))
        print(f"Слов: {len(words)}")
      - |
        text = input("Слова: ")
        print(text.replace(" ", ", "))
        print(f"Слов: {len(text.split())}")
  - id: sum-line
    title: Числа в одной строке
    text: |
      Программа спрашивает целые числа в одной строке через пробел и выводит их сумму. Например, для `3 5 10` ответ — `18`.
    tests:
      - input: "3 5 10"
        output: "18"
      - input: "7"
        output: "7"
      - input: "1 2 3 4 5 6 7 8 9 10"
        output: "55"
      - input: "100 -50 -50"
        output: "0"
    hints:
      - '`input().split()` даёт список строк, например `["3", "5", "10"]`.'
      - 'Переберите его циклом и прибавляйте к копилке каждое число, превратив его в `int`.'
    solution: |
      total = 0
      for part in input("Числа: ").split():
          total += int(part)
      print(total)
    wrong:
      - |
        parts = input("Числа: ").split()
        print(int(parts[0]) + int(parts[-1]))
      - |
        total = 0
        for part in input("Числа: ").split():
            total = int(part)
        print(total)
---

Вы уже знаете метод списка `append`. У строк тоже есть методы, и очень полезные. Их пишут через точку после строки или переменной.

## Большие и маленькие буквы

```python
name = "Аня Петрова"
print(name.upper())
print(name.lower())
```

`upper` делает все буквы заглавными, `lower` — строчными. Это удобно, чтобы сравнивать ответы, не обращая внимания на регистр:

```python
answer = input("Продолжить? ")
if answer.lower() == "да":
    print("Продолжаем")
else:
    print("Стоп")
```

## Пробелы по краям

На телефоне легко случайно поставить лишний пробел. `strip` убирает пробелы в начале и в конце строки:

```python
text = "   привет   "
print("[" + text + "]")
print("[" + text.strip() + "]")
```

## Замена и подсчёт

`replace` заменяет кусочек строки на другой, а `count` считает, сколько раз кусочек встречается:

```python
text = "мама мыла раму"
print(text.replace("м", "п"))
print(text.count("м"))
```

## Разрезать и склеить

`split` разрезает строку на слова и возвращает **список**:

```python
words = "яблоко банан груша".split()
print(words)
print(len(words))
```

Если в скобках указать символ, строка разрежется по нему: `"1,2,3".split(",")`.

Обратную работу делает `join`: склеивает список строк в одну. Перед точкой пишут, что поставить между частями:

```python
words = ["яблоко", "банан", "груша"]
print(", ".join(words))
print(" + ".join(words))
```

## Строка не меняется

Метод не меняет саму строку, а возвращает новую. Чтобы сохранить результат, его кладут в переменную:

```python
word = "кот"
word.upper()
print(word)
word = word.upper()
print(word)
```

## Несколько чисел в одной строке

С `split` можно спросить сразу несколько чисел. Каждый кусочек — строка, поэтому его превращают в число:

```python
numbers = []
for part in input("Числа через пробел: ").split():
    numbers.append(int(part))
print(numbers)
```

**Справочник:** [методы строк](docs:library/stdtypes.html#string-methods).
