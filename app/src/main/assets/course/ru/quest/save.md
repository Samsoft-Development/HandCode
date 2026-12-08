---
title: Сохранение
tasks:
  - id: save
    title: Сохранить и продолжить
    text: |
      Научите игру сохраняться. Игра из прошлого урока — в заготовке.

      - Команда `сохранить` записывает в файл `квест.txt` текущую сцену (первая строка), а за ней — предметы из сумки по алфавиту, по одному на строке. Потом выводит `Игра сохранена`. Это не ход: сцена покажется снова.
      - В начале игры программа пробует прочитать `квест.txt`. Получилось — выводит `Продолжаем сохранённую игру.` и продолжает с сохранённой сцены и с сохранённой сумкой. Файла нет — начинается новая игра.

      Ходы после загрузки считаются заново, с нуля.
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
    tests:
      - input: "лодка\nсохранить\nуплыть"
        output: |
          Вы на берегу у старого маяка. У причала качается лодка.
          Варианты: маяк, лодка
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы нашли: ключ
          Игра сохранена
          Лодка старая, но крепкая. Под скамейкой что-то блестит.
          Варианты: уплыть, назад
          Вы уплываете в открытое море. Тайна маяка остаётся тайной.
          Конец игры.
          Ходов: 2
        check: |
          import os
          assert os.path.exists("квест.txt"), "Файл квест.txt не создан"
          with open("квест.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          assert lines == ["boat", "ключ"], f"В файле должны быть строки ['boat', 'ключ'], а там {lines}"
      - setup: |
          with open("квест.txt", "w", encoding="utf-8") as file:
              file.write("door\nключ\n")
        input: "открыть"
        output: |
          Продолжаем сохранённую игру.
          Дверь маяка заперта на большой замок.
          Варианты: открыть, назад
          Наверху горит старый фонарь. Вы разгадали тайну маяка!
          Конец игры.
          Ходов: 1
      - setup: |
          with open("квест.txt", "w", encoding="utf-8") as file:
              file.write("start\n")
        input: "маяк\nоткрыть\nназад\nлодка\nуплыть"
        output: |
          Продолжаем сохранённую игру.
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
          Вы уплываете в открытое море. Тайна маяка остаётся тайной.
          Конец игры.
          Ходов: 4
    hints:
      - 'Загрузку поставьте перед циклом. Чтение файла — в `try`, а в `except FileNotFoundError:` — новая игра: `current = "start"` и `bag = set()`.'
      - 'Строки файла — `file.read().splitlines()`. Сцена — `lines[0]`, сумка — `set(lines[1:])`.'
      - 'Команду `сохранить` проверяйте рядом с `сумка`. Записывать удобно через `print(..., file=file)`: сначала `current`, потом каждый предмет из `sorted(bag)`. В конце — `continue`.'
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


      try:
          with open("квест.txt", encoding="utf-8") as file:
              lines = file.read().splitlines()
          current = lines[0]
          bag = set(lines[1:])
          print("Продолжаем сохранённую игру.")
      except FileNotFoundError:
          current = "start"
          bag = set()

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
          if choice == "сохранить":
              with open("квест.txt", "w", encoding="utf-8") as file:
                  print(current, file=file)
                  for thing in sorted(bag):
                      print(thing, file=file)
              print("Игра сохранена")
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


        try:
            with open("квест.txt", encoding="utf-8") as file:
                lines = file.read().splitlines()
            current = lines[0]
            bag = set(lines[1:])
            print("Продолжаем сохранённую игру.")
        except FileNotFoundError:
            current = "start"
            bag = set()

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
            if choice == "сохранить":
                with open("квест.txt", "w", encoding="utf-8") as file:
                    print(current, file=file)
                print("Игра сохранена")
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
        try:
            with open("квест.txt", encoding="utf-8") as file:
                lines = file.read().splitlines()
            current = lines[0]
            print("Продолжаем сохранённую игру.")
        except FileNotFoundError:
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
            if choice == "сохранить":
                with open("квест.txt", "w", encoding="utf-8") as file:
                    print(current, file=file)
                    for thing in sorted(bag):
                        print(thing, file=file)
                print("Игра сохранена")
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

Длинный квест жалко проходить заново с начала. Пусть игра умеет сохраняться — а знаний из модуля «Файлы и ошибки» для этого уже хватает.

## Что сохранять

Сохранить игру — значит записать всё, что нужно, чтобы продолжить с того же места. В нашем квесте это две вещи: в какой сцене игрок (`current`) и что у него в сумке (`bag`). Всё остальное — сцены, их тексты и варианты — и так есть в программе.

Удобно записывать по одной вещи на строке: в первой строке — сцена, дальше — предметы.

```python
current = "boat"
bag = {"ключ", "фонарик"}
with open("сохранение.txt", "w", encoding="utf-8") as file:
    print(current, file=file)
    for thing in sorted(bag):
        print(thing, file=file)
print("Записано")
```

После запуска файл `сохранение.txt` появится в «Песочнице» → «Мои файлы»: откройте его и посмотрите, что внутри.

## Загрузить сохранение

Читаем строки файла списком. Первая строка — сцена, а все остальные — предметы. Срез `lines[1:]` берёт список без первого элемента, а `set` делает из него сумку:

```python
with open("сохранение.txt", "w", encoding="utf-8") as file:
    file.write("boat\nключ\nфонарик\n")

with open("сохранение.txt", encoding="utf-8") as file:
    lines = file.read().splitlines()
current = lines[0]
bag = set(lines[1:])
print("Сцена:", current)
print("Ключ в сумке?", "ключ" in bag)
```

## Если сохранения нет

В самый первый раз файла ещё нет — и это не ошибка игрока, а обычная новая игра. Как в дневнике, ловим `FileNotFoundError`:

```python
try:
    with open("старое-сохранение.txt", encoding="utf-8") as file:
        lines = file.read().splitlines()
    current = lines[0]
    print("Продолжаем с", current)
except FileNotFoundError:
    current = "start"
    print("Новая игра")
```

> Сохраняются только данные, а не сама программа. Поэтому в файл пишут названия сцен (`boat`), а не их тексты: тексты возьмутся из словаря `scenes`.
