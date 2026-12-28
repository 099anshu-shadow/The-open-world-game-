# ASTRAVA — Complete Game Design Pack
Version: 1.0  
Purpose: Design and implementation reference for upgrading the existing Google AI Studio ASTRAVA project.

## What this pack is
This pack defines the intended game experience and the visual, animation, VFX, UI, rendering, performance, and quality standards for ASTRAVA. It is intended to be uploaded into Google AI Studio alongside the current project reports and implementation plan.

This is a design specification, not a replacement codebase and not permission to discard existing systems.

## Files in this pack
1. `00_MASTER_GAME_DESIGN.md` — project identity, pillars, canon, non-negotiable constraints.
2. `01_VISUAL_ART_DIRECTION.md` — overall art style, visual language, color/material principles.
3. `02_WORLD_AND_ENVIRONMENT_DESIGN.md` — five regions, world dressing, weather, water, environmental storytelling.
4. `03_CHARACTER_AND_ANIMATION_DESIGN.md` — character presentation, rigs, movement, facial acting, animation quality.
5. `04_COMBAT_AND_ELEMENTAL_VFX_DESIGN.md` — combat readability, eight-element visual treatment, skills, impacts and particles.
6. `05_LIGHTING_CAMERA_AND_RENDERING.md` — lighting, shadows, camera, post-processing and OpenGL ES implementation direction.
7. `06_UI_UX_AND_SCREEN_DESIGN.md` — menus, HUD, mobile controls, inventory, map, quests and dialogue.
8. `07_AUDIO_AND_CINEMATIC_PRESENTATION.md` — sound direction, dialogue presentation, cutscenes and feedback.
9. `08_TECHNICAL_IMPLEMENTATION_ROADMAP.md` — safe implementation phases for the existing Android architecture.
10. `09_QA_AND_VISUAL_ACCEPTANCE_CRITERIA.md` — verification checklist and definition of done.

## How to use in Google AI Studio
1. Upload all Markdown files in this pack.
2. Also provide the latest project report, current implementation plan, screenshots, and any existing Master Blueprint that contains approved story and gameplay details.
3. Ask AI Studio to read every design file before proposing code changes.
4. Ask it to compare the design pack against the actual source code and current implementation.
5. Require a gap analysis that identifies: already implemented, partially implemented, missing, technically constrained, and conflicting.
6. Have it update the implementation plan first. Do not authorize destructive changes until the plan and previews are reviewed.
7. Implement in small, testable phases and verify each phase in the actual Android build.

## Important source-of-truth rule
If this pack does not specify a detail, inspect the existing approved ASTRAVA Master Blueprint, source code, and project files. Do not invent canon, replace established decisions, or silently remove features.

## Suggested first prompt
"Read all uploaded ASTRAVA design documents and the existing project files. Treat the design pack as the visual and presentation target, while the approved ASTRAVA Master Blueprint and existing source code remain the source of truth for established story, characters, elements, quests, professions, modes, and gameplay rules. First produce a detailed implementation gap analysis and an updated phased implementation plan. Do not modify code, delete systems, migrate frameworks, or change canon yet. Identify the best four visual preview targets and explain how each can be implemented using the current Native Android Kotlin, Jetpack Compose, and custom OpenGL ES 3.0 architecture."


## Approved display direction
Approved display direction: primary gameplay is full-screen landscape with a 16:9 composition reference, adapted responsively to real device aspect ratios.
