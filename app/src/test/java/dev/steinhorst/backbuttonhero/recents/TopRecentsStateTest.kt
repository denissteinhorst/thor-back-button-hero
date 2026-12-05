// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.recents

import dev.steinhorst.backbuttonhero.SwitcherService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TopRecentsStateTest {
    @Test
    fun `overview and real task geometry are parsed from launcher dump`() {
        val state = TopRecentsState.parse(
            """
            com.android.quickstep.views.TaskView{abc VFE...C.. 402,55-1518,831}
            mState:Overview
            """.trimIndent(),
        )

        assertTrue(state.overview)
        assertEquals(TopRecentsState.CardBounds(402, 55, 1518, 831), state.cardBounds)
        assertEquals(776, state.cardBounds?.height)
    }

    @Test
    fun `offscreen horizontal task coordinates remain valid because only vertical bounds are used`() {
        val state = TopRecentsState.parse(
            "com.android.quickstep.views.TaskView{abc VFE...C.. -751,55-365,831}\nmState:Overview",
        )

        assertEquals(TopRecentsState.CardBounds(-751, 55, 365, 831), state.cardBounds)
    }

    @Test
    fun `normal launcher state is not overview even if pooled task views remain`() {
        val state = TopRecentsState.parse("TaskView{abc 402,55-1518,831}\nmState:Normal")

        assertFalse(state.overview)
    }

    @Test
    fun `missing malformed and degenerate geometry never creates a fallback target`() {
        assertNull(TopRecentsState.parse(null).cardBounds)
        assertNull(TopRecentsState.parse("mState:Overview").cardBounds)
        assertNull(TopRecentsState.parse("TaskView{abc 10,50-20,50}\nmState:Overview").cardBounds)
    }
    @Test
    fun `focused card is distinguished from action focus`() {
        assertTrue(TopRecentsState.parse("TaskView{abc VFE...C.. .F...... 402,55-1518,831}").cardFocused)
        assertFalse(TopRecentsState.parse("TaskView{abc VFE...C.. ........ 402,55-1518,831}").cardFocused)
        assertFalse(TopRecentsState.parse("Button{abc VFED..C.. .F...... 578,0-858,111}").cardFocused)
    }

    @Test
    fun `secondary drawer focus and stopped cached Overview never count as live top Recents`() {
        val dump = """
            ACTIVITY com.android.launcher3/.secondarydisplay.SecondaryDisplayLauncher
              mResumed=true mStopped=false
              TaskView{bottom VFE...C.. .F...... 10,55-20,831}
            ACTIVITY com.android.launcher3/.uioverrides.QuickstepLauncher
              mResumed=false mStopped=true
              TaskView{top VFE...C.. ........ 402,55-1518,831}
              mState:Overview
        """.trimIndent()
        val state = TopRecentsState.parse(dump)
        assertFalse(state.overview)
        assertFalse(state.cardFocused)
        assertEquals(TopRecentsState.CardBounds(402, 55, 1518, 831), state.cardBounds)
        assertTrue(TopRecentsState.parse(dump.replace("mStopped=true", "mStopped=false")).overview)
    }

    @Test
    fun `compact pservice records do not confuse action focus with a card on the same output line`() {
        val state = TopRecentsState.parse("mState:Overview|mResumed=true mStopped=false|" +
            "TaskView{top VFE...C.. ........ 402,55-1518,831}|" +
            "Button{action VFED..C.. .F...... app:id/action_screenshot aid=42}|")
        assertTrue(state.overview)
        assertFalse(state.cardFocused)
        assertTrue(state.actionsFocused)
        // pservice mangles commands of 256 characters and more (docs/DEVICE-TEST-SUITE.md); 259 returned nothing.
        assertTrue(SwitcherService.QUICKSTEP_STATE_COMMAND.length < 256)
    }

    @Test
    fun `cached focused card cannot make an unfocused animation window ready on reopening`() {
        val cache = "mState:Overview|mResumed=false mStopped=false|mHasWindowFocus=false|" +
            "TaskView{pooled VFE...C.. .F...... 402,55-1518,831}|"
        assertTrue(TopRecentsState.parse(cache).cardFocused)
        assertTrue(TopRecentsState.parse(cache).overview)
        assertFalse(TopRecentsState.parse(cache).windowFocused)
        assertFalse(TopRecentsState.parse(cache.replace("mResumed=false", "mResumed=true")).windowFocused)
        assertTrue(TopRecentsState.parse(cache.replace("mResumed=false", "mResumed=true")
            .replace("mHasWindowFocus=false", "mHasWindowFocus=true")).windowFocused)
    }

    /** Another home app (iiSU): Overview is Quickstep's fallback RecentsActivity; QuickstepLauncher stays stopped
     *  with its pooled cards. Shape as dumped on the Thor, in the compact pservice records. */
    private fun fallbackDump(resumed: Boolean, stopped: Boolean, focus: Boolean, card: String = "........") =
        "ACTIVITY com.android.launcher3/.uioverrides.QuickstepLauncher 379bb82 pid=15164|" +
            "mResumed=false mStopped=true mFinished=false|mHasWindowFocus=false|" +
            "com.android.quickstep.views.TaskView{598a141 VFE...C.. .F...... 8473,55-9589,831 aid=1}|mState:Normal|" +
            "ACTIVITY com.android.launcher3/com.android.quickstep.RecentsActivity 96c7fcf pid=15164|" +
            "mResumed=$resumed mStopped=$stopped mFinished=false|mHasWindowFocus=$focus|" +
            "com.android.quickstep.views.TaskView{fd7ff81 VFE...C.. $card 402,55-1518,831}|"

    @Test
    fun `the fallback Recents of another home app is live Overview while started`() {
        val opening = TopRecentsState.parse(fallbackDump(resumed = false, stopped = false, focus = false))
        assertTrue(opening.overview)
        assertTrue(opening.fallback)
        assertFalse("the app below still holds focus until the handoff", opening.windowFocused)
        assertFalse("the stopped launcher's pooled focus does not count", opening.cardFocused)
        assertEquals(TopRecentsState.CardBounds(402, 55, 1518, 831), opening.cardBounds)

        val focused = TopRecentsState.parse(fallbackDump(resumed = true, stopped = false, focus = true, card = ".F......"))
        assertTrue(focused.overview)
        assertTrue(focused.windowFocused)
        assertTrue(focused.cardFocused)
    }

    @Test
    fun `a stopped fallback Recents is closed and never outranks a live launcher Overview`() {
        val closed = TopRecentsState.parse(fallbackDump(resumed = false, stopped = true, focus = false))
        assertFalse(closed.overview)
        assertFalse(closed.fallback)

        val launcherLive = fallbackDump(resumed = false, stopped = true, focus = false)
            .replace("mResumed=false mStopped=true mFinished=false|mHasWindowFocus=false|com.android.quickstep.views.TaskView{598a141",
                "mResumed=true mStopped=false mFinished=false|mHasWindowFocus=true|com.android.quickstep.views.TaskView{598a141")
            .replace("mState:Normal", "mState:Overview")
        val state = TopRecentsState.parse(launcherLive)
        assertTrue(state.overview)
        assertFalse(state.fallback)
        assertEquals(TopRecentsState.CardBounds(8473, 55, 9589, 831), state.cardBounds)
    }

    @Test
    fun `the state query keeps the activity headers that tell launcher and fallback Recents apart`() {
        assertTrue(SwitcherService.QUICKSTEP_STATE_COMMAND.contains("/ACTIVITY |"))
        assertTrue(SwitcherService.QUICKSTEP_STATE_COMMAND.contains("sActivity "))
        assertTrue(SwitcherService.QUICKSTEP_STATE_COMMAND.contains("pLauncher "))
    }

}
