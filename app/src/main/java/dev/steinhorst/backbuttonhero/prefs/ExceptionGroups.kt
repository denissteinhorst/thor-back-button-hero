// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero.prefs

import dev.steinhorst.backbuttonhero.R

/** The input groups an app's exception is edited by; each opens one modal of switches. */
enum class ExceptionGroup(val titleRes: Int, val iconRes: Int, val sections: List<Section>) {
    ANDROID(
        R.string.exceptions_group_android, R.drawable.ic_settings_android,
        listOf(
            Section(R.string.exceptions_section_back, ExceptionControl.BACK),
            Section(R.string.exceptions_section_android_combos,
                listOf(ExceptionControl.HOME, ExceptionControl.START, ExceptionControl.SELECT)),
        ),
    ),
    FACE(
        R.string.exceptions_group_face, R.drawable.ic_settings_face,
        listOf(Section(null, listOf(ExceptionControl.A, ExceptionControl.B, ExceptionControl.X, ExceptionControl.Y))),
    ),
    SHOULDERS(
        R.string.exceptions_group_shoulders, R.drawable.ic_settings_shoulders,
        listOf(Section(null, listOf(ExceptionControl.L1, ExceptionControl.R1, ExceptionControl.L2, ExceptionControl.R2))),
    ),
    DPAD(
        R.string.exceptions_group_dpad, R.drawable.ic_settings_dpad,
        listOf(Section(null, listOf(ExceptionControl.UP, ExceptionControl.DOWN, ExceptionControl.LEFT, ExceptionControl.RIGHT))),
    ),
    STICKS(
        R.string.exceptions_group_sticks, R.drawable.ic_settings_stick,
        listOf(
            Section(R.string.stick_tab_left, stickControls("LEFT")),
            Section(R.string.stick_tab_right, stickControls("RIGHT")),
        ),
    );

    /** Controls listed together under an optional heading; the heading carries its own all-switch. */
    class Section(val titleRes: Int?, val controls: List<ExceptionControl>)

    val controls: List<ExceptionControl> get() = sections.flatMap { it.controls }

    /** Bits of this group's controls. */
    val mask: Long get() = controls.sumOf { it.bit }

    /** How many of this group's controls Back Button Hero still handles for [exception]. */
    fun allowedCount(exception: AppException): Int = controls.count { exception.allowed and it.bit != 0L }

    /** Some control of this group can still be changed for [exception]. */
    fun editable(exception: AppException): Boolean = controls.any { editable(exception, it) }

    /** Every combo is unreachable once Back reaches the app untouched; the Back gestures stay editable. */
    fun editable(exception: AppException, control: ExceptionControl): Boolean =
        exception.active && (control in ExceptionControl.BACK || !exception.backNative)
}

private fun stickControls(side: String) = listOf("UP", "DOWN", "LEFT", "RIGHT", "PRESS", "DOUBLE", "TAP_HOLD")
    .map { ExceptionControl.valueOf("${side}_STICK_$it") }
