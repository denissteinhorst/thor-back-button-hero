// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.actions

import dev.steinhorst.backbuttonhero.pad.PadButton
import dev.steinhorst.backbuttonhero.prefs.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionGroupsTest {
    @Test
    fun `groups fold only known single actions and never overlap`() {
        val all = ActionGroups.Group.values().flatMap { g -> g.options.map { it.action } }
        assertEquals(all.size, all.toSet().size)
        assertTrue(Prefs.KNOWN_ACTIONS.containsAll(all))
        assertEquals(all.toSet(), ActionGroups.GROUPED)
    }

    @Test
    fun `an app switcher binding keeps its own stored action`() {
        assertEquals(ActionGroups.Group.APP_SWITCHER, ActionGroups.groupOf(Prefs.SHOULDER_RECENTS))
        assertEquals(ActionGroups.Group.APP_SWITCHER, ActionGroups.groupOf(Prefs.SHOULDER_SWITCHER))
        assertEquals(ActionGroups.Group.VOLUME, ActionGroups.groupOfEntry("@group_volume"))
        assertNull(ActionGroups.groupOf(Prefs.SHOULDER_HOME))
        assertNull(ActionGroups.groupOfEntry("@volume_up"))
    }

    @Test
    fun `press button offers every pad button in the pad's order, each stored as its own action`() {
        val group = ActionGroups.Group.PRESS_BUTTON
        assertEquals("@group_press_button", group.entry)
        assertEquals(PadButton.entries.map { it.action }, group.options.map { it.action })
        assertEquals(PadButton.entries.map { it.labelRes }, group.options.map { it.labelRes })
        assertEquals(Prefs.PAD_ACTIONS, group.options.map { it.action }.toSet())
        Prefs.PAD_ACTIONS.forEach { assertEquals(group, ActionGroups.groupOf(it)) }
    }

    @Test
    fun `entries are never a storable action`() {
        assertTrue(ActionGroups.Group.values().none { it.entry in Prefs.KNOWN_ACTIONS || Prefs.isShoulderApp(it.entry) })
    }
}
