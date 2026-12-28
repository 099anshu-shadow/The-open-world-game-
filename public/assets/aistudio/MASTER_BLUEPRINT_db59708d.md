# ASTRAVA — Master Blueprint
Tagline: Your World. Your Story. Your Rules.
Project target: Full 3D anime-stylized fantasy open-world RPG. Android first, PC second.

## 1. Product and architecture invariants
- Native Android Kotlin + Jetpack Compose + custom OpenGL ES 3.0 renderer + Room persistence.
- Do not migrate to Unity, Unreal, React, Three.js, or another engine/framework without explicit approval.
- Preserve working systems and existing code. Back up before structural edits.
- 60 FPS target on capable devices, not a universal guarantee. Adaptive quality, LOD, culling, pooling, memory/thermal/battery awareness.
- Seamless outdoor traversal through asynchronous background region streaming. Loading transitions are appropriate for initial entry, teleportation, dungeons/interiors.
- Full-screen landscape-first. 16:9 is composition reference, not a fixed render surface. Support wider aspect ratios using responsive UI and camera framing. Respect cutouts, safe areas and gesture navigation. Never stretch assets or crop important HUD.
- Offline local save through Room. Google Sign-In/cloud sync is optional future work, not a requirement for core offline play.

## 2. Canonical world
Five connected regions:
1. Green Valley
2. Frost Kingdom
3. Desert Realm
4. Shadow Forest
5. Sky Kingdom

Main Story and Normal Life share the world but are distinct initial mode choices. A save slot locks its selected initial mode; do not allow arbitrary mode switching afterward.

## 3. Characters and story
- Two official starter heroes: male and female. Keep their approved identities and design. Current implementation report associates the heroes with Kael and Sera; confirm exact role mapping against the authoritative Master Blueprint before renaming or changing.
- Preserve Kael, Sera and Lily.
- Five story roles: Wanderer, Guardian, Seeker, Spellbound, Pathfinder.
- Seven approved narrative arcs:
  1. The Forgotten Awakening
  2. Five Broken Histories
  3. People Who Remember
  4. War of Five Crowns
  5. City That Never Existed
  6. Truth Behind the Script
  7. Choice Without a Fate
- Main Story timeline spans 2,000 years.
- Lily is approximately 10 million years old, immortal, once knew the whole world, and lost memories after The Great Alteration. The main hero awakens her in an ancient abandoned mechanism near the beginning. Memories return gradually; her true identity as ASTRAVA's most powerful being is revealed near the end, not early.
- THE SCRIPT is central mystery influencing fate, history, relationships and memories.
- Ordinary NPCs age naturally and have families/generations; powerful main/playable characters follow approved longevity rules.
- Multiple endings, evolving non-linear character arcs. Preserve all established story beats; do not invent canon details when sources are absent.

## 4. Element system
The game has eight approved elements and established reactions. Existing report names them as Frost/Cryo, Fire/Pyro, Lightning/Electro, Wind/Anemo, Light/Solar, Water/Hydro, Earth/Geo, Shadow/Void, and lists reactions including ECLIPSE, MELT, VOID SURGE, SHATTER, CONDUCT, SWIRL, FREEZE, CRYSTALLIZE, RESONANCE. Treat report values as provisional implementation references until reconciled against the authoritative approved element chart. Do not rename, rebalance, or add reactions without approval.

## 5. Normal Life professions — exact list
- Blacksmith
- Farmer
- Merchant
- Fisherman
- Explorer
- Hunter
- Treasure Hunter
- Adventurer
Do not substitute Cook, Alchemist, Miner, Builder, Tailor, or other professions. Cooking/crafting activities, if present, must not become extra professions unless approved.

## 6. Quest system
Use quest design ranking 1★ through 5★. The star rating reflects authored quest difficulty/design. Do not use D–S ranks. Do not use a universal combat-performance formula as the sole rating mechanism for every quest.

## 7. Weapons and equipment
- Permanent signature weapon plus special second weapon according to approved character design.
- Preserve approved weapon classes and naming. Powerful weapons need clear silhouette, material, lore, animation, sound and readable combat effects.
- Artifacts/relics need data-driven definitions, origin/lore, rarity, equipment rules and save compatibility.
- Do not invent a replacement weapon structure if the approved structure is not in the source files.

## 8. Visual direction
High-quality stylized anime 3D, strong silhouettes, coherent materials, detailed regional architecture, layered terrain, believable scale, rich but readable lighting, soft shadows, atmospheric depth, high-quality animation, restrained VFX and readable mobile combat telegraphs. Reference Genshin-like polish only as broad presentation inspiration; do not copy protected assets or exact UI.

## 9. Proposed content vs canon
New wildlife, monster families, bosses, weapons, artifacts, weather variants and regional landmarks are proposals until approved. Store them as content data and label `proposal=true` until signed off. Do not silently add proposal content to the canonical story.

## 10. Extension rules
Use data-driven registries for characters, NPCs, creatures, enemies, bosses, regions, weather, weapons, artifacts, quests and dialogue. New content should be additive, versioned, testable, and save-migration-safe. Never hard-code content into rendering code.
