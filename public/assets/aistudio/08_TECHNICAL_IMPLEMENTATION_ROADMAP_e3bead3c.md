# 08 — Technical Implementation Roadmap

## 1. Before implementation
Inspect:
- Current repository structure.
- Kotlin modules and package layout.
- Jetpack Compose screens.
- OpenGL ES renderer and shader pipeline.
- Asset loading and resource formats.
- Character model/rig/animation pipeline.
- Particle and VFX implementation.
- Room database and save compatibility.
- Current build, tests, and runtime behavior.
- Existing screenshots and known visual defects.

Produce a gap matrix:
| Area | Current state | Target state | Gap | Dependencies | Risk |
|---|---|---|---|---|---|
Use evidence from source files and actual builds. Do not guess.

## 2. Phase 1 — Baseline and visual audit
Deliver:
- Current screenshots from actual app.
- Screen inventory.
- Renderer architecture summary.
- Asset inventory.
- Animation/VFX inventory.
- Performance baseline.
- Defect list ranked by visual impact and implementation risk.

No destructive code changes in this phase.

## 3. Phase 2 — Design previews
Prepare previews for:
1. Main menu with a real-time 3D region scene.
2. Gameplay HUD over actual gameplay.
3. Character model and presentation.
4. Elemental combat VFX.
5. Inventory/quest/map UI.

Previews must be technically grounded in the current project. Label concept-only elements clearly. Do not present a static image as a functioning implementation.

## 4. Phase 3 — Foundation
Implement reusable foundations:
- Shared visual tokens.
- Material/shader conventions.
- Renderer profiling and debug overlays.
- Asset naming and loading conventions.
- LOD/culling/instancing strategy.
- Particle pooling and budgets.
- Animation state/blending conventions.
- Shared Compose components.
- Device quality configuration.

## 5. Phase 4 — World and rendering
Prioritize:
- Terrain and environment quality.
- Materials and texture treatment.
- Lighting and shadows.
- Water and atmosphere.
- Region-specific environmental dressing.
- Streaming stability and LOD.

Verify one representative area first, then apply the reusable system to the other regions.

## 6. Phase 5 — Characters and animation
- Improve one representative character pipeline first.
- Validate rig, skinning, movement, combat, facial expression, and equipment attachment.
- Apply the proven pipeline to the remaining characters.
- Preserve character identities and existing gameplay state machines.

## 7. Phase 6 — VFX and combat readability
- Establish particle budgets.
- Implement reusable VFX building blocks.
- Apply the approved eight-element definitions from source documents.
- Align effects with animation and combat events.
- Test effects in crowded combat and on lower-end devices.

## 8. Phase 7 — UI and cinematic polish
- Implement shared UI components.
- Upgrade screens incrementally.
- Connect all controls to real state/actions.
- Integrate camera and dialogue presentation.
- Validate touch interaction with the OpenGL surface.

## 9. Phase 8 — Optimization and regression
- Profile CPU/GPU frame time.
- Test memory and thermal behavior.
- Test region transitions and background streaming.
- Test save/load compatibility.
- Run unit tests and Android runtime tests.
- Capture before/after screenshots and short recordings.

## 10. Change management
For every phase:
- List files to be modified.
- Explain why each change is needed.
- Identify dependencies and risks.
- Preserve a working build.
- Avoid unrelated refactoring.
- Keep changes small enough to review and revert.
- Do not remove a feature without explicit approval.

## 11. Required progress report
At the end of each phase report:
- Completed work.
- Files changed.
- Features verified in actual runtime.
- Tests run and results.
- Performance measurements.
- Known limitations.
- Next phase proposal.

Never report a planned or mocked feature as completed.
