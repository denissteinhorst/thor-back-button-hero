// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.actions

object PowerMenu {
    /**
     * The first focusable node without focusable descendants, in layout order. The system power
     * dialog makes its option strip focusable as a whole: the first D-pad press lands on that strip
     * and further presses cannot move from it into the options, so the controller would be stuck.
     */
    fun <T> firstOption(root: T, children: (T) -> List<T>, focusable: (T) -> Boolean): T? {
        children(root).forEach { child -> firstOption(child, children, focusable)?.let { return it } }
        return root.takeIf(focusable)
    }
}
