# Volume Power Button

Android app (Kotlin) that turns the **Volume Up / Volume Down** keys into shortcuts such as
lock screen, power menu, screenshot, home, back, recents, notifications and quick settings.

Each key supports three gestures: **single press, double press, long press**.
Anything left on "Default" keeps normal volume behavior.

Extra actions: **Screen ON (wake up)** and **Screen ON / OFF (toggle)**, which also work while the
screen is off (e.g. long-press Volume Up to wake the phone, long-press Volume Down to lock it).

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

## Screen-off keys
Android does not give volume keys to accessibility services while the screen is off. So when the
screen turns off the app registers a small "remote volume" `MediaSession`; Android then sends the
volume keys to it, and they go through the same single/double/long-press logic. The session is removed
as soon as the screen turns on, so normal volume control is not affected. It can be disabled with the
**Also work while the screen is off** switch. The screen is woken with a 5 second `WAKE_LOCK`
(`ACQUIRE_CAUSES_WAKEUP`), after which the normal screen timeout applies.

## Limitations
- Requires Android 9+ (API 28).
- Cannot power on a fully switched-off phone, and cannot power off directly (only open the Power menu) - Android only allows that for system apps / root.
- Screen-off keys depend on the phone's firmware; some OEMs (aggressive battery managers) may not route volume keys to the media session.
- Some OEMs kill background services - disable battery optimization for the app if it stops responding.
- Publishing on Google Play requires an Accessibility API declaration explaining the use case.

## License
MIT

## Lightweight and battery friendly
- No dependencies (no AppCompat / Material library); plain Android views, light and dark theme. R8 shrinking is on for the release build, so the APK is tiny.
- No foreground service and no notification.
- The accessibility service requests **no accessibility events** (only hardware key events), so it is never woken by screen changes, and it cannot read screen content.
- Nothing polls or uses timers while idle. Gesture timers exist only for a few hundred milliseconds after a key press.
- The screen-off media session exists only while the screen is off and only if at least one shortcut is configured.
- Screen ON uses a 5 second wake lock, released automatically.
