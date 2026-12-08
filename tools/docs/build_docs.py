"""Собирает справочник HandCode: официальную документацию Python 3.11 на русском.

Официальный русский перевод готов только для Python 3.15, а в приложении Python 3.11.
Поэтому скрипт собирает документацию Python 3.11.17 (как в приложении) из её исходников
и берёт перевод 3.15 там, где английский абзац совпадает слово в слово. Остальное
остаётся английским оригиналом.

Запуск (подробнее — в README.md рядом):
    python tools/docs/build_docs.py

Результат кладётся в app/src/main/assets/docs. Источники закреплены (версия, коммит и
контрольная сумма), поэтому повторная сборка даёт тот же справочник.
"""

import argparse
import hashlib
import io
import os
import re
import shutil
import subprocess
import sys
import tarfile
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent

# Исходники документации: та же версия Python, что внутри приложения (Chaquopy 17.2.0).
CPYTHON_TAG = "v3.11.17"
CPYTHON_URL = f"https://github.com/python/cpython/archive/refs/tags/{CPYTHON_TAG}.tar.gz"
CPYTHON_SHA256 = "b1370f87a41dab68ab0d7f04268cc891196a64de2211f7bfdf99c2e68c123370"
# Из исходников нужны только эти части (остальное документация не читает).
CPYTHON_PARTS = (
    "Doc/",
    "Include/patchlevel.h",
    "Parser/",
    "Grammar/",
    "Tools/scripts/diff.py",
    "Lib/test/exception_hierarchy.txt",
)

# Официальный русский перевод: ветка 3.15 репозитория python/python-docs-ru.
RU_COMMIT = "4414c1243025bdeb7725d575f28457e3d33056d6"
RU_URL = f"https://github.com/python/python-docs-ru/archive/{RU_COMMIT}.tar.gz"
RU_SHA256 = "43b37918efca35236f77e6efcfee96ca7a42afc034c36bc2dcbb8603e837d2f7"
# Дата этого коммита: по ней Sphinx ставит год в копирайте, чтобы сборка не зависела от дня запуска.
SOURCE_DATE_EPOCH = "1796515830"

# Все переводы складываем в один каталог: тогда перевод находится, даже если статья
# в 3.15 переехала в другой файл (например, встроенные функции).
DOMAIN = "python-docs"

# Шрифты приложения: справочник выглядит как остальной HandCode.
FONTS = (
    "montserrat_regular.ttf",
    "montserrat_semibold.ttf",
    "montserrat_bold.ttf",
    "jetbrains_mono_regular.ttf",
    "jetbrains_mono_bold.ttf",
)


def download(url: str, target: Path, sha256: str) -> None:
    if not target.exists():
        print(f"Скачиваю {url}")
        request = urllib.request.Request(url, headers={"User-Agent": "HandCode-docs-build"})
        with urllib.request.urlopen(request, timeout=120) as response:
            target.write_bytes(response.read())
    digest = hashlib.sha256(target.read_bytes()).hexdigest()
    if digest != sha256:
        target.unlink()
        sys.exit(f"Контрольная сумма {target.name} не совпала: {digest}. Файл удалён, проверьте источник.")


def extract_cpython(archive: Path, target: Path) -> Path:
    shutil.rmtree(target, ignore_errors=True)
    with tarfile.open(archive) as tar:
        members = [m for m in tar.getmembers() if m.name.split("/", 1)[-1].startswith(CPYTHON_PARTS)]
        tar.extractall(target, members=members, filter="data")
    (source,) = target.iterdir()
    return source


def build_catalogs(archive: Path, locales: Path) -> int:
    """Переводы из всех .po → один каталог DOMAIN; переводы шаблонов (sphinx.po) — отдельно."""
    from babel.messages.catalog import Catalog
    from babel.messages.mofile import write_mo
    from babel.messages.pofile import read_po

    shutil.rmtree(locales, ignore_errors=True)
    folder = locales / "ru" / "LC_MESSAGES"
    folder.mkdir(parents=True)
    texts = Catalog(locale="ru", domain=DOMAIN)
    templates = None
    with tarfile.open(archive) as tar:
        for member in sorted(tar.getmembers(), key=lambda m: m.name):
            if not member.name.endswith(".po"):
                continue
            name = member.name.split("/", 1)[1]
            catalog = read_po(io.BytesIO(tar.extractfile(member).read()), locale="ru")
            if name == "sphinx.po":
                templates = catalog
                continue
            for message in catalog:
                # Пустые и «нечёткие» (непроверенные) переводы не берём.
                if message.id and message.string and not message.fuzzy and message.id not in texts:
                    texts.add(message.id, message.string)
    with open(folder / f"{DOMAIN}.mo", "wb") as file:
        write_mo(file, texts)
    if templates is not None:
        with open(folder / "sphinx.mo", "wb") as file:
            write_mo(file, templates)
    return len(texts)


def configure(doc: Path, locales: Path) -> None:
    """Дописывает в conf.py документации наши настройки сборки."""
    overrides = f"""

# --- HandCode: справочник для приложения (tools/docs/build_docs.py) ---
language = 'ru'
locale_dirs = [{str(locales)!r}]
gettext_compact = {DOMAIN!r}
html_theme = 'handcode'
html_theme_path = [{str(HERE / 'theme')!r}]
html_theme_options = {{}}
html_sidebars = {{}}
html_additional_pages = {{'index': 'indexcontent.html'}}
html_use_opensearch = ''
html_copy_source = False
html_show_sourcelink = False
html_last_updated_fmt = None
# В оригинале заголовок «3.11.17 Documentation» по-английски и без перевода.
html_title = f'Документация Python {{release}}'
html_short_title = html_title
exclude_patterns = exclude_patterns + ['whatsnew/changelog.rst']
extensions = [name for name in extensions if name != 'sphinxext.opengraph']
"""
    conf = doc / "conf.py"
    conf.write_text(conf.read_text(encoding="utf-8") + overrides, encoding="utf-8")


def tidy(html: Path) -> None:
    """Убирает то, что в приложении не нужно, и кладёт шрифты."""
    # Картинка для соцсетей и поиск по списку изменений (его в справочнике нет) не нужны.
    for name in (".buildinfo", "objects.inv", "_static/og-image.png", "_static/changelog_search.js"):
        (html / name).unlink(missing_ok=True)
    # Ссылка «Скачать документацию» ведёт на архивы в интернете — в приложении её нет.
    index = html / "index.html"
    text = index.read_text(encoding="utf-8")
    text = re.sub(r'\s*<p class="biglink"><a class="biglink" href="download.html">.*?</p>', "", text, flags=re.S)
    index.write_text(text, encoding="utf-8", newline="\n")
    fonts = html / "_static" / "fonts"
    fonts.mkdir(exist_ok=True)
    for name in FONTS:
        shutil.copy2(ROOT / "app" / "src" / "main" / "res" / "font" / name, fonts / name)
    unix_newlines(html)


def unix_newlines(html: Path) -> None:
    """Sphinx на Windows пишет переводы строк CRLF. Делаем LF, как при сборке на Linux:
    тогда справочник один и тот же, где бы его ни собрали."""
    for path in html.rglob("*"):
        if path.suffix in (".html", ".js", ".css", ".txt", ".json"):
            data = path.read_bytes()
            if b"\r\n" in data:
                path.write_bytes(data.replace(b"\r\n", b"\n"))


def main() -> None:
    # Консоль Windows по умолчанию не в UTF-8: без этого русский вывод может сломаться.
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--work", type=Path, default=ROOT / "build" / "docs", help="рабочая папка")
    parser.add_argument("--out", type=Path, default=ROOT / "app" / "src" / "main" / "assets" / "docs")
    args = parser.parse_args()
    work: Path = args.work
    work.mkdir(parents=True, exist_ok=True)

    cpython_archive = work / f"cpython-{CPYTHON_TAG}.tar.gz"
    ru_archive = work / f"python-docs-ru-{RU_COMMIT[:12]}.tar.gz"
    download(CPYTHON_URL, cpython_archive, CPYTHON_SHA256)
    download(RU_URL, ru_archive, RU_SHA256)

    source = extract_cpython(cpython_archive, work / "cpython")
    locales = work / "locales"
    count = build_catalogs(ru_archive, locales)
    print(f"Переводов в каталоге: {count}")
    configure(source / "Doc", locales)

    html = work / "html"
    shutil.rmtree(html, ignore_errors=True)
    env = dict(os.environ, SOURCE_DATE_EPOCH=SOURCE_DATE_EPOCH)
    command = [sys.executable, "-m", "sphinx", "-b", "html", "-q", "-j", "auto",
               "-d", str(work / "doctrees"), str(source / "Doc"), str(html)]
    print("Собираю страницы (несколько минут)...")
    subprocess.run(command, check=True, env=env)
    tidy(html)

    shutil.rmtree(args.out, ignore_errors=True)
    shutil.copytree(html, args.out)
    pages = sum(1 for _ in args.out.rglob("*.html"))
    size = sum(p.stat().st_size for p in args.out.rglob("*") if p.is_file())
    print(f"Готово: {pages} страниц, {size / 1024 / 1024:.1f} МБ, папка {args.out}")


if __name__ == "__main__":
    main()
