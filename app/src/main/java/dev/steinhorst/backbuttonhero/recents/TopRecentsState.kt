// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.recents

/**
 * The small, stable subset read from AYN Launcher3's dump while system Overview is active. With Quickstep
 * as the home app Overview is a state of `QuickstepLauncher`; with another home app (a frontend such as
 * iiSU) Quickstep shows it in its separate `RecentsActivity` instead, which has no launcher state and is
 * live while started. [fallback] says which of the two this snapshot describes.
 */
data class TopRecentsState(
    val overview: Boolean,
    val cardBounds: CardBounds?,
    val cardFocused: Boolean = false,
    val actionsFocused: Boolean = false,
    val windowFocused: Boolean = false,
    val fallback: Boolean = false,
) {
    data class CardBounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val height get() = bottom - top
    }

    companion object {
        const val LAUNCHER_ACTIVITY = ".uioverrides.QuickstepLauncher"
        const val FALLBACK_ACTIVITY = "com.android.quickstep.RecentsActivity"
        private val taskBounds = Regex("TaskView\\{.*? (-?\\d+),(\\d+)-(-?\\d+),(\\d+)")

        fun parse(dump: String?): TopRecentsState {
            if (dump == null) return TopRecentsState(overview = false, cardBounds = null)
            // Without activity headers the records are Quickstep's own (older compact answers).
            if (!dump.contains("ACTIVITY ")) return read(dump, fallback = false)
            // AYN dumps every launcher activity. The secondary drawer can retain its own focus, and a
            // stopped activity keeps its cached Overview state and pooled cards; only the live one counts.
            val launcher = StringBuilder()
            val recents = StringBuilder()
            var target: StringBuilder? = null
            for (record in dump.split('\n', '|')) {
                if (record.trimStart().startsWith("ACTIVITY ")) {
                    target = when {
                        record.contains(LAUNCHER_ACTIVITY) -> launcher
                        record.contains(FALLBACK_ACTIVITY) -> recents
                        else -> null
                    }
                    continue
                }
                target?.append(record)?.append('\n')
            }
            val main = read(launcher.toString(), fallback = false)
            if (main.overview) return main
            val other = read(recents.toString(), fallback = true)
            return if (other.overview) other else main
        }

        private fun read(scoped: String, fallback: Boolean): TopRecentsState {
            val records = scoped.split('\n', '|')
            val match = records.asSequence().mapNotNull(taskBounds::find).firstOrNull()
            val bounds = match?.groupValues?.let { groups ->
                val left = groups[1].toIntOrNull() ?: return@let null
                val top = groups[2].toIntOrNull() ?: return@let null
                val right = groups[3].toIntOrNull() ?: return@let null
                val bottom = groups[4].toIntOrNull() ?: return@let null
                CardBounds(left, top, right, bottom).takeIf { right > left && bottom > top }
            }
            val focused = records.any {
                it.contains("TaskView{") && it.contains(" .F")
            }
            val actions = records.any {
                it.contains(" .F") && (it.contains("app:id/action_screenshot") || it.contains("app:id/clear_all_button"))
            }
            val windowFocused = scoped.contains("mResumed=true") && scoped.contains("mHasWindowFocus=true")
            val stopped = scoped.contains("mStopped=true")
            // The fallback activity is started for exactly as long as it shows Overview.
            val overview = if (fallback) scoped.contains("mResumed=") && !stopped else scoped.contains("mState:Overview") && !stopped
            return TopRecentsState(overview, bounds, focused, actions, windowFocused, fallback)
        }
    }
}
