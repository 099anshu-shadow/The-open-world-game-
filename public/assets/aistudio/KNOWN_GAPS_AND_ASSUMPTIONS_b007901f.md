# Known gaps and assumptions at package creation

## Files reviewed
- `astrava_report.md`
- `implementation_plan.md`
- `implementation_plan (1).md`
- A screenshot of the current AI Studio emulator preview.
The retrieved Library did not include the complete Kotlin source repository, Gradle wrapper, or all runtime logs.

## Reported, not independently re-tested
The project report claims 42 Kotlin files, a native Kotlin/Compose/OpenGL ES 3.0/Room architecture, five preliminary regions, some characters, combat/quest/save systems, successful cloud build and unit tests. It explicitly says physical device/emulator runtime verification remains outstanding.

## Conflicts requiring correction
- Report and old plan mention D–S quest ranks. Canonical requirement is 1–5 stars.
- Old plan lists Cook, Alchemist, Smith, Farmer, Fisher, Miner, Builder, Tailor. Canonical professions are Blacksmith, Farmer, Merchant, Fisherman, Explorer, Hunter, Treasure Hunter, Adventurer.
- Older report lists Kael/Sera as starters and adds Aurelia and other story/boss content. Verify against approved Master Blueprint before changing canon.
- An older plan allowed portrait-responsive UI; current confirmed direction is landscape-first.
- Some report content includes proposed bosses, story chapters, recipes and item details not independently confirmed as canon. Treat as implementation data requiring approval.
- Report's elemental reaction values are not automatically authoritative if they conflict with the approved element chart.

## Startup
A screenshot of an emulator preview shows a main menu-like screen, but it does not show the reported failure state or root cause. Need exact error screenshot and first Gradle/Logcat error. Do not claim diagnosis.

## Code package status
The source files in `03_SOURCE_CODE` form a minimal starter foundation, not the complete open-world game. It intentionally does not pretend to contain finished 3D models, rigs, animations, boss AI, physics, weather simulation or a production world renderer.
