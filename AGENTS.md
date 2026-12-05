# AGENTS.md

Repository instructions for coding agents. Read this file before making changes. Use
the more detailed documents linked below when working in their area.

## Project at a glance

Thor Back Button Hero is a small, single-module Android app for the dual-screen AYN
Thor. Its `AccessibilityService` extends the hardware Back button with timed gestures,
an app switcher, screen swapping, and configurable Back + shoulder/D-pad shortcuts.

- Package/application ID: `dev.steinhorst.backbuttonhero`
- Production language: Kotlin, plus one small C input helper
- UI: framework Views built in Kotlin; no Compose and no layout XML
- Android entry points: `SettingsActivity` and `SwitcherService`
- Build variants: `debug` and `release`
- Toolchain: JDK 17, AGP 9.5.3, Kotlin 2.4.21, Gradle 9.9.3
- Android: min SDK 30, compile/target SDK 34, NDK 29.0.14206865
- Tests: JUnit 4 + Robolectric; one physical-device instrumentation smoke test

The current features, visual design, and wording are intentionally frozen. Do not
change behavior, layout, styling, strings, defaults, or assets unless the task asks for
it. A production change that breaks an existing test or golden is normally the bug.

## Working agreement

The app is currently stable. Preserve that stability by changing as much as necessary
and as little as possible. Keep the established code style and the existing high
quality bar; do not use feature work as an excuse for unrelated cleanup, redesign, or
speculative refactoring.

The agent acts as the senior developer and the user as project owner. Surface decisions,
trade-offs, ambiguities, and risks that could materially affect behavior, compatibility,
UX, stored data, architecture, security, releases, or maintainability. Ask the project
owner and wait for the decision instead of guessing or making a consequential product
decision autonomously. Routine, reversible implementation details within an agreed
direction remain the senior developer's responsibility.

Ask questions directly in chat with numbered answer choices (1–n), and wait for the
project owner's reply before continuing work. Do not use follow-up input menus or
asynchronous question tools; the owner easily overlooks them.

The ongoing work is to implement features and fixes without lowering quality. When work
touches an area with known open points or community reports, remind the project owner of them
and identify useful same-area synergies. Do not silently expand scope: propose the synergy and
let the project owner decide whether it belongs in the current change.

## Development workflow with the project owner

During development, the physical Android device is normally connected over USB with
USB debugging enabled and is reachable through `adb`. Re-check the actual device with
`adb devices` rather than assuming a serial. After implementing and locally verifying a
feature or fix, deploy the newest debug build to the device so the project owner can
test exactly that version. The agent owns this build/install step; do not hand the owner
an APK-install task unless device access is unexpectedly unavailable.

When the deployed change is ready for owner verification, create a clearly separated
chat section headed **Test task for the project owner**. It must contain:

- one short sentence explaining the feature or fix being tested;
- a focused checklist for the new behavior or bug fix;
- targeted regression checks for existing behavior that the change could affect.

Keep this task specific to the current change. Do not turn every handoff into the full
manual test suite, but include every relevant interaction identified by the applicable
risk tier in `docs/MANUAL-TESTING.md`.

Prefer logs, tests, `adb` state, and the project owner's direct description over visual
inspection by screenshot. If a visual question remains, ask the owner to describe what
they see first. Capture or inspect screenshots only when no better verification path is
available and after asking the owner; the owner may then explicitly request screenshot
inspection.

### Pace and autonomy

- **An implementation mandate means no intermediate questions.** Once the owner has assigned
  features or fixes, pick the best way within the agreed direction, implement, verify, and ask
  only for the final acceptance. Decisions made along the way belong in the handover, not in a
  question mid-way. Genuinely consequential product decisions outside the mandate still go to the
  owner.
- **In a multi-step plan (a refactoring, a batch of features) do not end each step with "continue?".**
  Keep going; the owner announces pauses. Stop only for a real owner decision or a stop rule of the
  plan.
- **The owner tests once, at the very end.** Verify every phase yourself with the JVM gate and the
  device suite (`tools/devicetest`). Every changed area a device check can cover must have one
  (write new emulated-input checks where missing) and must have run green before the handover; a
  checklist that still lists untested behavior is not a valid end state. Fix findings at once,
  including pre-existing harness bugs and clear-cut review findings with an obvious minimal fix,
  instead of turning them into questions.
- **Scale every check to the change.** JVM tests: only the affected classes while iterating,
  `./tools/verify.sh` once per finished change (see "Build and verification"). Device suite: only
  the affected areas (`run.py --changed` or `--only`); `--full` only before a push or on request.
  Manual checks follow the risk tier in `docs/MANUAL-TESTING.md`; a change without production code
  needs no device pass.
- **Do not verify website changes in a browser yourself** (`site/`, `docs/gesture-explainer.html`):
  it costs many tokens. Make the change, say it is done, and let the owner check it on the dev
  server, unless the owner explicitly asks for a browser check.
- **Spare the GitHub API.** Unauthenticated calls are capped at 60 per hour per IP, and the app's
  update check and the website share that budget. No ad-hoc `curl` loops against
  `api.github.com`, few reloads of `site/` (it fetches the releases on every load); check
  `/rate_limit` before blaming code for a 403.

### Commits

Once a feature or fix is genuinely complete and its applicable automated and owner
verification has succeeded, create one clean, focused commit containing only that work.
Never bypass hooks. Do not push the commit. The project owner will explicitly announce
when release preparation starts; do not infer, tag, publish, or push a release early.

## Start here

Before editing, inspect the relevant implementation and its tests. All technical documentation
lives in `docs/`; [`docs/README.md`](docs/README.md) is the index and the reading path. The most
used entries:

- `docs/ARCHITECTURE.md`: components, runtime flows, external contracts
- `docs/PROJECT-STRUCTURE.md`: file-by-file map
- `docs/TESTING.md`: gates, expected numbers, ratchets and environment traps
- `docs/MANUAL-TESTING.md`: risk tiers and device procedures
- `docs/DEVICE-TEST-SUITE.md`: the on-device suite and post-install prerequisites
- `docs/HELPER.md`: mandatory reading before changing the D-pad/root-helper path
- `docs/BUILD-AND-RELEASE.md`: setup, change recipes, dependencies, releases, signing key
- `README.md`: user-visible product contract
- `CLAUDE.md`: Claude-specific operational notes

Prefer executable configuration and current source over prose when they disagree. Keep the
documentation current: a change that alters what a document states updates that document in the
same commit. New documentation goes into `docs/` only.

## Repository map

- `app/src/main/java/dev/steinhorst/backbuttonhero/`: production code in feature packages
  (`core`, `prefs`, `input`, `actions`, `recents`, `panels`, `pad`, `macro`, `capture`, `overlay`,
  `settings`); the root keeps only frozen entry points (see `docs/PROJECT-STRUCTURE.md`)
- `app/src/main/cpp/padhelper.c`: native root input helper, compiled by Gradle
- `app/src/main/res/`: English/German strings, icons, accessibility config
- `app/src/test/`: JVM/Robolectric tests and snapshot helpers
- `app/src/test/resources/golden/`: deterministic View-tree snapshots
- `app/src/androidTest/`: physical-device startup smoke test
- `app/build.gradle.kts`: Android config, signing, native helper, lint, JaCoCo ratchets
- `build.gradle.kts`: root plugins, git-hook installation, aggregate `verify` task
- `tools/verify.sh`: canonical local quality gate
- `.github/workflows/`: CI and signed release publication

The untracked or modified files in the worktree belong to the user. Preserve them and
do not fold unrelated changes into the task.

## Architecture invariants

### Gesture and key handling

`SwitcherService` coordinates Android side effects and physical keys. Back timing
decisions live in the side-effect-free `BackGestureMachine`; `DoubleTapDetector` tracks
press intervals independently. Preserve the DOWN-time latch of `pressFollowsTap`: the
pending single-tap callback may fire before the later UP event.

Shoulder actions run only while Back is down. Otherwise shoulder events must remain
unconsumed so the foreground game/app receives them. `PhysicalKeyTracker` deduplicates
the Thor's mirrored controller devices. `DEBUG_GESTURES` must be `false` in committed
production code.

### Displays and overlays

The top screen is `Display.DEFAULT_DISPLAY`. Discover the bottom screen dynamically;
never introduce hard-coded logical display IDs. Display-bound overlays use a display
context/window context so they stay on the intended screen.

`AccessibilityAppSource` reconstructs per-display recents only from accessibility
windows observed since service startup. Its thumbnail cache is populated separately by
`SwitcherService`; do not treat it as a system task list.

### Preferences and compatibility

`Prefs` owns the stored schema, defaults, and one-time migrations. When renaming a key
or changing a default for existing installs, add a versioned, guarded migration rather
than silently changing persisted behavior. Preserve the distinction between app package
names and `@`-prefixed action sentinels.

### D-pad and privileged operations

The D-pad is a hat axis and does not arrive through normal key events. `PadHelper` plus
`padhelper.c` interposes an identical uinput controller through AYN's `pservice` root
daemon; `DpadOverlay` is the focus-taking fallback. Read `docs/HELPER.md` completely
before editing this path. Preserve every controller-restoration exit path.

All package names passed to privileged shell commands must be validated through
`Shell.isPkg`. Keep the controller-focus command sequence OEM-compatible, including
`input keyevent 60` without a display argument.

### UI and dependencies

Keep UI code consistent with the existing hand-built framework Views. Do not introduce
Compose, layout XML, DI, or a runtime library without explicit justification and user
approval. Comments should explain why an Android/OEM/timing workaround exists, not
narrate obvious code.

English resources are the source of truth; maintain German parity. User-visible changes
must be deliberate because snapshot and resource-integrity tests freeze the output.

### Self-contained compatibility

All compatibility fixes must ship entirely in this app's APK and work automatically
after its normal setup. Never patch another app's APK, code, files, or settings to make
our integration work. Device-side probes are development verification only; no probe,
ADB command, companion patch, or extra manual configuration may be a prerequisite for
other users. Adapt how our app observes and controls existing windows/tasks instead.

Solve shared compatibility problems through general window, task, and input behavior,
not package-specific exceptions, unless an app-specific distinction is demonstrated
and explicitly agreed. Keep effects on other apps and existing workflows in view.

Implement our own solutions. Other open-source projects may inform investigation and
design, but never copy their implementation verbatim or transplant it into this app.

### GPL-3.0-or-later licensing and independent implementation

The project is licensed under the GNU General Public License, version 3 or (at your option)
any later version, with the additional terms under section 7 recorded in
[`ADDITIONAL_TERMS`](ADDITIONAL_TERMS) (author attribution, modified versions marked as different
with their own application ID, no rights to the project's name and icon).
[`LICENSE`](LICENSE) holds the unmodified GPL text; never edit it, and never weaken, drop or
reword the additional terms without the owner's decision. The owner's other project TilesWM uses
the same terms; keep both in step. Third-party components are listed in
[`THIRD_PARTY_NOTICES`](THIRD_PARTY_NOTICES); update it when one is added or removed. Every
project-owned source file starts with this header (in the file's comment syntax, after a shebang
or `<!doctype html>`):

```
// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
```

The project owner's standing requirement is that project-owned work can be distributed
under GPL-3.0-or-later with those terms and that nothing is shipped unless its provenance,
license, and distribution obligations are compatible with that requirement. Compatible means
the material may be combined with and conveyed under GPL-3.0-or-later (for example Apache-2.0,
MIT, BSD, ISC, zlib, LGPL, MPL-2.0); GPL-2.0-only, non-commercial, "no derivatives",
proprietary and unlicensed material is not. Never assume third-party material can be
relicensed as GPL merely because it is public, open source, AI-generated, or found in a paper.
This applies to code, assets, documentation, generated output, bundled libraries, and
transitive dependencies. Check the actual license and notices before incorporating or
shipping third-party material; preserve applicable notices and do not represent separately
licensed components as project-owned. If compatibility, provenance, attribution, patent
terms, or other obligations are unclear, do not incorporate or ship the material; surface the
specific uncertainty to the project owner for a decision.

Papers, specifications, and general ideas may inform an independently written solution.
Understand the concepts and implement them in our own words and code; do not copy or
closely translate a paper's or another project's protected text, code, pseudocode, assets,
or distinctive implementation. AI output is subject to the same provenance and license
checks. Existing third-party components retain their own licenses: the release currently
includes the Apache-2.0 Kotlin standard library. Do not infer from its existing inclusion
that it or any new dependency is project-owned, or that an unresolved compatibility
question has been approved; flag any issue to the owner. Test-only and debug-only tools
must likewise be checked according to what is actually distributed in each artifact.

## Build and verification

Use the wrapper, never a system Gradle. The canonical gate for a finished change is:

```sh
./tools/verify.sh
```

It resolves the local JDK 17 installation and runs lint, JVM tests, JaCoCo verification,
debug/release builds, androidTest compilation and the device harness's host tests. It does
not run device tests. Run it once per finished change, before handing it over or committing,
not after every intermediate fix: while iterating, run only the test classes the edit affects
(`testDebugUnitTest --tests '<Class>'`). Do not substitute a bare Gradle task for this final
gate, and do not bypass git hooks (the pre-commit hook runs the full JVM suite).

For targeted runs before the final gate, set JDK 17 explicitly on this machine:

```sh
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  ./gradlew <task> --console=plain
```

The expected results (test counts, lint baseline, coverage, APK size, release classpath) are
listed in `docs/TESTING.md` under "Expected results".

Treat a baseline deviation as something to investigate, not something to normalize.
Never lower a coverage ratchet, weaken lint, or expand the lint baseline merely to make
the gate green.

### Test traps

- JVM tests run with `app/` as their working directory.
- Lint analyzes test and androidTest sources too, with warnings as errors.
- Start fake clocks above `0L`; `DoubleTapDetector` uses zero as its sentinel.
- Robolectric qualifiers must be ordered like `en-night-xxhdpi`.
- `SettingsActivity` starts the real `UpdateChecker` network thread in Robolectric;
  failures are swallowed and a timeout can add about five seconds. Override
  `updateCheck()` in a test subclass (see `UpdateFlowTest`) when a test needs control.
- `windowsOnAllDisplays` is unreliable/unavailable under Robolectric.
- A local release APK is unsigned unless all release-signing environment variables are
  supplied; install debug for ordinary device testing.

### Golden files

Do not re-record a golden to hide a regression. Update snapshots only when the user has
explicitly requested the corresponding visible UI/text change, and review the snapshot
diff as product output.

## Manual device testing

Automated tests do not meaningfully exercise the accessibility connection, real key
events, two-display routing, the switcher UI, the root helper, or most overlays. Use the
risk tiers and numbered procedures in `docs/MANUAL-TESTING.md`.

In particular, changes to `SwitcherService`, `SwitcherOverlay`,
`AccessibilityAppSource`, controller focus, D-pad/helper code, key-event handling,
display targeting, the manifest/accessibility config, or the Android/Kotlin/Gradle
toolchain require a physical AYN Thor pass. Scale device testing to the highest tier of
any touched file. Documentation and test-only changes do not need a device pass.

Before device work, re-check the connected device with `adb devices`; do not assume a
stable serial or display ID. Avoid unnecessary reinstalls during a game because service
restart recreates the virtual pad and the game may need to be paused/resumed.

## Release safety

A release requires both an increased `versionCode` and a semantic `versionName`. The tag
must be exactly `v<versionName>` (for example `v1.3.0`). The release workflow enforces
this and `UpdateChecker` compares the release tag with installed `versionName`.

Every place the app shows its version (the "Version" row in the settings, the welcome sheet
title) must show the exact installed `versionName`, read from the package at runtime. Never
hard-code a version number in a string resource.

Never commit a keystore, certificate, password, token, or signing environment value.
Do not print secret values while diagnosing release builds. Local unsigned releases are
expected; CI signs from environment-backed GitHub secrets. Do not tag, publish, alter
repository visibility, or change secrets unless explicitly requested.

Before an explicitly requested release: run the full gate, ensure CI is green, complete
the S4 device procedure, verify the tag/version pair, and verify the published APK's
certificate and in-place upgrade behavior as documented.

## Definition of done

For a code/configuration change:

1. The requested behavior is implemented with existing invariants preserved.
2. Focused tests cover the change where practical.
3. Existing goldens and baselines were not weakened to mask a regression.
4. `./tools/verify.sh` passes.
5. The applicable manual-test tier is reported and, when device access is available,
   completed.
6. The final handoff names changed files, verification performed, and any unrun physical
   device checks or residual risk.
