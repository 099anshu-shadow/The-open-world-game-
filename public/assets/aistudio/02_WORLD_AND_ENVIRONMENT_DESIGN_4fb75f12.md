# 02 — World and Environment Design

## 1. World design goals
The world should feel connected, explorable, inhabited, and visually authored. Outdoor traversal should not be interrupted by unnecessary loading screens. Stream world sectors in the background and reserve explicit loading transitions for justified boundaries such as initial entry, teleportation, dungeons, and interiors.

## 2. Five-region identity
Do not change the established region names or replace their identities. Use the following as visual direction; inspect existing approved lore and maps before adding specific locations.

### Green Valley
Visual mood: welcoming, expansive, alive, naturally beautiful.
- Rolling hills, varied terrain profiles, valleys, streams, ponds, rock formations.
- Layered grass, flowers, shrubs, trees, and distant mountain silhouettes.
- Villages and structures that feel integrated into the terrain.
- Warm daylight, soft clouds, gentle atmospheric depth.
- Environmental movement: grass sway, leaves, birds or approved ambient life, water motion.

### Frost Kingdom
Visual mood: quiet, majestic, cold, crystalline.
- Snow-covered terrain, ice formations, frozen water, rocky peaks.
- Snow accumulation and wind-shaped snow patterns.
- Cool ambient light with carefully controlled warm light sources.
- Snowfall, drifting frost, breath-like atmospheric effects only where appropriate.
- Strong material distinction between snow, ice, stone, metal, and cloth.

### Desert Realm
Visual mood: vast, ancient, sunlit, mysterious.
- Dunes, rocky desert, sandstone cliffs, dry valleys, oasis-like areas if supported by canon.
- Wind-shaped sand, dust, heat-haze approximation where practical.
- Strong sunlight and long shadows at selected times.
- Architecture should use locally coherent forms and materials.
- Avoid featureless flat sand planes; use readable terrain variation.

### Shadow Forest
Visual mood: mysterious, layered, dense, magical.
- Dense tree silhouettes, roots, moss, rock, layered foliage, winding paths.
- Controlled visibility through mist and atmospheric depth.
- Selective bioluminescent or magical details, not everywhere.
- Strong foreground/midground/background separation.
- Avoid making the entire region uniformly dark; maintain navigability and readable paths.

### Sky Kingdom
Visual mood: elevated, airy, luminous, otherworldly.
- Strong vertical composition, cloud layers, elevated architecture, bridges and platforms only where consistent with approved world design.
- Distant sky silhouettes and atmospheric depth.
- Soft high-altitude lighting and cloud movement.
- Clear navigation landmarks and safe visual readability.

## 3. Terrain and world geometry
- Use modular terrain chunks with consistent scale.
- Avoid obvious tile seams and repeated silhouettes.
- Use terrain blending between grass, dirt, stone, snow, sand, and other approved surfaces.
- Add believable slopes, ledges, paths, riverbanks, and cliff transitions.
- Use LOD for distant terrain and objects.
- Use collision meshes that match visible geometry closely enough to avoid floating or invisible obstacles.
- Keep walkable routes visually understandable.

## 4. Environment dressing
Create reusable prop families:
- Vegetation and ground cover.
- Rocks and geological formations.
- Ruins and architectural pieces.
- Village and settlement props.
- Bridges, fences, lamps, signs, and pathways.
- Region-specific objects from approved lore.
- Interactive props that clearly communicate interaction.

Use procedural variation in scale, rotation, and placement where appropriate, but preserve hand-authored composition at important landmarks.

## 5. Water design
- Use a stable water surface with readable depth and shoreline transitions.
- Add subtle waves or ripples appropriate to water body size.
- Add splashes for character entry, movement, and impacts where supported.
- Use waterfall flow and mist effects with controlled particle counts.
- Avoid mirror-like water everywhere or opaque flat blue surfaces.
- Ensure water effects remain readable at mobile resolutions.

## 6. Weather and time atmosphere
Where the current game design supports weather/time variation, present it through:
- Rain and wet-surface response.
- Snow and wind.
- Dust and sand movement.
- Fog and mist.
- Cloud movement and sky color shifts.
- Day/night lighting changes.

Do not add a new world simulation rule without checking the approved blueprint. Visual weather should not imply unapproved gameplay mechanics.

## 7. Environmental storytelling
Use visual clues to support exploration:
- Worn paths, abandoned objects, damaged structures, old markings.
- Distinctive silhouettes for important landmarks.
- Subtle lighting or sound cues for points of interest.
- Environmental changes that reflect established story events.
- Hidden discoveries should be discoverable without turning every object into a glowing marker.

Do not reveal story mysteries visually before the approved narrative allows it, especially the late reveal concerning Lily and the mystery of THE SCRIPT.

## 8. Performance
- Stream chunks asynchronously.
- Use LOD and frustum culling.
- Pool repeated props and particles.
- Use instancing or batched rendering where practical.
- Keep collision and render representations appropriately separated.
- Profile memory and frame time during region transitions.
