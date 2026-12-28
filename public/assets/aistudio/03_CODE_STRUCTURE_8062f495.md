# Suggested Code Structure (adapt to existing packages; do not duplicate)

character/
├── model/
│   ├── CharacterModel.kt
│   ├── CharacterTransform.kt
│   └── CharacterStats.kt
├── animation/
│   ├── AnimationState.kt
│   ├── AnimationController.kt
│   ├── AnimationBlender.kt
│   └── CharacterAnimator.kt
├── movement/
│   ├── CharacterMovement.kt
│   ├── CharacterController.kt
│   └── CharacterRotation.kt
├── rig/
│   ├── Skeleton.kt
│   ├── Bone.kt
│   └── SkinningData.kt
├── rendering/
│   ├── CharacterRenderer.kt
│   ├── SkeletalAnimator.kt
│   └── CharacterMaterial.kt
└── assets/
    ├── models/
    ├── textures/
    ├── animations/
    ├── weapons/
    └── materials/

Responsibilities:
- Movement: desired locomotion velocity and locomotion state.
- Physics: gravity, collision, grounding and terrain response.
- Animation: state transitions, clip playback and blending.
- Rig: skeleton hierarchy, inverse bind matrices and skin weights.
- Renderer: GPU buffers, materials, lighting, shadows and skinning.
- Game input: translate touch/controller input into game actions.
- Compose: UI only; do not put 3D rendering or physics logic here.
