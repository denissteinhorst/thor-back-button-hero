// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero

import androidx.test.core.app.ApplicationProvider
import dev.steinhorst.backbuttonhero.prefs.Prefs
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SmokeTest {
    @Test
    fun `Prefs can be constructed against a Robolectric application context`() {
        val prefs = Prefs(ApplicationProvider.getApplicationContext())
        assertNotNull(prefs)
    }
}
