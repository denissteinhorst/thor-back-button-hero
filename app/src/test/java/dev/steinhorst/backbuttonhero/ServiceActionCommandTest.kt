// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
package dev.steinhorst.backbuttonhero

import android.os.Looper
import dev.steinhorst.backbuttonhero.core.AppSource
import dev.steinhorst.backbuttonhero.core.RunningApp
import dev.steinhorst.backbuttonhero.input.BackGestureButton
import dev.steinhorst.backbuttonhero.overlay.FocusIndicatorOverlay
import dev.steinhorst.backbuttonhero.prefs.Prefs
import dev.steinhorst.backbuttonhero.recents.SwitcherOverlay
import dev.steinhorst.backbuttonhero.support.FakePService
import java.io.File
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.util.ReflectionHelpers

/**
 * Runs every stored action through the connected service's Back single tap and freezes the root
 * commands it sends, including "none". Recorded once on the baseline production code into
 * `src/test/resources/commands/actions.txt`; UPDATE_COMMAND_FIXTURES=1 re-records, only for an
 * explicitly approved command change. Polling loops repeat a command a timing-dependent number of
 * times, so consecutive identical commands are recorded once; the root helper's background launch is
 * recorded once, separately. Actions in [ORDER_FREE] are compared regardless of command order.
 */
@RunWith(RobolectricTestRunner::class)
class ServiceActionCommandTest {

    private fun run(action: String): List<String> {
        val fake = FakePService().install()
        val service = Robolectric.buildService(SwitcherService::class.java).create().get()
        try {
            ReflectionHelpers.callInstanceMethod<Unit>(service, "onServiceConnected")
            settle()
            val startup = fake.commands.size
            val source = object : AppSource {
                override fun appsOnDisplay(displayId: Int) = emptyList<RunningApp>()
                override fun forget(packageName: String) = Unit
            }
            ReflectionHelpers.setField(service, "overlay", SwitcherOverlay(service, source, { true }, {}, { _, _ -> }, {}, { _, _ -> }, {}, {}))
            ReflectionHelpers.setField(service, "focusIndicator", FocusIndicatorOverlay(service))
            val prefs = Prefs(service)
            val before = prefs.snapshot()
            val single = BackGestureButton.SINGLE.prefKey
            prefs.applySettings(before, before.copy(bindings = before.bindings + (single to before.bindings.getValue(single).copy(action = action))))
            service.onSingleTap()
            settle()
            val all = fake.commands.map { normalize(service, it) }
            helperLaunches += all.filter { it.contains(HELPER_START) }
            return all.drop(startup).filterNot { it.contains(HELPER_START) }
                .fold(mutableListOf()) { acc, c -> if (acc.lastOrNull() != c) acc += c; acc }
        } finally {
            runCatching { service.onDestroy() }
            fake.uninstall()
        }
    }

    /** The root helper is (re)launched in the background at timing-dependent moments, independent of the action. */
    private val helperLaunches = sortedSetOf<String>()

    private fun settle() = repeat(30) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        Thread.sleep(20)
    }

    private fun normalize(service: SwitcherService, text: String) = Regex("pservice_\\d+\\.sh").replace(
        text.replace(service.cacheDir.absolutePath, "<cache>").replace(Regex("'[^']*/libpadhelper\\.so'"), "'<lib>/libpadhelper.so'").replace(service.applicationInfo.sourceDir, "<apk>"), "pservice_<n>.sh")

    @Test
    fun `every stored action sends unchanged root commands`() {
        val out = StringBuilder()
        for (action in Prefs.KNOWN_ACTIONS.sorted()) {
            out.append("## ").append(action).append('\n')
            run(action).forEach { out.append(it).append('\n') }
        }
        out.append("## root helper launch, whenever it happens\n")
        helperLaunches.forEach { out.append(it).append('\n') }
        val file = File("src/test/resources/commands/actions.txt")
        if (System.getenv("UPDATE_COMMAND_FIXTURES") == "1") {
            file.parentFile?.mkdirs()
            file.writeText(out.toString())
            return
        }
        if (!file.exists()) fail("Command fixture $file is missing; it is frozen evidence and is never regenerated to pass.")
        assertEquals("root commands differ from the frozen fixture", unordered(file.readText()), unordered(out.toString()))
    }

    /** Sorts the commands of each [ORDER_FREE] section; every other section keeps its exact order. */
    private fun unordered(text: String): String {
        val result = mutableListOf<String>()
        var section = mutableListOf<String>()
        var sorting = false
        fun flush() = result.addAll(if (sorting) section.sorted() else section).also { section = mutableListOf() }
        for (line in text.lines()) {
            if (line.startsWith("## ")) {
                flush()
                result += line
                sorting = line.removePrefix("## ") in ORDER_FREE
            } else section += line
        }
        flush()
        return result.joinToString("\n")
    }

    private companion object {
        const val HELPER_START = "padhelper_start.sh"

        /**
         * Actions whose commands come from independent worker threads, so their order depends on
         * scheduling: Do Not Disturb's toggle runs on AynControls' worker, its pop-up check on HidePopups'.
         */
        val ORDER_FREE = setOf("@do_not_disturb")
    }
}
