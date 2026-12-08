# The offline Python reference

HandCode has a built-in reference: the official Python 3.11 documentation, readable without the internet. This folder builds it into `app/src/main/assets/docs/`.

## What the script does

1. Downloads the Python 3.11.17 source (the same Python version that runs in the app) and the official Russian translation of the docs ([python/python-docs-ru](https://github.com/python/python-docs-ru), branch 3.15). Both are pinned to a version or commit and checked by SHA-256.
2. Puts all translated paragraphs into one catalog. The Russian translation exists only for Python 3.15, so a paragraph is translated only where its English text is exactly the same in 3.11. Everything else stays in the original English.
3. Builds the HTML with Sphinx and the `handcode` theme (`theme/`): black and white, the app's fonts, light and dark modes, no sidebars, pages that fit a phone screen.
4. Removes what the app does not need (download links, build info) and copies the fonts.

The sources are pinned, so a rebuild gives the same reference.

## Rebuilding

You need Python 3.12 or newer and about 5 minutes. In the project folder:

```
python -m venv build/docs-venv
build/docs-venv/Scripts/python -m pip install -r tools/docs/requirements.txt
build/docs-venv/Scripts/python tools/docs/build_docs.py
```

On Linux and macOS, use `build/docs-venv/bin/python`. Downloads and intermediate files go to `build/docs/`.

After a rebuild, run the course autotest: it checks that every `docs:` link in the lessons still points to an existing page and anchor.

## Licenses

- The Python documentation: © Python Software Foundation, [PSF License](https://docs.python.org/3/license.html).
- The Russian translation: [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/).
- Sphinx, which builds the pages and runs the search: BSD 2-Clause License. The Russian search uses Snowball stemming: BSD 3-Clause License.

The license texts are in `app/src/main/assets/licenses/` and on the app's About screen.
