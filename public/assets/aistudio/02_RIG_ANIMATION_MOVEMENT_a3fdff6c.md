# Rigging, Animation and Movement Specification

## Skeleton groups
- Root / pelvis
- Spine / chest / neck / head
- Clavicles / upper arms / forearms / hands / fingers
- Thighs / calves / feet / toes
- Weapon socket(s)
- Optional hair and cloth secondary bones
- Optional facial joints or blend shapes

## Animation clips
| Group | Clips |
|---|---|
| Locomotion | Idle, Walk, Run, Sprint, Start, Stop, Turn |
| Air | Jump Start, Jump Loop, Fall, Landing |
| Evasion | Dodge |
| Combat | Draw, Sheathe, Normal Attack, Heavy Attack |
| Abilities | Elemental Skill, Ultimate |
| Reactions | Hit, Stagger, Knockback |
| Interaction | Talk, Inspect, Gather, Use |

## State transition rules
- Idle -> Walk/Run/Sprint when movement input exceeds a dead zone.
- Locomotion -> Idle using deceleration and a short blend.
- Locomotion -> Jump Start when jump is accepted and grounded.
- Jump Start -> Jump Loop after takeoff.
- Jump Loop -> Fall when vertical velocity becomes negative.
- Fall -> Landing when ground contact is confirmed.
- Locomotion -> Dodge when dodge input is accepted and action is available.
- Combat action clips use animation events for hit windows and recovery.
- Return to locomotion only when the action's transition rules permit it.

## Run-cycle quality
- Contact, compression, passing, flight and opposite contact phases.
- Keep foot contact synchronized with actual speed.
- Use in-place locomotion clips when code-driven movement is used.
- Adjust playback rate based on horizontal speed.
- Avoid foot sliding, abrupt yaw snaps and cloth clipping.

## Movement integration
Movement code should produce desired velocity/state. Existing physics resolves
gravity, collision, slopes and ground contact. Existing camera supplies yaw.
Animation controller consumes movement state and speed. Renderer evaluates
the skeleton pose and performs skinning on the GL thread.
