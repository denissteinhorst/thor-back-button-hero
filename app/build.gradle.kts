// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) Denis Steinhorst and Thor Back Button Hero contributors
// Thor Back Button Hero is free software; see LICENSE and ADDITIONAL_TERMS for details.
import javax.inject.Inject

plugins {
    id("com.android.application")
    id("jacoco")
}

tasks.named("preBuild") {
    dependsOn(":installGitHooks")
}

// Release signing comes from the environment (CI secrets), never from a committed
// keystore. Locally, these are unset and release builds stay unsigned - that's fine,
// only CI needs to produce an installable release APK. See .github/workflows/release.yml.
val releaseKeystorePath: String? = System.getenv("RELEASE_KEYSTORE_PATH")
val releaseKeystorePassword: String? = System.getenv("RELEASE_KEYSTORE_PASSWORD")
val releaseKeyAlias: String? = System.getenv("RELEASE_KEY_ALIAS")
val releaseKeyPassword: String? = System.getenv("RELEASE_KEY_PASSWORD")

/**
 * Compiles the root input helper (src/main/cpp/padhelper.c, see docs/HELPER.md) into an arm64
 * executable named like a native library, so it ships inside the APK. Plain NDK clang against libc
 * and the kernel UAPI - no CMake, no third-party code.
 */
abstract class BuildPadHelper : DefaultTask() {
    @get:InputFile abstract val source: RegularFileProperty
    @get:Input abstract val clang: Property<String>
    @get:OutputDirectory abstract val outputDir: DirectoryProperty
    @get:Inject abstract val execOps: ExecOperations

    @TaskAction
    fun compile() {
        val abiDir = outputDir.get().dir("arm64-v8a").asFile.apply { mkdirs() }
        execOps.exec {
            commandLine(
                clang.get(), "--target=aarch64-linux-android30", "-O2", "-Wall", "-Wextra", "-Werror", "-s",
                "-o", File(abiDir, "libpadhelper.so").path, source.get().asFile.path,
            )
        }
    }
}

val ndkHostTag = System.getProperty("os.name").lowercase().let {
    when {
        it.contains("mac") -> "darwin-x86_64"
        it.contains("win") -> "windows-x86_64"
        else -> "linux-x86_64"
    }
}

val buildPadHelper = tasks.register<BuildPadHelper>("buildPadHelper") {
    source.set(layout.projectDirectory.file("src/main/cpp/padhelper.c"))
    clang.set(androidComponents.sdkComponents.ndkDirectory.map {
        it.file("toolchains/llvm/prebuilt/$ndkHostTag/bin/clang" + if (ndkHostTag.startsWith("windows")) ".exe" else "").asFile.path
    })
    outputDir.set(layout.buildDirectory.dir("generated/padhelper/jniLibs"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.jniLibs?.addGeneratedSourceDirectory(buildPadHelper, BuildPadHelper::outputDir)
    }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

android {
    namespace = "dev.steinhorst.backbuttonhero"
    compileSdk = 34
    // Only used to compile the root input helper (src/main/cpp); the app itself has no JNI.
    ndkVersion = "29.0.14206865"

    defaultConfig {
        // The one place to change on a rebrand (Android's actual "package name").
        // app_name in strings.xml is the other.
        applicationId = "dev.steinhorst.backbuttonhero"
        minSdk = 30
        targetSdk = 34
        versionCode = 13
        versionName = "2.1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        // The helper is an executable shipped as lib*.so; pservice runs it from nativeLibraryDir,
        // which only exists when native libraries are extracted at install time.
        jniLibs.useLegacyPackaging = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    lint {
        baseline = file("lint-baseline.xml")
        warningsAsErrors = true
        abortOnError = true
        // OldTargetApi only fires where a platform newer than targetSdk is installed, so it
        // stays invisible on a machine with just android-34 and turns the CI runner red - and
        // with warningsAsErrors it cannot be left as a warning. targetSdk is pinned at 34 on
        // purpose; a baseline entry would be wrong here because the finding does not exist in
        // every environment. Re-enable when deliberately moving targetSdk forward.
        disable += "OldTargetApi"
    }

    if (releaseKeystorePath != null) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            if (releaseKeystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
        }
    }
}

jacoco {
    toolVersion = "0.8.11"
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    // Robolectric classes are independent and each starts its own sandbox, so they spread over
    // several test JVMs: half the cores (8 on the owner's M3 Max, 2 on a 4-core CI runner). Each
    // fork appends to the same JaCoCo exec file, which the agent supports.
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
    maxHeapSize = "2g"
    extensions.configure<org.gradle.testing.jacoco.plugins.JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

private val coverageClassFilter = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
)

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            exclude(coverageClassFilter)
        }
    )
    executionData.setFrom(
        layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    )
}

tasks.register<JacocoCoverageVerification>("jacocoCoverageVerification") {
    dependsOn("jacocoTestReport")
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            exclude(coverageClassFilter)
        }
    )
    executionData.setFrom(
        layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    )

    violationRules {
        // One rule per class. `counter` and `value` are mandatory: without them JaCoCo
        // measures INSTRUCTION coverage, not LINE. Raise these numbers when tests grow -
        // never lower them.
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.input.BackGestureMachine")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.98".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.prefs.Prefs")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "1.00".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.pad.LevelSteps")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "1.00".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.input.DpadDirection*")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "1.00".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.input.DoubleTapDetector")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "1.00".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.core.AccessibilityAppSource")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.61".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.UpdateChecker")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.46".toBigDecimal()
            }
        }
        rule {
            element = "CLASS"
            includes = listOf("dev.steinhorst.backbuttonhero.recents.CardTouch")
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "1.00".toBigDecimal()
            }
        }
        // Classes already at (nearly) full coverage when the suite was extended for the
        // grouped settings, Recents routing and panel work. Exact class names, so nested
        // classes are not folded in. Same rule: raise, never lower.
        mapOf(
            "recents.RecentsSelection" to "1.00", "input.ServiceToggleGesture" to "1.00",
            "settings.ExceptionSettingsPage" to "0.98", "input.PhysicalKeyTracker" to "1.00",
            "prefs.AppException" to "1.00", "prefs.ExceptionControl" to "1.00",
            "recents.TopRecentsNavigation" to "1.00", "recents.TopRecentsState" to "1.00",
            "recents.RecentTaskQuery" to "1.00", "panels.PanelWindows" to "1.00",
            "recents.RecentsBadges" to "1.00", "prefs.SettingsState" to "1.00",
            "pad.PadNavigationMode" to "1.00", "recents.RecentsCardStyle" to "0.95",
            "recents.TaskMovePolicy" to "1.00", "prefs.BindingSettings" to "1.00",
            "settings.SettingsNavigation" to "1.00", "input.ShoulderButton" to "1.00",
            "settings.SettingsPage" to "1.00", "prefs.SettingsChangesKt" to "1.00",
            "input.KeyInterceptionGate" to "1.00", "settings.SettingsUiKitKt" to "1.00",
            "settings.SettingsSection" to "1.00", "panels.BottomPanels" to "0.98",
            "input.GestureScheduler" to "1.00", "prefs.SettingsChangePlan" to "1.00",
            "input.StickDetector" to "1.00", "pad.LevelRepeater" to "1.00", "pad.RepeatCurve" to "1.00",
            "input.StickClickMachine" to "1.00", "input.StickClickButton" to "1.00", "input.StickClick" to "1.00",
            "input.StickButton" to "1.00", "input.Stick" to "1.00",
            "prefs.SettingsBackup" to "1.00", "prefs.ActionCodec" to "1.00", "prefs.Migrations" to "1.00", "input.ComboRouter" to "1.00", "input.DirectionalRouter" to "1.00", "input.StickClickRouter" to "1.00", "actions.SystemActions" to "1.00", "macro.MacroPlayback" to "1.00", "actions.AppControlActions" to "1.00", "actions.LastAppAction" to "1.00", "pad.GyroActions" to "1.00", "recents.WindowTracker" to "1.00", "recents.TaskOps" to "0.98", "recents.SwapCoordinator" to "0.95", "recents.BottomSwitcherController" to "1.00", "recents.TopRecentsLauncher" to "0.94", "recents.TopRecentsSession" to "0.91", "overlay.TopOverlayWindow" to "1.00", "settings.BindingDescriber" to "1.00", "settings.ChangeDescriber" to "0.97", "settings.BackupFlow" to "0.57", "settings.UpdateFlow" to "0.57", "settings.BindingCard" to "0.91", "capture.recorder.MicRing" to "1.00", "capture.recorder.AudioMixer" to "0.97", "pad.HelperProtocol" to "1.00","prefs.Action\$Builtin" to "1.00",
            "input.AndroidButton" to "1.00", "input.FaceButton" to "1.00", "prefs.ExceptionGroup" to "1.00", "input.HomeAsBack" to "1.00",
            "macro.Macro" to "1.00", "macro.MacroRecorder" to "1.00", "macro.MacroButton" to "1.00", "macro.MacroDirection" to "1.00",
            "macro.Evdev" to "1.00", "macro.MacroEditor" to "0.97", "macro.SavedMacro" to "1.00", "macro.MacroLibraryDialog" to "1.00",
            "macro.MacroEdits" to "1.00", "macro.MacroUi" to "1.00", "macro.MacroUi\$Sheet" to "1.00", "macro.MacroWidgetsKt" to "1.00", "macro.StepStrip" to "0.80", "macro.ScrollIndicator" to "1.00",
            "pad.GyroSettings" to "1.00", "pad.GyroSettings\$Companion" to "1.00", "pad.GyroAxis" to "1.00", "pad.GyroMapper" to "1.00",
            "pad.GyroFusion" to "1.00", "pad.GyroRest" to "1.00", "pad.GyroRest\$Companion" to "1.00",
            "pad.GyroCalibration" to "1.00", "pad.GyroCalibration\$Companion" to "1.00",
            "pad.GyroControl" to "1.00", "pad.GyroTilt" to "1.00", "pad.GyroPosture" to "1.00", "settings.GyroPreview" to "1.00", "settings.GyroSettingsDialog" to "1.00",
            "settings.WelcomeSheet" to "1.00", "settings.WelcomeSheetKt" to "1.00",
            "input.PromptKeys" to "1.00", "input.FacePosition" to "1.00", "overlay.FaceButtonPictogram" to "1.00", "overlay.ButtonHintOverlay" to "1.00",
        ).forEach { (name, minimum) ->
            rule {
                element = "CLASS"
                includes = listOf("dev.steinhorst.backbuttonhero.$name")
                limit {
                    counter = "LINE"
                    value = "COVEREDRATIO"
                    this.minimum = minimum.toBigDecimal()
                }
            }
        }
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // Stays on 4.17: 4.18 fails 89 tests with NoClassDefFoundError (VirtualDeviceManager$VirtualDeviceListener) on SDK 34,
    // and SDK 35 changes the framework output the goldens freeze. The lint hint is baselined; see docs/BUILD-AND-RELEASE.md.
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.4.1")
    debugImplementation("com.squareup.leakcanary:leakcanary-android:2.14")
}

