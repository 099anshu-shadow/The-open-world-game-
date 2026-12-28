# Male Starter Hero — Visual Design Specification

## Visual direction
Premium anime-stylized 3D fantasy RPG character. The supplied concept board
shows a provisional dark-haired hero in a white, navy/blue and gold layered
outfit with a blue energy-blade concept. Treat these as visual proposals only.
The approved ASTRAVA starter-hero identity and any already-approved weapon
design take priority.

## Required views
1. Front full-body orthographic view.
2. Back full-body orthographic view.
3. Left and right side views.
4. Three-quarter view.
5. Face close-up and expression sheet.
6. Outfit material/detail sheet.
7. Weapon front/side/detail sheet.
8. Neutral A-pose/T-pose for modeling and rigging.
9. In-game third-person scale preview.

## Model requirements
- Consistent silhouette and proportions across views.
- Clean topology suitable for deformation.
- UV-unwrapped mesh and texture sets.
- PBR materials: base color, normal, metallic/roughness as appropriate.
- Hair cards/strands or optimized geometry suitable for mobile.
- Separate or maskable cloth layers where practical.
- Correct hands, fingers, boots and weapon grip.
- LODs and texture resolution tiers for adaptive graphics.

## Suggested asset handoff
Use a standard interchange format supported by the project's actual loader
(e.g. glTF 2.0/GLB only if the existing asset pipeline supports it).
Do not assume support without inspecting the current loader.
The character mesh, skeleton, skin weights, animation clips and materials
must be imported and verified in the real renderer.
