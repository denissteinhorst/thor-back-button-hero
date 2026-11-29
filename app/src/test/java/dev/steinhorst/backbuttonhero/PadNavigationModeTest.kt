// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero

import dev.steinhorst.backbuttonhero.pad.PadNavigationMode
import org.junit.Assert.assertEquals
import org.junit.Test

class PadNavigationModeTest {
    @Test
    fun `wire values match the native helper protocol`() {
        assertEquals(0, PadNavigationMode.OFF.wireValue)
        assertEquals(1, PadNavigationMode.CAPTURE.wireValue)
        assertEquals(2, PadNavigationMode.TOP.wireValue)
        assertEquals(3, PadNavigationMode.PASSTHROUGH.wireValue)
    }
}
