---
title: Циклы в рисунках
tasks:
  - id: polygon
    title: Любой многоугольник
    text: |
      Программа спрашивает целое число `n` — сколько у фигуры сторон — и рисует пером правильный многоугольник: `n` сторон длиной 80, все углы одинаковые.

      Для `3` получится треугольник, для `4` — квадрат, для `8` — восьмиугольник.
    starter: |
      import draw

      n = int(input("Сколько сторон? "))
    tests:
      - input: "5"
        check: |
          import math
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 5, f"Для 5 сторон нужно 5 линий, а нарисовано {len(lines)}"
          assert all(abs(math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"]) - 80) < 0.01 for s in lines), "Каждая сторона должна быть длиной 80"
          assert math.hypot(lines[-1]["x2"] - lines[0]["x1"], lines[-1]["y2"] - lines[0]["y1"]) < 0.01, "Фигура не замкнулась: поворачивать нужно на 360 / n градусов"
      - input: "3"
        check: |
          import math
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 3, f"Для 3 сторон нужно 3 линии, а нарисовано {len(lines)}"
          assert all(abs(math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"]) - 80) < 0.01 for s in lines), "Каждая сторона должна быть длиной 80"
          assert math.hypot(lines[-1]["x2"] - lines[0]["x1"], lines[-1]["y2"] - lines[0]["y1"]) < 0.01, "Фигура не замкнулась: поворачивать нужно на 360 / n градусов"
      - input: "8"
        check: |
          import math
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 8, f"Для 8 сторон нужно 8 линий, а нарисовано {len(lines)}"
          assert all(abs(math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"]) - 80) < 0.01 for s in lines), "Каждая сторона должна быть длиной 80"
          assert math.hypot(lines[-1]["x2"] - lines[0]["x1"], lines[-1]["y2"] - lines[0]["y1"]) < 0.01, "Фигура не замкнулась: поворачивать нужно на 360 / n градусов"
    hints:
      - 'Сторон `n`, значит и повторов цикла `n`: `for i in range(n):`.'
      - 'Поворот после каждой стороны — `360 / n` градусов.'
    solution: |
      import draw

      n = int(input("Сколько сторон? "))
      for i in range(n):
          draw.forward(80)
          draw.left(360 / n)
    wrong:
      - |
        import draw

        n = int(input("Сколько сторон? "))
        for i in range(n):
            draw.forward(80)
            draw.left(360 / 5)
      - |
        import draw

        n = int(input("Сколько сторон? "))
        for i in range(n):
            draw.forward(80)
            draw.left(180 - 360 / n)
  - id: row
    title: Ряд кругов
    text: |
      Нарисуйте циклом пять кругов радиусом 20 в ряд на линии `y = 0`. Центр первого — в точке `(-160, 0)`, каждый следующий на 80 правее: `-160`, `-80`, `0`, `80`, `160`.
    starter: |
      import draw
    tests:
      - check: |
          circles = [s for s in _drawing if s["t"] == "circle"]
          assert len(circles) == 5, f"Нужно пять кругов, а нарисовано {len(circles)}"
          assert all(s["r"] == 20 for s in circles), "Радиус каждого круга — 20"
          centers = [(s["x"], s["y"]) for s in circles]
          assert centers == [(-160, 0), (-80, 0), (0, 0), (80, 0), (160, 0)], f"Центры кругов должны быть в точках (-160, 0), (-80, 0), (0, 0), (80, 0), (160, 0) — по порядку слева направо"
    hints:
      - 'Числа -160, -80, 0, 80, 160 даёт `range(-160, 161, 80)`.'
      - 'Можно и по-другому: `for i in range(5):` и центр `x = -160 + i * 80`.'
    solution: |
      import draw

      for x in range(-160, 161, 80):
          draw.circle(x, 0, 20)
    wrong:
      - |
        import draw

        for x in range(-160, 160, 80):
            draw.circle(x, 0, 20)
      - |
        import draw

        for i in range(5):
            draw.circle(i * 80, 0, 20)
  - id: rainbow
    title: Радуга
    text: |
      Нарисуйте «радугу-мишень»: шесть залитых кругов с центром `(0, 0)`. Самый большой — радиусом 180, каждый следующий на 25 меньше. Цвета заливки по порядку, от большого к маленькому, — из списка в заготовке.

      Рисуйте от большого круга к маленькому: иначе большой закроет маленькие.
    starter: |
      import draw

      colors = ["red", "orange", "yellow", "green", "blue", "purple"]
    tests:
      - check: |
          circles = [s for s in _drawing if s["t"] == "circle"]
          assert len(circles) == 6, f"Нужно шесть кругов, а нарисовано {len(circles)}"
          assert [s["r"] for s in circles] == [180, 155, 130, 105, 80, 55], "Радиусы по порядку: 180, 155, 130, 105, 80, 55"
          codes = ["#ff0000", "#ffa500", "#ffff00", "#008000", "#0000ff", "#800080"]
          assert [s["fill"] for s in circles] == codes, "Заливка кругов — по порядку цветов из списка colors"
    hints:
      - 'Переберите список цветов: `for color in colors:`.'
      - 'Заведите радиус до цикла: `r = 180`, а в цикле после каждого круга уменьшайте его: `r -= 25`.'
      - 'В цикле: `draw.fill(color)`, затем `draw.circle(0, 0, r)`.'
    solution: |
      import draw

      colors = ["red", "orange", "yellow", "green", "blue", "purple"]
      r = 180
      for color in colors:
          draw.fill(color)
          draw.circle(0, 0, r)
          r -= 25
    wrong:
      - |
        import draw

        colors = ["red", "orange", "yellow", "green", "blue", "purple"]
        r = 55
        for color in colors:
            draw.fill(color)
            draw.circle(0, 0, r)
            r += 25
      - |
        import draw

        colors = ["red", "orange", "yellow", "green", "blue", "purple"]
        r = 180
        for color in colors:
            draw.circle(0, 0, r)
            draw.fill(color)
            r -= 25
---

Главная сила рисования программой — циклы. Человеку нарисовать сто одинаковых кругов скучно, а для цикла это одна строка.

## Ряд фигур

Переменная цикла может быть координатой:

```python
import draw

for x in range(-150, 151, 50):
    draw.circle(x, 0, 20)
```

Круг ставится в точки -150, -100, … 150 — через каждые 50 шагов.

## Растущие фигуры

Переменная цикла может быть и размером:

```python
import draw

for r in range(10, 200, 15):
    draw.circle(0, 0, r)
```

## Цвета из списка

Цикл по списку цветов раскрашивает фигуры по очереди:

```python
import draw

colors = ["red", "orange", "gold", "green", "blue"]
x = -160
for color in colors:
    draw.fill(color)
    draw.rect(x, -40, 60, 80)
    x += 70
```

## Сетка

Цикл внутри цикла рисует сетку — ряды и столбцы:

```python
import draw

for x in range(-150, 151, 60):
    for y in range(-150, 151, 60):
        draw.circle(x, y, 10)
```

Для каждого `x` внутренний цикл перебирает все `y`. Получается 6 × 6 = 36 кругов.

## Пером в цикле

С пером циклы рисуют спирали. Здесь каждая следующая линия длиннее предыдущей:

```python
import draw

draw.color("purple")
for i in range(60):
    draw.forward(i * 5)
    draw.left(91)
```

Поменяйте угол `91` на `89`, `120` или `144` — получатся совсем другие узоры.

> Рисунок не получился с первого раза? Уменьшите число повторов до двух-трёх и посмотрите, что делает каждый шаг цикла.
