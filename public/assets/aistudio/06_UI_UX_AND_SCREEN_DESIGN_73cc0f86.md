# 06 — UI/UX and Screen Design

## 0. Approved screen orientation and aspect-ratio direction
- Primary gameplay is full-screen landscape.
- Use 16:9 as the reference composition for gameplay and major screens, following the broad landscape presentation approach seen in Genshin Impact.
- Do not hard-lock all devices to a literal 16:9 render surface if that causes black bars, stretching, or cropped controls. Use the full available landscape display and adapt composition to the actual device aspect ratio.
- Preserve the intended 16:9 visual balance: keep the player/action focus near the central gameplay area, place HUD elements in stable edge zones, and keep critical information away from notches and system gesture areas.
- Use responsive anchors and safe-area insets rather than fixed pixel coordinates.
- On wider devices, expand peripheral world visibility or spacing without stretching assets. On narrower devices, adjust HUD spacing and camera framing without hiding critical gameplay.
- Keep touch controls sized for the physical display and reachable in landscape.
- Main menu, inventory, map, character, and dialogue screens should also be designed primarily for landscape unless an existing approved flow explicitly requires another orientation.
- Verify actual fullscreen/immersive behavior on Android devices; do not claim immersive mode if system bars remain visible.

## 1. Interface identity
The interface should feel like a premium fantasy RPG while remaining readable and practical on touchscreens. Use consistent typography, spacing, iconography, panel shapes, transitions, and color semantics.

Use a restrained dark fantasy foundation with carefully chosen luminous accents. The UI must not compete with the world or hide gameplay.

## 2. Main menu
- Use an in-game 3D scene or a carefully integrated real-time environment background.
- Present the selected hero with polished lighting and subtle idle animation.
- Keep primary navigation obvious.
- Use clear loading and transition states.
- Avoid static placeholder backgrounds where a real-time scene is intended.
- Every visible menu item must work.

## 3. Character selection and character details
- Full-body character presentation with appropriate camera framing.
- Clear name and approved role information.
- Show only abilities and statistics that exist in the actual game systems.
- Smooth selection transitions.
- Avoid inventing stats, rarity, or character lore.
- Keep both official starter hero choices intact.

## 4. Gameplay HUD
Design for thumb reach and visibility:
- Health and other existing status indicators.
- Active character indicator and character switching.
- Existing skill and ultimate controls.
- Attack, dodge, jump, and interaction controls where supported.
- Quest objective and tracking.
- Mini-map or navigation interface if already part of the approved design.
- Context-sensitive prompts.

Controls must be touch-friendly, configurable where supported, and must not cover important action areas. Keep the number of simultaneous HUD elements under control.

## 5. Inventory and equipment
- Clear item categories based on actual game data.
- Item icons with consistent framing.
- Equipment slots that match existing weapon/equipment rules.
- Readable item details and comparison.
- Clear selected, equipped, locked, and unavailable states.
- Avoid fake item data or decorative buttons.
- Preserve the signature weapon plus special second weapon structure.

## 6. Quest interface
- Show quest title, description, objectives, and current progress from actual quest data.
- Preserve the approved 1–5 star quest ranking.
- Use star icons consistently.
- Separate Main Story, side/independent quests, and other categories only as supported by existing systems.
- Do not apply an unapproved combat-performance formula to star rank.

## 7. World map
- Show the established five regions and the actual world geography.
- Use consistent markers and readable labels.
- Distinguish discovered and undiscovered content only according to existing game rules.
- Avoid revealing hidden discoveries through excessive markers.
- Map interactions must be functional.

## 8. Dialogue and story presentation
- Clear speaker identity.
- Readable dialogue typography.
- Appropriate character portrait or 3D framing.
- Distinct dialogue choices where supported.
- Smooth transitions and restrained effects.
- Do not expose Lily's late-game identity or other story secrets prematurely.

## 9. Normal Life interfaces
Preserve the exact approved professions:
Blacksmith, Farmer, Merchant, Fisherman, Explorer, Hunter, Treasure Hunter, Adventurer.

Design each interface around its existing gameplay loop. Do not add unapproved professions or invent systems to populate empty screens.

## 10. Accessibility and responsive layout
- Respect Android safe areas and system insets.
- Support different aspect ratios and screen sizes.
- Use readable text sizes.
- Maintain sufficient contrast.
- Avoid tiny touch targets.
- Keep important controls reachable.
- Provide settings for audio, graphics, and supported accessibility options.
- Test both portrait/landscape only according to the game's actual supported orientation.

## 11. Compose implementation
- Use reusable composables and shared design tokens.
- Keep UI state connected to actual game state.
- Separate presentation from gameplay logic.
- Avoid hard-coded screen-specific visual inconsistencies.
- Ensure Compose overlays integrate cleanly with the OpenGL surface.
- Verify touch routing between Compose UI and the game renderer.
