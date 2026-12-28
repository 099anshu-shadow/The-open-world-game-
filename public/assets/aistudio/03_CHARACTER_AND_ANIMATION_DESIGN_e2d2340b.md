# 03 — Character and Animation Design

## 1. Character presentation goals
Characters must feel authored, expressive, and consistent with the anime-fantasy art direction. Preserve the approved identity, role, outfit direction, personality, story information, and abilities of every existing character.

Do not redesign Kael, Sera, Lily, or the two starter heroes in a way that changes their established identity. Inspect the approved source materials and current assets before making character-specific decisions.

## 2. Model quality
Improve:
- Head and face proportions.
- Eye shape, iris detail, eyelids, brows, and expression readability.
- Hair silhouette, clumps, material response, and movement.
- Outfit layering, seams, folds, trims, and accessories.
- Armor and weapon geometry.
- Hands, feet, and joints.
- Silhouette readability at close, medium, and gameplay camera distances.

Avoid overly simple geometry, distorted anatomy, clipping, floating accessories, and inconsistent scale.

## 3. Rigging requirements
- Use stable skeletal hierarchy and naming conventions.
- Ensure correct joint orientation and skin weights.
- Check deformation at shoulders, elbows, wrists, hips, knees, ankles, neck, and face.
- Use IK or procedural correction where useful for feet and hands.
- Keep equipment attachment points stable.
- Test animation deformation with the actual character mesh.

## 4. Core animation state set
Implement or improve the states that the current gameplay supports:
- Idle and idle variations.
- Start/stop movement.
- Walk, jog, run, sprint.
- Direction changes and turning.
- Jump start, airborne, fall, landing.
- Dodge or evade.
- Weapon ready and weapon switching.
- Basic attack chains.
- Charged or heavy attacks where supported.
- Skill activation and recovery.
- Ultimate activation and recovery.
- Hit reaction and stagger.
- Knockback and recovery.
- Interaction and gathering.
- Dialogue idle and facial expressions.
- Victory, defeat, and other existing game states.

Do not add unsupported gameplay actions merely to fill the animation list.

## 5. Animation quality principles
- Smooth state transitions with tuned blend times.
- No sudden pose snapping.
- Correct foot contact and reduced foot sliding.
- Anticipation before powerful actions.
- Follow-through after movement and attacks.
- Appropriate timing and weight.
- Root motion or in-place movement must be consistent with the existing movement controller.
- Avoid animation/controller disagreement.
- Keep combat response responsive; animation should not make controls feel delayed.
- Use additive layers for upper-body actions only when technically stable.

## 6. Facial animation and dialogue
- Support readable facial expression changes.
- Use eye direction and head turns to support dialogue.
- Use lip-sync only if the project has the required dialogue/audio data and runtime support.
- Avoid exaggerated facial movement that conflicts with the character's tone.
- Keep dialogue framing clear on mobile screens.

## 7. Character presentation camera
- Use stable framing for character selection and profile views.
- Allow controlled camera orbit/zoom only where appropriate.
- Keep gameplay camera distance readable.
- Avoid clipping through hair, weapons, or large accessories.
- Character switching should communicate the active character clearly.

## 8. Animation testing checklist
Test each character at:
- Idle.
- Walk/run in all supported directions.
- Start/stop.
- Jump and landing.
- Dodge.
- Attack chain.
- Skill and ultimate.
- Hit reaction.
- Interaction.
- Dialogue.
- Character switching.

Check for mesh clipping, foot sliding, broken joints, weapon detachment, animation pops, and controller conflicts.
