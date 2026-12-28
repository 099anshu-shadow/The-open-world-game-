# 07 — Audio and Cinematic Presentation

## 1. Audio direction
Audio should reinforce the visual identity and world atmosphere. Preserve existing music, dialogue, and sound assets unless a replacement is explicitly approved.

Create a coherent sound hierarchy:
- Region ambience.
- Environmental loops.
- Footsteps by surface.
- Weapon handling and impacts.
- Skill activation and elemental effects.
- UI interaction feedback.
- Quest and discovery feedback.
- Dialogue and cinematic sound.
- Boss and major event cues.

## 2. Spatial and environmental audio
Where supported by the current runtime:
- Position world sounds in 3D space.
- Use distance attenuation.
- Avoid too many simultaneous ambient sources.
- Blend region ambience smoothly during streaming transitions.
- Prevent audio popping when entering or leaving streamed areas.

## 3. Combat audio
- Distinguish light and heavy attacks.
- Give skills clear activation and impact cues.
- Align impact audio with animation and VFX timing.
- Preserve clarity when multiple effects overlap.
- Avoid excessive volume or repetitive sounds.

## 4. Cinematic presentation
Cinematics should use:
- Clear shot composition.
- Character acting and readable expressions.
- Consistent camera continuity.
- Smooth transitions.
- Correct animation/audio synchronization.
- Appropriate environmental sound and music.
- Subtitle support where dialogue is present.

Do not create story scenes that contradict the approved narrative or reveal mysteries too early.

## 5. Dialogue presentation
- Keep text readable on mobile.
- Synchronize lip movement only when suitable data and implementation exist.
- Do not fake lip-sync by randomly moving the mouth.
- Preserve speaker identity and dialogue order from the story data.
- Provide subtitle timing that matches spoken dialogue if voice is implemented.
