# Brand notes

This repository carries the Cowlsly Labs brand from the canonical kit:
[`Cowlsly-Labs/branding-cowlsly-labs`](https://github.com/Cowlsly-Labs/branding-cowlsly-labs)
(branch `root`, commit `459596f`). The kit is the source of truth; update these
copies when the artwork there changes.

## Assets copied

21 files under `brand/logos/`, byte-identical to the kit (verified by git blob hash):

- `brand/logos/master/cowlsly-labs-master.{svg,-1024.png,-512.png}` — master colour logo
- `brand/logos/simple/cowlsly-labs-simple-{outline,solid}-{black,white}.{svg,-1024.png,-512.png}` — one-colour mark
- `brand/logos/simple/lockup/cowlsly-labs-simple-lockup-{black,white}.{svg,-1024.png,-512.png}` — mark with wordmark

Minimum sizes: master 240 px wide, outline mark 32 px, solid mark 24 px, lockup 120 px. Never recolour, stretch or retype the wordmark.

## Tokens applied

| Token | Hex | Where |
| --- | --- | --- |
| Ivory | `#F5F1E8` | `cowlsly_ivory`, `CowlslyColors.Ivory`, body surface |
| Ivory light | `#FFFCF7` | `cowlsly_ivory_light`, raised surfaces, text on fills |
| Marble | `#EDE8DF` | `cowlsly_marble`, quiet panels, secondary text on dark |
| Gold | `#C9A96E` | `cowlsly_gold`, structure and outlines |
| Gold deep | `#94713E` | `cowlsly_gold_deep`, gold at text weight |
| Emerald | `#008F65` | `cowlsly_emerald`, secondary/action |
| Emerald deep | `#006B4C` | `cowlsly_emerald_deep`, pressed actions and containers |
| Charcoal | `#252321` | `cowlsly_charcoal`, background and body text |
| Ruby | `#B3202C` | `cowlsly_ruby`, primary and destructive |

Wrong pre-kit values corrected in place: `#17191F` → `#252321`, `#C90016` → `#B3202C`, `#00A86B` → `#008F65`, `#F7F7F5` → `#F5F1E8`. Every existing resource and Compose symbol name is unchanged, so no call site moved. The footer line for Cowlsly Labs documents is `©2026 Cowlsly Labs.`

## Logo artwork

README header: `brand/logos/full/circle.png` (detailed circle logo), 180 px wide.
All six real logos live under `brand/logos/`: `full/square.png`, `full/circle.png`, `full/ivory-square.png`, `simple/square.png`, `simple/circle.png`, `simple/bar.png`.
Canonical set: `assets/logos/` in `Cowlsly-Labs/branding-cowlsly-labs`, same layout. These are the owner's real artwork; the redrawn SVGs were wrong, have been deleted and must not come back.
