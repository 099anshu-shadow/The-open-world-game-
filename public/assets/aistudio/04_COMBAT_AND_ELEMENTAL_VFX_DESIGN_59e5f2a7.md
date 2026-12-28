# 04 — Combat and Elemental VFX Design

## 1. Combat presentation goal
Combat should feel impactful, responsive, readable, and visually coherent. Visual effects must communicate what happened without hiding enemies, player position, attack timing, or important telegraphs.

Preserve the existing hybrid weapon + magic + character-skill combat design, companion behavior, signature weapon plus special second weapon structure, and approved combat rules.

## 2. Eight-element preservation
ASTRAVA has an approved eight-element system. The exact element names, properties, colors, interactions, and reaction rules must be read from the approved project files and preserved.

Do not invent replacement elements, rename elements, or create new reactions. If the current source files do not contain the approved definitions, report the missing information and request the authoritative reference.

## 3. Element visual identity framework
For each existing element, document its approved:
- Primary and secondary colors.
- Particle shape language.
- Energy movement pattern.
- Material/emissive response.
- Projectile or trail treatment.
- Impact treatment.
- Skill and ultimate visual grammar.
- Environmental interaction visuals.
- Existing reaction presentation.

Each element must be visually distinguishable even when viewed on a small phone screen. Do not rely on color alone; use shape, motion, timing, and particle behavior as additional cues.

## 4. VFX categories
### Character and weapon
- Weapon trails.
- Charge-up effects.
- Skill activation.
- Ultimate activation.
- Aura or status effects already supported by gameplay.
- Movement and landing effects.
- Shield or protection feedback where supported.

### Impact and combat feedback
- Contact sparks or energy bursts.
- Ground impact rings.
- Controlled shockwave effects.
- Projectile trails.
- Hit confirmation.
- Enemy stagger feedback.
- Boss attack telegraphs.
- Existing elemental reaction effects.

### Environment
- Ambient magical particles.
- Fireflies or region-specific motes where appropriate.
- Leaves, snow, dust, mist, rain, water splashes.
- Environmental energy at approved landmarks.

## 5. Timing and layering
A readable effect generally follows:
1. Anticipation or charge.
2. Main action.
3. Impact or reaction.
4. Dissipation.

Not every effect needs all four stages. Keep effects short enough to preserve combat clarity. Avoid overlapping multiple full-screen effects.

## 6. Boss presentation
- Make boss silhouettes and attack telegraphs readable.
- Use distinct wind-up and impact timing.
- Provide clear visual feedback for phases already defined in gameplay.
- Avoid hiding the boss behind particles.
- Keep camera feedback controlled.
- Do not invent boss mechanics or phases as part of a visual-only upgrade.

## 7. Particle system requirements
- Pool particle emitters and particles.
- Use deterministic limits by quality tier.
- Avoid per-particle allocations during gameplay.
- Cull effects outside the camera view.
- Use GPU-friendly batching where practical.
- Provide graceful fallback for lower-end devices.
- Avoid excessive transparency overdraw.

## 8. Accessibility and readability
- Maintain contrast between effects and the environment.
- Avoid flashing patterns that may be uncomfortable.
- Do not use excessive screen shake.
- Preserve readable enemy silhouettes and telegraphs.
- Provide reduced camera shake and reduced visual intensity options if supported by the settings design.
