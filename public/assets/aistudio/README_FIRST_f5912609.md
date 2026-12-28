# ASTRAVA — Male Starter Hero Complete Pack

This package groups the character visual reference, Google AI Studio prompt,
implementation plan, Kotlin foundation code, and integration notes.

## Important project constraints
- Target project: Google AI Studio ASTRAVA project.
- Existing architecture: Native Android Kotlin + Jetpack Compose + custom OpenGL ES 3.0 + Room.
- Do not migrate engines/frameworks.
- Do not replace approved character canon or existing working systems.
- The generated reference board is a visual proposal, not proof of a production-ready 3D model.
- Kotlin files here are foundations/adapters. They are NOT guaranteed drop-in replacements for the existing project because its exact renderer, physics, asset-loader, and input APIs have not been inspected.

## Contents
- `reference_images/`: generated character reference board.
- `prompts/GOOGLE_AI_STUDIO_MASTER_PROMPT.txt`: copy-paste implementation prompt.
- `docs/`: design specification, animation plan, file structure, integration and QA.
- `app_reference/`: Kotlin starter code organized by responsibility.

## How to use
1. Back up the existing ASTRAVA project and save data.
2. Upload the reference board and this package's design documents to Google AI Studio.
3. Paste `prompts/GOOGLE_AI_STUDIO_MASTER_PROMPT.txt`.
4. Ask the AI Studio agent to audit the existing code and map these foundations to actual classes.
5. Do not replace existing files until the agent shows the exact changes and you approve them.
6. Integrate the Kotlin foundations with the existing OpenGL renderer, physics, camera, and input systems.
7. Import/author real 3D model and animation assets separately; Kotlin source code alone does not create a rigged 3D character.

## Visual target
Premium anime-style fantasy RPG protagonist, consistent front/back/side identity,
detailed face and outfit, weapon design, humanoid rig, locomotion cycle,
and in-game third-person presentation. The reference image's white/blue/gold
outfit and blue energy sword are provisional visual direction only.
Preserve any already-approved official starter-hero design.
