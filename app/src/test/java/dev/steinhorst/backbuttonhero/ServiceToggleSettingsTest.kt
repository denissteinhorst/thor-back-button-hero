// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero

import android.os.Looper
import dev.steinhorst.backbuttonhero.pad.DpadOverlay
import dev.steinhorst.backbuttonhero.pad.PadHelper
import dev.steinhorst.backbuttonhero.prefs.Prefs
import dev.steinhorst.backbuttonhero.prefs.SettingsChangeAction
import dev.steinhorst.backbuttonhero.prefs.SettingsChangePlan
import dev.steinhorst.backbuttonhero.settings.SettingsSection
import dev.steinhorst.backbuttonhero.support.useEarlierDefaults
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
class ServiceToggleSettingsTest {
    @org.junit.Before
    fun earlierDefaults() {
        Prefs(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()).useEarlierDefaults()
    }

    private fun withSuspendedService(check: (SwitcherService, Prefs, PadHelper) -> Unit) {
        val service = Robolectric.buildService(SwitcherService::class.java).create().get()
        val helper = PadHelper(service, {}, {}, {})
        // Exercise service reactions without starting a real privileged input connection.
        ReflectionHelpers.setField(helper, "closed", true)
        helper.setSuspended(true)
        ReflectionHelpers.setField(service, "padHelper", helper)
        ReflectionHelpers.setField(service, "dpadOverlay", DpadOverlay(service, {}, {}))
        ReflectionHelpers.setField(service, "interceptionEnabled", false)
        val prefs = Prefs(service)
        val listener = ReflectionHelpers.getField<() -> Unit>(service, "prefsListener")
        prefs.registerListener(listener)
        try {
            check(service, prefs, helper)
        } finally {
            prefs.unregisterListener(listener)
            service.onDestroy()
        }
    }

    @Test
    fun `removing activation shortcut reactivates service and exits helper pass through`() = withSuspendedService { service, prefs, helper ->
        val before = prefs.snapshot()
        val plan = SettingsChangePlan.create(before, SettingsSection.SETTINGS, SettingsChangeAction.UNBIND)
        assertFalse(ReflectionHelpers.getField(service, "interceptionEnabled"))
        assertTrue(prefs.applySettings(before, plan.after))
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(ReflectionHelpers.getField(service, "interceptionEnabled"))
        assertFalse(ReflectionHelpers.getField(helper, "suspended"))
        // Subsequent changed values must not toggle it back off.
        prefs.doubleTapMs = 500L
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(ReflectionHelpers.getField(service, "interceptionEnabled"))
    }

    @Test
    fun `an applied settings change preserves temporary deactivation when a shortcut remains assigned`() = withSuspendedService { service, prefs, helper ->
        prefs.toggleButtons = Prefs.TOGGLE_L1_R1
        val before = prefs.snapshot()
        assertTrue(prefs.applySettings(before, before.copy(allApps = true)))
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(ReflectionHelpers.getField(service, "interceptionEnabled"))
        assertTrue(ReflectionHelpers.getField(helper, "suspended"))
    }
}
