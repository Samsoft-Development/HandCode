---
title: Даты
tasks:
  - id: birthday
    title: Скоро день рождения
    text: |
      Напишите функцию `days_to_birthday(month, day, today)`. Она получает месяц и число дня рождения и сегодняшнюю дату `today` (объект `date`) и **возвращает**, сколько дней осталось до ближайшего дня рождения.

      Если день рождения сегодня — `0`. Если в этом году он уже прошёл — считайте до дня рождения в следующем году.

      Например, `days_to_birthday(12, 31, date(2026, 12, 8))` возвращает `23`.
    starter: |
      from datetime import date


      def days_to_birthday(month, day, today):
          pass
    tests:
      - check: |
          from datetime import date
          today = date(2026, 12, 8)
          assert days_to_birthday(12, 31, today) == 23, "От 8 до 31 декабря 2026 года — 23 дня"
          assert days_to_birthday(12, 8, today) == 0, "День рождения сегодня — осталось 0 дней"
          assert days_to_birthday(1, 15, today) == 38, "15 января в 2026 году уже прошло: до 15 января 2027 года — 38 дней"
          assert days_to_birthday(3, 1, date(2027, 2, 28)) == 1, "От 28 февраля до 1 марта 2027 года — 1 день"
    hints:
      - 'День рождения в году `today`: `birthday = date(today.year, month, day)`.'
      - 'Если `birthday < today`, он уже прошёл: возьмите `date(today.year + 1, month, day)`.'
      - 'Разность дат — это промежуток, а число дней в нём — `.days`: `(birthday - today).days`.'
    solution: |
      from datetime import date


      def days_to_birthday(month, day, today):
          birthday = date(today.year, month, day)
          if birthday < today:
              birthday = date(today.year + 1, month, day)
          return (birthday - today).days
    wrong:
      - |
        from datetime import date


        def days_to_birthday(month, day, today):
            birthday = date(today.year, month, day)
            return (birthday - today).days
      - |
        from datetime import date


        def days_to_birthday(month, day, today):
            birthday = date(date.today().year, month, day)
            if birthday < date.today():
                birthday = date(date.today().year + 1, month, day)
            return (birthday - date.today()).days
  - id: weekday
    title: День недели
    text: |
      Программа спрашивает дату в виде `ДД.ММ.ГГГГ`, например `12.04.1961`, и выводит, какой это был день недели: `среда`.

      Если такой даты не бывает (например, `31.02.2026`), выведите `Такой даты нет`.
    starter: |
      from datetime import date

      days = ["понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"]
    tests:
      - input: "12.04.1961"
        output: "среда"
      - input: "08.12.2026"
        output: "вторник"
      - input: "01.01.2000"
        output: "суббота"
      - input: "31.02.2026"
        output: "Такой даты нет"
    hints:
      - 'Разделите дату на части: `day, month, year = input("Дата: ").split(".")` — и превратите каждую в число.'
      - 'Номер дня недели даёт `date(year, month, day).weekday()`: 0 — понедельник, 6 — воскресенье. Название — `days[номер]`.'
      - 'Несуществующая дата — это `ValueError` в `date(...)`: поставьте его в `try`.'
    solution: |
      from datetime import date

      days = ["понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"]
      day, month, year = input("Дата: ").split(".")
      try:
          when = date(int(year), int(month), int(day))
          print(days[when.weekday()])
      except ValueError:
          print("Такой даты нет")
    wrong:
      - |
        from datetime import date

        days = ["воскресенье", "понедельник", "вторник", "среда", "четверг", "пятница", "суббота"]
        day, month, year = input("Дата: ").split(".")
        try:
            when = date(int(year), int(month), int(day))
            print(days[when.weekday()])
        except ValueError:
            print("Такой даты нет")
      - |
        from datetime import date

        days = ["понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"]
        day, month, year = input("Дата: ").split(".")
        when = date(int(year), int(month), int(day))
        print(days[when.weekday()])
---

Сколько дней до каникул? Какой день недели будет 1 сентября? Сколько вам лет в днях? Для таких вопросов есть модуль `datetime`.

## Дата

Дата — объект `date`: год, месяц, число. Сегодняшнюю дату даёт `date.today()`:

```python
from datetime import date

today = date.today()
print(today)
print(today.year, today.month, today.day)

flight = date(1961, 4, 12)
print("Первый полёт человека в космос:", flight)
```

Дату печатают в виде год-месяц-число: так её одинаково понимают во всех странах. По-нашему её можно вывести самим: `f"{d.day}.{d.month}.{d.year}"`.

## Сколько дней между датами

Даты можно вычитать. Получается промежуток времени, а в нём — число дней `.days`:

```python
from datetime import date

new_year = date(2027, 1, 1)
start = date(2026, 12, 8)
print("До Нового года:", (new_year - start).days, "дней")
```

Даты можно и сравнивать: `<`, `>`, `==`. Раньше — значит меньше.

## Прибавить дни

Чтобы узнать дату через 100 дней, к дате прибавляют промежуток `timedelta`:

```python
from datetime import date, timedelta

start = date(2026, 12, 8)
print(start + timedelta(days=100))
print(start - timedelta(weeks=2))
```

## День недели

`weekday()` возвращает номер дня недели: 0 — понедельник, 6 — воскресенье. Название удобно брать из списка:

```python
from datetime import date

days = ["понедельник", "вторник", "среда", "четверг", "пятница", "суббота", "воскресенье"]
print(days[date(2027, 9, 1).weekday()])
```

## Несуществующая дата

31 февраля не бывает, и `date` сообщит об этом ошибкой `ValueError`:

```python error
from datetime import date

print(date(2026, 2, 31))
```

Если дату вводит человек, такую ошибку ловят через `try`, как в модуле «Файлы и ошибки».

**Справочник:** [модуль datetime](docs:library/datetime.html#module-datetime).
