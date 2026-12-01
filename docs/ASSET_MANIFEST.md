# Asset manifest

## Active character art

The arena, title and ending use a 320×180 art buffer with nearest-neighbor sampling. The original traveler artwork lives in `tools/build_traveler.py` (project license). Run it with Python 3 and Pillow to export `assets/actors/traveler.png`. The sheet has eight columns and three rows of untrimmed 96×72 cells, with the floor pivot at (48, 68) from the top left. Rows hold idle, walk and brush attack in that order. Transparent margins accommodate the backswing and ink arc. Each opaque character silhouette has a one-pixel ink contour. `TravelerClip` specifies the frame exposures. Idle loops over 2.40 seconds, walk loops every 80 campaign units, and an accepted answer plays the 0.64-second attack once.

The original monster sprites are authored in `tools/build_monsters.py` under the project license. Run it with Python 3 and Pillow to export `assets/actors/monsters-1.png` through `monsters-4.png`. Each 720×960 atlas has one row per campaign encounter in ID order and six 120×96 idle cells per row. Cells share the floor pivot (60, 94) from the top left. Resting silhouettes measure 90 art pixels tall, compared with the traveler's 60. Idle loops every 1.8 seconds with a brief blink. Weather spirits drift and Mr. Kotoba keeps his single eye and serrated mouth.

`CombatEffects` emits ink droplets at brush release. Monster impacts use a short red flash and sparks. On defeat, the sprite dissolves from top to bottom and sheds particles sampled from its own silhouette. The effect finishes before victory. Mr. Kotoba flashes at each accepted answer and dissolves after the last.

DistrictArt generates two 512×112 repeating strips per district. ScreenView draws the physical street furniture at full scroll speed and the silhouettes at 20% and 62%. Lantern tassels move in whole pixels. Full-screen menu layouts and the cinematic skip sheet use a 320×180 source grid. Gameplay lettering and rendered handwriting share the 320×180 buffer. Pointer samples retain their original input precision.

The table includes assets from the original prototype that are still used by the campaign or its regression tests.

| Path / asset | Purpose | Dimensions / frames | Format | Status |
| --- | --- | --- | --- | --- |
| `assets/fonts/DotGothic16-Regular.ttf` | Japanese and Latin pixel UI text | Selected glyphs | TTF | Included in JAR |
| `assets/fonts/DotGothic16-OFL.txt` | Font notices/license | N/A | Text | Included in JAR |
| `assets/fonts/cinematic.fnt` and `cinematic.png` | Cinematic A–Z lettering and layout reference | 320×180 source image, 7-pixel-tall glyphs | BMFont / PNG | Included in JAR |
| `assets/SkipAnim.png` | Animated cinematic Skip control | Two arrow poses on a 320×180 sheet | PNG | Included in JAR |
| `assets/data/kanji/water-source.svg` | Original ordered 水 paths, provenance | 109×109 viewBox, four paths; not a sprite sheet | SVG | Preserved KanjiVG original, CC BY-SA 3.0 |
| `assets/data/kanji/water.json` | Derived cubic templates | Four ordered strokes; sampled at load | JSON | Implemented, CC BY-SA 3.0 derived data |
| `assets/data/kanji/KanjiVG-LICENSE.txt` | Preserved supplied license | N/A | Text | Included in JAR |
| `assets/data/level.json` | Level solids, spawns, projectile/enemy tuning, elemental matrix | 1800-unit horizontal level | JSON | Implemented |
| `assets/CREDITS.md` | Font/data authors, source URLs, attribution, changes and license links | N/A | Markdown | Included in JAR |
| `assets/audio/` | Six synthesized music loops, supplied story track and six sound effects | Generated WAVs use 22,050 Hz mono PCM | WAV / MP3 | Included in JAR |

Font and stroke sources are documented in the [credits](../assets/CREDITS.md).

Verified SHA256 snapshot values (2026-11-14):

| File | SHA256 |
| --- | --- |
| water-source.svg | `17025cc265555ea3172b361fee740e58f178c7ed61fb7d1c7124175358f2d41e` |
| water.json | `de9e09de4c869d44c275aac36101bd7cd82f79cd9c7d52da2c98fe8457838300` |

## Star layer, tutorial props and gameplay lettering

| Runtime asset | Source and playback |
| --- | --- |
| `scene/stars.png` | Original transparent 320×180 artwork drawn at 75% opacity behind submenus and scenes. The title uses its original red background. Pause uses a 75% black backdrop over the arena. |
| `scene/tutorial-house.png` | Four 136×90 frames at 4 fps. The house sits on its bottom edge and cycles chimney smoke and window light. |
| `scene/tutorial-exit.png` | Eight 52×82 frames anchored at the floor. Idle alternates two sign frames at 2 fps. A correct tutorial answer opens the door over six frames at 9 fps. |
| `fonts/gameplay.fnt` and `fonts/gameplay.png` | Bitmap glyphs on a 512×512 page. Latin letter shapes come from the authored Saves artwork. Japanese glyphs and punctuation are rasterized from the included DotGothic16 font under its accompanying OFL license. |

Run `java tools/BuildSceneArt.java` with JDK 21 from the repository root to regenerate the images and font. Animation sheets use consecutive horizontal frames, transparent margins, and nearest-neighbor filtering.
