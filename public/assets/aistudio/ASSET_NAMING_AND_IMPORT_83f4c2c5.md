# Asset naming and import rules
- Stable IDs: lowercase kebab-case, e.g. `green-valley-river-bridge`.
- Files: `category_subject_variant_lod.ext`; never encode mutable display names into IDs.
- 3D interchange: prefer glTF 2.0 `.glb` for runtime asset delivery; preserve editable source project separately.
- Textures: PNG for UI/masks, KTX2/Basis where the runtime pipeline supports it; document color space and channel packing.
- Units: meters; consistent character height and pivot conventions; Y-up only if the renderer/import pipeline explicitly standardizes it.
- Pivots: character root at ground center; weapon grip socket; environment origin documented.
- Include LOD0/1/2, collision proxy, material count, texture dimensions, triangle count, dependencies and license/source.
- Never put generated JPEG concept boards in the runtime asset folder as if they were 3D assets.
- Every imported asset needs a manifest entry, source provenance, checksum and validation status.
