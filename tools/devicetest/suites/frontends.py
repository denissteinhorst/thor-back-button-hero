# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
# Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
"""A third-party frontend's full-screen bottom panel: NeoStation draws a Presentation there. It is
an owner-installed app; these checks start it and stop it again, and bring the launchers back to
the front. Cocoon has a swap of its own on X: its check proves that Hold presses it and leaves Cocoon's
tasks alone. Whether Cocoon opens its bottom activity at all depends on its own task history, so that
check skips when it does not.

IISU, also owner-installed, lays out both screens itself: its checks prove that Hold hands the swap to
IISU's own screen swap and that a swap IISU takes back is refused from then on. A test that toggles IISU's
swap toggles it back, so its home screen ends where it was."""

import re
import time

from dt import pad
from dt.device import Fail
from dt.pad import Seq
from dt.runner import Skip, test

from .common import IISU, NEO, end_frontend_panel, frontend_panel, helper_settled, only_frontend
from .windows import (FALLBACK_RECENTS, GALLERY, SETTINGS, _clean, _dpad, _fallback_closed,
                      _fallback_left_to, _focused_card, _focused_window, _home_tasks, _other_homes, _press, _recents_block,
                      _select_card)

KEY = "face_y"
HIDDEN, SHOWN = "0x8", "0x0"


def _launchers(d):
    d.keyevent("KEYCODE_HOME", d.top)
    d.sh(f"am start --display {d.bottom} -a android.intent.action.MAIN -c android.intent.category.SECONDARY_HOME")
    time.sleep(1.0)


_panel = frontend_panel


def _expect_panel(d, state, timeout, what):
    d.eventually(lambda: _panel(d) == state, timeout, f"{what}: the panel's visibility is {_panel(d)}, expected {state}")


def _start_neo(d):
    only_frontend(d, NEO)
    d.stop_app(NEO)
    d.sh(f"monkey -p {NEO} -c android.intent.category.LAUNCHER 1")
    d.eventually(lambda: d.resumed().get(d.top, "").startswith(NEO + "/"), 10, "NeoStation did not open on top")
    _expect_panel(d, SHOWN, 10, "NeoStation started")


def _hide_by_home(d):
    d.bind(KEY, "@home", display="bottom")
    # After a service restart, a pad change or a fresh start of the frontend the helper may still swap the
    # pad, and a press made meanwhile is lost.
    helper_settled(d)
    d.press(Seq().combo(d.face("y")))
    d.eventually(lambda: d.resumed().get(d.bottom, "").startswith("com.android.launcher3"), 6,
                 f"Home did not open on the bottom screen: {d.resumed().get(d.bottom)}")
    _expect_panel(d, HIDDEN, 6, "Home on the bottom screen")


def _open_switcher(d):
    d.bind(KEY, "@switcher")
    helper_settled(d)
    d.press(Seq().combo(d.face("y")))
    d.eventually(lambda: d.own_windows(d.bottom), 4, "the switcher did not open")
    time.sleep(0.8)


def _end_neo(d, last=False):
    if d.own_windows(d.bottom):
        d.press(Seq().tap(pad.BACK))
    _launchers(d)
    d.stop_app(NEO)
    # The force-stop leaves the panel while NeoStation's accessibility service is enabled; later areas'
    # bottom switchers would list it. Only the area's last test ends it: every kill lengthens Android's
    # restart back-off of that service, and the next test's force-stop restarts NeoStation anyway.
    if last:
        end_frontend_panel(d)


@test("frontends", "A bottom panel hides for a bottom launch and comes back from its own switcher card")
def panel_card(d):
    try:
        _start_neo(d)
        _hide_by_home(d)
        if not d.resumed().get(d.top, "").startswith(NEO + "/"):
            raise Fail(f"the frontend left the top screen: {d.resumed().get(d.top)}")
        _open_switcher(d)
        if _panel(d) != HIDDEN:
            raise Fail("opening the switcher showed the panel again")
        d.press(Seq().tap(d.confirm_key()))
        _expect_panel(d, SHOWN, 6, "confirming the panel card")
        d.eventually(lambda: not d.own_windows(d.bottom), 3, "the switcher stayed open")
        if not d.resumed().get(d.top, "").startswith(NEO + "/"):
            raise Fail(f"restoring the panel moved the frontend: {d.resumed().get(d.top)}")
    finally:
        _end_neo(d)


@test("frontends", "Cancelling the switcher never hides a visible panel")
def panel_cancel(d):
    try:
        _start_neo(d)
        _open_switcher(d)
        d.press(Seq().tap(pad.BACK))
        d.eventually(lambda: not d.own_windows(d.bottom), 3, "Back left the switcher open")
        _expect_panel(d, SHOWN, 3, "cancelling the switcher")
    finally:
        _end_neo(d)


@test("frontends", "A hidden panel comes back when the service restarts or its root host dies")
def panel_restored(d):
    try:
        _start_neo(d)
        _hide_by_home(d)
        d.restart_service()
        _expect_panel(d, SHOWN, 8, "service restart")
        _hide_by_home(d)
        host = d.root("ps -A -o PID,ARGS | grep PanelWindowHost | grep -v grep").split()
        if not host:
            raise Fail("no root panel host is running while a panel is hidden")
        d.root(f"kill -9 {host[0]}")
        _expect_panel(d, SHOWN, 8, "root panel host killed")
    finally:
        _end_neo(d)


@test("frontends", "Pause and standby keep a hidden panel hidden and its card still restores it")
def panel_pause_standby(d):
    try:
        _start_neo(d)
        _hide_by_home(d)
        d.put("toggle_buttons", "l1_r1")
        d.put("toggle_hold_ms", 300)
        pair = Seq().key(pad.L1, True).key(pad.R1, True).wait(600).key(pad.L1, False).key(pad.R1, False).wait(300)
        d.press(pair)
        time.sleep(2.0)
        if _panel(d) != HIDDEN:
            raise Fail(f"pausing changed the hidden panel: {_panel(d)}")
        d.press(pair)
        time.sleep(1.0)
        d.sh("input keyevent KEYCODE_SLEEP")
        d.eventually(lambda: not d.awake(), 5, "the device did not go to standby")
        d.keyevent("KEYCODE_WAKEUP")
        d.eventually(d.awake, 5, "the device did not wake up")
        d.sh("wm dismiss-keyguard")
        time.sleep(2.0)
        d.reconnect()
        if _panel(d) != HIDDEN:
            raise Fail(f"standby changed the hidden panel: {_panel(d)}")
        _open_switcher(d)
        d.press(Seq().tap(d.confirm_key()))
        _expect_panel(d, SHOWN, 6, "confirming the panel card after pause and standby")
    finally:
        _end_neo(d)


IISU_MAIN = IISU + "/.launcher.MainActivity"
IISU_SETTINGS = f"/data/data/{IISU}/files/datastore/launcher_settings.preferences_pb"


def _iisu_location(d):
    """Which screen IISU's home is on, from its own settings; its screen swap flips it."""
    return d.root(f"tr -cs 'A-Za-z_' '\\n' < {IISU_SETTINGS} | grep -x -A1 dual_display_home_location | tail -1").strip()


def _iisu_tasks(d):
    return sorted(set(re.findall(rf"#(\d+) type=standard A=\d+:{re.escape(IISU)}", d.sh("dumpsys activity activities"))))


def _start_iisu(d):
    """A cold start, alone: IISU lays out both screens itself only when it starts."""
    if not d.sh(f"pm path {IISU}"):
        raise Skip("IISU is not installed")
    only_frontend(d, IISU)
    if not all(d.resumed().get(i, "").startswith(IISU + "/") for i in (d.top, d.bottom)):
        d.stop_app(IISU)
        d.sh(f"am start -n {IISU_MAIN}")
    d.eventually(lambda: all(d.resumed().get(i, "").startswith(IISU + "/") for i in (d.top, d.bottom)), 12,
                 f"IISU did not fill both screens: {d.resumed()}")
    time.sleep(1.0)


def _end_iisu(d):
    _launchers(d)
    d.stop_app(IISU)


def _hold(d):
    d.bind("back_hold", "@swap_apps")
    d.put("hold_ms", 600)
    helper_settled(d)
    d.press(Seq().key(pad.BACK, True).wait(900).key(pad.BACK, False))


@test("frontends", "Hold in IISU presses IISU's own screen swap instead of moving its tasks")
def iisu_swap(d):
    _start_iisu(d)
    try:
        before, tasks = _iisu_location(d), _iisu_tasks(d)
        for turn in (1, 2):
            _hold(d)
            d.eventually(lambda: (_iisu_location(d) != before) == (turn == 1), 6,
                         f"hold {turn}: IISU's home location is {_iisu_location(d)!r}, was {before!r}")
            if _iisu_tasks(d) != tasks:
                raise Fail(f"hold {turn}: IISU's tasks changed from {tasks} to {_iisu_tasks(d)}")
    finally:
        _end_iisu(d)


def _iisu_set_location(d, wanted):
    """Flips IISU's home location with its own screen swap (Hold while IISU fills both screens)."""
    if _iisu_location(d) == wanted:
        return
    _start_iisu(d)
    _hold(d)
    d.eventually(lambda: _iisu_location(d) == wanted, 6, f"IISU's home location stayed {_iisu_location(d)!r}")


@test("frontends", "A swap IISU takes back is refused with a notice instead of being repeated")
def iisu_take_back(d):
    _start_iisu(d)
    before = _iisu_location(d)
    try:
        # Only with its home on the primary screen does IISU rebuild its layout when its top screen moves away;
        # with ThorExternal it accepts the swap.
        _iisu_set_location(d, "PrimaryHome")
        # With a stock app over IISU's bottom screen nothing is delegated, so the tasks really move.
        d.start_app("com.android.settings/.Settings", d.bottom)
        d.eventually(lambda: d.resumed().get(d.bottom, "").startswith("com.android.settings"), 6,
                     f"Settings did not open on the bottom screen: {d.resumed()}")
        d.wait_toasts_gone()
        _hold(d)
        d.expect_toast(d.text("panel_swap_unavailable"), timeout=6)
        if not d.resumed().get(d.top, "").startswith(IISU + "/"):
            raise Fail(f"IISU did not keep its top screen: {d.resumed()}")
    finally:
        d.stop_app("com.android.settings")
        _iisu_set_location(d, before)
        _end_iisu(d)


ESDE, COMPANION, COCOON = "org.es_de.frontend", "com.esde.companion", "rip.moth.cocoonshell"


def _fronts(d, top, bottom, what, timeout=8):
    d.eventually(lambda: d.resumed().get(d.top, "").startswith(top + "/") and d.resumed().get(d.bottom, "").startswith(bottom + "/"),
                 timeout, f"{what}: expected {top} on top and {bottom} below, saw {d.resumed()}")


def _hold_twice(d, top, bottom):
    """Hold trades the two screens and Hold again trades them back, without a refusal notice."""
    for turn, (up, down) in enumerate(((bottom, top), (top, bottom)), 1):
        d.wait_toasts_gone()
        _hold(d)
        _fronts(d, up, down, f"hold {turn}")
        time.sleep(2.0)  # past the take-back check
        if d.text("panel_swap_unavailable") in d.notices():
            raise Fail(f"hold {turn}: the swap was reported as taken back")


@test("frontends", "Hold swaps ES-DE with its Companion and back")
def esde_swap(d):
    for pkg in (ESDE, COMPANION):
        if not d.sh(f"pm path {pkg}"):
            raise Skip(f"{pkg} is not installed")
    only_frontend(d, ESDE)
    for pkg in (ESDE, COMPANION):
        d.stop_app(pkg)
    try:
        d.sh(f"monkey -p {ESDE} -c android.intent.category.LAUNCHER 1")
        d.eventually(lambda: d.resumed().get(d.top, "").startswith(ESDE + "/"), 12, f"ES-DE did not open on top: {d.resumed()}")
        # ES-DE leaves the bottom screen alone; the owner opens Companion there.
        d.sh(f"am start --display {d.bottom} -n {COMPANION}/.ui.MainActivity")
        _fronts(d, ESDE, COMPANION, "ES-DE with Companion", 10)
        _hold_twice(d, ESDE, COMPANION)
    finally:
        _launchers(d)
        for pkg in (COMPANION, ESDE):
            d.stop_app(pkg)


COCOON_SETTINGS = f"/data/data/{COCOON}/shared_prefs/cocoon_settings.xml"


def _cocoon_swapped(d):
    """Cocoon's own layout setting, which its X swap toggles."""
    return d.root(f"grep -o 'swap_screens\" value=\"[a-z]*' {COCOON_SETTINGS}").strip()


def _cocoon_tasks(d):
    return sorted(set(re.findall(rf"#(\d+) type=standard A=\d+:{re.escape(COCOON)}", d.sh("dumpsys activity activities"))))


@test("frontends", "Hold in Cocoon presses Cocoon's own screen swap instead of moving its tasks")
def cocoon_swap(d):
    if not d.sh(f"pm path {COCOON}"):
        raise Skip("Cocoon is not installed")
    only_frontend(d, COCOON)
    d.stop_app(COCOON)
    try:
        d.sh(f"monkey -p {COCOON} -c android.intent.category.LAUNCHER 1")
        try:
            _fronts(d, COCOON, COCOON, "Cocoon", 12)
        except Fail as e:
            # Whether Cocoon opens its bottom activity depends on its own history (see the module doc).
            raise Skip(f"Cocoon did not open both screens: {e}")
        time.sleep(2.0)
        before, tasks = _cocoon_swapped(d), _cocoon_tasks(d)
        for turn in (1, 2):
            d.wait_toasts_gone()
            _hold(d)
            d.eventually(lambda: (_cocoon_swapped(d) != before) == (turn == 1), 6,
                         f"hold {turn}: Cocoon's swap setting is {_cocoon_swapped(d)!r}, was {before!r}")
            if _cocoon_tasks(d) != tasks:
                raise Fail(f"hold {turn}: Cocoon's tasks changed from {tasks} to {_cocoon_tasks(d)}")
            if d.text("panel_swap_unavailable") in d.notices():
                raise Fail(f"hold {turn}: the swap was refused")
    finally:
        _launchers(d)
        d.stop_app(COCOON)


@test("frontends", "With every other home app, the D-pad moves through top Recents, Back returns to the app, confirm opens one and repeated opening never freezes")
def recents_other_home(d):
    """Another home app (a frontend such as IISU, ES-DE, NeoStation, Cocoon or AYN's Odin launcher) makes Quickstep
    show Overview in its fallback RecentsActivity, which the controller session must recognise and focus. Back there
    would go Home; the session brings back the app instead, as with Quickstep as home. Every installed home app is
    checked, one at a time, and the failures are reported together. It runs after the windows area, whose Switch to
    last app tests read the per-screen app history the frontends enter, and after the IISU checks, which a just
    force-stopped IISU can fail. The home and recents tasks the switches create are removed afterwards."""
    homes = _other_homes(d)
    if not homes:
        raise Skip("no home app other than Quickstep is installed")
    original = d.home_activity()
    before = _home_tasks(d)
    failures = []
    try:
        for home in homes:
            try:
                _recents_with_home(d, home, original)
                d.log(f"    {home}: ok")
            except Fail as e:
                failures.append(f"{home}: {e}")
                d.log(f"    {home}: {e}")
    finally:
        d.sh(f"cmd package set-home-activity {original}")
        d.keyevent("KEYCODE_HOME", d.top)
        _clean(d)
        # Each home app leaves a home task (and Quickstep its fallback Recents task) in Recents; later runs' Switch
        # to last app and Launch app checks fail over them. Only tasks this test created go.
        for task in _home_tasks(d) - before:
            d.sh(f"am stack remove {task}")
    if failures:
        raise Fail("; ".join(failures))


def _recents_with_home(d, home, original):
    _clean(d)
    try:
        d.sh(f"cmd package set-home-activity {home}")
        if d.home_activity() != home:
            raise Fail(f"the home app did not change: {d.home_activity()}")
        # The new home comes up first, as on a device in use; an app started while it is still starting can lose
        # the screen to it.
        d.keyevent("KEYCODE_HOME", d.top)
        time.sleep(1.5)
        d.start_app(GALLERY, d.top)
        time.sleep(0.8)
        d.start_app(SETTINGS, d.top)
        d.focus(d.top)
        d.bind(KEY, "@recents")
        _press(d)
        d.eventually(lambda: "mHasWindowFocus=true" in _recents_block(d) and FALLBACK_RECENTS in d.resumed().get(d.top, ""), 6,
                     f"the fallback Recents did not take the focus: {d.resumed().get(d.top)}")
        _select_card(d, 0)
        _dpad(d, "left")
        d.eventually(lambda: _focused_card(d) == 1, 3, f"Left did not move to the previous card: {_focused_card(d)}")
        d.press(Seq().tap(pad.BACK))
        # The app comes back in front of Overview with the input focus (a task merely moved to the front would stay
        # below the Recents task while the dump still lists the app as resumed).
        d.eventually(lambda: _fallback_closed(d, "com.android.settings"), 6,
                     f"Back left the fallback Recents in front: {_focused_window(d, d.top)}")
        d.eventually(lambda: not d.own_windows(d.top), 5, f"Back left the Recents session open: {d.own_windows(d.top)}")

        _press(d)
        d.eventually(lambda: FALLBACK_RECENTS in d.resumed().get(d.top, ""), 6, "the fallback Recents did not reopen")
        _select_card(d, 1)
        d.press(Seq().tap(d.confirm_key()))
        d.eventually(lambda: _fallback_closed(d, "com.android.gallery3d"), 6,
                     f"confirm did not open Gallery from the fallback Recents: {_focused_window(d, d.top)}")
        if d.route() != d.top:
            raise Fail(f"the controller left the top screen: {d.route()}")

        # Opening and closing again and again: from the second time on, a card launch from the fallback Recents
        # after the focus handoff left no window focused (frozen touch and buttons), so nothing may be launched
        # from them, and a user's tap on that card is rescued.
        for turn in range(3):
            _press(d)
            d.eventually(lambda: "mHasWindowFocus=true" in _recents_block(d), 6, f"open {turn + 2}: the fallback Recents took no focus")
            d.press(Seq().tap(d.cancel_key() if turn % 2 else pad.BACK))
            _fallback_left_to(d, "com.android.gallery3d", f"close {turn + 2}")
            d.eventually(lambda: not d.own_windows(d.top), 5, f"close {turn + 2} left the Recents session open")
        for turn in range(2):
            _press(d)
            d.eventually(lambda: "mHasWindowFocus=true" in _recents_block(d), 6, f"open for tap {turn + 1}: no focus")
            # The card of the app Overview was opened over sits in the centre of the top screen; the tap comes once the
            # session has settled its card focus, as a finger would.
            time.sleep(1.0)
            d.sh(f"input -d {d.top} tap 960 450")
            _fallback_left_to(d, "com.android.gallery3d", f"tap {turn + 1} on the centred card")
    finally:
        # The original home comes back before the next home app's _clean: a frontend that is still home restarts
        # (with NeoStation's bottom panel) as soon as it is stopped. Stopping it is _clean's: NeoStation's
        # accessibility service needs its careful stop.
        d.sh(f"cmd package set-home-activity {original}")
        d.keyevent("KEYCODE_HOME", d.top)


@test("frontends", "Hold-to-swap is refused while the frontend owns a bottom panel, shown or hidden")
def panel_blocks_swap(d):
    try:
        _start_neo(d)
        d.bind("back_hold", "@swap_apps")
        d.put("hold_ms", 600)
        hold = Seq().key(pad.BACK, True).wait(900).key(pad.BACK, False)
        for state in ("shown", "hidden"):
            if state == "hidden":
                _hide_by_home(d)
            tasks = d.sh(f"dumpsys activity recents | grep -c 'A=[0-9]*:{NEO}'").strip()
            d.wait_toasts_gone()
            d.press(hold)
            try:
                d.expect_toast(d.text("panel_swap_unavailable"), timeout=5)
            except Fail as e:
                raise Fail(f"panel {state}: {e}")
            if not d.resumed().get(d.top, "").startswith(NEO + "/"):
                raise Fail(f"panel {state}: the frontend moved: {d.resumed()}")
            if d.sh(f"dumpsys activity recents | grep -c 'A=[0-9]*:{NEO}'").strip() != tasks:
                raise Fail(f"panel {state}: the frontend's tasks changed")
    finally:
        # The last test of the area (see _end_neo).
        _end_neo(d, last=True)
