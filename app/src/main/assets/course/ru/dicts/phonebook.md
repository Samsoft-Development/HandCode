---
title: Проект «Телефонная книга»
tasks:
  - id: book
    title: Телефонная книга
    text: |
      Программа снова и снова спрашивает команду и ведёт телефонную книгу. Имя — одно слово, номер — тоже без пробелов.

      - `добавить Аня 555-12-34` — записать номер (если имя уже есть, номер заменяется). Ответ: `Записано: Аня`.
      - `найти Аня` — вывести номер. Если такого имени нет: `Нет такого контакта: Аня`.
      - `удалить Аня` — удалить контакт. Ответ: `Удалено: Аня` или `Нет такого контакта: Аня`.
      - `все` — все контакты по алфавиту в виде `Аня: 555-12-34`. Если книга пуста — `Книга пуста`.
      - `стоп` — вывести `Пока!` и закончить.

      На любую другую команду ответьте `Не понял команду`.
    starter: |
      book = {}
      while True:
          command = input("> ")
    tests:
      - input: |
          добавить Аня 555-12-34
          добавить Борис 555-56-78
          найти Аня
          найти Вика
          стоп
        output: |
          Записано: Аня
          Записано: Борис
          555-12-34
          Нет такого контакта: Вика
          Пока!
      - input: |
          все
          добавить Вика 111
          добавить Аня 222
          добавить Вика 333
          все
          удалить Аня
          удалить Гоша
          все
          стоп
        output: |
          Книга пуста
          Записано: Вика
          Записано: Аня
          Записано: Вика
          Аня: 222
          Вика: 333
          Удалено: Аня
          Нет такого контакта: Гоша
          Вика: 333
          Пока!
      - input: |
          позвонить Аня
          добавить
          стоп
        output: |
          Не понял команду
          Не понял команду
          Пока!
    hints:
      - 'Разберите команду на части: `parts = command.split()`. Первое слово — `parts[0]`, имя — `parts[1]`.'
      - 'Сколько частей у правильной команды, проверяет `len(parts)`: у `добавить` их три, у `найти` и `удалить` — две. Иначе — `Не понял команду`.'
      - 'Контакты по алфавиту: `for name in sorted(book):`.'
    solution: |
      book = {}
      while True:
          command = input("> ")
          parts = command.split()
          if command == "стоп":
              print("Пока!")
              break
          elif command == "все":
              if len(book) == 0:
                  print("Книга пуста")
              for name in sorted(book):
                  print(f"{name}: {book[name]}")
          elif len(parts) == 3 and parts[0] == "добавить":
              book[parts[1]] = parts[2]
              print(f"Записано: {parts[1]}")
          elif len(parts) == 2 and parts[0] == "найти":
              print(book.get(parts[1], f"Нет такого контакта: {parts[1]}"))
          elif len(parts) == 2 and parts[0] == "удалить":
              if parts[1] in book:
                  del book[parts[1]]
                  print(f"Удалено: {parts[1]}")
              else:
                  print(f"Нет такого контакта: {parts[1]}")
          else:
              print("Не понял команду")
    wrong:
      - |
        book = {}
        while True:
            command = input("> ")
            parts = command.split()
            if command == "стоп":
                print("Пока!")
                break
            elif command == "все":
                if len(book) == 0:
                    print("Книга пуста")
                for name in book:
                    print(f"{name}: {book[name]}")
            elif len(parts) == 3 and parts[0] == "добавить":
                book[parts[1]] = parts[2]
                print(f"Записано: {parts[1]}")
            elif len(parts) == 2 and parts[0] == "найти":
                print(book.get(parts[1], f"Нет такого контакта: {parts[1]}"))
            elif len(parts) == 2 and parts[0] == "удалить":
                if parts[1] in book:
                    del book[parts[1]]
                    print(f"Удалено: {parts[1]}")
                else:
                    print(f"Нет такого контакта: {parts[1]}")
            else:
                print("Не понял команду")
      - |
        book = {}
        while True:
            command = input("> ")
            parts = command.split()
            if command == "стоп":
                print("Пока!")
                break
            elif command == "все":
                if len(book) == 0:
                    print("Книга пуста")
                for name in sorted(book):
                    print(f"{name}: {book[name]}")
            elif parts[0] == "добавить":
                book[parts[1]] = parts[2]
                print(f"Записано: {parts[1]}")
            elif parts[0] == "найти":
                print(book.get(parts[1], f"Нет такого контакта: {parts[1]}"))
            elif parts[0] == "удалить":
                del book[parts[1]]
                print(f"Удалено: {parts[1]}")
            else:
                print("Не понял команду")
  - id: caller
    title: Кто звонит?
    text: |
      Телефон знает номер, а показать нужно имя. В заготовке есть книга: имя → номер. Программа спрашивает номер и выводит имя его владельца. Если номера в книге нет — `Неизвестный номер`.
    starter: |
      book = {"Аня": "555-12-34", "Борис": "555-56-78", "Вика": "555-00-11"}
      number = input("Звонит номер: ")
    tests:
      - input: "555-56-78"
        output: "Борис"
      - input: "555-00-11"
        output: "Вика"
      - input: "555-99-99"
        output: "Неизвестный номер"
    hints:
      - 'Ключи здесь — имена, а искать нужно по значению. Переберите пары: `for name, phone in book.items():`.'
      - 'Нашли — выведите имя. А чтобы после цикла понять, нашли ли вообще, заведите `caller = None` до цикла.'
    solution: |
      book = {"Аня": "555-12-34", "Борис": "555-56-78", "Вика": "555-00-11"}
      number = input("Звонит номер: ")
      caller = None
      for name, phone in book.items():
          if phone == number:
              caller = name
      if caller is None:
          print("Неизвестный номер")
      else:
          print(caller)
    wrong:
      - |
        book = {"Аня": "555-12-34", "Борис": "555-56-78", "Вика": "555-00-11"}
        number = input("Звонит номер: ")
        print(book.get(number, "Неизвестный номер"))
      - |
        book = {"Аня": "555-12-34", "Борис": "555-56-78", "Вика": "555-00-11"}
        number = input("Звонит номер: ")
        for name, phone in book.items():
            if phone == number:
                print(name)
            else:
                print("Неизвестный номер")
---

В этом проекте вы соберёте настоящую телефонную книгу. Она понимает команды, как список покупок из модуля «Списки и строки», только хранит не список, а словарь: имя → номер.

## Команда из нескольких слов

Теперь у команды есть части: что сделать, с кем и какой номер. Их разделяет `split`:

```python
command = "добавить Аня 555-12-34"
parts = command.split()
print(parts)
print(len(parts))
print("Действие:", parts[0])
print("Имя:", parts[1])
```

Прежде чем брать `parts[1]` или `parts[2]`, проверьте `len(parts)`. Если человек ввёл просто `добавить`, частей всего одна, и `parts[1]` даст ошибку `IndexError`.

## Основа программы

Программа с командами устроена как раньше: бесконечный цикл и цепочка `if` / `elif`. Вот основа записной книжки дней рождения — с двумя командами:

```python
birthdays = {}
while True:
    command = input("Команда: ")
    parts = command.split()
    if command == "стоп":
        print("Пока!")
        break
    elif len(parts) == 3 and parts[0] == "день":
        birthdays[parts[1]] = parts[2]
        print("Запомнил")
    elif len(parts) == 2 and parts[0] == "когда":
        print(birthdays.get(parts[1], "Не знаю"))
    else:
        print("Не понял команду")
```

## Что понадобится

- `{}` и `book[name] = number` — завести книгу и пополнять её;
- `get` или `in` — найти контакт без ошибки `KeyError`;
- `del` — удалить контакт;
- `sorted(book)` — перебрать имена по алфавиту;
- `split` и `len` — разобрать команду.

> Начните с команд `добавить` и `стоп`, проверьте их кнопкой «Запустить», потом добавляйте остальные по одной.
