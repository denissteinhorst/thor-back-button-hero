// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.recents

import dev.steinhorst.backbuttonhero.input.DpadDirection

/** Retains presses during Overview initialization; the opening Back release never starts input. */
class TopRecentsNavigation(
    private val navigate: (DpadDirection) -> Unit,
    private val dismiss: () -> Unit,
) {
    private val pending = ArrayDeque<DpadDirection>()
    private var ready = false
    private var actions = false

    fun reset() {
        pending.clear()
        ready = false
        actions = false
    }

    fun press(direction: DpadDirection) {
        pending.addLast(direction)
        drain()
    }

    fun pause() { ready = false }

    fun ready(actionsFocused: Boolean = false) {
        actions = actionsFocused
        ready = true
        drain()
    }

    private fun drain() {
        while (ready && pending.isNotEmpty()) {
            val direction = pending.removeFirst()
            when {
                direction == DpadDirection.UP && !actions -> dismiss()
                direction == DpadDirection.DOWN && actions -> Unit
                else -> {
                    navigate(direction)
                    if (direction == DpadDirection.DOWN) actions = true
                    if (direction == DpadDirection.UP) actions = false
                }
            }
        }
    }
}
