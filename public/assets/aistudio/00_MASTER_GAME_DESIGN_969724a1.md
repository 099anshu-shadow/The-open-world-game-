# 00 — ASTRAVA Master Game Design

## 1. Product identity
**Title:** ASTRAVA  
**Tagline:** Your World. Your Story. Your Rules.  
**Genre:** Anime-stylized 3D fantasy open-world RPG  
**Primary platform:** Android  
**Secondary platform:** PC  
**Presentation target:** Premium, cohesive, polished 3D anime-fantasy RPG  
**Performance target:** 60 FPS target, supported through device-aware adaptive quality rather than a universal guarantee.

The Google AI Studio ASTRAVA project is a **Full 3D** project. Do not treat it as a 2D or 2.5D project.

## 2. Core experience pillars
1. **A connected fantasy world:** exploration should feel continuous and rewarding.
2. **A character-led story:** character identities, histories, relationships, and arcs matter.
3. **Expressive combat:** weapon use, character skills, elemental interactions, and readable feedback work together.
4. **A living world:** the world feels inhabited through NPCs, environments, activities, and Normal Life systems.
5. **Player freedom:** exploration and discovery should reward curiosity without turning the world into an empty checklist.
6. **Long-term evolution:** the game is designed to support meaningful new content and story development over multiple years.
7. **Premium presentation:** all visual, audio, animation, and interface systems should feel like parts of one authored game.

## 3. World structure
The shared world contains five established regions:
- Green Valley
- Frost Kingdom
- Desert Realm
- Shadow Forest
- Sky Kingdom

Main Story and Normal Life exist within the same shared world. The initial mode choice is locked; mode switching is not part of the approved design. Preserve the established implementation and rules for this system.

World exploration should be seamless during ordinary outdoor traversal. Use asynchronous background streaming where appropriate. Loading transitions are acceptable for initial entry, teleportation, dungeons, interiors, and other justified transitions.

## 4. Established story and character canon — preserve exactly
The following are established design decisions. Do not rewrite, replace, or silently omit them:
- Seven major story arcs:
  1. The Forgotten Awakening
  2. Five Broken Histories
  3. People Who Remember
  4. War of Five Crowns
  5. City That Never Existed
  6. Truth Behind the Script
  7. Choice Without a Fate
- Five story roles: Wanderer, Guardian, Seeker, Spellbound, Pathfinder. All five roles must appear in the Main Story and their arcs must reach completion.
- Lily is approximately 10 million years old and immortal. She once knew the whole world and lost her memories after The Great Alteration. The Main Hero awakens her in an ancient abandoned mechanism near the beginning. Her memories return gradually. Her true identity as ASTRAVA's most powerful being is revealed near the end, not prematurely.
- THE SCRIPT is the central mystery influencing fate, history, relationships, and memories.
- The Main Story's historical timeline spans 2,000 years.
- Preserve established longevity rules for powerful main/playable characters. Ordinary NPCs age naturally and can have families and generations.
- Preserve the two official starter heroes, male and female. Players choose between them. Their identities and designs are developer-defined; do not add player renaming or redesign unless explicitly approved.
- Preserve all existing approved characters, including Lily, Kael, and Sera. Inspect existing project files for their approved designs and roles.
- Preserve multiple endings, evolving story content, non-linear character arcs, and the approved mixed tone: emotion, action, comedy, friendship, mystery, betrayal, and epic fantasy.

Do not invent missing plot details to fill gaps. If source documents disagree, report the conflict and ask for a decision.

## 5. Gameplay systems — preservation requirements
Preserve existing approved systems and their current rules, including:
- Hybrid weapon + magic + character-skill combat.
- Companions and established character abilities.
- Permanent signature weapon plus special second weapon structure.
- Existing eight-element system and its approved names, properties, and reactions.
- Quest ranking from 1 to 5 stars. Do not replace with D–S ranks.
- Both independent quests and story quests where appropriate.
- Existing hybrid living-world simulation and hidden discoveries.
- Normal Life professions exactly:
  - Blacksmith
  - Farmer
  - Merchant
  - Fisherman
  - Explorer
  - Hunter
  - Treasure Hunter
  - Adventurer
- Do not substitute unapproved professions such as Cook, Alchemist, Miner, Builder, or Tailor.
- Preserve existing save data, quest progress, inventory, world state, and player settings.

Quest star rank should represent the designed quest's challenge and scope. Do not apply an arbitrary combat-performance formula to every quest.

## 6. Visual design objective
The current visual quality has been reported as inadequate. The goal is a complete game-wide visual overhaul:
- 3D world and environment art
- Character models and materials
- Rigging and animation
- Elemental and combat VFX
- Lighting, shadows, atmosphere, and weather
- Camera and cinematic presentation
- Menus, HUD, inventory, map, quests, and dialogue UI
- Audio-visual feedback
- Rendering quality and performance

The target is a cohesive premium anime-fantasy look, not a collection of unrelated effects or asset styles.

## 7. Display orientation and screen composition — approved direction
- Primary gameplay is **full-screen landscape**, using a **16:9 composition reference**, similar to the overall landscape presentation style of Genshin Impact.
- Treat 16:9 as the design/reference canvas, not as permission to force-stretch every device to exactly 16:9.
- Use the available device screen in immersive full-screen mode where Android platform behavior and system requirements allow.
- Support wider and narrower landscape phone aspect ratios with responsive layout, safe-area handling, and adaptive HUD placement.
- Never stretch character models, world geometry, UI, or artwork to fill a different aspect ratio.
- Avoid destructive cropping of important gameplay information. Adapt camera framing and UI margins.
- Test notches, camera cutouts, rounded corners, gesture navigation areas, and different landscape resolutions.
- Keep essential touch controls reachable and the central gameplay view clear.
- Do not switch to portrait gameplay unless a separately approved screen or flow requires it.

## 8. Technical baseline — do not migrate without approval
The current AI Studio project has been reported as:
- Native Android Kotlin
- Jetpack Compose
- Custom OpenGL ES 3.0 renderer
- Room Database for local persistence

Treat this as the existing baseline and verify it against the current repository before changing anything. Do not migrate to Unity, Unreal, React, Three.js, or another framework as part of a visual upgrade.

## 9. Non-negotiable implementation rules
- Audit before editing.
- Preserve all existing working systems.
- Never replace functional gameplay with static mockups.
- Never use placeholder UI that looks complete but has no working behavior.
- Never claim a visual feature is implemented until it is present in the actual build.
- Prefer reusable systems and data-driven configuration.
- Profile expensive effects on real target devices.
- Document any feature that cannot be implemented within the current renderer.
- Do not silently lower visual ambition; propose a technically realistic staged solution instead.
