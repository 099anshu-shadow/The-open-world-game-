# 05 — Lighting, Camera and Rendering Design

## 1. Technical baseline
The current AI Studio project has been reported to use Native Android Kotlin, Jetpack Compose, and a custom OpenGL ES 3.0 renderer. Verify the repository and improve the existing renderer. Do not migrate frameworks as part of this task.

## 2. Lighting goals
- Consistent key-light direction within a scene.
- Natural ambient fill.
- Region-appropriate color temperature.
- Character lighting that matches the environment.
- Readable shadows and contact with the ground.
- Controlled highlights on metal, water, hair, and magical materials.
- Avoid flat, uniformly lit scenes.
- Avoid crushed blacks and overexposed highlights.

## 3. Lighting techniques
Evaluate and implement where supported and performant:
- Directional sunlight or moonlight.
- Ambient/environment lighting approximation.
- Point and spot lights for local sources.
- Baked or precomputed lighting for static environments where feasible.
- Dynamic lighting for important moving sources.
- Shadow mapping or suitable lower-cost shadow approximations.
- Contact-shadow approximation.
- Fog and atmospheric depth.
- Bloom with restrained thresholds and intensity.
- Exposure and color grading controls.

Document limitations of OpenGL ES 3.0 implementation and select practical techniques rather than assuming desktop rendering features are available.

## 4. Shadow quality
- Shadows must anchor characters and objects to surfaces.
- Avoid detached or overly dark shadows.
- Use distance and quality tiers.
- Prefer stable shadow filtering and avoid visible flicker.
- Disable or simplify expensive shadow sources on lower tiers.
- Ensure shadow settings do not cause major frame-time spikes.

## 5. Camera design
### Gameplay camera
- Smooth follow with responsive player control.
- Stable horizon and predictable framing.
- Collision handling around walls and terrain.
- Avoid clipping through environment geometry.
- Maintain visibility of player and nearby threats.
- Camera motion must not create nausea or obscure combat.

### Combat camera
- Subtle framing adjustments for important actions.
- Controlled impact feedback.
- Optional restrained shake for heavy impacts.
- Keep player control and enemy telegraphs readable.

### Cinematic and dialogue camera
- Clear subject framing.
- Eye-line consistency.
- Shot changes that support dialogue and story.
- Avoid clipping and abrupt transitions.
- Respect mobile aspect ratios.

## 6. Post-processing
Use only effects that can be implemented efficiently and consistently:
- Bloom.
- Color grading.
- Vignette, only when subtle and contextually appropriate.
- Fog/atmospheric depth.
- Tone mapping or exposure control where practical.
- Anti-aliasing appropriate to device capability.

Avoid stacking effects simply because they are available.

## 7. OpenGL ES 3.0 engineering requirements
- Profile GPU and CPU frame time separately.
- Avoid unnecessary draw calls and state changes.
- Batch compatible geometry.
- Use texture atlases or arrays where appropriate.
- Use compressed textures supported by target devices.
- Use instancing where supported by the existing renderer.
- Manage framebuffer and render-target memory carefully.
- Avoid expensive full-screen passes on every quality tier.
- Handle context loss and surface recreation correctly.
- Keep renderer lifecycle safe with Android activity lifecycle.

## 8. Frame budget and adaptive quality
Target 60 FPS where the device can sustain it. Use adaptive quality based on measured performance:
- Reduce particle count first when effects are over budget.
- Reduce shadow resolution/distance when needed.
- Reduce distant geometry and texture detail through LOD.
- Use dynamic resolution if implemented reliably.
- Avoid sudden visual-quality oscillation; use hysteresis or smoothing.
- Never change gameplay rules to meet a graphics target.

Track frame time, memory, thermal behavior, and battery impact on representative devices.
