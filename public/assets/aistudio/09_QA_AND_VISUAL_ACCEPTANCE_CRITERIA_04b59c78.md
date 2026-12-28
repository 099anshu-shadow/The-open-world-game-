# 09 — QA and Visual Acceptance Criteria

## 0. Landscape and screen-ratio checks
- Primary gameplay runs in landscape orientation.
- Layout is composed against a 16:9 reference.
- Full available display area is used where platform behavior allows.
- No stretched geometry, distorted characters, or stretched UI assets.
- No important HUD elements or touch controls are clipped on wider/narrower landscape displays.
- Safe areas, camera cutouts, rounded corners, and gesture navigation areas are respected.
- Camera framing remains readable across tested landscape aspect ratios.
- Touch controls remain reachable and do not obscure the main action.

## 1. General definition of done
A visual upgrade is complete only when:
- It is integrated into the actual Android application.
- It builds successfully.
- It works at runtime.
- It does not break existing gameplay or save data.
- It has been checked at representative screen sizes.
- Its performance impact has been measured.
- Evidence is provided through actual screenshots or recordings.

A design document, mockup, generated concept image, or code stub alone is not completion.

## 2. World and environment checks
- All five established regions retain their identity.
- Terrain has depth and varied silhouettes.
- No obvious missing surfaces or major seams.
- Props are not visibly duplicated in repetitive patterns.
- Walkable paths are readable.
- Character feet contact the ground.
- Water and weather effects do not obscure navigation.
- Streaming transitions do not cause severe stutter or missing geometry.

## 3. Character checks
- Character identity is preserved.
- Model proportions and materials are coherent.
- No severe mesh clipping.
- Hair and accessories remain attached.
- Weapons attach correctly.
- Animation transitions do not snap.
- Feet do not visibly slide during ordinary movement.
- Character remains readable at gameplay distance.

## 4. Animation checks
- Idle, locomotion, jump, landing, dodge, attack, skill, hit, and interaction states work where supported.
- Transitions are smooth.
- Animation and movement controller remain synchronized.
- No stuck or frozen states.
- Combat input remains responsive.
- Character switching does not leave the wrong animation active.

## 5. VFX checks
- Effects match their gameplay events.
- The eight existing elements remain distinguishable according to approved definitions.
- VFX do not obscure enemies or important telegraphs.
- Particle count remains within device-tier budgets.
- No persistent orphan particles or memory leaks.
- Effects remain visually consistent across quality tiers.
- Flashing and camera shake are restrained.

## 6. Lighting and camera checks
- Characters receive lighting consistent with the environment.
- Shadows anchor objects to surfaces.
- No severe shadow flicker.
- Highlights are controlled.
- Camera does not clip through common geometry.
- Camera movement remains comfortable and readable.
- Combat camera does not hide player or enemy attacks.

## 7. UI/UX checks
- Every visible control works.
- Touch targets are usable.
- No text clipping or overlap.
- Safe areas are respected.
- HUD does not cover critical gameplay.
- Inventory, quest, map, and dialogue content comes from real game state.
- Existing five-star quest ranking is preserved.
- Existing Normal Life professions are preserved exactly.

## 8. Performance checks
Measure on representative Android devices:
- Average frame rate and frame-time stability.
- CPU and GPU frame time.
- Memory use and peak allocations.
- Loading and streaming stutter.
- Particle-heavy combat behavior.
- Thermal behavior during extended play.
- Battery impact where measurable.

The target is 60 FPS on capable devices. Report actual measurements and device details; do not claim a universal 60 FPS guarantee.

## 9. Regression checks
Verify:
- Main Story progression.
- Normal Life mode.
- Locked initial mode selection behavior.
- Character selection.
- Combat and elemental reactions.
- Quest tracking and 1–5 star display.
- Inventory and equipment.
- Save/load behavior.
- Room database compatibility.
- Region streaming and transitions.

## 10. Evidence required
For each completed phase provide:
- Before/after screenshots from the actual app.
- Short runtime recording for animation or VFX changes where practical.
- Test results.
- Performance measurements.
- List of known limitations.
