---
title: Считаем в цикле
tasks:
  - id: sum-to-n
    title: Сумма до n
    text: |
      Программа спрашивает целое число `n` и выводит сумму всех чисел от 1 до `n`. Например, для `4` ответ — `10`, потому что 1 + 2 + 3 + 4 = 10.
    tests:
      - input: "4"
        output: "10"
      - input: "10"
        output: "55"
      - input: "1"
        output: "1"
      - input: "100"
        output: "5050"
    hints:
      - 'Заведите копилку до цикла: `total = 0`.'
      - 'Перебирайте числа `range(1, n + 1)` и прибавляйте каждое: `total += i`.'
      - 'Выведите `total` после цикла, без отступа.'
    solution: |
      n = int(input("n = "))
      total = 0
      for i in range(1, n + 1):
          total += i
      print(total)
    wrong:
      - |
        n = int(input("n = "))
        total = 0
        for i in range(n):
            total += i
        print(total)
      - |
        n = int(input("n = "))
        total = 0
        for i in range(1, n + 1):
            total += i
            print(total)
  - id: until-zero
    title: До нуля
    text: |
      Программа спрашивает числа, пока не введут `0`. Потом выводит их сумму и сколько чисел было введено (ноль не считается). Например, если ввели `5`, `3`, `2` и `0`:

      ```
      Сумма: 10
      Чисел: 3
      ```
    tests:
      - input: |
          5
          3
          2
          0
        output: |
          Сумма: 10
          Чисел: 3
      - input: |
          -4
          10
          0
        output: |
          Сумма: 6
          Чисел: 2
      - input: "0"
        output: |
          Сумма: 0
          Чисел: 0
    hints:
      - 'Нужны две копилки: `total = 0` для суммы и `count = 0` для количества.'
      - 'Удобно взять `while True:` и выйти по `break`, когда ввели 0.'
      - 'Не забудьте превратить ввод в число: `int(input())`.'
    solution: |
      total = 0
      count = 0
      while True:
          number = int(input("Число: "))
          if number == 0:
              break
          total += number
          count += 1
      print(f"Сумма: {total}")
      print(f"Чисел: {count}")
    wrong:
      - |
        total = 0
        count = 0
        while True:
            number = int(input("Число: "))
            total += number
            count += 1
            if number == 0:
                break
        print(f"Сумма: {total}")
        print(f"Чисел: {count}")
---

Циклы умеют не только повторять, но и **накапливать**: сумму, количество, самое большое значение. Для этого нужна переменная-«копилка».

## Сумма

Посчитаем сумму чисел от 1 до 5:

```python
total = 0
for i in range(1, 6):
    total = total + i
print(total)
```

1. До цикла копилка пустая: `total = 0`.
2. На каждом повторе в неё добавляется очередное число.
3. После цикла в копилке — сумма всех чисел.

## Короткая запись

`total = total + i` пишут так часто, что для этого придумали сокращение `+=`:

```python
total = 0
for i in range(1, 6):
    total += i
print(total)
```

Так же работают `-=`, `*=` и другие: `lives -= 1` уменьшает `lives` на один.

## Счётчик

Копилка может считать, **сколько раз** что-то случилось. Например, сколько в слове букв «а»:

```python
word = input("Слово: ")
count = 0
for letter in word:
    if letter == "а":
        count += 1
print(f"Букв «а»: {count}")
```

## Сумма того, что ввели

Можно копить и то, что вводит человек:

```python
total = 0
for i in range(3):
    price = int(input("Цена покупки: "))
    total += price
print(f"Всего потрачено: {total}")
```

> Копилку заводят **до** цикла. Если написать `total = 0` внутри цикла, она будет обнуляться на каждом повторе.
