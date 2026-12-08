---
title: Цвета
tasks:
  - id: flag
    title: Трёхцветный флаг
    text: |
      Нарисуйте флаг Армении: три горизонтальные полосы одна над другой — сверху красная, посередине синяя, снизу оранжевая.

      Каждая полоса — прямоугольник шириной 300 и высотой 60, левый край у всех на `x = -150`. Нижние углы полос: у красной `y = 30`, у синей `y = -30`, у оранжевой `y = -90`.
    starter: |
      import draw
    tests:
      - check: |
          rects = [s for s in _drawing if s["t"] == "rect"]
          assert len(rects) == 3, f"Нужно три полосы-прямоугольника, а нарисовано {len(rects)}"
          for s in rects:
              assert (s["x"], s["w"], s["h"]) == (-150, 300, 60), "Каждая полоса: левый край -150, ширина 300, высота 60"
          fills = {s["y"]: s["fill"] for s in rects}
          assert set(fills) == {30, -30, -90}, "Нижние углы полос: y = 30, y = -30 и y = -90"
          assert fills[30] == "#ff0000", 'Верхняя полоса должна быть залита красным: draw.fill("red")'
          assert fills[-30] == "#0000ff", 'Средняя полоса должна быть залита синим: draw.fill("blue")'
          assert fills[-90] == "#ffa500", 'Нижняя полоса должна быть залита оранжевым: draw.fill("orange")'
    hints:
      - 'Перед каждой полосой задайте её заливку: `draw.fill("red")`, потом `draw.rect(...)`.'
      - 'Верхняя полоса: `draw.rect(-150, 30, 300, 60)`. Две другие — такие же, только ниже.'
      - 'Чтобы у полос не было чёрной обводки, задайте `draw.color` тем же цветом, что и заливку. Проверка этого не требует.'
    solution: |
      import draw

      draw.fill("red")
      draw.color("red")
      draw.rect(-150, 30, 300, 60)

      draw.fill("blue")
      draw.color("blue")
      draw.rect(-150, -30, 300, 60)

      draw.fill("orange")
      draw.color("orange")
      draw.rect(-150, -90, 300, 60)
    wrong:
      - |
        import draw

        draw.color("red")
        draw.rect(-150, 30, 300, 60)
        draw.color("blue")
        draw.rect(-150, -30, 300, 60)
        draw.color("orange")
        draw.rect(-150, -90, 300, 60)
      - |
        import draw

        draw.fill("orange")
        draw.rect(-150, 30, 300, 60)
        draw.fill("blue")
        draw.rect(-150, -30, 300, 60)
        draw.fill("red")
        draw.rect(-150, -90, 300, 60)
  - id: night
    title: Ночное небо
    text: |
      Нарисуйте ночь:

      - фон холста — тёмно-синий (`navy`);
      - луна — круг, залитый жёлтым (`yellow`), с центром в точке `(100, 100)` и радиусом 50;
      - внизу белым цветом напишите `Спокойной ночи!` — где именно, решайте сами.
    starter: |
      import draw
    tests:
      - check: |
          assert {"t": "background", "color": "#000080"} in _drawing, 'Фон холста: draw.background("navy")'
          moons = [s for s in _drawing if s["t"] == "circle" and (s["x"], s["y"], s["r"]) == (100, 100, 50)]
          assert moons, "Луна — круг с центром (100, 100) и радиусом 50"
          assert moons[0]["fill"] == "#ffff00", 'Луну нужно залить жёлтым: draw.fill("yellow") перед draw.circle'
          texts = [s for s in _drawing if s["t"] == "text" and s["text"] == "Спокойной ночи!"]
          assert texts, "Напишите на холсте «Спокойной ночи!» — draw.text(x, y, ...)"
          assert texts[0]["color"] == "#ffffff", 'Текст должен быть белым: draw.color("white") перед draw.text'
    hints:
      - 'Фон: `draw.background("navy")`.'
      - 'Луна: сначала `draw.fill("yellow")`, потом `draw.circle(100, 100, 50)`.'
      - 'Текст рисуется цветом линий: `draw.color("white")`, а затем `draw.text(-120, -150, "Спокойной ночи!")`.'
    solution: |
      import draw

      draw.background("navy")
      draw.fill("yellow")
      draw.color("yellow")
      draw.circle(100, 100, 50)
      draw.color("white")
      draw.text(-120, -150, "Спокойной ночи!", size=24)
    wrong:
      - |
        import draw

        draw.background("navy")
        draw.color("yellow")
        draw.circle(100, 100, 50)
        draw.color("white")
        draw.text(-120, -150, "Спокойной ночи!")
      - |
        import draw

        draw.background("navy")
        draw.fill("yellow")
        draw.circle(100, 100, 50)
        draw.text(-120, -150, "Спокойной ночи!")
---

Пока все рисунки получались чёрными на белом. Цвет можно менять.

## Цвет линий

`draw.color` задаёт цвет, которым рисуются линии, контуры фигур и текст. Он действует на всё, что нарисовано **после** него:

```python
import draw

draw.color("red")
draw.circle(-100, 0, 50)
draw.color("blue")
draw.circle(0, 0, 50)
draw.color("green")
draw.circle(100, 0, 50)
```

Цвета называют по-английски, в кавычках: `"red"`, `"orange"`, `"yellow"`, `"green"`, `"blue"`, `"purple"`, `"pink"`, `"brown"`, `"black"`, `"white"`, `"gray"`, `"navy"`, `"skyblue"`, `"gold"` и другие.

Цвет можно задать и кодом: `"#ff8800"`. Шесть знаков после решётки — сколько в цвете красного, зелёного и синего, от `00` (нисколько) до `ff` (полностью). Например, `"#ff8800"` — оранжевый.

Если такого цвета нет, Python скажет об ошибке:

```python error
import draw

draw.color("redd")
```

## Заливка

`draw.fill` задаёт цвет, которым **заливаются** прямоугольники, круги и многоугольники. Контур при этом остаётся цвета `draw.color`:

```python
import draw

draw.fill("yellow")
draw.circle(0, 0, 80)
draw.fill("skyblue")
draw.rect(-180, -180, 100, 60)
```

`draw.fill()` без цвета снова выключает заливку.

## Толщина линий

`draw.width` задаёт толщину линий. Обычная толщина — 2:

```python
import draw

for i in range(1, 6):
    draw.width(i * 3)
    draw.line(-150, 100 - i * 40, 150, 100 - i * 40)
```

## Фон

`draw.background` перекрашивает весь холст:

```python
import draw

draw.background("black")
draw.color("white")
draw.circle(0, 0, 100)
```

## Текст

`draw.text(x, y, текст)` пишет текст на холсте. `(x, y)` — левый нижний угол текста. Размер букв задают так: `size=30`.

```python
import draw

draw.color("purple")
draw.text(-150, 0, "Привет, холст!", size=30)
draw.text(-150, -50, "мелкий текст", size=12)
```

> Сначала выберите цвет, потом рисуйте. Цвет, заданный после фигуры, на неё уже не повлияет.
