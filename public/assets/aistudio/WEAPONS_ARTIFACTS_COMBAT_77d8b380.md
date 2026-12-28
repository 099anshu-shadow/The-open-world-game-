# Weapons, artifacts, combat and VFX production specification

## Weapons
Preserve each character's permanent signature weapon and approved special second weapon. For every weapon create silhouette sheet, front/side details, grip and socket points, materials, wear, rarity language, equip/unequip animation, idle pose, attack animation, trail, impact VFX, sound set, inventory icon and 3D preview. Weapon classes must follow the approved weapon structure, not an invented replacement.

## Artifacts and relics
Data-driven item definitions: stable ID, display name, icon, 3D preview, origin, lore, rarity, slot, effect/stat definition, VFX, acquisition source, save schema version and balance tags. New names/effects are proposals until approved.

## Combat
Hybrid weapon + magic + character-skill combat with companions. Combat state machine: idle, approach, windup, active, recovery, hit reaction, stagger, dodge, skill, ultimate, defeat. Keep hitboxes separate from rendering. Telegraphs and recovery windows are mandatory. Use data-driven cooldowns, stamina/energy and damage rules. Preserve existing approved eight elements/reactions.

## VFX
Attack trails, impact sparks, ground decals, energy charges, shields, shockwaves, elemental reaction bursts, boss warnings and phase effects. Provide Low/Balanced/High tiers, pooled particles, bounded lifetimes and fallback materials. Do not obscure player/enemy silhouettes or UI.
