# How to add content without breaking ASTRAVA

1. Create a stable ID and a data definition; never place new content logic inside renderer classes.
2. Mark new lore/content as `proposal` until approved.
3. Add art source, runtime export, license/provenance, import settings, LOD and manifest row.
4. Add data validation and unit tests.
5. Add save schema only when needed; write Room migration and migration tests.
6. Add UI localization keys and accessibility text.
7. Add low-quality device fallback for shaders, particles and shadows.
8. Add content to registry behind a feature flag if risk is high.
9. Test old save files and new game start.
10. Update changelog, asset manifest and Master Blueprint only after approval.
