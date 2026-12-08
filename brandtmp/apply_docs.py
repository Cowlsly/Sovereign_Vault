import pathlib
import re

HDR = (
    '<p align="center">\n'
    '  <img src="brand/logos/master/cowlsly-labs-master-512.png" alt="Cowlsly Labs" width="360">\n'
    '</p>\n\n'
)

PAL = (
    '\n## Brand\n\n'
    'Cowlsly Labs palette — Ivory `#F5F1E8` · Ivory light `#FFFCF7` · Marble `#EDE8DF` · '
    'Gold `#C9A96E` · Gold deep `#94713E` · Emerald `#008F65` · Emerald deep `#006B4C` · '
    'Charcoal `#252321` · Ruby `#B3202C`. Gold is structure, emerald means act or succeeded, '
    'ruby is destructive and jewels only. See [BRAND-NOTES.md](BRAND-NOTES.md).\n'
)

FOOT = '\n---\n\n©2026 Cowlsly Labs.\n'

BRAND = """# Brand notes

This repository carries the Cowlsly Labs brand from the canonical kit,
[Cowlsly-Labs/branding-cowlsly-labs](https://github.com/Cowlsly-Labs/branding-cowlsly-labs)
(branch `root`, commit `459596f`). The kit is the source of truth.

## Assets copied

21 files under `brand/logos/`, byte-identical to the kit (verified by git blob hash):

- `brand/logos/master/cowlsly-labs-master.{svg,-1024.png,-512.png}` — master colour logo
- `brand/logos/simple/cowlsly-labs-simple-{outline,solid}-{black,white}.{svg,-1024.png,-512.png}` — one-colour mark
- `brand/logos/simple/lockup/cowlsly-labs-simple-lockup-{black,white}.{svg,-1024.png,-512.png}` — mark with wordmark

Minimum sizes: master 240 px wide, outline mark 32 px, solid mark 24 px, lockup 120 px.
Never recolour, stretch or retype the wordmark.

## Tokens

| Token | Hex | Role |
| --- | --- | --- |
| Ivory | `#F5F1E8` | body surface |
| Ivory light | `#FFFCF7` | raised surfaces, text on fills |
| Marble | `#EDE8DF` | quiet panels |
| Gold | `#C9A96E` | structure, outlines |
| Gold deep | `#94713E` | gold at text weight |
| Emerald | `#008F65` | act, succeeded |
| Emerald deep | `#006B4C` | pressed actions |
| Charcoal | `#252321` | background, body text |
| Ruby | `#B3202C` | destructive, jewels only |

## Documents

`README.md` follows `docs/REPOSITORY-README-SCHEMA.md`: logo at the top, one-paragraph
description, palette summary, footer `©2026 Cowlsly Labs.`
"""


def transform(text: str) -> str:
    text = re.sub(r'<p align="center">\s*<img src="brand/logos/master/.*?</p>\n*', '', text, flags=re.S)
    text = re.sub(r'<p align="center">\s*<img src="assets/branding/[^>]*>\s*</p>\n*', '', text, flags=re.S)
    text = re.sub(
        r'<!-- cowlsly-labs-animated-banner -->.*?<!-- /cowlsly-labs-animated-banner -->\n*',
        '',
        text,
        flags=re.S,
    )
    text = re.sub(r'\n*## Brand\n.*?BRAND-NOTES\.md\)\.\n', '', text, flags=re.S)
    text = re.sub(r'\n*---\n+\u00a92026 Cowlsly Labs\.\s*$', '', text)
    return HDR + text.strip('\n') + '\n' + PAL + FOOT


def main() -> None:
    readme = pathlib.Path('README.md')
    if readme.exists():
        readme.write_text(transform(readme.read_text(encoding='utf-8')), encoding='utf-8')
    notes = pathlib.Path('BRAND-NOTES.md')
    if not notes.exists():
        notes.write_text(BRAND, encoding='utf-8')


if __name__ == '__main__':
    main()
