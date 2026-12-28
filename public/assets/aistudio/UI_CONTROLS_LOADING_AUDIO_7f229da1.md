# UI, controls, loading, settings, audio and cinematics

## Screen flow
Splash → loading → title/main menu → sign-in (optional) → locked initial mode selection → starter hero selection → opening scene → gameplay. Settings, map, inventory, equipment, quests, dialogue, party, artifact details and pause are overlays/screens. Do not allow mode switching after slot creation.

## Landscape controls
Left virtual joystick for camera-relative movement. Right side: camera orbit swipe, attack, skill, ultimate, dodge, jump and contextual interact. Hero swap appears only if allowed by approved gameplay. Use minimum 48dp touch targets, thumb reach zones, safe-area insets and responsive layout for 16:9 composition and wider aspect ratios.

## HUD
Health, stamina/energy, active hero, party/companion state, quest objective, minimap/compass, interaction prompt, boss health/phase, cooldown feedback and readable damage/reaction callouts. Keep center of screen clear.

## Loading
Use a branded background illustration, region title, short lore hint, progress indicator only when real progress is available, and asynchronous asset staging. Do not fake percentage progress. Avoid loading screens during ordinary seamless traversal.

## Settings
Graphics preset, render scale if supported, shadows, effects density, frame cap, camera sensitivity, joystick size/opacity, left/right-handed layout, music/SFX/voice volume, language, subtitles, vibration, accessibility and data/save controls. Persist through Room. Offer safe defaults.

## Audio/cinematics
Region ambience, weather layers, footsteps, weapon impacts, enemy cues, dialogue/voice, music states and spatial audio. Cinematic package includes storyboard, shot list, blocking, camera path, facial performance, lighting/audio cues, subtitles and skip/save-safe behavior.
