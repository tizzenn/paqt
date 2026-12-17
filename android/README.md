# Android app

The app reads the data the iPhone app bundles (brand, carrier catalog, copy, map) from its assets: `:app` packages the
files `:core` reads, synced from `ios/PeekDeliveryTracker/Resources` along with its own country names, under `peek/`,
without the whitespace that lays the JSON out for people, and `SharedResources` reads them there. The web's list of
the carriers whose page explains their statuses (`src/generated/carrierStatuses.ts`) goes with them, for a parcel's
link to that section. The contract fixtures, read only by debug previews, ship in debug builds alone.

## F-Droid build

Paqt has one Android build: the F-Droid variant. It contains no Google Play-specific SDKs or services. Notifications use
UnifiedPush when a compatible distributor is installed; otherwise Paqt periodically checks its inbox. The app does not
send Umami usage analytics and does not include Firebase Cloud Messaging, Play Integrity, Play In-App Review, ML Kit's
Google barcode model, Sentry crash reporting or Android App Functions.

The release APK is signed with a Paqt-controlled key. F-Droid and GitHub releases use the same application ID
(`com.tizzenn.paqt`); the original Peek signing key is never used.

## App tests and screenshots

`./gradlew :app:testDebugUnitTest` runs the shared app tests and F-Droid-specific tests on the JVM with Robolectric.
The design system's screenshots are kept in `app/src/test/snapshots`:
`./gradlew :app:verifyRoborazziDebug` checks them and
`./gradlew :app:recordRoborazziDebug` records them after an intentional visual change. These short task names target
the F-Droid build. The tests use the app's stopped clock and a fixed Zurich time zone, so screenshots stay reproducible.

Device tests in `app/src/androidTest` run on an emulator with
`./gradlew :app:connectedFdroidDebugAndroidTest`. Robolectric skips device-only accessibility checks; device tests
cover the screens and interactions that need a real Android runtime.

## CI

`.github/workflows/android.yml` runs for the changes [docs/DEPLOYMENT.md](../docs/DEPLOYMENT.md) lists. On Linux it
checks that the generated Kotlin contract is current, runs `:core:test` in UTC and in Europe/Zurich, then lints and
builds the app and `:coredevice` and runs the F-Droid build's own tests (`app/src/testFdroid`). The app's tests and `:app:verifyRoborazziDebug` run on a Mac with Apple silicon, where the
screenshots are recorded: Robolectric draws text edges and blurs a little differently on Linux x86-64. A failed run
keeps the reports, and each differing screenshot's `_actual` and `_compare` images, as artifacts.

## Pushes

Android notifications use the same two transports on Paqt's server and on any compatible alternative server
(`platform/UnifiedPush.kt`). With a UnifiedPush distributor app on the phone (ntfy and the like), Paqt registers with
it, signed with the server's VAPID key from `/api/push/config`, and the server sends Web Push messages to the endpoint
it gives. Without one, the server keeps notifications in an inbox and a WorkManager job checks it about every 15
minutes, whenever the phone is online; Doze and battery saver may space checks out. With notifications turned off on
the phone the job takes nothing and stops until the app is next opened with them on. Both transports carry the same
data and use the same Android notification handling.

Signing out, an expired session or a deleted account takes the phone's token off the server but keeps the person's
notification preference. The same account signing in again gets its notifications back; another account sees the
prompt first. If a token cannot be removed immediately because the phone is offline or the session has ended, it waits
on the phone and is cleaned up before a later registration.

## Another server

Paqt can work with another server that runs compatible Peek code, as the iPhone app can: Settings › Account & data ›
Advanced › Server, or the server named under sign-in, asks the address for `/api/public/instance` and switches to it.
The choice and the server's last answer stay in the app's preferences (`ServerSetting`). Each launch on another
server checks it again and keeps the answer for the next launch. A server too old for the app says so. Switching
servers signs out of the old one, removes or replaces its push registration, clears the widget and shortcut, and
recreates the stores (`PeekApplication.switchServer`). Each server's data and keystore entries stay isolated under
`servers/<host>/`, so switching back finds that server's parcels as they were.

Notifications on every server use UnifiedPush or the inbox. The Android app has no Firebase token relay or Play
Integrity dependency.

## Shortcuts on the app's icon

Long-pressing the icon offers the iPhone's two App Shortcuts (`ShortcutIntents.swift`) as launcher shortcuts:

- **Add a parcel** (`res/xml/shortcuts.xml`), there from install on, opens Add with its field empty over the app as
  it was, or leaves Add already open as it is. Android starts a manifest shortcut in a new task, so it goes through
  `AddShortcutActivity`, which hands Add's link to the app's window in its own task.
- **Next delivery** (`LauncherShortcuts.kt`) follows what the app publishes for the widget. It is named after the
  first parcel on its way in the widget's order and opens its page. It goes when nothing is on the way or nobody is
  signed in; a copy pinned to the home screen stays, greyed, as "Next delivery" in the app's language, renamed when it
  changes.



## Home screen widget

The widget, **Parcels** (`ParcelsWidget.kt`), reads only what the app publishes for it (`DeliveryWidgetSharedStore`):
every parcel on its way, then those delivered within a day, in the app list's order. It is drawn again whenever the app
publishes, and at least every 20 minutes while one is placed. Its days follow the clock while the app stays closed: the
app also words each parcel's day, with its section in the app's list and whether it is Next up, for the next seven
midnights where one changes (`DeliveryWidgetDays`). The widget reads them for the moment it draws, and is drawn again
at those midnights and at the one after each step it shows, whose time then names its weekday. "Tomorrow" reads "today"
on the day, under Arriving today, last night's delivery "yesterday", and a passed estimate gives way to the status.
A parcel out for delivery leads the widget, under Arriving today whatever day its estimate names, until its round
ends, at midnight on the carrier's clock, then waits among the others, its row saying "In transit" until a scan comes:
the app also words the parcels for that moment, and the widget is drawn again then.
When the time zone changes while the app runs, it words the days again for the new zone's midnights and draws the
widget again.

Its receiver keeps the name of the Next delivery widget it replaced (`NextDeliveryWidgetReceiver`), so a widget placed
as Next delivery shows the list, at the size it was placed with.

It shows the parcels as the iPhone's list widget does. Its size stands for one of the iPhone's three (`listSize`): from
280 dp tall the large one, else from 250 dp wide the medium one, else the small one. Its design follows how many
parcels it shows (`DeliveryWidgetList.design`), with `k` = 1, 2 or 3 for the small, medium or large size:
- up to `k`, cards, the app list's Next up first: one card, or two side by side, as the iPhone's
  (`DeliveryWidgetContent.kt`); in a large widget one wide card over the parcel's last four steps, worded as its page
  words them, a step dated by its day alone naming that day and no time, two wide cards, or three of the app list's
  cards;
- up to `2k`, passes in each carrier's colours, in two columns in a medium widget, only where every one fits
  (`passesFit`): where two can't stand one above the other, in a shorter widget or at larger text, the parcels are
  rows, in a medium widget down one column without headings before one is left out (`DeliveryWidgetList.fits`);
- more, rows under the app list's sections, each marked by its carrier's truck, then a line counting the rest at the
  foot of the last column, after the last row shown (`SectionsLayout`). As many rows as fit at every size, so that no
  room for another parcel is left blank: a small widget leaves the headings out, the name over the stage and day; a
  medium one has two columns about as tall as each other (`DeliveryWidgetList.columns`); a large one has a line each
  where the widget is 250 dp wide. A small or medium widget takes smaller type before it gives a row up
  (`DeliveryWidgetList.layouts`), and larger text keeps fewer rows. The type is the iPhone's, in dp. A day it is
  expected says so ("expected tomorrow"): a bare day reads as the day a parcel came. Where a line doesn't fit, a
  parcel the carrier has keeps its day (`dayAlone`); a delivered one, one not handed over yet, whose label's day
  seldom holds, one that needs the reader ("At customs"), or one whose day doesn't fit either keeps its stage, at a smaller size where it must (down to 0.8 of it).
  A stage too long even then takes the widget's shorter words (`widget.stage.*`, which the app publishes as the
  stage's `short`), in rows, passes and cards alike; the list and the parcel's page keep their own.

The app draws it itself (`ParcelsWidget.draw`) rather than through Glance's sessions, at each size the launcher gives
taken to its whole dp and 2 dp under (`ParcelsWidget.fitting`): a launcher can frame a widget a little smaller than the
size it gives, and the launcher shows the closest layout that fits the frame, which would otherwise be another
screen's. It draws one widget at a time: Glance ends a widget's composition with an exception when another for the same
widget starts, and the launcher's update and the app's own reload can come together.

Cards and passes use the pictures the app draws for the first 8 parcels (`WidgetCardPictures`); until those are drawn,
the widget shows rows. Each card, pass or row opens its parcel; the rest of the widget opens the list
(`peekdeliverytracker://parcels`).

A parcel whose card in the app's list shows the new-update dot shows it in the widget too, before its stage, and loses
it when the card does: once it is opened on any of the account's devices, or when "Dot on updated parcels" is off
(`DeliveryWidgetParcel.newUpdate`). The line keeps to the room the dot leaves, so every size keeps its rows. TalkBack
reads "New update." first.

Peek AI's words on a parcel's card in the app show in the widget too, as "✦ Peek AI" in a pill and the words
(`WidgetPeekAi.kt`): under the status line on a card tall enough, under the day or in its place on a large widget's
list cards, and after the day on passes and rows where the room left holds them, so that no size gives a parcel up for
them. They go when they stop holding (`DeliveryWidgetParcel.peekAiUntil`) or Peek AI is switched off in Settings, and TalkBack
reads them last.
Where Peek AI doubts the carrier's day ("maybe later"), the widget writes the day with a question mark
("expected tomorrow?", `peekAi.doubted`) and no words; in the app, the day on a card, Next up, the parcel's page and a
link's sheet is followed by Peek AI's sparkle and a "?" in its pill, which TalkBack reads "Peek AI: maybe later".
Notifications and shared texts keep the plain day.

Its gallery picture shows invented parcels in the phone's language (`DeliveryWidgetListSample`), never the reader's.

## Release APK

Build the F-Droid release from a clean checkout of the intended Paqt commit:

```sh
./gradlew :app:assembleFdroidRelease -Ppeek.releaseXcconfig=fdroid/release.xcconfig -Ppaqt.signingProperties=<path-to-paqt-signing.properties>
```

The signed APK is written to
`app/build/outputs/apk/fdroid/release/app-fdroid-release.apk`. The signing properties file contains
`storeFile`, `storePassword`, `keyAlias` and `keyPassword`; keep it and the keystore outside the repository.
The release refuses to build without server settings (`SDT_USE_API = YES`, `SDT_SUPABASE_URL` and
`SDT_SUPABASE_PUBLISHABLE_KEY`), so a fresh checkout cannot accidentally ship the demo.

The publishing script checks the APK's Paqt signing certificate, absence of Google Play libraries and Sentry, and
version ordering before publishing the APK and F-Droid index to the `fdroid` branch and creating a GitHub Release.
The F-Droid metadata is in `fdroid/com.tizzenn.paqt.yml`, with anti-feature definitions in
`fdroid/antiFeatures.yml`. Paqt's independent release key and Paqt-specific 512px PNG icon must be provisioned
before publishing.

## Macrobenchmarks and the baseline profile

`:baselineprofile` holds the app's macrobenchmarks, run on a device or emulator against the app's `benchmark` build
type: the release as R8 shrinks it, signed with the debug key and profileable. `StartupBenchmark` times a cold start on
the list, `ScrollBenchmark` the frames of a list of 60 parcels as it is flung to its end and back, and `PageBenchmark`
the frames of a parcel's page as it opens from the list, each with JIT alone and with the APK's baseline profile
installed as Google Play installs it; the instrumentation argument `peek.compilation` (`none` or `profile`) keeps one, to
time two builds in turn. On a fresh install they open the demo from the welcome; `ScrollBenchmark` adds synthetic
numbers to the demo's parcels through Add, which a build without a server keeps on the phone, so it needs a fresh
install for each run. `BaselineProfileGenerator` collects a profile from the unshrunk `nonMinifiedBenchmark` build.

Besides its libraries' profiles, the app ships its own, `app/src/main/baselineProfiles/baseline-prof.txt`, as
`BaselineProfileGenerator` collects it: a start on the welcome and into the demo, a start on the list, the list
scrolled and a parcel's page opened. R8 rewrites its rules for the shrunk release. Collect it again when those screens
change, and keep it while the benchmarks show it helps. Its startup profile,
`app/src/main/baselineProfiles/startup-prof.txt`, is what `StartupProfileGenerator` collects from a start on the list:
R8 puts the code it names in the APK's first dex file, so a cold start reads fewer pages of code from storage. Collect
it again with the baseline profile.

```sh
./gradlew :app:assemblePlayBenchmark :app:assemblePlayNonMinifiedBenchmark :baselineprofile:assembleBenchmark
adb install -r app/build/outputs/apk/play/benchmark/app-play-benchmark.apk
adb install -r baselineprofile/build/outputs/apk/benchmark/baselineprofile-benchmark.apk
adb shell am instrument -w -r -e class com.plhery.peekdeliverytracker.baselineprofile.StartupBenchmark \
  -e androidx.benchmark.suppressErrors EMULATOR \
  com.plhery.peekdeliverytracker.baselineprofile/androidx.test.runner.AndroidJUnitRunner
```

`suppressErrors` is for an emulator alone, whose timings vary with the computer's load. For the profiles, install the
`nonMinifiedBenchmark` APK and run `BaselineProfileGenerator` and `StartupProfileGenerator`. The results, traces and
profiles land in `/sdcard/Android/media/com.plhery.peekdeliverytracker.baselineprofile/`.

## Core tests on a device

`./gradlew :core:test` runs the core's JUnit tests on the JVM, with ICU4J standing in for the phone's ICU.
`:coredevice` builds the same tests (`core/src/test`) into an instrumented test APK, so they also run against a
phone's own ICU, regular expressions, number parsing, normalizer and zone data. With an emulator or device connected:

```sh
./gradlew :coredevice:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.timeZone=Europe/Zurich
```

`timeZone` takes any zone ID, such as `UTC`; without it the tests run in the device's zone. To run one class, add
`-Pandroid.testInstrumentationRunnerArguments.class=com.plhery.peekdeliverytracker.core.CoreParityTests`.

The JUnit XML lands in `coredevice/build/outputs/androidTest-results/connected/debug/` and the HTML report in
`coredevice/build/reports/androidTests/connected/debug/`; each run replaces the last.

The tests run from Android 12 (API 31) up: `./gradlew :coredevice:lintDebug` fails on a test that calls a newer API.
