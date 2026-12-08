---
title: Перо
tasks:
  - id: square
    title: Квадрат пером
    text: |
      Нарисуйте пером квадрат со стороной 100. Используйте `draw.forward` и `draw.left`, а не `draw.rect` и не `draw.line`.
    starter: |
      import draw
    tests:
      - check: |
          import math
          assert any(s["t"] == "pen" for s in _drawing), "Рисуйте пером: draw.forward и draw.left"
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 4, f"У квадрата четыре стороны, а нарисовано линий: {len(lines)}"
          for s in lines:
              length = math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"])
              assert abs(length - 100) < 0.01, "Каждая сторона квадрата должна быть длиной 100"
          for a, b in zip(lines, lines[1:]):
              dot = (a["x2"] - a["x1"]) * (b["x2"] - b["x1"]) + (a["y2"] - a["y1"]) * (b["y2"] - b["y1"])
              assert abs(dot) < 0.01, "Соседние стороны квадрата должны идти под прямым углом: поворот на 90"
          last, first = lines[-1], lines[0]
          assert abs(last["x2"] - first["x1"]) < 0.01 and abs(last["y2"] - first["y1"]) < 0.01, "Квадрат должен замкнуться: перо возвращается туда, откуда начало"
    hints:
      - 'Одна сторона и поворот: `draw.forward(100)`, затем `draw.left(90)`.'
      - 'Повторите эти две строки четыре раза — или поставьте их в цикл `for i in range(4):`.'
    solution: |
      import draw

      for i in range(4):
          draw.forward(100)
          draw.left(90)
    wrong:
      - |
        import draw

        for i in range(4):
            draw.forward(100)
            draw.left(80)
      - |
        import draw

        for i in range(3):
            draw.forward(100)
            draw.left(90)
      - |
        import draw

        draw.rect(0, 0, 100, 100)
  - id: triangle
    title: Треугольник
    text: |
      Нарисуйте пером равносторонний треугольник со стороной 150: у него все три стороны равны.
    starter: |
      import draw
    tests:
      - check: |
          import math
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 3, f"У треугольника три стороны, а нарисовано линий: {len(lines)}"
          for s in lines:
              length = math.hypot(s["x2"] - s["x1"], s["y2"] - s["y1"])
              assert abs(length - 150) < 0.01, "Каждая сторона треугольника должна быть длиной 150"
          last, first = lines[-1], lines[0]
          assert abs(last["x2"] - first["x1"]) < 0.01 and abs(last["y2"] - first["y1"]) < 0.01, "Треугольник не замкнулся. Проверьте угол поворота: перо поворачивает не на угол треугольника, а на 180 минус этот угол"
    hints:
      - 'Перо поворачивает на **внешний** угол. Чтобы обойти фигуру и вернуться, всего нужно повернуться на 360 градусов.'
      - 'У треугольника три поворота, значит каждый — `360 / 3 = 120` градусов.'
      - '`for i in range(3):` — `draw.forward(150)` и `draw.left(120)`.'
    solution: |
      import draw

      for i in range(3):
          draw.forward(150)
          draw.left(120)
    wrong:
      - |
        import draw

        for i in range(3):
            draw.forward(150)
            draw.left(60)
      - |
        import draw

        for i in range(3):
            draw.forward(100)
            draw.left(120)
  - id: steps
    title: Лесенка
    text: |
      Нарисуйте пером лесенку из пяти ступенек. Каждая ступенька — шаг вверх на 40 и шаг вправо на 40. Начните с того, что поднимите перо и перенесите его в точку `(-100, -100)`, а затем опустите.

      Первая линия идёт вверх: от `(-100, -100)` до `(-100, -60)`.
    starter: |
      import draw
    tests:
      - check: |
          lines = [s for s in _drawing if s["t"] == "line"]
          assert len(lines) == 10, f"У пяти ступенек 10 линий: 5 вверх и 5 вправо. А нарисовано: {len(lines)}"
          first = lines[0]
          assert (round(first["x1"]), round(first["y1"])) == (-100, -100), "Лесенка начинается в точке (-100, -100). Перо нужно перенести туда поднятым: draw.penup(), draw.goto(...), draw.pendown()"
          x, y = -100, -100
          for i, s in enumerate(lines):
              if i % 2 == 0:
                  y += 40
              else:
                  x += 40
              assert (round(s["x2"]), round(s["y2"])) == (x, y), f"Линия {i + 1} должна закончиться в точке ({x}, {y})"
    hints:
      - 'Перенести перо, не рисуя: `draw.penup()`, `draw.goto(-100, -100)`, `draw.pendown()`.'
      - 'Перо смотрит вправо. Чтобы пойти вверх, поверните его: `draw.left(90)`.'
      - 'Ступенька: `forward(40)`, `right(90)`, `forward(40)`, `left(90)`. Повторите пять раз.'
    solution: |
      import draw

      draw.penup()
      draw.goto(-100, -100)
      draw.pendown()
      draw.left(90)
      for i in range(5):
          draw.forward(40)
          draw.right(90)
          draw.forward(40)
          draw.left(90)
    wrong:
      - |
        import draw

        draw.goto(-100, -100)
        draw.left(90)
        for i in range(5):
            draw.forward(40)
            draw.right(90)
            draw.forward(40)
            draw.left(90)
      - |
        import draw

        draw.penup()
        draw.goto(-100, -100)
        draw.pendown()
        draw.left(90)
        for i in range(5):
            draw.forward(40)
            draw.right(90)
            draw.forward(40)
---

Есть и другой способ рисовать: не по координатам, а командами для **пера**. Представьте, что по холсту ползёт черепашка с карандашом. Ей можно сказать «иди вперёд на 100 шагов» или «повернись налево». Где она прошла, остаётся линия.

Перо начинает в центре холста и смотрит вправо. Его видно на холсте — маленький треугольник.

```python
import draw

draw.forward(100)
draw.left(90)
draw.forward(50)
```

- `draw.forward(n)` — пройти вперёд на `n` шагов;
- `draw.backward(n)` — отойти назад, не поворачиваясь;
- `draw.left(угол)` — повернуться налево на угол в градусах;
- `draw.right(угол)` — повернуться направо.

> Такие же команды есть в модуле `turtle` в Python на компьютере. Всё, чему вы научитесь здесь, пригодится и там.

## Квадрат

Квадрат — это четыре раза «вперёд и повернуть на 90 градусов». Повторение — работа для цикла:

```python
import draw

for i in range(4):
    draw.forward(120)
    draw.left(90)
```

## На какой угол поворачивать

Перо, обойдя фигуру, возвращается туда, откуда начало, и смотрит туда же. Значит, всего оно поворачивается на полный круг — 360 градусов. Если у фигуры `n` углов, каждый поворот — `360 / n`:

```python
import draw

for i in range(6):
    draw.forward(80)
    draw.left(360 / 6)
```

Это шестиугольник. А если поворачивать сильнее, получится звезда:

```python
import draw

draw.color("gold")
draw.width(4)
for i in range(5):
    draw.forward(200)
    draw.right(144)
```

## Перенести, не рисуя

Иногда перо нужно перенести в другое место без линии. Его поднимают, переносят и опускают:

- `draw.penup()` — поднять перо: дальше оно ходит, не рисуя;
- `draw.pendown()` — опустить перо: дальше снова рисует;
- `draw.goto(x, y)` — пойти прямо в точку `(x, y)`.

```python
import draw

for x in [-150, -50, 50]:
    draw.penup()
    draw.goto(x, 0)
    draw.pendown()
    for i in range(4):
        draw.forward(60)
        draw.left(90)
```

Три квадрата в ряд. Без `penup` их соединили бы лишние линии.

> Цвет, заливка и толщина работают и для пера: `draw.color("red")` перед `forward` — и линия будет красной.
