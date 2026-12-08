---
title: Проект «Список покупок»
tasks:
  - id: basket
    title: Что купить
    text: |
      Программа спрашивает покупки по одной, пока не введут пустую строку. Потом выводит заголовок `Нужно купить:` и покупки с номерами:

      ```
      Нужно купить:
      1. молоко
      2. хлеб
      3. сыр
      ```

      Если не ввели ни одной покупки, выведите только `Список пуст`.
    tests:
      # Пустая строка в конце ввода — сигнал «покупок больше нет».
      - input: "молоко\nхлеб\nсыр\n\n"
        output: |
          Нужно купить:
          1. молоко
          2. хлеб
          3. сыр
      - input: "яблоки\n\n"
        output: |
          Нужно купить:
          1. яблоки
      - input: "\n"
        output: "Список пуст"
    hints:
      - 'Собирайте покупки в цикле `while True:` и выходите из него через `break`, когда `item == ""`.'
      - 'Пустой список проверяют так: `if len(items) == 0:`.'
      - 'Номер покупки можно считать копилкой: `number += 1` перед каждой строкой.'
    solution: |
      items = []
      while True:
          item = input("Покупка: ")
          if item == "":
              break
          items.append(item)
      if len(items) == 0:
          print("Список пуст")
      else:
          print("Нужно купить:")
          number = 0
          for item in items:
              number += 1
              print(f"{number}. {item}")
    wrong:
      - |
        items = []
        while True:
            item = input("Покупка: ")
            if item == "":
                break
            items.append(item)
        print("Нужно купить:")
        number = 0
        for item in items:
            number += 1
            print(f"{number}. {item}")
      - |
        items = []
        while True:
            item = input("Покупка: ")
            if item == "":
                break
            items.append(item)
        if len(items) == 0:
            print("Список пуст")
        else:
            print("Нужно купить:")
            number = 0
            for item in items:
                print(f"{number}. {item}")
                number += 1
  - id: commands
    title: Список с командами
    text: |
      Настоящий список покупок управляется командами. Программа снова и снова спрашивает команду:

      - `+ хлеб` — добавить покупку. Если она уже есть, выведите `Уже в списке: хлеб`.
      - `- хлеб` — вычеркнуть покупку. Если её нет, выведите `Такого нет: хлеб`.
      - `?` — показать список: каждая покупка на своей строке после `- `. Если список пуст — `Список пуст`.
      - `стоп` — закончить работу и вывести `Пока!`.

      На любую другую команду ответьте `Не понял команду`.

      Например:

      ```
      > + хлеб
      > + сыр
      > + хлеб
      Уже в списке: хлеб
      > - молоко
      Такого нет: молоко
      > ?
      - хлеб
      - сыр
      > стоп
      Пока!
      ```

      Здесь `> ` — подсказка в `input`, а после неё — то, что ввёл человек. Проверка смотрит только на то, что выводит `print`.
    starter: |
      items = []
      while True:
          command = input("> ")
    tests:
      - input: |
          + хлеб
          + сыр
          + хлеб
          - молоко
          ?
          стоп
        output: |
          Уже в списке: хлеб
          Такого нет: молоко
          - хлеб
          - сыр
          Пока!
      - input: |
          ?
          + чай
          - чай
          ?
          стоп
        output: |
          Список пуст
          Список пуст
          Пока!
      - input: |
          купить хлеб
          + молоко
          + молоко и печенье
          ?
          стоп
        output: |
          Не понял команду
          - молоко
          - молоко и печенье
          Пока!
    hints:
      - 'Начало команды проверяет `startswith`: `command.startswith("+ ")`. Название покупки — всё после двух первых символов: `command[2:]`.'
      - 'Сначала проверьте `стоп` и `?`, потом `+ ` и `- `, а в `else` — непонятную команду.'
      - 'Перед `append` проверьте `if item in items:`, перед `remove` — `if item not in items:`.'
    solution: |
      items = []
      while True:
          command = input("> ")
          if command == "стоп":
              print("Пока!")
              break
          elif command == "?":
              if len(items) == 0:
                  print("Список пуст")
              for item in items:
                  print(f"- {item}")
          elif command.startswith("+ "):
              item = command[2:]
              if item in items:
                  print(f"Уже в списке: {item}")
              else:
                  items.append(item)
          elif command.startswith("- "):
              item = command[2:]
              if item not in items:
                  print(f"Такого нет: {item}")
              else:
                  items.remove(item)
          else:
              print("Не понял команду")
    wrong:
      - |
        items = []
        while True:
            command = input("> ")
            if command == "стоп":
                print("Пока!")
                break
            elif command == "?":
                for item in items:
                    print(f"- {item}")
            elif command.startswith("+ "):
                items.append(command[2:])
            elif command.startswith("- "):
                item = command[2:]
                if item not in items:
                    print(f"Такого нет: {item}")
                else:
                    items.remove(item)
            else:
                print("Не понял команду")
      - |
        items = []
        while True:
            command = input("> ")
            if command == "стоп":
                print("Пока!")
                break
            elif command == "?":
                if len(items) == 0:
                    print("Список пуст")
                for item in items:
                    print(f"- {item}")
            elif command.startswith("+ "):
                item = command.split()[1]
                if item in items:
                    print(f"Уже в списке: {item}")
                else:
                    items.append(item)
            elif command.startswith("- "):
                item = command.split()[1]
                if item not in items:
                    print(f"Такого нет: {item}")
                else:
                    items.remove(item)
            else:
                print("Не понял команду")
---

Пора собрать всё, что вы узнали о списках и строках, в настоящую программу — список покупок. Она запоминает покупки, вычёркивает купленное и показывает, что осталось.

## Строка начинается с…

Чтобы понять команду, нужно проверить, с чего она начинается. Это делает метод `startswith`:

```python
command = "+ хлеб"
print(command.startswith("+ "))
print(command.startswith("- "))
print(command[2:])
```

Срез `[2:]` отрезает первые два символа — плюс и пробел. Остаётся название покупки, даже если в нём несколько слов.

## Программа с командами

Программы, которые понимают команды, обычно устроены одинаково: бесконечный цикл спрашивает команду, а цепочка `if` / `elif` решает, что с ней делать. Вот основа такой программы — калькулятор очков в игре:

```python
score = 0
while True:
    command = input("Команда (+ число, счёт, стоп): ")
    if command == "стоп":
        print("Игра окончена")
        break
    elif command == "счёт":
        print(f"Очков: {score}")
    elif command.startswith("+ "):
        score += int(command[2:])
    else:
        print("Не понял команду")
```

Вторая задача устроена так же, только вместо одного числа — список.

## Что понадобится

- `[]` и `append` — завести список и пополнять его;
- `in` и `not in` — проверить, есть ли покупка;
- `remove` — вычеркнуть покупку;
- `startswith` и срезы — разобрать команду;
- `while True` и `break` — работать, пока не скажут «стоп».

> Сначала добейтесь, чтобы работала одна команда, например `+`. Потом добавляйте остальные по одной и проверяйте каждую кнопкой «Запустить».
