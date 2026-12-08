---
title: Сцены квеста
tasks:
  - id: show
    title: Показать сцену
    text: |
      Напишите функцию `show(scene)`. Она получает одну сцену — словарь с ключами `"text"` и `"choices"` — и печатает:

      - текст сцены;
      - строку `Варианты: маяк, лодка` — названия вариантов через запятую в том порядке, в котором они в словаре;
      - а если вариантов нет (это концовка) — вместо неё строку `Конец игры.`
    starter: |
      def show(scene):
          pass
    tests:
      - check: |
          import contextlib
          import io


          def printed(scene):
              buffer = io.StringIO()
              with contextlib.redirect_stdout(buffer):
                  show(scene)
              return buffer.getvalue()


          start = {"text": "Вы у старого маяка.", "choices": {"маяк": "door", "лодка": "boat"}}
          assert printed(start) == "Вы у старого маяка.\nВарианты: маяк, лодка\n", "Для сцены с вариантами «маяк» и «лодка» нужно вывести её текст и строку: Варианты: маяк, лодка"
          dead_end = {"text": "Тупик.", "choices": {"назад": "start"}}
          assert printed(dead_end) == "Тупик.\nВарианты: назад\n", "Если вариант один, строка такая: Варианты: назад"
          ending = {"text": "Вы уплыли в море.", "choices": {}}
          assert printed(ending) == "Вы уплыли в море.\nКонец игры.\n", "У концовки вариантов нет: после текста — строка «Конец игры.»"
    hints:
      - 'Текст сцены — `scene["text"]`, варианты — словарь `scene["choices"]`.'
      - 'Названия вариантов — это ключи словаря. Склеит их `", ".join(scene["choices"])`.'
      - 'Концовку узнают по пустому словарю: `if len(scene["choices"]) == 0:`.'
    solution: |
      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))
    wrong:
      - |
        def show(scene):
            print(scene["text"])
            print("Варианты: " + ", ".join(scene["choices"]))
      - |
        def show(scene):
            print(scene["text"])
            if len(scene["choices"]) == 0:
                print("Конец игры.")
            else:
                print("Варианты: " + ", ".join(scene["choices"].values()))
  - id: broken
    title: Проверка карты
    text: |
      В большом квесте легко ошибиться: вариант ведёт в сцену, которой нет. Напишите функцию `broken_links(scenes)`, которая находит такие ошибки.

      Она получает весь квест — словарь «имя сцены → сцена» — и **возвращает** список имён сцен, куда ведут варианты, но которых нет в квесте. Каждое имя — один раз, по алфавиту. Если ошибок нет — пустой список.
    starter: |
      def broken_links(scenes):
          pass
    tests:
      - check: |
          good = {
              "start": {"text": "Начало", "choices": {"вперёд": "end", "налево": "start"}},
              "end": {"text": "Конец", "choices": {}},
          }
          assert broken_links(good) == [], "Если все варианты ведут в существующие сцены, функция возвращает []"
          bad = {
              "start": {"text": "Начало", "choices": {"дверь": "hall", "окно": "garden"}},
              "hall": {"text": "Коридор", "choices": {"назад": "start", "лестница": "roof", "вниз": "cellar"}},
              "garden": {"text": "Сад", "choices": {"калитка": "roof"}},
          }
          assert broken_links(bad) == ["cellar", "roof"], 'Здесь нет сцен "roof" и "cellar": функция должна вернуть ["cellar", "roof"] — по алфавиту и без повторов'
    hints:
      - 'Переберите все сцены: `for scene in scenes.values():`, а в каждой — все цели вариантов: `scene["choices"].values()`.'
      - 'Цели, которых нет в `scenes`, собирайте в множество — так каждая попадёт один раз.'
      - 'По алфавиту список выстроит `sorted(...)`.'
    solution: |
      def broken_links(scenes):
          missing = set()
          for scene in scenes.values():
              for target in scene["choices"].values():
                  if target not in scenes:
                      missing.add(target)
          return sorted(missing)
    wrong:
      - |
        def broken_links(scenes):
            missing = []
            for scene in scenes.values():
                for target in scene["choices"].values():
                    if target not in scenes:
                        missing.append(target)
            return sorted(missing)
      - |
        def broken_links(scenes):
            missing = set()
            for scene in scenes.values():
                for choice in scene["choices"]:
                    if choice not in scenes:
                        missing.add(choice)
            return sorted(missing)
---

Последний модуль с задачами — итоговый проект. Вы напишете **текстовый квест**: игру, в которой человек читает, где он оказался, и выбирает, что делать дальше. Каждый урок добавляет к игре что-то новое, а в конце вы придумаете свой квест.

## Квест — это сцены

Квест состоит из **сцен**. У сцены есть текст и варианты: куда можно пойти. Вариант ведёт в другую сцену. Сцена без вариантов — **концовка**: игра закончилась.

Нарисуйте квест на бумаге — получится карта: кружки-сцены и стрелки-варианты.

## Словарь в словаре

Сцену удобно хранить словарём: `"text"` — текст, `"choices"` — варианты. А варианты — это тоже словарь: название варианта → имя сцены, куда он ведёт.

Все сцены вместе — ещё один словарь: имя сцены → сцена.

```python
scenes = {
    "start": {
        "text": "Вы на берегу у старого маяка. У причала качается лодка.",
        "choices": {"маяк": "door", "лодка": "boat"},
    },
    "boat": {
        "text": "Вы уплываете в открытое море.",
        "choices": {},
    },
    "door": {
        "text": "Наверху маяка горит фонарь. Тайна раскрыта!",
        "choices": {},
    },
}

print(len(scenes), "сцены")
print(scenes["start"]["text"])
print(scenes["start"]["choices"]["лодка"])
```

`scenes["start"]["choices"]["лодка"]` читается по шагам: в квесте — сцена `start`, в ней — варианты, среди них — куда ведёт «лодка».

## Данные отдельно от кода

Обратите внимание: в словаре нет ни одного `if` — только данные. Код игры будет один и тот же для любого квеста: он просто читает словарь. Хотите новую сцену — допишите её в словарь, код менять не нужно.

Так устроены многие настоящие игры: уровни, диалоги и предметы хранятся в файлах с данными, а «движок» их только читает.

## Перебор сцен

Словарь сцен можно перебирать, как любой другой:

```python
scenes = {
    "start": {"text": "Начало.", "choices": {"вперёд": "end"}},
    "end": {"text": "Конец.", "choices": {}},
}

for name, scene in scenes.items():
    if len(scene["choices"]) == 0:
        print(name, "— концовка")
    else:
        print(name, "→", ", ".join(scene["choices"].values()))
```
