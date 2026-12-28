# World, environment and weather production specification

## Five region visual bibles
- Green Valley: grasslands, rivers, cliffs, forests, farms, settlements, layered hills.
- Frost Kingdom: snow fields, ice cliffs, frozen lakes, wind-carved stone, mountain bridges.
- Desert Realm: dunes, sandstone, dry valleys, oasis, dust haze, ancient structures.
- Shadow Forest: dense canopy, bioluminescent flora, roots, ruins, fog pockets, readable dark values.
- Sky Kingdom: floating landforms, bridges, high-altitude clouds, wind currents, distant sky structures.

## Geology
Mountain kits: foothills, ridges, peaks, cliffs, caves, scree, snow caps, erosion strata, ledges and paths. Volcanoes should appear only where approved by world map/lore: dormant cone, crater, basalt, ash, fumaroles, lava shader, heat distortion and smoke/ember particles. Mark environmental hazards clearly.

## Weather and natural systems
Clear, overcast, drizzle, rain, heavy rain, thunderstorm, windstorm, fog, mist, snowfall, blizzard, heat haze, dust/sandstorm and approved magical sky events. Weather volumes blend locally. Wind drives foliage, cloth and particles. Rain drives wetness, puddles, runoff, ripples and visibility. Snow accumulation/melt uses material masks. Lightning uses cloud flash and thunder delay. Fog must not hide traversal or combat telegraphs.

## Water, vegetation and ambience
Rivers, lakes, waterfalls and other approved water bodies; flow direction, shoreline foam, reflections approximation and rain ripples. Instanced vegetation with wind response, density culling and seasonal/region variants. Audio zones for birds, insects, wind, water, distant thunder and structures.

## Technical implementation
Use chunked terrain, shared height data for collision/rendering, asynchronous asset streaming, occlusion/frustum/distance culling, LOD, instancing, texture atlases, GPU particles and strict memory budgets. Do not create a physics body for every raindrop or leaf.
