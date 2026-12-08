"""Рисование в HandCode: фигуры по координатам и «перо», как черепашка turtle.

Холст — квадрат 400 × 400. Точка (0, 0) в центре, ось y направлена вверх, как в школе
и в turtle: левый нижний угол холста — (-200, -200), правый верхний — (200, 200).

Фигуры по координатам: line, rect, circle, polygon, text.
Перо: forward, backward, left, right, penup, pendown, goto. Перо начинает в центре
и смотрит вправо; left поворачивает против часовой стрелки, как в turtle.
Оформление: color (цвет линий и текста), fill (заливка фигур), width (толщина линий),
background (цвет холста), clear (стереть всё).

Каждая команда превращается в фигуру (словарь) и уходит в _sink. При обычном запуске
handcode_runner передаёт её в Kotlin, и фигура появляется на экране; при проверке
задачи фигуры собираются в список _drawing, который смотрит тест. Перед каждым запуском
handcode_runner загружает этот модуль заново, поэтому цвет, перо и всё остальное
каждый раз начинаются с чистого листа.
"""

import math

# Размер холста. Видно всё от -HALF до HALF по обеим осям.
SIZE = 400
HALF = SIZE // 2

# Цвета по именам. Имена — как в HTML и turtle, чтобы привычка пригодилась и на компьютере.
_COLORS = {
    "black": "#000000",
    "white": "#ffffff",
    "gray": "#808080",
    "grey": "#808080",
    "lightgray": "#d3d3d3",
    "darkgray": "#a9a9a9",
    "red": "#ff0000",
    "darkred": "#8b0000",
    "orange": "#ffa500",
    "yellow": "#ffff00",
    "gold": "#ffd700",
    "green": "#008000",
    "lime": "#00ff00",
    "darkgreen": "#006400",
    "olive": "#808000",
    "teal": "#008080",
    "cyan": "#00ffff",
    "lightblue": "#add8e6",
    "skyblue": "#87ceeb",
    "blue": "#0000ff",
    "navy": "#000080",
    "purple": "#800080",
    "violet": "#ee82ee",
    "magenta": "#ff00ff",
    "pink": "#ffc0cb",
    "brown": "#a52a2a",
    "chocolate": "#d2691e",
    "beige": "#f5f5dc",
}

# Разделители для передачи фигур в Kotlin: поля фигуры и сами фигуры в пачке.
# Это служебные символы ASCII, в обычном тексте их не бывает.
FIELD = "\x1f"
RECORD = "\x1e"

# Куда уходят фигуры. Задаёт handcode_runner перед запуском программы.
_sink = None

_color = "#000000"
_fill = None
_width = 2.0

# Перо: где стоит, куда смотрит (в градусах, 0 — вправо) и опущено ли.
_x = 0.0
_y = 0.0
_heading = 0.0
_down = True


def color(name):
    """Цвет линий, контуров и текста: color("red") или color("#ff8800")."""
    global _color
    _color = _parse_color(name, "color")


def fill(name=None):
    """Цвет заливки фигур: fill("yellow"). fill() без цвета — снова без заливки."""
    global _fill
    _fill = None if name is None else _parse_color(name, "fill")


def width(size):
    """Толщина линий: width(5)."""
    global _width
    number = _number(size, "width", "size")
    if number <= 0:
        raise ValueError(f"width(): size must be greater than 0, not {_show(size)}")
    _width = number


def background(name):
    """Цвет всего холста: background("black")."""
    _emit({"t": "background", "color": _parse_color(name, "background")})


def clear():
    """Стирает всё, что нарисовано. Цвет холста, цвета и перо не меняются."""
    _emit({"t": "clear"})


def line(x1, y1, x2, y2):
    """Отрезок от точки (x1, y1) до точки (x2, y2)."""
    _emit({
        "t": "line",
        "x1": _number(x1, "line", "x1"),
        "y1": _number(y1, "line", "y1"),
        "x2": _number(x2, "line", "x2"),
        "y2": _number(y2, "line", "y2"),
        "color": _color,
        "width": _width,
    })


def rect(x, y, w, h):
    """Прямоугольник: левый нижний угол в точке (x, y), ширина w и высота h."""
    x = _number(x, "rect", "x")
    y = _number(y, "rect", "y")
    w = _number(w, "rect", "width")
    h = _number(h, "rect", "height")
    # Отрицательная ширина или высота — прямоугольник просто откладывается в другую сторону.
    if w < 0:
        x, w = x + w, -w
    if h < 0:
        y, h = y + h, -h
    _emit({"t": "rect", "x": x, "y": y, "w": w, "h": h,
           "color": _color, "fill": _fill, "width": _width})


def circle(x, y, radius):
    """Круг с центром в точке (x, y) и радиусом radius."""
    x = _number(x, "circle", "x")
    y = _number(y, "circle", "y")
    r = _number(radius, "circle", "radius")
    if r < 0:
        raise ValueError(f"circle(): radius must not be negative, not {_show(radius)}")
    _emit({"t": "circle", "x": x, "y": y, "r": r,
           "color": _color, "fill": _fill, "width": _width})


def polygon(points):
    """Многоугольник по точкам: polygon([(0, 0), (100, 0), (50, 80)])."""
    if isinstance(points, (str, bytes)) or not hasattr(points, "__iter__"):
        raise TypeError(f"polygon(): points must be a list of points, not {type(points).__name__}")
    flat = []
    for point in points:
        if isinstance(point, (str, bytes)) or not hasattr(point, "__len__") or len(point) != 2:
            raise TypeError(f"polygon(): each point must be a pair (x, y), not {_show(point)}")
        flat.append([_number(point[0], "polygon", "x"), _number(point[1], "polygon", "y")])
    if len(flat) < 3:
        raise ValueError(f"polygon(): needs at least 3 points, got {len(flat)}")
    _emit({"t": "polygon", "points": flat, "color": _color, "fill": _fill, "width": _width})


def text(x, y, words, size=16):
    """Текст: левый нижний угол в точке (x, y). size — высота букв."""
    x = _number(x, "text", "x")
    y = _number(y, "text", "y")
    height = _number(size, "text", "size")
    if height <= 0:
        raise ValueError(f"text(): size must be greater than 0, not {_show(size)}")
    _emit({"t": "text", "x": x, "y": y, "text": str(words), "size": height, "color": _color})


def forward(distance):
    """Перо идёт вперёд на distance шагов и, если опущено, рисует линию."""
    distance = _number(distance, "forward", "distance")
    angle = math.radians(_heading)
    # Округляем, чтобы после поворота на 90° получалось ровно 100, а не 99.99999999999999:
    # так проще и ученику, который печатает координаты, и тестам задач.
    # «+ 0.0» превращает -0.0 в обычный 0.0.
    _move_to(round(_x + distance * math.cos(angle), 6) + 0.0, round(_y + distance * math.sin(angle), 6) + 0.0)


def backward(distance):
    """Перо идёт назад, не поворачиваясь."""
    forward(-_number(distance, "backward", "distance"))


def left(angle):
    """Поворот пера налево (против часовой стрелки) на angle градусов."""
    global _heading
    _heading = (_heading + _number(angle, "left", "angle")) % 360
    _emit_pen()


def right(angle):
    """Поворот пера направо (по часовой стрелке) на angle градусов."""
    global _heading
    _heading = (_heading - _number(angle, "right", "angle")) % 360
    _emit_pen()


def penup():
    """Поднять перо: дальше оно ходит, не рисуя."""
    global _down
    _down = False
    _emit_pen()


def pendown():
    """Опустить перо: дальше оно снова рисует."""
    global _down
    _down = True
    _emit_pen()


def goto(x, y):
    """Перо идёт прямо в точку (x, y) и, если опущено, рисует линию."""
    _move_to(_number(x, "goto", "x"), _number(y, "goto", "y"))


def _move_to(x, y):
    global _x, _y
    if _down:
        _emit({"t": "line", "x1": _x, "y1": _y, "x2": x, "y2": y, "color": _color, "width": _width})
    _x, _y = x, y
    _emit_pen()


def _emit_pen():
    _emit({"t": "pen", "x": _x, "y": _y, "heading": _heading, "down": _down})


def _emit(shape):
    if _sink is not None:
        _sink(shape)


def _number(value, function, argument):
    """Проверяет, что пришло число. Текст из input() — частая ошибка, отсюда понятный TypeError."""
    if isinstance(value, bool) or not isinstance(value, (int, float)):
        raise TypeError(f"{function}(): {argument} must be a number, not {type(value).__name__} {_show(value)}")
    try:
        number = float(value)
    except OverflowError:
        # Целое число может быть слишком большим даже для float: 10 ** 400.
        number = math.inf
    if not math.isfinite(number):
        raise ValueError(f"{function}(): {argument} must be a finite number, not {_show(value)}")
    return number


def _parse_color(value, function):
    if not isinstance(value, str):
        raise TypeError(f"{function}(): color must be a string like 'red' or '#ff8800', "
                        f"not {type(value).__name__} {_show(value)}")
    name = value.strip().lower().replace(" ", "")
    if name in _COLORS:
        return _COLORS[name]
    digits = name[1:]
    if name.startswith("#") and len(digits) in (3, 6) and all(c in "0123456789abcdef" for c in digits):
        if len(digits) == 3:
            digits = "".join(c * 2 for c in digits)
        return "#" + digits
    raise ValueError(f"unknown color: {value!r}")


def _show(value):
    text = repr(value)
    return text if len(text) <= 40 else text[:37] + "..."


def _encode(shape):
    """Фигура → строка для Kotlin (am.samsoft.handcode.draw.Drawing разбирает её обратно)."""
    kind = shape["t"]
    if kind == "line":
        fields = ["L", shape["x1"], shape["y1"], shape["x2"], shape["y2"], shape["color"], shape["width"]]
    elif kind == "rect":
        fields = ["R", shape["x"], shape["y"], shape["w"], shape["h"],
                  shape["color"], shape["fill"] or "", shape["width"]]
    elif kind == "circle":
        fields = ["C", shape["x"], shape["y"], shape["r"], shape["color"], shape["fill"] or "", shape["width"]]
    elif kind == "polygon":
        fields = ["P", shape["color"], shape["fill"] or "", shape["width"]]
        for x, y in shape["points"]:
            fields += [x, y]
    elif kind == "text":
        # Служебные разделители из текста убираем: иначе они разрезали бы фигуру.
        words = shape["text"].replace(FIELD, " ").replace(RECORD, " ")
        fields = ["T", shape["x"], shape["y"], shape["size"], shape["color"], words]
    elif kind == "background":
        fields = ["B", shape["color"]]
    elif kind == "clear":
        fields = ["X"]
    elif kind == "pen":
        fields = ["N", shape["x"], shape["y"], shape["heading"], 1 if shape["down"] else 0]
    else:
        raise ValueError(f"unknown shape: {kind}")
    return FIELD.join(_field(value) for value in fields)


def _field(value):
    if isinstance(value, float):
        # Два знака после точки хватает с запасом: холст на экране меньше 4000 точек.
        value = round(value, 2)
        return str(int(value)) if value.is_integer() else repr(value)
    return str(value)
