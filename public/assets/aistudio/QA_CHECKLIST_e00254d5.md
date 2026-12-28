# QA checklist — mark only with evidence
- [ ] Clean Gradle sync
- [ ] Debug APK assembles
- [ ] Unit tests pass
- [ ] Instrumentation tests pass (if configured)
- [ ] APK installs on named emulator/device
- [ ] App launches and reaches main menu
- [ ] Story/Normal Life initial choice locks per save
- [ ] Landscape safe areas verified on 16:9 and wider ratio
- [ ] Joystick movement and camera input verified
- [ ] OpenGL ES context and shaders verified
- [ ] Room save/load survives process restart
- [ ] All five regions load and unload safely
- [ ] No ordinary traversal loading stalls
- [ ] NPC/enemy AI and boss telegraphs readable
- [ ] Weather transitions and VFX quality tiers verified
- [ ] Memory/thermal/battery profile captured
- [ ] No canon regression
- [ ] Save migration from prior build verified
Evidence must include device, Android version, build variant, commit, test command and logs.
