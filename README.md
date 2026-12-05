<a id="readme-top"></a>

<!-- SHIELDS -->
<div align="center">

[![CI][ci-shield]][ci-url]
[![Latest release][release-shield]][release-url]
[![License][license-shield]][license-url]

![Platform][platform-shield]
![Min SDK][minsdk-shield]
![Runtime dependencies][deps-shield]

<br />

<img src="docs/assets/launcher-icon.png" alt="Back Button Hero app icon" width="160" />

</div>

# Thor Back Button Hero

> [!NOTE]
> **Get more out of the Back button on your [AYN Thor](https://www.ayntec.com/products/ayn-thor).**
> Double-tap for an app switcher on the bottom screen, hold to swap both screens, and put your favorite
> actions on L1, L2, R1, R2 and the D-pad: screenshots, volume, brightness, controller focus, minimizing or closing the app in front and more.
> <ins>No rooting needed. Free and open source.</ins>
>
> Every setting is optional. The app is lean by design, and none of the gestures or hotkeys has to be used.
>
> I don't earn anything from this app and don't even know how many people use it. If it helps you, a [star on GitHub](https://github.com/denissteinhorst/thor-back-button-hero) would mean a lot.
>
> [Download the latest release][release-url] · [Try the App-Simulation][explainer-url]
>
> **More information, the video and every settings page:** [the website][pages-url]

## One button, many possibilities

<div align="center">

[▶ Watch the 2.0 film (30 seconds)][video-url]

</div>

**Every Back gesture is freely assignable** (single tap, double tap, tap then hold and hold), with the same action list as the shoulder buttons, including *Regular Back press*, *App switcher (bottom screen)* and *Switch both apps*. A gesture's timing is only shown once it has an action. An unassigned gesture does nothing, and Back + button hotkeys keep working. Below is what each gesture does once you assign it.

**Single tap:** Opens the launcher on the bottom screen (or any action you choose).

**Double tap:** Opens an app switcher on the bottom screen, which the Thor does not have on its own. It shows a card for every app opened there, the available memory, and actions for a bottom-screen screenshot or closing all bottom-screen apps. Tap a card to open the app or swipe it up to close it. *(Timing adjustable.)*

**Tap, then hold:** Opens the system's Recents on the top screen. *(Timing adjustable.)*

**Hold:** Swaps the apps on the top and bottom screens, or moves the only open app to the other screen, whichever screen the controller is on. *(Timing adjustable.)*

Each gesture can be switched off in the app's settings.

Hold **L2 + R2 together for 300 ms** to deactivate all Back gestures and shortcuts; hold again to reactivate them. While deactivated, Back and its combinations reach your game normally. Stick clicks always reach the game. Settings also offer L3 + R3, L1 + R1, Start + Select or Back + Home, and a hold time from 100 to 3000 ms. A message confirms each change. Back Button Hero starts active after a device or service restart.

## Shoulder buttons, face buttons and D-pad

Hold Back and press another button to run a shortcut. The shoulder buttons **L1, L2, R1, R2**, the face buttons **A, B, X, Y**, the keys **Home, Start, Select** and the four D-pad directions **D-pad left, D-pad up, D-pad right, D-pad down** can each be assigned any action from the list below. The face buttons follow their printed letters, whichever controller style is set. Home means the house key; AYN's own button keeps its role. A button without an assignment is left alone, so games and apps still receive its normal input. The four directions of the **left and right analog stick** can be assigned the same way, starting unassigned: each push runs its action once, the stick has to return to the centre before the next one, and pressing a stick in (L3/R3) offers press, double press and tap and hold, timed and set up like the Back button's own gestures. Volume and brightness repeat while you hold, and get faster the longer you do (also on the D-pad).

**Available actions:**

- **Launch an app** on the top or bottom screen, the focused screen (the one the controller drives when you press the hotkey), or ask each time
- **Home** on the top, bottom or focused screen
- **Back** sends a normal Android Back.
- **Recents**: the system Recents on the top screen, the app switcher on the bottom screen, or whichever of the two belongs to the focused screen
- **Switch both apps** swaps the apps on the top and the bottom screen. If only one screen has an app open, it moves that app to the other screen. It works whichever screen the controller is on.
- **Switch to last app** returns to the app you used before on the screen the controller is on (in AYN's Auto mode, the screen you touched last); press again to flip between the two. If that app has been closed, a message says so.
- **Screenshot** of the top screen, the bottom screen, both, or the focused screen (the one the controller drives when you press the hotkey). Every image uses Android's native screenshot actions; "both" creates one image with the smaller bottom screen centered below the top screen.
- **Record video** of the top screen, the bottom screen, both, or the focused screen, with optional microphone and push-to-talk voice. Press again to stop; videos are saved under Videos/BBH-Records. A recording also ends when the screens go off.
- **Macro** plays a recorded button sequence through the controller, as if you pressed it yourself. Record it with the red button in the macro editor or add buttons by hand, then tap a step to change it, hold and drag it to move it or drop it on the bin, and undo anything; a preview shows the timing without sending input; inputs pressed together form one step, and sticks are recorded in eight directions. Saved macros get a name and can be picked for any other hotkey, edited from the list, renamed or deleted; an edit reaches every hotkey that plays it. The macro starts once you let go of Back, and pressing the same hotkey again stops it. Up to 60 seconds and 200 steps. Not available for Back's own gestures, and only while AYN's root service is reachable.
- **Press button** presses one of the controller's own buttons (A, B, X, Y, L1, L2, R1, R2, L3, R3, Start, Select, Home or a D-pad direction) for as long as you hold the hotkey, as if you pressed it yourself, so a game gets a button it cannot map or one more reachable spot. A, B, X and Y follow their printed letters, whichever controller style is set. Back's own gestures have no hold, so they only tap the button. Only while AYN's root service is reachable.
- **Gyro on/off** steers a stick by turning the handheld: swing it or steer it like a wheel, on the right or the left stick, added to what the stick itself does. By default the stick follows how far the handheld is tilted from its middle posture and returns to the middle with it; "Follow turning speed" makes it follow how fast the handheld turns instead, like a camera. A popup sets sensitivity, deadzone, a minimum deflection that bridges a game's own stick deadzone and inverted axes, with a ball preview that moves the way the stick would. Without a hold button the hotkey simply turns the gyro on and off; with one, for example the aim button, it only steers while that button is held, which can still reach the game. Before first use, Calibrate measures the sensor offset and noise while the handheld rests untouched on a stable surface (normally about four seconds; it need not be level). Movement delays or rejects the measurement; failure keeps the previous calibration. The separate **Calibrate gyro** action starts the same measurement. Pick the handheld up afterwards and toggle gyro off/on, press its hold button, or tap the preview to set the playing posture as the middle without changing calibration. Calibration belongs to this device and sensor pair, is excluded from backups, and replaces the earlier unverified offset only after a successful measurement. A short message confirms on and off. Only while AYN's root service is reachable.
- **Navigation flick** to the previous or next app.
- **Volume up / down / mute** on both screens, only the top, or only the bottom.
- **Brightness up / down** on both screens, only the top, only the bottom, or the focused screen.
- **Media control:** play / pause, next track and previous track for whatever is playing music or podcasts, without leaving the game.
- **Set controller focus** to the top or bottom screen, either as a toggle or fixed to one screen, or hand it to AYN's **Auto** mode, where the controller follows the screen you touched last. Toggling while Auto is active locks the screen the controller is not on. A short pictogram confirms the active screen; for Auto it shows both screens lit with an AUTO label. Its position (a 3 × 3 grid), display time, and visibility can be set; tapping the pictogram opens these settings.
- **Switch active app** moves the foreground app on the controller/input screen to the other screen. The other app stays there in the background. To move apps without changing the controller focus first, use **Switch both apps**. **Gamepad focus follows the app** is enabled by default and can be switched off for each hotkey; AYN Auto-lock stays enabled when in use.
- **Active App Control** minimizes the app in front (as if you swiped up), force-closes it, or restarts it on the same screen, on the top screen, the bottom screen, both, the focused screen, or asks each time. "Ask" opens a small prompt on the screen the controller is on, which you steer with the D-pad or stick. **Force-Close and Restart end the app immediately and do not save anything for you, so unsaved progress and files can be lost.** For a fixed screen it can optionally ask first.
- **Close Apps** ends every app on the chosen screens at once, or only the ones in the background. It asks first unless you switch that off.
- **Power Menu** opens Android's power dialog, ready for the D-pad. **Standby** switches the screens off like a short press of the power button, optionally after asking.
- **Status Overlay** shows the battery level, the time left or until full, and the temperature.
- **Do Not Disturb → Try to hide all pop-ups** (on by default) keeps the screens clear for streaming, recording or just playing: while Do Not Disturb is on, text toasts, heads-up notification banners and this app's own messages stay hidden too. Do Not Disturb's own message confirms on and off. Notifications still arrive in the shade. Pausing the app, turning the service off, an app crash, an uninstall or the next start each show pop-ups again, and a setting you changed yourself in the meantime is left alone. Hiding toasts and banners needs AYN's root service; without it only this app's own messages are hidden, and a message says so. Not covered: an old app's custom-drawn toast, and messages an app draws inside its own window.
- **AYN controls**, each confirmed by a short message:
  - **Performance Mode** (Standard, Medium, High), **Fan Control** (Turned Off, Quiet, Smart, Sports) and **Handle Style** (Standard, XBox, Ban On Use), either fixed or chosen in a small prompt each time.
  - **Toggle Display Power** turns the top or the bottom screen off and on; the other one always stays on.
  - **Refresh Rate** toggles between 60 and 120 Hz or sets one of them.
  - **Stick Lighting** turns the LEDs of both sticks, the left or the right one off and on.
  - On/off switches: **Direct Power Supply**, **Vibration**, **Force Landscape**, **Virtual Mouse** (a stick moves a mouse cursor), **Do Not Disturb** and **Mute Microphone** (blocks the microphone for every app).
- **Quick Settings** and **notifications**
- **System settings pages:** Wi-Fi and internet, Bluetooth, Night Light, Extra Dim, Display, Sound, Location, Cast, Do Not Disturb, Battery Saver
- **Not set**

In every prompt, the bottom app switcher and top Recents, **A confirms and B cancels**, as everywhere in Android, whichever controller style is set. A small legend shows the matching button.

## Your default Settings and Binds

Nothing is assigned on a fresh install: no Back gesture, no shoulder button, no D-pad direction, no stick direction or press, and no on/off shortcut. Back Button Hero does nothing until you assign something, and an unassigned Back gesture does nothing (a single press of Back is simply swallowed). Back + button hotkeys work whether or not the Back gestures are assigned. Updating from an earlier version keeps the settings you had.

Pick what you want on each page of the app. **Clear bindings** on a page previews and then removes that page's assignments, and **Settings → Backup** saves everything to a file you can load again.

The controller-focus pictogram appears at the center right of the top screen for 500 ms, unless you change this for a button.

## How the D-pad shortcuts work

The game keeps running and never sees a D-pad shortcut. Normal apps cannot read the Thor's D-pad without taking focus away from the game, so the app uses a root service that AYN's firmware already provides. For the D-pad, Back Button Hero uses it to start a tiny helper program that sits between the controller and Android and holds back D-pad presses made while Back is held. Your device is not rooted.

| | |
|---|---|
| **What the helper can do** | Pass the controller's input on unchanged, except D-pad presses made while Back is held. |
| **What it cannot do** | By design it has no network access, reads no files and cannot see the screen. It only opens the controller, a virtual controller, and a private connection to the app. |
| **Where it runs** | As a small separate program (about 300 lines, in this repository), started through AYN's root service. Only the app can talk to it. |
| **If it's unavailable** | Shortcuts still work, but games may pause while Back is held. The settings screen shows a warning. |

Full explanation: [`docs/HELPER.md`](docs/HELPER.md)

**What else uses AYN's root service?** Everything that needs more than an ordinary app may do: brightness and bottom-screen volume, setting the controller focus, moving apps between the screens (hold-to-swap and picking an app in Recents), force-closing apps, the real Back for apps with exceptions, the frontend compatibility for ES-DE Companion, NeoStation, Cocoon and IISU (hold-to-swap presses IISU's and Cocoon's own screen swap button), controller navigation in Recents, and the native screenshots of the bottom screen. It works while the Thor's SELinux is permissive, which is AYN's factory default. Where it is unavailable, the app falls back to a simpler method where one exists (for example closing an app through Android's normal background kill) and otherwise reports the action as unavailable.

## Screenshots of the app's settings

The six most important views of the settings. Everything shown can be changed; a fresh
install assigns nothing until you choose. [The website][pages-url] walks through every page, with a video.

<table>
<tr><td width="50%" align="center"><img src="site/assets/screenshots/03-overview.webp" alt="Overview: every binding at a glance on a drawing of the Thor"><br><sub><b>Overview</b> — every binding at a glance on a drawing of the Thor</sub></td><td width="50%" align="center"><img src="site/assets/screenshots/15-dual-dpad.webp" alt="Dual mode: Home + button and Back + button side by side"><br><sub><b>Dual mode</b> — Home + button and Back + button side by side</sub></td></tr>
<tr><td width="50%" align="center"><img src="site/assets/screenshots/05-basic-single.webp" alt="Basic Controls: what a single press of Back does"><br><sub><b>Basic Controls</b> — what a single press of Back does</sub></td><td width="50%" align="center"><img src="site/assets/screenshots/20-shoulders.webp" alt="Shoulder Button Binds: one action per button while Back is held"><br><sub><b>Shoulder Button Binds</b> — one action per button while Back is held</sub></td></tr>
<tr><td width="50%" align="center"><img src="site/assets/screenshots/32-actions-macro-editor.webp" alt="Macros: a sequence of button presses on one shortcut"><br><sub><b>Macros</b> — a sequence of button presses on one shortcut</sub></td><td width="50%" align="center"><img src="site/assets/screenshots/33-exceptions.webp" alt="Exceptions: apps that keep a gesture or button for themselves"><br><sub><b>Exceptions</b> — apps that keep a gesture or button for themselves</sub></td></tr>
</table>

## Is it safe?

Back Button Hero uses Android's Accessibility Service, which is a powerful permission.
Here is what that means in practice:

- **Open source.** Every line is in this repository, and releases are built by GitHub Actions from this code.
- **No tracking.** No analytics, no telemetry, no accounts.
- **One network request.** An HTTPS call to GitHub to check for updates. It sends no settings, app list or screenshots.
- **Only your hardware buttons.** It acts on Back, L1, L2, R1, R2, L3, R3 and the D-pad. All other keys, including typing on a keyboard, are passed on untouched and are never stored or logged ([`onKeyEvent`](app/src/main/java/dev/steinhorst/backbuttonhero/SwitcherService.kt)).
- **No reading of app content.** The service sees which apps are open, not the text inside them.
- **Nothing leaves your device.** Switcher previews live in memory only and are discarded when the service stops.
- **Easy to undo.** Switch the service off or uninstall the app, and everything is gone.

Details: [Accessibility, permissions & privacy](#accessibility-permissions--privacy) ·
[D-pad helper](#how-the-d-pad-shortcuts-work) ·
[Verify your download](#verify-your-download) ·
[FAQ](docs/FAQ.md)

## Compatibility

Tested on an **AYN Thor Max 16GB/1TB (Rainbow), 1st Batch**: Android 13,
firmware `Thor_V1.0.0.377_20260206_165408_user`. The app uses no model-specific
features, so other Thor variants (Base, Pro, Max512) should work too. If yours
doesn't, please [open an issue](https://github.com/denissteinhorst/thor-back-button-hero/issues)
with your model and firmware version.

Other devices, Android versions, and what the app needs from the hardware:
see the [FAQ](docs/FAQ.md#compatibility).

## Settings and service health

The settings screen shows whether the accessibility service is running. If
gestures stop responding, **Repair service** takes you straight to the right
toggle in Android's settings, because Android does not let an app re-enable its
own accessibility service.

- **Clear bindings** on a page previews the bindings it will remove. Removing the
  activation shortcut also resumes temporarily paused interception. Gesture timings
  and other settings stay as they are.
- **Use the Home button as Back** (Settings page, off by default) makes the house
  key act exactly like Back: every gesture, shortcut and app exception. Back + Home
  is unavailable while it is on; its binding is kept.
- **Dual mode** (Settings page, off by default, not together with Home as Back) makes
  the house key a second modifier with its own complete set of bindings and timings:
  Back + L1 and Home + L1 can run different actions. The first activation copies the
  Back bindings (Home's single tap stays Home); the binding pages then show Home and
  Back side by side. Turning it off keeps the Home bindings for later.
- **Backup** (Settings page) saves all bindings, timings, switches, the activation
  shortcut and the app exceptions as one JSON file, named
  `back-button-hero-backup_v<version>_<date>.json`, through Android's file picker, so
  the app needs no storage permission. **Load backup** shows every change first and
  only then applies it. A backup from another app version gets a hint that it may cause
  incompatibilities, but doesn't have to. Unknown parts of a file are ignored, missing
  ones keep their default, every value is checked on its own, and a file that is not a
  backup is refused without changing anything.
- **Exceptions** decide per app which Back gestures, Home/Start/Select, face buttons,
  shoulder buttons, D-pad directions and stick inputs Back Button Hero handles; the app on the screen with controller focus
  counts. An unchecked action behaves as if the app were not installed: a single tap
  becomes a normal Back, a hold the app's own long press, and a combo button reaches
  the game. With all four Back gestures unchecked, Back and every combo go to that
  app untouched. Each app can be switched off without losing its boxes, and
  An unchecked **Hold** also keeps that app on its screen when a hold-to-swap is
  triggered from the other screen: only the other app moves, covering it if needed.
  Selecting the excepted app in Recents can still move it to the selected screen.
  A short message explains when app exceptions block a hold-to-swap; native Back
  handling stays intact, including when all four Back gestures are unchecked.
  **Remove all exceptions** previews and clears the whole list.
- **Check for new version** asks GitHub Releases for a newer version, in addition to
  the automatic check when you open the app. This is useful right after installing.

Settings are kept when you update the app. A new version only applies its
defaults to settings you have never changed, and it does not overwrite buttons
you have assigned or deliberately left empty.

## Small footprint

With the accessibility service enabled and idle in the background, Back
Button Hero 1.4.0 used **41.9 MiB PSS**, and `top` showed **0.0%** CPU in four of
five consecutive one-second samples and 1.0% in the fifth. Version 1.3.0 measured
7.8 MiB; the larger figure now includes the new Recents, the root helper and the
frontend handling. This is still a small footprint for a service that stays ready to
handle button input.

<details>
<summary>How this was measured</summary>

Measured live over ADB on 30 October 2026 on an AYN Thor Max 16GB/1TB
(Rainbow), 1st Batch, Android 13, firmware
`Thor_V1.0.0.377_20260206_165408_user`, with the release build of 1.4.0 (signed
with a debug key, since release signing happens in CI). About 20 seconds after a
fresh install and service start, the app had no open activities. `dumpsys meminfo`
reported 42,943 KiB PSS (Java heap 8,036 KiB, native heap 17,064 KiB) and
175,696 KiB RSS; RSS includes shared resident pages, while
PSS apportions shared pages and is the more useful estimate of memory
attributable to this process. CPU was sampled with `top -b -d 1 -n 5 -p <pid>`.
These are idle-state readings, not a peak-use benchmark; actual usage varies
with device state and activity, and opening the switcher briefly captures a
screen preview.

</details>

## Installing

This isn't on the Play Store. Grab the latest APK from
[Releases](../../releases), [verify it](#verify-your-download), install it, then:

1. Open Back Button Hero once and tap **Turn on accessibility service**.
2. In Android's Accessibility settings, select Back Button Hero and switch on
   its service. **Android will show a standard warning** that the service can
   observe your actions and see what is on the screen. Android shows this for
   *every* accessibility app; it is generic, not specific to this one. What Back
   Button Hero actually does with the permission is listed under
   [Accessibility, permissions & privacy](#accessibility-permissions--privacy).
   Android requires you to enable this yourself; the app cannot do it for you.
3. Return to Back Button Hero and check that the service status shows as on.
4. On Android 13 and later, allow notifications if you want update alerts.

The app checks GitHub Releases for updates and notifies you when a newer one
is available. Nothing installs on its own: **Check for new version** downloads the
release inside the app, and Android asks you to confirm every installation. On the
first in-app update, Android asks you once to allow installs from Back Button Hero.

### Verify your download

Every release is signed with the same key, and GitHub shows a SHA-256 checksum next to each file.

| | |
|---|---|
| **Signing certificate SHA-256** | `7f8ab05139a406a3d50ba6267c60228b90935f4c02f854c26d69cf1b275df3ee` |
| **APK checksum** | shown next to the file in each [release](../../releases) |

Check the file before installing:

```sh
shasum -a 256 thor-back-button-hero-v<version>.apk
```

To check the signing key (`apksigner` is part of the Android SDK build tools):

```sh
apksigner verify --print-certs thor-back-button-hero-v<version>.apk
```

The certificate digest it prints must match the one above. An update signed with
a different key will not install over the existing app. If Android refuses an
update, don't force it. Open an issue instead.

## Accessibility, permissions & privacy

The accessibility service is what lets Back Button Hero recognize Back,
shoulder-button and D-pad input, find which apps are open on each screen, and
show the app switcher. Because Android grants it broad capabilities, here is
exactly what the app uses them for:

<details>
<summary>What does the Accessibility Service access?</summary>

It receives Back, shoulder-button and D-pad events, plus window-change events and
click events used to identify selected cards in the top system Recents.
It uses app window/package information to build the recent-app list for each
screen, and takes a screenshot of the bottom screen to make the switcher's
preview cards. Screenshots and the recent-app history are kept in memory for
the switcher; they are not saved as files. The service also uses Android
accessibility actions to perform configured gestures and shortcuts.

**Which keys does it see?** Android delivers key presses to accessibility
services that ask for them, so the service technically receives every key press.
Back Button Hero acts only on Back, L1, L2, R1, R2 and, through the helper, the
D-pad. Everything else is passed on untouched, and key presses are never stored
or logged. The code is `onKeyEvent` in
[`SwitcherService.kt`](app/src/main/java/dev/steinhorst/backbuttonhero/SwitcherService.kt).

**Does it read window contents?** It reads window package names and, while the
top system Recents is open, its card labels and focus information to identify
the selected app and route controller input. Clicks from other apps are ignored.
It does not read input fields or other app content. Android requires the
"retrieve window content" capability for these queries, so it is enabled in the
[service configuration](app/src/main/res/xml/accessibility_config.xml).

</details>

<details>
<summary>What is stored on the device?</summary>

Gesture timings, enabled actions, shoulder-button and D-pad assignments, screen
targets, and related settings are stored in the app's private preferences.
Recent-app history and preview images are held in memory while the service is
running. The app does not send this information to its developer.

</details>

<details>
<summary>What network connections does the app make?</summary>

The app makes an HTTPS request to the GitHub Releases API to check for the
latest version. It retrieves the release version, link and APK checksum. If you
choose to update, the APK is downloaded from that GitHub release, checked against
the published checksum and handed to Android's installer, which accepts only an
APK signed with the same key as the installed app. The request does not include your app
settings, app list, or screenshots. GitHub receives the usual connection
metadata for an HTTPS request, such as your IP address. Back Button Hero has
no analytics or telemetry.

</details>

<details>
<summary>Why does it need the other Android permissions?</summary>

- **Package visibility:** lets the app find installed apps so it can list and
  launch them in the switcher and shortcut settings.
- **Background process management:** lets the switcher's close actions ask
  Android to stop an app's background process. Android controls what can
  actually be stopped.
- **Internet:** used for the GitHub update check and download described above.
- **Install apps:** lets the in-app update hand the downloaded APK to Android's
  installer. Android asks you to grant it once, and asks for confirmation on
  every update.
- **Notifications:** used to alert you when an update is available. On Android
  13 and later, notification permission can be declined; update checks remain
  available from the settings screen.

</details>

**Removing it completely:** turn the service off in Android's Accessibility
settings, then uninstall the app. Settings live only in the app's private
storage and go with it. Uninstalling clears them; use **Backup** first if you want to keep them.

## Troubleshooting & support

- **Gestures stop responding:** open Back Button Hero and check the service
  status. Use **Repair service** to jump to Android's Accessibility settings,
  switch the service off, then on again.
- **Update notifications do not appear:** check Android's notification
  permission for Back Button Hero. You can always check manually from the app's
  settings.
- **An app is missing from the switcher:** the list is built from apps seen
  since the accessibility service started; reopen the app on that screen and
  open the switcher again.

For bugs or feature requests, open a
[GitHub Issue](https://github.com/denissteinhorst/thor-back-button-hero/issues).
Include your Thor model, Android/firmware version, app version, and steps to
reproduce the problem. Back Button Hero is a hobby project maintained as time
allows; there is no guaranteed response time or commitment to implement every
request.

## Building from source

```sh
./gradlew assembleDebug   # debug APK
./tools/verify.sh         # the full quality gate
```

Requires JDK 17, the Android SDK (platform 34) and NDK `29.0.14206865` for the
small native input helper. `minSdk` is 30 (Android 11). Machine setup, the gate
and release steps are in the [build and release guide](docs/BUILD-AND-RELEASE.md).

## Project documentation

The app can be used without reading these, but the repository includes more
detail for people who want to understand or work on it. The
[documentation index](docs/README.md) lists every document.

- [FAQ](docs/FAQ.md) — device compatibility, how updating works, and the
  privacy and trust questions an accessibility service ought to answer.
- [Helper service](docs/HELPER.md) — what the AYN firmware helper does and why
  the D-pad shortcuts need it.
- [Performance](docs/PERFORMANCE.md) — measured runtime cost of the hot paths, and
  the optimizations that were tried and not kept.
- [Thor system Recents reference](docs/THOR-SYSTEM-RECENTS.md) — what the AYN launcher's
  Recents does, and how the bottom Recents copies it.
- [App-Simulation][explainer-url] — a clickable device diagram
  showing what each function does. Self-contained; every release also ships it
  as a single file that works offline.
- [Architecture](docs/ARCHITECTURE.md) — the main components, how a gesture
  flows through the app, and how it targets the two displays.
- [Testing and quality gates](docs/TESTING.md) — the automated verification
  command, CI checks, coverage boundaries, and what the tests are intended to
  protect.
- [Manual testing procedures](docs/MANUAL-TESTING.md) — when a real Thor test
  is needed and the repeatable steps for checking settings, gestures, the
  switcher, shoulder buttons, D-pad shortcuts, and releases.
- [Project structure](docs/PROJECT-STRUCTURE.md) — a file-by-file guide to
  the source tree, resources, tests, and automation.
- [Build and release guide](docs/BUILD-AND-RELEASE.md) — developer setup,
  everyday commands, safe change recipes, dependency updates, and release
  procedures.
- [Website](docs/WEBSITE.md) — the GitHub Pages site, the App-Simulation, the
  2.0 film and the 3D model it is built on.

## About this project

This app was built with AI assistance: I directed, reviewed, and tested
every part of it myself, using OpenAI's Codex (GPT-5.6 Sol and GPT-5.6 Luna)
and Anthropic's Claude Code (Sonnet 5.5 and Opus 5.5) as the coding tools. The visual assets — the app
icon and the illustrations and animation in this README — were likewise
created with AI assistance, using OpenAI's ChatGPT. As a full-stack software
engineer with several years of professional experience, I built it to the best of
my knowledge and have used it extensively on my own AYN Thor. It is a
hobby project and may contain bugs; see [Troubleshooting & support](#troubleshooting--support)
for how to report one and what support to expect.

## Third-party licenses

The app itself ships with zero runtime dependencies beyond the Kotlin standard library
(Apache-2.0), which the Kotlin Gradle plugin adds automatically. The test suite under
`app/src/test` and `app/src/androidTest` depends on JUnit (EPL-1.0), Robolectric (MIT),
AndroidX Test / Espresso / UiAutomator (Apache-2.0), and JaCoCo (EPL-2.0) — none of these
are included in the release APK. You can verify that mechanically — the release runtime
classpath resolves to nothing but the Kotlin standard library and its annotations
artifact:

```sh
./gradlew :app:dependencies --configuration releaseRuntimeClasspath
```

LeakCanary (Apache-2.0) is `debugImplementation`-only and ships in debug builds alone,
never in release. The website's 3D model editor and film use Three.js (MIT), kept
unmodified with its notice in `site/model-editor/vendor/`; it is not part of the app.

## License

Thor Back Button Hero is free software, made by the community for the community, and it stays
that way. It is licensed under the [GNU General Public License v3.0 or later](LICENSE)
(GPL-3.0-or-later): you may use, study, share and change it, and every copy or modified version
you pass on must stay under the same license and come with its source code.

[ADDITIONAL_TERMS](ADDITIONAL_TERMS) adds three terms under section 7 of the GPL. If you
distribute the app or a modified version:

- The complete source code must be available under the same license, so the app and every fork
  stay open source.
- Keep the attribution **"Based on Thor Back Button Hero by Denis Steinhorst"** with a link to this
  repository wherever your version shows its license information, and keep all copyright notices.
- Mark modified versions as different from the original; never present them as the original or as
  an official release.
- Use your own name, logo and app icon (see [Trademark](#trademark)), and your own Android
  application ID instead of `dev.steinhorst.backbuttonhero`.

Third-party components keep their own licenses, listed in [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES).

Versions published before the switch, up to and including 2.1.1, were released under 0BSD and
remain available under it.

## Trademark

The names "Thor Back Button Hero" and "Back Button Hero", the logo and the app icon identify the
original project and are not covered by the open source license. Forks and modified versions must
use a different name, logo and app icon. Saying that your project is "based on Thor Back Button
Hero" is welcome and required by the license. For any other use of the name or logo, please ask
first.

<!-- SHIELD DEFINITIONS -->
[ci-shield]: https://img.shields.io/github/actions/workflow/status/denissteinhorst/thor-back-button-hero/ci.yml?branch=main&style=for-the-badge&label=CI
[ci-url]: https://github.com/denissteinhorst/thor-back-button-hero/actions/workflows/ci.yml
[release-shield]: https://img.shields.io/github/v/release/denissteinhorst/thor-back-button-hero?style=for-the-badge
[release-url]: https://github.com/denissteinhorst/thor-back-button-hero/releases/latest
[explainer-url]: https://denissteinhorst.github.io/thor-back-button-hero/app-simulation.html
[pages-url]: https://denissteinhorst.github.io/thor-back-button-hero/
[video-url]: https://denissteinhorst.github.io/thor-back-button-hero/thor-ad-v2/?autoplay
[license-shield]: https://img.shields.io/github/license/denissteinhorst/thor-back-button-hero?style=for-the-badge
[license-url]: https://github.com/denissteinhorst/thor-back-button-hero/blob/main/LICENSE
[platform-shield]: https://img.shields.io/badge/platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white
[minsdk-shield]: https://img.shields.io/badge/min%20SDK-30%20(Android%2011)-3DDC84?style=for-the-badge
[deps-shield]: https://img.shields.io/badge/runtime%20dependencies-none-success?style=for-the-badge
