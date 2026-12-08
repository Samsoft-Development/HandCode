---
title: Проект «Рисунок-узор»
tasks:
  - id: rosette
    title: Розетка из квадратов
    text: |
      Напишите функцию `square(size)`: она рисует пером квадрат со стороной `size` и возвращает перо в начальное положение — туда же и тем же «носом».

      Потом нарисуйте розетку: 36 квадратов со стороной 100, а после каждого квадрата поворачивайте перо на 10 градусов.
    starter: |
      import draw


      def square(size):
          # нарисуйте пером квадрат со стороной size
          pass
    tests:
      - check: |
          import math
          assert callable(globals().get("square")), "Нужна функция square(size)"
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 144, f"36 квадратов по 4 стороны — это 144 линии, а нарисовано {len(lines)}"
          assert all(abs(math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"]) - 100) < 0.01 for s in lines), "Сторона каждого квадрата в розетке — 100"
          directions = {round(math.degrees(math.atan2(s["y2"] - s["y1"], s["x2"] - s["x1"]))) % 360 for s in lines[::4]}
          assert len(directions) == 36, "Квадраты лежат друг на друге: после каждого квадрата поверните перо на 10 градусов"
          start = len(_drawing)
          square(50)
          new = [s for s in _drawing[start:] if s["t"] == "line"]
          assert len(new) == 4 and all(abs(math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"]) - 50) < 0.01 for s in new), "square(50) должна рисовать четыре линии длиной 50: сторона — это параметр size"
          assert math.hypot(new[-1]["x2"] - new[0]["x1"], new[-1]["y2"] - new[0]["y1"]) < 0.01, "Квадрат должен замыкаться"
    hints:
      - 'Квадрат пером — это цикл из четырёх шагов: `draw.forward(size)` и `draw.left(90)`.'
      - 'Розетка — второй цикл, уже не внутри функции: `for i in range(36):`, в нём `square(100)` и `draw.left(10)`.'
    solution: |
      import draw


      def square(size):
          for i in range(4):
              draw.forward(size)
              draw.left(90)


      for i in range(36):
          square(100)
          draw.left(10)
    wrong:
      - |
        import draw


        def square(size):
            for i in range(4):
                draw.forward(size)
                draw.left(90)


        for i in range(36):
            square(100)
      - |
        import draw


        def square(size):
            for i in range(4):
                draw.forward(100)
                draw.left(90)


        for i in range(36):
            square(100)
            draw.left(10)
  - id: free
    title: Свой узор
    text: |
      Нарисуйте свой узор — какой захочется. Условия всего два:
      - в рисунке хотя бы 20 фигур: линий, кругов, прямоугольников, многоугольников или надписей;
      - хотя бы 3 разных цвета (считаются и цвет линий, и заливка).

      Используйте цикл и, если хочется, свою функцию. Красивее, чем в решении, — только приветствуется.
    starter: |
      import draw
    tests:
      - check: |
          shapes = [s for s in _drawing if s["t"] in ("line", "rect", "circle", "polygon", "text")]
          assert len(shapes) >= 20, f"В узоре должно быть хотя бы 20 фигур, а сейчас {len(shapes)}"
          colors = {s["color"] for s in shapes} | {s["fill"] for s in shapes if s.get("fill")}
          assert len(colors) >= 3, f"Возьмите хотя бы 3 разных цвета, а сейчас {len(colors)}"
    hints:
      - 'Начните с одной фигуры, а потом повторите её в цикле, каждый раз что-то меняя: место, размер, угол или цвет.'
      - 'Цвета по очереди даёт список и остаток от деления: `draw.color(colors[i % 3])`.'
    solution: |
      import draw

      draw.background("navy")
      colors = ["gold", "orange", "pink"]
      for i in range(36):
          draw.color(colors[i % 3])
          draw.forward(150)
          draw.backward(150)
          draw.left(10)
      draw.fill("yellow")
      draw.circle(0, 0, 30)
    wrong:
      - |
        import draw

        for i in range(36):
            draw.forward(150)
            draw.backward(150)
            draw.left(10)
      - |
        import draw

        draw.color("red")
        draw.circle(0, 0, 50)
        draw.color("green")
        draw.circle(0, 0, 100)
        draw.color("blue")
        draw.circle(0, 0, 150)
---

В этом проекте вы соберёте всё, что знаете о рисовании, вместе с функциями. Функция рисует одну деталь, а цикл повторяет её — и получается узор.

## Функция рисует деталь

Деталь, которая нужна много раз, удобно завернуть в функцию. Например, квадрат пером:

```python
import draw


def square(size):
    for i in range(4):
        draw.forward(size)
        draw.left(90)


square(50)
square(100)
square(150)
```

Один раз написали — и рисуем квадраты любого размера. Функция заканчивает там же, где начала: перо прошло четыре стороны и повернулось на 4 × 90 = 360 градусов. Поэтому следующий квадрат начинается из того же угла.

## Деталь в разных местах

Параметрами функции могут быть координаты. Тогда одну деталь можно поставить куда угодно:

```python
import draw


def flower(x, y, color):
    draw.color("darkgreen")
    draw.line(x, y, x, y - 80)
    draw.color(color)
    draw.fill(color)
    draw.circle(x - 15, y, 15)
    draw.circle(x + 15, y, 15)
    draw.circle(x, y - 15, 15)
    draw.circle(x, y + 15, 15)
    draw.fill("yellow")
    draw.circle(x, y, 10)


draw.background("skyblue")
colors = ["red", "pink", "violet", "orange"]
x = -150
for color in colors:
    flower(x, 50, color)
    x += 100
```

## Деталь с поворотом

Если после каждой детали поворачивать перо, детали ложатся кругом. Двенадцать треугольников, каждый следующий повёрнут на 30 градусов, — и 12 × 30 = 360, полный оборот:

```python
import draw


def triangle(size):
    for i in range(3):
        draw.forward(size)
        draw.left(120)


draw.color("teal")
for i in range(12):
    triangle(120)
    draw.left(30)
```

## Цвета по кругу

Остаток от деления `i % 6` бежит по кругу: 0, 1, 2, 3, 4, 5, 0, 1, … Так цвета из списка повторяются по очереди сколько угодно раз:

```python
import draw

colors = ["red", "orange", "gold", "green", "blue", "purple"]
for i in range(60):
    draw.color(colors[i % 6])
    draw.forward(i * 3)
    draw.left(59)
```

## Как придумать свой узор

1. Нарисуйте одну деталь: круг, квадрат, лепесток, звезду.
2. Заверните её в функцию с параметрами: где рисовать, какого размера, каким цветом.
3. Повторите деталь в цикле и каждый раз что-то меняйте: место, размер, угол или цвет.
4. Поиграйте с числами. Угол 10 вместо 30, размер `i * 2` вместо 100 — и узор становится совсем другим.

> Узор удался? Сохраните его в «Песочнице» под своим именем — пусть останется на память.
