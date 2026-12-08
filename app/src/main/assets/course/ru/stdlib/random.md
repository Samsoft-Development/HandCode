---
title: Случайные числа
tasks:
  - id: coin
    title: Орёл или решка
    text: |
      Программа спрашивает, сколько раз подбросить монету, и подбрасывает её: каждый бросок — `random.choice(["орёл", "решка"])`. Выведите каждый бросок на своей строке, а в конце — итог: `Орлов: 2, решек: 1`.
    starter: |
      import random

      count = int(input("Сколько бросков? "))
    tests:
      - input: "3"
        setup: |
          import random

          flips = iter(["орёл", "решка", "орёл"])


          def fake_choice(items):
              assert sorted(items) == ["орёл", "решка"], 'Монета выбирает из двух вариантов: random.choice(["орёл", "решка"])'
              return next(flips)


          random.choice = fake_choice
        output: |
          орёл
          решка
          орёл
          Орлов: 2, решек: 1
      - input: "2"
        setup: |
          import random

          flips = iter(["решка", "решка"])


          def fake_choice(items):
              assert sorted(items) == ["орёл", "решка"], 'Монета выбирает из двух вариантов: random.choice(["орёл", "решка"])'
              return next(flips)


          random.choice = fake_choice
        output: |
          решка
          решка
          Орлов: 0, решек: 2
    hints:
      - 'Бросайте в цикле `for i in range(count):` и сохраните бросок в переменную: `side = random.choice(["орёл", "решка"])`.'
      - 'Орлы и решки считайте двумя копилками. Сколько решек — можно и не считать: `count - heads`.'
    solution: |
      import random

      count = int(input("Сколько бросков? "))
      heads = 0
      for i in range(count):
          side = random.choice(["орёл", "решка"])
          print(side)
          if side == "орёл":
              heads += 1
      print(f"Орлов: {heads}, решек: {count - heads}")
    wrong:
      - |
        import random

        count = int(input("Сколько бросков? "))
        heads = 0
        for i in range(count):
            print(random.choice(["орёл", "решка"]))
            if random.choice(["орёл", "решка"]) == "орёл":
                heads += 1
        print(f"Орлов: {heads}, решек: {count - heads}")
      - |
        import random

        count = int(input("Сколько бросков? "))
        side = random.choice(["орёл", "решка"])
        heads = 0
        for i in range(count):
            print(side)
            if side == "орёл":
                heads += 1
        print(f"Орлов: {heads}, решек: {count - heads}")
  - id: teams
    title: Жеребьёвка
    text: |
      Программа спрашивает имена игроков через пробел, перемешивает их через `random.shuffle` и делит на две команды: первая половина перемешанного списка — первая команда, остальные — вторая. Если игроков нечётное число, во второй команде на одного больше.

      Выведите команды в виде:

      ```
      Команда 1: Гоша, Вика
      Команда 2: Борис, Аня
      ```
    tests:
      - input: "Аня Борис Вика Гоша"
        setup: &reverse-shuffle |
          import random


          def fake_shuffle(items):
              items.reverse()


          random.shuffle = fake_shuffle
        output: |
          Команда 1: Гоша, Вика
          Команда 2: Борис, Аня
      - input: "Аня Борис Вика Гоша Дина"
        setup: *reverse-shuffle
        output: |
          Команда 1: Дина, Гоша
          Команда 2: Вика, Борис, Аня
    hints:
      - '`random.shuffle(names)` перемешивает сам список и ничего не возвращает: писать `names = random.shuffle(names)` нельзя.'
      - 'Половина — `half = len(names) // 2`, первая команда — срез `names[:half]`, вторая — `names[half:]`.'
      - 'Имена через запятую склеит `", ".join(...)`.'
    solution: |
      import random

      names = input("Игроки: ").split()
      random.shuffle(names)
      half = len(names) // 2
      print("Команда 1: " + ", ".join(names[:half]))
      print("Команда 2: " + ", ".join(names[half:]))
    wrong:
      - |
        import random

        names = input("Игроки: ").split()
        half = len(names) // 2
        print("Команда 1: " + ", ".join(names[:half]))
        print("Команда 2: " + ", ".join(names[half:]))
      - |
        import random

        names = input("Игроки: ").split()
        random.shuffle(names)
        half = len(names) // 2 + 1
        print("Команда 1: " + ", ".join(names[:half]))
        print("Команда 2: " + ", ".join(names[half:]))
---

Случайность нужна в играх, жеребьёвках, викторинах. В модуле `random` для этого много функций — вот самые полезные.

## Случайное число

```python
import random

print(random.randint(1, 6))
print(random.randrange(0, 100, 10))
print(random.random())
```

- `randint(1, 6)` — целое от 1 до 6, оба края включены;
- `randrange(0, 100, 10)` — как `range`: одно из 0, 10, 20, … 90;
- `random()` — дробное число от 0 до 1 (единица не включена).

## Случайный элемент

`choice` выбирает один элемент из списка или строки:

```python
import random

fruits = ["яблоко", "груша", "слива"]
print(random.choice(fruits))
print(random.choice("АБВГД"))
```

## Перемешать и выбрать несколько

`shuffle` перемешивает сам список — как колоду карт. Он ничего не возвращает: список меняется на месте. А `sample` выбирает несколько **разных** элементов и возвращает их новым списком:

```python
import random

cards = ["6", "7", "8", "9", "10", "В", "Д", "К", "Т"]
random.shuffle(cards)
print(cards)

numbers = list(range(1, 50))
print(sorted(random.sample(numbers, 6)))
```

Второй пример — лотерея «6 из 49»: шесть разных номеров.

## Почему случайность «ненастоящая»

Компьютер не бросает монету: числа он вычисляет по формуле из начального числа, «зерна». Задайте зерно сами через `seed` — и «случайные» числа будут каждый раз одинаковыми:

```python
import random

random.seed(7)
print(random.randint(1, 100), random.randint(1, 100))
random.seed(7)
print(random.randint(1, 100), random.randint(1, 100))
```

Для игр это не страшно. А вот для паролей такая предсказуемость опасна — об этом урок про модуль `secrets`.

**Справочник:** [модуль random](docs:library/random.html#module-random).
