---
title: Свой квест
tasks:
  - id: my-quest
    title: Мой квест
    text: |
      Придумайте свой квест — про космос, школу, замок или что угодно. В заготовке — готовый движок (функции `show` и `play`) и маленький пример из трёх сцен. Замените пример своими сценами.

      Требования к квесту:

      - квест лежит в словаре `scenes`, игра начинается со сцены `"start"`;
      - сцен хотя бы 5, у каждой есть текст `"text"` и словарь вариантов `"choices"`;
      - каждый вариант ведёт в сцену, которая есть в квесте;
      - концовок (сцен без вариантов) хотя бы 2;
      - до каждой сцены можно дойти от `"start"`.

      Предметы (`"item"`) и запертые варианты (`"needs"`) — по желанию. Но если вариант требует предмет, этот предмет должен где-то лежать.

      Нажмите «Запустить» и сыграйте сами, а потом — «Проверить».
    starter: |
      scenes = {
          "start": {
              "text": "Вы стоите на развилке в тёмном лесу.",
              "choices": {"налево": "river", "направо": "village"},
          },
          "river": {
              "text": "Вы вышли к реке и устроили привал. Конец пути.",
              "choices": {},
          },
          "village": {
              "text": "Вы пришли в деревню, и вас угостили пирогами!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      def play(scenes):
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
                  return
              # Проверка запускает игру без игрока: тогда input
              # выбрасывает EOFError («ввод закончился»), и игра просто заканчивается.
              try:
                  choice = input("> ").strip().lower()
              except EOFError:
                  return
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


      play(scenes)
    tests:
      - check: |
          assert isinstance(scenes, dict), "Квест должен лежать в словаре scenes"
          assert "start" in scenes, 'В квесте нет сцены "start"'
          assert len(scenes) >= 5, f"Сцен должно быть хотя бы 5, а их {len(scenes)}"
          _endings = 0
          _items = set()
          for _name, _scene in scenes.items():
              assert isinstance(_scene, dict), f'Сцена "{_name}" должна быть словарём'
              _text = _scene.get("text")
              assert isinstance(_text, str) and _text.strip() != "", f'У сцены "{_name}" нет текста "text"'
              _choices = _scene.get("choices")
              assert isinstance(_choices, dict), f'У сцены "{_name}" нет словаря вариантов "choices"'
              for _choice, _target in _choices.items():
                  assert _target in scenes, f'Вариант "{_choice}" в сцене "{_name}" ведёт в сцену "{_target}", а её в квесте нет'
              if len(_choices) == 0:
                  _endings += 1
              if _scene.get("item") is not None:
                  _items.add(_scene["item"])
          assert _endings >= 2, f"Концовок должно быть хотя бы 2, а их {_endings}"
          for _name, _scene in scenes.items():
              for _choice, _need in _scene.get("needs", {}).items():
                  assert _need in _items, f'Для варианта "{_choice}" в сцене "{_name}" нужен предмет "{_need}", но он не лежит ни в одной сцене'
          _seen = {"start"}
          _queue = ["start"]
          while len(_queue) > 0:
              for _target in scenes[_queue.pop()]["choices"].values():
                  if _target not in _seen:
                      _seen.add(_target)
                      _queue.append(_target)
          _lost = sorted(set(scenes) - _seen)
          assert len(_lost) == 0, f'До этих сцен нельзя дойти от "start": {", ".join(_lost)}'
    hints:
      - 'Начните с плана на бумаге: сцены — кружки, варианты — стрелки между ними. Так сразу видно, куда ведёт каждый вариант и где концовки.'
      - 'Концовка — сцена с пустыми вариантами: `"choices": {}`. Нужны хотя бы две, например победа и поражение.'
      - 'Если проверка не прошла, она напишет, что не так: какой вариант ведёт в никуда или до какой сцены нельзя дойти. Поправьте и проверьте снова.'
    solution: |
      scenes = {
          "start": {
              "text": "Вы просыпаетесь на космической станции. Свет погас, гудит тревога.",
              "choices": {"склад": "storage", "люк": "hatch"},
          },
          "storage": {
              "text": "На складе темно. На полке лежит фонарик.",
              "choices": {"назад": "start"},
              "item": "фонарик",
          },
          "hatch": {
              "text": "За люком — тёмный коридор. Без света идти страшно.",
              "choices": {"идти": "bridge", "назад": "start"},
              "needs": {"идти": "фонарик"},
          },
          "bridge": {
              "text": "Вы на мостике. Здесь радио и пульт двигателей.",
              "choices": {"радио": "radio", "двигатели": "engine"},
          },
          "radio": {
              "text": "Вы вызываете Землю. Спасательный корабль уже летит. Победа!",
              "choices": {},
          },
          "engine": {
              "text": "Двигатели загудели, и станция полетела к Луне. Новое приключение!",
              "choices": {},
          },
      }


      def show(scene):
          print(scene["text"])
          if len(scene["choices"]) == 0:
              print("Конец игры.")
          else:
              print("Варианты: " + ", ".join(scene["choices"]))


      def play(scenes):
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
                  return
              try:
                  choice = input("> ").strip().lower()
              except EOFError:
                  return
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


      play(scenes)
    wrong:
      - |
        scenes = {
            "start": {"text": "Станция.", "choices": {"склад": "storage", "люк": "hatch"}},
            "storage": {"text": "Склад.", "choices": {"назад": "start"}},
            "hatch": {"text": "Люк.", "choices": {"идти": "bridge", "назад": "start"}},
            "bridge": {"text": "Мостик.", "choices": {"радио": "radioroom", "двигатели": "engine"}},
            "radio": {"text": "Победа!", "choices": {}},
            "engine": {"text": "К Луне!", "choices": {}},
        }
      - |
        scenes = {
            "start": {"text": "Станция.", "choices": {"склад": "storage", "люк": "hatch"}},
            "storage": {"text": "Склад.", "choices": {"назад": "start"}},
            "hatch": {"text": "Люк.", "choices": {"идти": "bridge", "назад": "start"}},
            "bridge": {"text": "Мостик.", "choices": {"радио": "radio"}},
            "radio": {"text": "Победа!", "choices": {}},
            "engine": {"text": "К Луне!", "choices": {}},
        }
      - |
        scenes = {
            "start": {"text": "Станция.", "choices": {"склад": "storage", "люк": "hatch"}},
            "storage": {"text": "Склад.", "choices": {"назад": "start"}, "item": "фонарик"},
            "hatch": {"text": "Люк.", "choices": {"идти": "bridge", "назад": "start"}, "needs": {"идти": "ключ"}},
            "bridge": {"text": "Мостик.", "choices": {"радио": "radio", "двигатели": "engine"}},
            "radio": {"text": "Победа!", "choices": {}},
            "engine": {"text": "К Луне!", "choices": {}},
        }
---

Вы прошли весь путь: от первого `print` до настоящей игры с предметами и сохранением. Осталось последнее — придумать свою.

## Движок и данные

Посмотрите на игру внимательно: она состоит из двух частей.

- **Данные** — словарь `scenes`: тексты, варианты, предметы. Это сам квест.
- **Движок** — код, который показывает сцены, спрашивает игрока и следит за сумкой. Ему всё равно, про что квест.

В заготовке задачи движок спрятан в функцию `play(scenes)`. Дайте ей другой словарь — получится другая игра, а движок менять не нужно. Так устроены и настоящие игры: одна программа — много уровней.

## Как придумать квест

1. Выберите тему и цель: выбраться из замка, найти клад, починить станцию.
2. Нарисуйте план: сцены — кружки, варианты — стрелки. Отметьте концовки — хорошую и плохую.
3. Решите, нужен ли предмет: что-то должно быть заперто, а ключ — лежать в другой сцене.
4. Перенесите план в словарь. Названия сцен (ключи словаря) пишите латиницей и коротко: `"hall"`, `"cave"`. Игрок их не видит.
5. Сыграйте сами и пройдите все пути.

## Как сделать ещё интереснее

Когда квест заработает, его можно развивать — всё нужное вы уже знаете:

- **сохранение** из прошлого урока;
- **здоровье**: число, которое уменьшается в опасных сценах, а на нуле игра заканчивается;
- **случайность**: `random.choice` выбирает, куда унесёт течение или кто встретится на пути;
- **счёт**: монеты в сценах и итог в конце.

> Покажите квест друзьям: дайте им телефон и посмотрите, найдут ли они все концовки.
