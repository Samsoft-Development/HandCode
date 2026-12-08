---
title: Где живут переменные
tasks:
  - id: score
    title: Почините счёт
    text: |
      Программа в заготовке должна набрать 10 и 5 очков и вывести `15`, но падает с ошибкой. Запустите её и прочитайте объяснение ошибки.

      Исправьте программу без `global`: пусть функция `add_points(score, points)` получает текущий счёт и очки и **возвращает** новый счёт. Программа сохраняет то, что вернула функция, и в конце выводит `15`.
    starter: |
      score = 0

      def add_points(points):
          score += points

      add_points(10)
      add_points(5)
      print(score)
    tests:
      - output: "15"
        check: |
          assert add_points(1, 2) == 3, "add_points(1, 2) должна вернуть 3"
          assert add_points(100, 0) == 100, "add_points(100, 0) должна вернуть 100"
    hints:
      - 'Заголовок функции: `def add_points(score, points):`, а в теле — `return score + points`.'
      - 'Функция ничего не меняет сама. Новый счёт нужно сохранить: `score = add_points(score, 10)`.'
    solution: |
      def add_points(score, points):
          return score + points

      score = 0
      score = add_points(score, 10)
      score = add_points(score, 5)
      print(score)
    wrong:
      - |
        def add_points(score, points):
            return score + points

        score = 0
        add_points(score, 10)
        add_points(score, 5)
        print(score)
      - |
        score = 0

        def add_points(points):
            global score
            score += points

        add_points(10)
        add_points(5)
        print(score)
---

У каждой функции есть свои переменные. Параметры и всё, что создано внутри функции, живут только в ней. Их называют **локальными** — «местными».

```python
def make_greeting(name):
    text = f"Привет, {name}!"
    return text

print(make_greeting("Аня"))
```

Снаружи переменных `name` и `text` нет: они исчезают, как только функция закончила работу.

```python error
def make_greeting(name):
    text = f"Привет, {name}!"
    return text

make_greeting("Аня")
print(text)
```

Чтобы получить результат функции, его возвращают через `return`, а не достают из её переменных.

## Одинаковые имена не мешают

Раз у функции свои переменные, внутри можно спокойно использовать имена, которые уже есть снаружи. Это разные переменные:

```python
def count_down(n):
    while n > 0:
        print(n)
        n -= 1
    print("Старт!")

n = 3
count_down(n)
print(f"Снаружи n по-прежнему {n}")
```

Функция уменьшала свою `n` до нуля, а внешняя `n` осталась тройкой.

## Читать можно, менять — нет

Функция может **прочитать** переменную, созданную снаружи:

```python
greeting = "Здравствуйте"

def greet(name):
    print(f"{greeting}, {name}!")

greet("Борис")
```

Но если внутри функции что-то этой переменной присвоить, Python решит, что это новая локальная переменная. А раз она ещё пустая, к ней нечего прибавить:

```python error
count = 0

def add_one():
    count += 1

add_one()
print(count)
```

Есть слово `global`, которое разрешает функции менять внешнюю переменную. Но им лучше не пользоваться: в большой программе уже не понять, кто и когда поменял переменную. Надёжнее передать значение в параметре и вернуть новое через `return`:

```python
def add_one(count):
    return count + 1

count = 0
count = add_one(count)
count = add_one(count)
print(count)
```

> Правило простое: всё, что нужно функции, — в параметры; всё, что она насчитала, — в `return`.

**Справочник:** [области видимости](docs:tutorial/classes.html#tut-scopes).
