# Creature, monster and boss design production specification

All entries in this file are taxonomy and production slots. New named creatures/bosses remain proposals until approved.

## Creature families
- Passive wildlife: birds, fish, small mammals, insects, grazing fauna.
- Neutral magical fauna: luminous moths, crystal-backed fauna, seed spirits, floating wisps.
- Defensive fauna: territorial beasts with warning, retreat and nest-defense states.
- Rare/ancient fauna: large silhouette, unique habitat, scarce spawn rules and lore hook.
For every creature: front/side/back, scale chart, anatomy, locomotion, habitat, diet/behavior, idle/walk/run/flee/attack if applicable, sound identity, material sheet, collision profile, navigation, LOD and drop rules.

## Enemy tiers
- Low-level: one or two readable attacks, short recovery, clear wind-up; teaches basic combat.
- Mid-level: 2–3 attacks, group roles (melee/ranged/support/guard), basic elemental interactions.
- High-level: phase changes, arena awareness, counters, distinct locomotion, stronger but readable telegraphs.
- Elite: one signature mechanic, weak point/armor/support behavior, unique silhouette.
No unavoidable attacks. Mobile telegraphs must remain readable and never be obscured by particles.

## Boss package
Regional guardian; ancient construct; colossal beast; weather/element-linked; faction champion; main-story arc boss. Each boss needs concept turnarounds, scale comparison, arena blockout, navigation constraints, 3–5 signature moves, phase diagram, telegraph shapes/colors, counter windows, hit reactions, cinematic intro/outro, camera blocking, spatial audio cues, rewards and save-safe encounter state. Named boss concepts require canon approval.

## AI and performance
Use behavior trees or finite-state machines with deterministic transitions, perception radius, leash rules, target selection, attack cooldowns, telegraph timing, recovery windows and bounded update rates. Pool projectiles/VFX, use distance-based AI throttling and LOD.
