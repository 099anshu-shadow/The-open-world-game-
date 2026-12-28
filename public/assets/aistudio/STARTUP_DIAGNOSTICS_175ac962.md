# Startup failure diagnosis and repair workflow

## Evidence required
The exact root cause cannot be identified from a project summary or a menu screenshot alone. Collect:
1. Screenshot of the exact error screen.
2. First Gradle/build error, including 30–50 lines around the first `FAILURE`, `error:` or `Caused by:`.
3. If app installs but closes: Android Logcat from process launch through `FATAL EXCEPTION`, including the first `Caused by`.
4. Device/emulator model, Android version, ABI and available memory.
5. State: build fails / install fails / splash hangs / black screen / app closes / menu opens but Start fails.
6. Exact commit or ZIP export being tested.

## Ordered diagnosis
A. Confirm Gradle wrapper, AGP, Kotlin, KSP and JDK compatibility.
B. Run Gradle sync and identify the FIRST meaningful error, not the last cascade.
C. Verify `applicationId`, namespace, manifest launcher Activity and exported flag.
D. Verify Activity lifecycle and Compose initialization.
E. Verify GLSurfaceView requests OpenGL ES 3.0 and device supports GLES 3.0.
F. Capture GLSL compile/link errors and GL thread exceptions.
G. Check asset paths, file names, texture decode and shader resources.
H. Check Room schema/version migrations and main-thread database access.
I. Check runtime permissions and Android 13+ notification/media changes only if used.
J. Reproduce after a minimal fix; change one cause at a time.

## Useful commands
```bash
./gradlew --version
./gradlew tasks
./gradlew clean
./gradlew :app:assembleDebug --stacktrace
./gradlew :app:testDebugUnitTest --stacktrace
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb logcat -v time AndroidRuntime:E System.err:E '*:S'
```

## Do not do
- Do not delete Gradle caches or project files as a first response.
- Do not randomly upgrade every dependency.
- Do not replace the renderer/engine to silence a startup error.
- Do not report a fix without a successful build and launch reproduction.
- Do not assume an emulator preview screenshot proves a physical-device runtime pass.

## Repair report template
- Reproduction:
- First failing error:
- Confirmed root cause:
- Affected files:
- Minimal patch:
- Build result:
- Unit/integration result:
- Emulator/device launch result:
- Remaining risks:
