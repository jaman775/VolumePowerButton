# Volume Power Button

Android app (Kotlin) that turns the **Volume Up / Volume Down** keys into shortcuts such as
lock screen, power menu, screenshot, home, back, recents, notifications and quick settings.

Each key supports three gestures: **single press, double press, long press**.
Anything left on "Default" keeps normal volume behavior.

## How it works
Uses an `AccessibilityService` with `flagRequestFilterKeyEvents` to intercept volume keys and
`performGlobalAction()` to trigger the chosen action. No internet permission, no data collected.

## Build
- **GitHub Actions:** push to `main` -> download the APK from the run's *Artifacts*.
  Push a tag like `v1.0` to attach the APK to a GitHub Release.
- **Android Studio:** open the folder, let it sync, press Run. (Studio generates the Gradle wrapper.)

## Use
1. Install the APK, open the app.
2. Tap **Open Accessibility Settings** and enable *Volume Power Button*.
3. Pick an action for each gesture.

## Limitations
- Requires Android 9+ (API 28).
- Cannot power on a fully switched-off phone. Some phones don't deliver key events while the screen is off.
- Some OEMs kill background services - disable battery optimization for the app if it stops responding.
- Publishing on Google Play requires an Accessibility API declaration explaining the use case.

## License
MIT
