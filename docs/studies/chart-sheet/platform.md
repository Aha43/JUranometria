# Chart sheets, weighed on one machine

Sprint 18, issue #141; classified in Sprint 31, issue #315.

**This is one machine's answer.** What is written here is what the desktop
this was generated on calls things and binds; another desktop answers differently
and is not wrong. The contract holds it to reproducing within an environment,
never across two - the portable half of this study is the document beside it.

| the machine | |
|---|---|
| operating system | Mac OS X |
| architecture | aarch64 |
| Java | 21.0.12.1 |
| headless | true |

Recorded on: `Mac OS X 27.2.1/aarch64/Eclipse Adoptium 21.0.12.1+1-LTS`

What a sheet weighs is what its fonts encode to: an SVG with its text as
outlines carries the glyph paths of whatever font drew it, and a PNG carries
whatever those glyphs rasterised to. How many labels the page placed is
the fonts' answer as well: the renderer fits a label by its font's metrics, so
another machine may fit one more or one fewer on the same sheet - the
solar-system sheet placed 15 on macOS and 14 on Linux (#418). The report
beside this one carries the file's structure - its shapes and its paper -
which is the sheet's own answer and the same everywhere.

| file | bytes | labels placed |
|---|---:|---:|
| `sheet-a4.svg` | 461379 | 26 |
| `sheet-letter.svg` | 504392 | 26 |
| `sheet-a4-outlines.svg` | 536890 | 0 (as outlines) |
| `sheet-a4-modules.svg` | 392296 | 16 |
| `sheet-a4.pdf` | 516013 | 26 as outlines |
| `sheet-a4-modules.pdf` | 421221 | 16 as outlines |
| `sheet-a4-300dpi.png` | 428020 | 26 |
| `sheet-a4-solar-system.svg` | 397017 | 14 |
| `sheet-a4-solar-system.pdf` | 420491 | 14 as outlines |
| `sheet-a4-solar-system.png` | 376012 | 14 |
