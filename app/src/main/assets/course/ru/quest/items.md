---
title: Предметы
tasks:
  - id: pickup
    title: Ключ от маяка
    text: |
      Теперь дверь маяка заперта, а ключ лежит в лодке. В заготовке — новый квест и игра из прошлого урока. Научите её работать с предметами:

      - у сцены может быть ключ `"item"` — предмет, который в ней лежит. Когда игрок впервые попадает в такую сцену, предмет кладётся в сумку и после показа сцены выводится `Вы нашли: ключ`. Второй раз тот же предмет не находится;
      - у сцены может быть ключ `"needs"` — словарь «вариант → нужный предмет». Если игрок выбрал такой вариант, а предмета в сумке нет, выведите `Нужен предмет: ключ`. Это не ход, сцена покажется снова.

      Сумка — множество, в начале игры пустое.
    starter: |
      scenes = {
          "start": {
              "text": "Вы на берегу у старого маяка. У причала качается лодка.",
              "choices": {"маяк": "door", "лодка": "boat"},
          },
          "door": {
              "text": "Дверь маяка заперта на большой замок.",
              "choices": {"открыть": "tower", "назад": "start"},
              "needs": {"открыть": "ключ"},
          },
          "boat": {
              "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
              "choices": {"уплыть": "sea", "назад": "start"},
              "item": "ключ",
          },
          "sea": {
              "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
              "choices": {},
          },
          "tower": {
              "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      current = "start"
      moves = 0
      while True:
          scene = scenes[current]
          show(scene)
          if len(scene["choices"]) == 0:
              print(f"Ходов: {moves}")
              break
          choice = input("> ").strip().lower()
          if choice in scene["choices"]:
              current = scene["choices"][choice]
              moves += 1
          else:
              print("Нет такого варианта")
    tests:
      - input: "маяк\nоткрыть\nназад\nлодка\nназад\nмаяк\nоткрыть"
        output: |
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Дверь маяка заперта на большой замок.
          Варианты: открыть, назад
          Нужен предмет: ключ
          Дверь маяка заперта на большой замок.
          Варианты: открыть, назад
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы нашли: ключ
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Дверь маяка заперта на большой замок.
          Варианты: открыть, назад
          Наверху горит старый фонарь. Вы разгадали тайну маяка!
          Конец игры.
          Ходов: 6
      - input: "лодка\nназад\nлодка\nуплыть"
        output: |
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы нашли: ключ
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы уплываете в открытое море. Тайна маяка остаётся тайной.
          Конец игры.
          Ходов: 4
    hints:
      - 'Сумка — `bag = set()` до цикла. Предмет сцены — `scene.get("item")`: у сцены без предмета это `None`.'
      - 'Нужный для варианта предмет: `scene.get("needs", {}).get(choice)`. Если он не `None` и его нет в `bag` — `Нужен предмет: ...` и `continue`.'
      - 'Удобный порядок проверок после ввода: сначала «нет такого варианта» (`continue`), потом «нужен предмет» (`continue`), а в конце — переход и `moves += 1`.'
    solution: |
      scenes = {
          "start": {
              "text": "Вы на берегу у старого маяка. У причала качается лодка.",
              "choices": {"маяк": "door", "лодка": "boat"},
          },
          "door": {
              "text": "Дверь маяка заперта на большой замок.",
              "choices": {"открыть": "tower", "назад": "start"},
              "needs": {"открыть": "ключ"},
          },
          "boat": {
              "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
              "choices": {"уплыть": "sea", "назад": "start"},
              "item": "ключ",
          },
          "sea": {
              "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
              "choices": {},
          },
          "tower": {
              "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      bag = set()
      current = "start"
      moves = 0
      while True:
          scene = scenes[current]
          show(scene)
          item = scene.get("item")
          if item is not None and item not in bag:
              bag.add(item)
              print(f"Вы нашли: {item}")
          if len(scene["choices"]) == 0:
              print(f"Ходов: {moves}")
              break
          choice = input("> ").strip().lower()
          if choice not in scene["choices"]:
              print("Нет такого варианта")
              continue
          need = scene.get("needs", {}).get(choice)
          if need is not None and need not in bag:
              print(f"Нужен предмет: {need}")
              continue
          current = scene["choices"][choice]
          moves += 1
    wrong:
      - |
        scenes = {
            "start": {
                "text": "Вы на берегу у старого маяка. У причала качается лодка.",
                "choices": {"маяк": "door", "лодка": "boat"},
            },
            "door": {
                "text": "Дверь маяка заперта на большой замок.",
                "choices": {"открыть": "tower", "назад": "start"},
                "needs": {"открыть": "ключ"},
            },
            "boat": {
                "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
                "choices": {"уплыть": "sea", "назад": "start"},
                "item": "ключ",
            },
            "sea": {
                "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
                "choices": {},
            },
            "tower": {
                "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
                "choices": {},
            },
        }


        def show(scene):
            print(scene["text"])
            if len(scene["choices"]) == 0:
                print("Конец игры.")
            else:
                print("Варианты: " + ", ".join(scene["choices"]))


        bag = set()
        current = "start"
        moves = 0
        while True:
            scene = scenes[current]
            show(scene)
            item = scene.get("item")
            if item is not None:
                bag.add(item)
                print(f"Вы нашли: {item}")
            if len(scene["choices"]) == 0:
                print(f"Ходов: {moves}")
                break
            choice = input("> ").strip().lower()
            if choice not in scene["choices"]:
                print("Нет такого варианта")
                continue
            need = scene.get("needs", {}).get(choice)
            if need is not None and need not in bag:
                print(f"Нужен предмет: {need}")
                continue
            current = scene["choices"][choice]
            moves += 1
      - |
        scenes = {
            "start": {
                "text": "Вы на берегу у старого маяка. У причала качается лодка.",
                "choices": {"маяк": "door", "лодка": "boat"},
            },
            "door": {
                "text": "Дверь маяка заперта на большой замок.",
                "choices": {"открыть": "tower", "назад": "start"},
                "needs": {"открыть": "ключ"},
            },
            "boat": {
                "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
                "choices": {"уплыть": "sea", "назад": "start"},
                "item": "ключ",
            },
            "sea": {
                "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
                "choices": {},
            },
            "tower": {
                "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
                "choices": {},
            },
        }


        def show(scene):
            print(scene["text"])
            if len(scene["choices"]) == 0:
                print("Конец игры.")
            else:
                print("Варианты: " + ", ".join(scene["choices"]))


        bag = set()
        current = "start"
        moves = 0
        while True:
            scene = scenes[current]
            show(scene)
            item = scene.get("item")
            if item is not None and item not in bag:
                bag.add(item)
                print(f"Вы нашли: {item}")
            if len(scene["choices"]) == 0:
                print(f"Ходов: {moves}")
                break
            choice = input("> ").strip().lower()
            if choice not in scene["choices"]:
                print("Нет такого варианта")
                continue
            current = scene["choices"][choice]
            moves += 1
  - id: bag
    title: Что в сумке?
    text: |
      Добавьте в игру команду `сумка`. Её можно ввести в любой сцене, кроме концовки: игра выводит `В сумке: ключ` — предметы по алфавиту через запятую — или `Сумка пуста`. Это не ход: после ответа сцена показывается снова.

      Игра из прошлой задачи — в заготовке.
    starter: |
      scenes = {
          "start": {
              "text": "Вы на берегу у старого маяка. У причала качается лодка.",
              "choices": {"маяк": "door", "лодка": "boat"},
          },
          "door": {
              "text": "Дверь маяка заперта на большой замок.",
              "choices": {"открыть": "tower", "назад": "start"},
              "needs": {"открыть": "ключ"},
          },
          "boat": {
              "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
              "choices": {"уплыть": "sea", "назад": "start"},
              "item": "ключ",
          },
          "sea": {
              "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
              "choices": {},
          },
          "tower": {
              "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      bag = set()
      current = "start"
      moves = 0
      while True:
          scene = scenes[current]
          show(scene)
          item = scene.get("item")
          if item is not None and item not in bag:
              bag.add(item)
              print(f"Вы нашли: {item}")
          if len(scene["choices"]) == 0:
              print(f"Ходов: {moves}")
              break
          choice = input("> ").strip().lower()
          if choice not in scene["choices"]:
              print("Нет такого варианта")
              continue
          need = scene.get("needs", {}).get(choice)
          if need is not None and need not in bag:
              print(f"Нужен предмет: {need}")
              continue
          current = scene["choices"][choice]
          moves += 1
    tests:
      - input: "сумка\nлодка\nСумка\nуплыть"
        output: |
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Сумка пуста
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы нашли: ключ
          В сумке: ключ
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы уплываете в открытое море. Тайна маяка остаётся тайной.
          Конец игры.
          Ходов: 2
    hints:
      - 'Проверьте команду сразу после `input`, до проверки вариантов: `if choice == "сумка":`.'
      - 'Предметы по алфавиту через запятую: `", ".join(sorted(bag))`. Пустую сумку узнают по `len(bag) == 0`.'
      - 'В конце ответа на команду — `continue`: это не ход.'
    solution: |
      scenes = {
          "start": {
              "text": "Вы на берегу у старого маяка. У причала качается лодка.",
              "choices": {"маяк": "door", "лодка": "boat"},
          },
          "door": {
              "text": "Дверь маяка заперта на большой замок.",
              "choices": {"открыть": "tower", "назад": "start"},
              "needs": {"открыть": "ключ"},
          },
          "boat": {
              "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
              "choices": {"уплыть": "sea", "назад": "start"},
              "item": "ключ",
          },
          "sea": {
              "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
              "choices": {},
          },
          "tower": {
              "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      bag = set()
      current = "start"
      moves = 0
      while True:
          scene = scenes[current]
          show(scene)
          item = scene.get("item")
          if item is not None and item not in bag:
              bag.add(item)
              print(f"Вы нашли: {item}")
          if len(scene["choices"]) == 0:
              print(f"Ходов: {moves}")
              break
          choice = input("> ").strip().lower()
          if choice == "сумка":
              if len(bag) == 0:
                  print("Сумка пуста")
              else:
                  print("В сумке: " + ", ".join(sorted(bag)))
              continue
          if choice not in scene["choices"]:
              print("Нет такого варианта")
              continue
          need = scene.get("needs", {}).get(choice)
          if need is not None and need not in bag:
              print(f"Нужен предмет: {need}")
              continue
          current = scene["choices"][choice]
          moves += 1
    wrong:
      - |
        scenes = {
            "start": {
                "text": "Вы на берегу у старого маяка. У причала качается лодка.",
                "choices": {"маяк": "door", "лодка": "boat"},
            },
            "door": {
                "text": "Дверь маяка заперта на большой замок.",
                "choices": {"открыть": "tower", "назад": "start"},
                "needs": {"открыть": "ключ"},
            },
            "boat": {
                "text": "Лодка старая, но крепкая. Под скамейкой что-то блестит.",
                "choices": {"уплыть": "sea", "назад": "start"},
                "item": "ключ",
            },
            "sea": {
                "text": "Вы уплываете в открытое море. Тайна маяка остаётся тайной.",
                "choices": {},
            },
            "tower": {
                "text": "Наверху горит старый фонарь. Вы разгадали тайну маяка!",
                "choices": {},
            },
        }


        def show(scene):
            print(scene["text"])
            if len(scene["choices"]) == 0:
                print("Конец игры.")
            else:
                print("Варианты: " + ", ".join(scene["choices"]))


        bag = set()
        current = "start"
        moves = 0
        while True:
            scene = scenes[current]
            show(scene)
            item = scene.get("item")
            if item is not None and item not in bag:
                bag.add(item)
                print(f"Вы нашли: {item}")
            if len(scene["choices"]) == 0:
                print(f"Ходов: {moves}")
                break
            choice = input("> ").strip().lower()
            if choice == "сумка":
                print(f"В сумке: {bag}")
                continue
            if choice not in scene["choices"]:
                print("Нет такого варианта")
                continue
            need = scene.get("needs", {}).get(choice)
            if need is not None and need not in bag:
                print(f"Нужен предмет: {need}")
                continue
            current = scene["choices"][choice]
            moves += 1
---

Настоящий квест интереснее, когда в нём есть предметы: ключ открывает дверь, фонарик освещает подвал. Для этого игре нужна сумка и правила «без предмета не пройти».

## Сумка — это множество

Предмет в сумке либо есть, либо нет, и два одинаковых ключа не нужны. Это как раз множество:

```python
bag = set()
bag.add("ключ")
bag.add("фонарик")
bag.add("ключ")
print(len(bag), "предмета")
print("ключ" in bag)
print("В сумке: " + ", ".join(sorted(bag)))
```

## Необязательные ключи сцены

Не в каждой сцене лежит предмет. Писать в каждую сцену `"item": None` скучно — проще не писать ключ вовсе. А читать его через `get`: для сцены без предмета он вернёт `None`:

```python
boat = {"text": "Лодка.", "choices": {}, "item": "ключ"}
shore = {"text": "Берег.", "choices": {}}
print(boat.get("item"))
print(shore.get("item"))
```

`None` — особое значение «ничего». Проверяют его так: `if item is not None:` — «если предмет есть».

## Запертые варианты

Какой предмет нужен для варианта, хранит словарь `"needs"`. Его тоже есть не у всех сцен, поэтому `get` здесь двойной: сначала берём словарь (или пустой), потом — предмет для варианта:

```python
door = {"text": "Дверь заперта.", "choices": {"открыть": "tower"}, "needs": {"открыть": "ключ"}}
print(door.get("needs", {}).get("открыть"))
print(door.get("needs", {}).get("назад"))
```

## continue — к следующему шагу цикла

`break` заканчивает цикл совсем, а `continue` — только текущий шаг: оставшиеся строки цикла пропускаются, и начинается следующий шаг. В игре это «сцена покажется снова»:

```python
for number in range(1, 8):
    if number % 3 == 0:
        print(number, "— пропускаем")
        continue
    print(number)
```

С `continue` проверки в цикле легко выстроить по очереди: не подошло — `continue`, а дальше идёт код для случая, когда всё в порядке.
