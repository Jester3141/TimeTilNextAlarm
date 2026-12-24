# Time Til Next Alarm

<img src="play_store/icon_512.png" alt="App icon: a red twin-bell alarm clock" width="96">

An Android widget that shows how many hours and minutes are left until your next alarm, so you know
how much sleep you'll get if you go to bed now.

This is a rewrite of an older app whose source code was lost.

## Features

- Home screen widget, also offered for the lock screen on phones that support lock screen widgets
- Follows the next alarm set in your clock app
- Tap the time to open your alarm app, or the small label above it to change the widget's style
- Each widget has its own background, transparency, text color, text size and border
- No ads, tracking or internet access

Requires Android 8.0 (API 26) or later.

## Using the app

1. Open the app and tap **Add widget to home screen**.
2. If the app shows **Keep the time accurate**, tap **Open settings** and allow alarms and reminders.
   The app never sets an alarm that rings. Android requires this access for updates on the minute.

Good to know:

- Without that access the widget still works, but the time shown can be out of date.
- Android reports the next alarm from any app, so an alarm set by something other than your clock app
  can also appear.
- Some phones report calendar reminders as alarms. The widget labels these **Calendar Reminder In**.
  Android hides any alarm after the reminder, but if you use AMdroid, the widget asks it for its next
  alarm and shows that instead.

## Building

You need Android Studio, or its bundled JDK, and Android SDK platform 37.0. Open the folder in Android
Studio, or build from the command line. In PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew testDebugUnitTest lintDebug assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. It can't be installed over the Play
version, because the signing keys differ.

The app is written in Kotlin with Jetpack Compose. Compose is held at BOM 2026.09.00 because later
versions need Android SDK 37.1.

## How it works

The code is in `app/src/main/java/com/Jester3141/timetilnextalarm/`.

| File | Purpose |
|---|---|
| `Countdown.kt` | Works out the hours and minutes left. Has unit tests. |
| `NextAlarm.kt` | Tells alarms from calendar reminders and picks which to show. Has unit tests. |
| `AmdroidAlarms.kt` | Asks AMdroid for its next alarm |
| `WidgetUpdater.kt` | Redraws every widget and schedules the next redraw |
| `WidgetRenderer.kt` | Draws the widget, both on the home screen and in the app's previews |
| `WidgetStyle.kt` | Style options, presets and storage |
| `UpdateReceiver.kt` | Redraws each minute, and when the alarm, clock, time zone or language changes |
| `AlarmWidgetProvider.kt` | Handles widgets being added, resized, removed or restored |
| `MainActivity.kt`, `StyleActivity.kt`, `ColorPicker.kt`, `WidgetPreview.kt`, `Theme.kt` | User interface |

Design notes:

- **Alarm source:** the original read `Settings.System.NEXT_ALARM_FORMATTED`. That is deprecated text
  such as "Tue 8:00 AM", so this version uses `AlarmManager.getNextAlarmClock()`, which gives the
  exact time.
- **AMdroid:** the lookup uses AMdroid's plugin for automation apps such as Tasker. Its values are
  undocumented and were read from AMdroid 5.6.0, so an update could break it. The widget would then
  show the calendar reminder.
- **Minute updates:** these use `AlarmManager` alarms that don't wake the phone. They are only
  scheduled while a widget exists and an alarm is set.
- **Counting:** the widget counts clock minutes. At any point during 7:58, an 8:00 alarm is 2 minutes
  away.

## Releasing

1. Copy `keystore.properties.example` to `keystore.properties` and fill in the keystore details. Git
   ignores this file and `*.keystore` files. Never commit either.
2. Check that the keystore's certificate matches the upload key in Play Console, using `keytool` from
   the JDK: `keytool -list -v -keystore <file>`
3. In `app/build.gradle.kts`, raise `versionCode` above the last version in Play Console and update
   `versionName`.
4. Build the signed bundle with `.\gradlew bundleRelease`. It is written to
   `app/build/outputs/bundle/release/`. Without `keystore.properties`, the bundle is unsigned.
5. Test a signed release build on a real phone, then upload it to Play Console.

The application ID must stay `com.Jester3141.timetilnextalarm`, with the capital J, to update the
existing listing.

## Original app

`original_app/` holds what was left of the original: its icon, screenshots and description.
