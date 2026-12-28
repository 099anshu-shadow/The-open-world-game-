# Integration Guide

## Before changing code
1. Create a version-control checkpoint/backup.
2. Build the project unchanged and record the baseline.
3. Locate existing renderer, asset loader, physics, camera, input and animation.
4. Record exact package names and APIs.
5. Map the supplied foundation classes to existing systems.

## Integration order
1. Add/confirm character asset loading.
2. Validate model scale, coordinate axes, materials and skeleton.
3. Validate skinning in the existing OpenGL renderer.
4. Add animation clip loading and pose evaluation.
5. Connect locomotion state to existing movement controller.
6. Connect movement speed to animation playback rate.
7. Add jump/landing and ground-contact events.
8. Add combat clips and weapon sockets.
9. Add secondary hair/cloth motion if performance permits.
10. Profile and test on physical Android devices.

## Required tests
- Model loads without missing textures.
- Same character identity from all angles.
- Skeleton deforms shoulders, elbows, hips and knees correctly.
- Feet do not slide excessively during run.
- Stop and turn transitions are smooth.
- Jump and landing respect physics/ground contact.
- Weapon stays attached to the correct hand/socket.
- No duplicate movement or physics controllers.
- No GL calls from the wrong thread.
- No per-frame object allocation spikes.
- No regressions in save data or existing gameplay.
- Landscape aspect ratios and safe areas remain correct.

## Important
The supplied Kotlin files are starter foundations, not a verified drop-in
patch for an unseen project. The existing source must be inspected before
wiring them into project-specific APIs.
