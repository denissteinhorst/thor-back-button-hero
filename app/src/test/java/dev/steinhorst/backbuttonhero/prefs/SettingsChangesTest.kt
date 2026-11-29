// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.prefs

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import dev.steinhorst.backbuttonhero.input.AndroidButton
import dev.steinhorst.backbuttonhero.input.BackGestureButton
import dev.steinhorst.backbuttonhero.input.DpadDirection
import dev.steinhorst.backbuttonhero.input.FaceButton
import dev.steinhorst.backbuttonhero.input.ShoulderButton
import dev.steinhorst.backbuttonhero.input.StickButton
import dev.steinhorst.backbuttonhero.input.StickClickButton
import dev.steinhorst.backbuttonhero.settings.SettingsSection
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SettingsChangesTest {
    private val prefs = Prefs(ApplicationProvider.getApplicationContext())

    private fun customized(): SettingsState = SettingsState().let { factory ->
        factory.copy(
            doubleMs = 550, tapHoldMs = 1700, holdMs = 1900,
            allApps = true, controller = false, homeAsBack = true, toggleButtons = Prefs.TOGGLE_L1_R1, toggleMs = 1300,
            bindings = factory.bindings.mapValues { (_, value) -> value.copy(
                action = "com.example.game", display = Prefs.DISPLAY_TOP,
                targetOverride = Prefs.DISPLAY_BOTTOM, focusTarget = Prefs.DISPLAY_BOTTOM,
                indicator = false, duration = 900, position = Prefs.FOCUS_POS_TOP_LEFT,
            ) },
        )
    }

    @Test
    fun `factory state agrees with fresh installs and can be written back`() {
        assertEquals(SettingsState(), prefs.snapshot())
        assertTrue(prefs.applySettings(prefs.snapshot(), customized()))
        assertTrue(prefs.applySettings(prefs.snapshot(), SettingsState()))
        assertEquals(SettingsState(), prefs.snapshot())
    }

    @Test
    fun `all page presets change only their own values and restore every auxiliary field`() {
        val before = customized()
        val factory = SettingsState()
        SettingsSection.entries.forEach { section ->
            val plan = SettingsChangePlan.create(before, section, SettingsChangeAction.PRESET)
            val after = plan.after
            when (section) {
                SettingsSection.BASIC -> assertEquals(before.copy(
                    bindings = before.bindings.mapValues { (key, value) ->
                        if ((BackGestureButton.entries + AndroidButton.entries).any { it.prefKey == key }) factory.bindings.getValue(key) else value
                    },
                    doubleMs = factory.doubleMs, tapHoldMs = factory.tapHoldMs, holdMs = factory.holdMs,
                ), after)
                SettingsSection.FACE, SettingsSection.SHOULDERS, SettingsSection.DPAD, SettingsSection.STICKS -> {
                    val keys = when (section) {
                        SettingsSection.FACE -> FaceButton.entries.map { it.prefKey }
                        SettingsSection.SHOULDERS -> ShoulderButton.entries.map { it.prefKey }
                        SettingsSection.STICKS -> (StickButton.entries.map { it.prefKey } + StickClickButton.entries.map { it.prefKey })
                        else -> DpadDirection.entries.map { it.prefKey }
                    }
                    assertEquals(before.copy(bindings = before.bindings.mapValues { (key, value) ->
                        if (key in keys) factory.bindings.getValue(key) else value
                    }, stickTimings = if (section == SettingsSection.STICKS) factory.stickTimings else before.stickTimings), after)
                }
                SettingsSection.SETTINGS -> assertEquals(before.copy(
                    allApps = factory.allApps, controller = factory.controller, homeAsBack = factory.homeAsBack,
                    toggleButtons = factory.toggleButtons, toggleMs = factory.toggleMs,
                ), after)
                SettingsSection.OVERVIEW, SettingsSection.HELP, SettingsSection.EXCEPTIONS -> assertTrue(plan.isEmpty)
            }
            assertTrue(prefs.applySettings(prefs.snapshot(), before))
            assertTrue(prefs.applySettings(plan.before, after))
            assertEquals(after, prefs.snapshot())
        }
    }

    @Test
    fun `all page unbinds preserve timings targets and other pages`() {
        val before = customized()
        SettingsSection.entries.forEach { section ->
            val plan = SettingsChangePlan.create(before, section, SettingsChangeAction.UNBIND)
            val keys = when (section) {
                SettingsSection.FACE -> FaceButton.entries.map { it.prefKey }
                SettingsSection.SHOULDERS -> ShoulderButton.entries.map { it.prefKey }
                SettingsSection.DPAD -> DpadDirection.entries.map { it.prefKey }
                SettingsSection.STICKS -> (StickButton.entries.map { it.prefKey } + StickClickButton.entries.map { it.prefKey })
                else -> emptyList()
            }
            val expected = when (section) {
                SettingsSection.BASIC -> before.copy(bindings = before.bindings.mapValues { (key, value) ->
                    if ((BackGestureButton.entries + AndroidButton.entries).any { it.prefKey == key }) value.copy(action = "") else value
                })
                SettingsSection.SETTINGS -> before.copy(toggleButtons = Prefs.TOGGLE_NONE)
                else -> before.copy(bindings = before.bindings.mapValues { (key, value) ->
                    if (key in keys) value.copy(action = "") else value
                })
            }
            assertEquals(expected, plan.after)
            assertEquals(section == SettingsSection.SETTINGS, plan.removesToggle)
        }
    }

    @Test
    fun `whole app unbind removes the optional bindings without changing primary gestures`() {
        val before = customized()
        val plan = SettingsChangePlan.create(before, null, SettingsChangeAction.UNBIND)
        assertTrue(plan.removesToggle)
        // Outside dual mode the resting Home layer is not touched either.
        val primary = BackGestureButton.entries.map { it.prefKey } + Prefs.HOME_LAYER_BUTTONS.map { it.prefKey }
        assertEquals(before.copy(toggleButtons = Prefs.TOGGLE_NONE,
            bindings = before.bindings.mapValues { (key, value) -> if (key in primary) value else value.copy(action = "") }), plan.after)
        assertTrue(prefs.applySettings(prefs.snapshot(), before))
        assertTrue(prefs.applySettings(before, plan.after))
        assertEquals(plan.after, Prefs(ApplicationProvider.getApplicationContext()).snapshot())
    }

    @Test
    fun `whole app preset is atomic and does not disturb migration markers`() {
        val before = customized()
        prefs.applySettings(prefs.snapshot(), before)
        val observed = mutableListOf<SettingsState>()
        val listener = { observed.add(prefs.snapshot()); Unit }
        prefs.registerListener(listener)
        val plan = SettingsChangePlan.create(before, null, SettingsChangeAction.PRESET)
        assertEquals(SettingsState(), plan.after)
        assertTrue(prefs.applySettings(before, plan.after))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(observed.isNotEmpty())
        assertTrue(observed.all { it == plan.after })
        prefs.unregisterListener(listener)
        assertEquals(plan.after, Prefs(ApplicationProvider.getApplicationContext()).snapshot())
    }

    @Test
    fun `empty plans cause no writes and stale plans cannot overwrite new choices`() {
        val before = prefs.snapshot()
        var writes = 0
        val listener = { writes++; Unit }
        prefs.registerListener(listener)
        assertTrue(SettingsChangePlan.create(before, null, SettingsChangeAction.PRESET).isEmpty)
        assertTrue(prefs.applySettings(before, before))
        assertEquals(0, writes)
        prefs.setShoulderAction(BackGestureButton.SINGLE, Prefs.SHOULDER_BACK)
        assertFalse(prefs.applySettings(before, customized()))
        assertEquals(Prefs.SHOULDER_BACK, prefs.shoulderAction(BackGestureButton.SINGLE))
        prefs.unregisterListener(listener)
    }

    @Test
    fun `preset clears target overrides and preserves distinct screenshot and level defaults`() {
        val before = prefs.snapshot()
        prefs.setLevelTarget(ShoulderButton.L1, Prefs.TARGET_BOTH)
        val current = prefs.snapshot()
        val plan = SettingsChangePlan.create(current, SettingsSection.SHOULDERS, SettingsChangeAction.PRESET)
        assertFalse(plan.isEmpty)
        assertTrue(prefs.applySettings(current, plan.after))
        assertEquals(before, prefs.snapshot())
        prefs.setShoulderAction(ShoulderButton.L1, Prefs.SHOULDER_SCREENSHOT)
        assertEquals(Prefs.DISPLAY_TOP, prefs.levelTarget(ShoulderButton.L1))
        prefs.setShoulderAction(ShoulderButton.L1, Prefs.SHOULDER_VOLUME_UP)
        assertEquals(Prefs.TARGET_BOTH, prefs.levelTarget(ShoulderButton.L1))
    }
}
