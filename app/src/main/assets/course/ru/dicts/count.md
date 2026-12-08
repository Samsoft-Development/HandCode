---
title: Подсчёт
tasks:
  - id: votes
    title: Голосование
    text: |
      Класс выбирает старосту. Программа принимает голоса — по одному имени на строке, пустая строка — конец голосования.

      Потом выводит каждого кандидата и число его голосов в виде `Аня: 3` — в том порядке, в котором кандидаты впервые появились. Последней строкой — `Победитель: Аня`. Если у нескольких поровну, побеждает тот, кто появился раньше.
    tests:
      - input: "Аня\nБорис\nАня\nВика\nАня\nБорис\n\n"
        output: |
          Аня: 3
          Борис: 2
          Вика: 1
          Победитель: Аня
      - input: "Гоша\nДина\nДина\nГоша\n\n"
        output: |
          Гоша: 2
          Дина: 2
          Победитель: Гоша
      - input: "Ева\nЖеня\nЖеня\n\n"
        output: |
          Ева: 1
          Женя: 2
          Победитель: Женя
    hints:
      - 'Копилка голосов — словарь: `votes[name] = votes.get(name, 0) + 1`.'
      - 'Победителя ищите перебором пар, как в уроке «Перебор словаря». При равенстве его не меняйте: сравнение строгое, `>`.'
    solution: |
      votes = {}
      while True:
          name = input("Голос за: ")
          if name == "":
              break
          votes[name] = votes.get(name, 0) + 1
      winner = None
      for name, count in votes.items():
          print(f"{name}: {count}")
          if winner is None or count > votes[winner]:
              winner = name
      print(f"Победитель: {winner}")
    wrong:
      - |
        votes = {}
        while True:
            name = input("Голос за: ")
            if name == "":
                break
            votes[name] = 1
        winner = None
        for name, count in votes.items():
            print(f"{name}: {count}")
            if winner is None or count > votes[winner]:
                winner = name
        print(f"Победитель: {winner}")
      - |
        votes = {}
        while True:
            name = input("Голос за: ")
            if name == "":
                break
            votes[name] = votes.get(name, 0) + 1
        winner = None
        for name, count in votes.items():
            print(f"{name}: {count}")
            if winner is None or count >= votes[winner]:
                winner = name
        print(f"Победитель: {winner}")
  - id: letters
    title: Буквы в слове
    text: |
      Программа спрашивает слово и выводит, сколько раз в нём встречается каждая буква. Каждая буква — один раз, в порядке первого появления, в виде `м: 2`.

      Например, для слова `мама`:

      ```
      м: 2
      а: 2
      ```
    tests:
      - input: "мама"
        output: |
          м: 2
          а: 2
      - input: "программа"
        output: |
          п: 1
          р: 2
          о: 1
          г: 1
          а: 2
          м: 2
      - input: "я"
        output: "я: 1"
    hints:
      - 'Строку можно перебрать циклом по буквам: `for letter in word:`.'
      - 'Считайте в словарь: `counts[letter] = counts.get(letter, 0) + 1`.'
      - 'Выводите после подсчёта — циклом по словарю, а не по слову: иначе буквы повторятся.'
    solution: |
      word = input("Слово: ")
      counts = {}
      for letter in word:
          counts[letter] = counts.get(letter, 0) + 1
      for letter, count in counts.items():
          print(f"{letter}: {count}")
    wrong:
      - |
        word = input("Слово: ")
        counts = {}
        for letter in word:
            counts[letter] = counts.get(letter, 0) + 1
        for letter in word:
            print(f"{letter}: {counts[letter]}")
      - |
        word = input("Слово: ")
        for letter in word:
            print(f"{letter}: {word.count(letter)}")
---

Словарь отлично считает: сколько раз встречается каждое слово, сколько голосов у каждого кандидата, сколько раз выпала каждая грань кубика.

## Словарь-копилка

Ключ — то, что считаем, значение — сколько раз оно встретилось. Встретили снова — прибавляем единицу:

```python
fruits = ["яблоко", "груша", "яблоко", "слива", "яблоко", "груша"]
counts = {}
for fruit in fruits:
    if fruit in counts:
        counts[fruit] += 1
    else:
        counts[fruit] = 1
print(counts)
```

Первый раз фрукта ещё нет в словаре, поэтому начинаем с единицы. Дальше прибавляем.

## Короче — через get

То же самое в одну строку: `get` вернёт 0 для того, что ещё не встречалось:

```python
fruits = ["яблоко", "груша", "яблоко", "слива", "яблоко", "груша"]
counts = {}
for fruit in fruits:
    counts[fruit] = counts.get(fruit, 0) + 1
for fruit, count in counts.items():
    print(f"{fruit}: {count}")
```

## Слова в тексте

Так считают слова. Чтобы «Кот» и «кот» считались одним словом, сначала переведите текст в маленькие буквы:

```python
text = "Кот видит кота а кот видит мышь"
counts = {}
for word in text.lower().split():
    counts[word] = counts.get(word, 0) + 1
print(counts)
print("Слово «кот» встретилось", counts["кот"], "раза")
```

## Кубик

А так можно проверить, честно ли падает кубик:

```python
import random

counts = {}
for i in range(600):
    side = random.randint(1, 6)
    counts[side] = counts.get(side, 0) + 1
for side in sorted(counts):
    print(side, counts[side])
```

У честного кубика каждая грань выпадает примерно 100 раз из 600.

**Справочник:** [метод get](docs:library/stdtypes.html#dict.get).
