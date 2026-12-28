package com.stormgbca.emulator

import com.stormgbca.emulator.ui.common.STORM_FAST_FORWARD_SPEED_OPTIONS
import com.stormgbca.emulator.ui.common.formatFastForwardSpeedLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Wave3ContractsAndRegressionTest {

    private fun resolveRepoRoot(): File {
        var dir = File(System.getProperty("user.dir") ?: ".").canonicalFile
        repeat(6) {
            if (File(dir, "app/build.gradle.kts").isFile && File(dir, "core/CMakeLists.txt").isFile) {
                return dir
            }
            dir = dir.parentFile ?: return@repeat
        }
        return File("""F:\STORM GBCA""")
    }

    @Test
    fun allEightFastForwardSpeedsAndAudioOboeContractsHold() {
        assertEquals(listOf(0.5f, 1.0f, 2.0f, 3.0f, 4.0f, 5.0f, 6.0f, 16.0f), STORM_FAST_FORWARD_SPEED_OPTIONS)
        assertEquals("0.5x", formatFastForwardSpeedLabel(0.5f, "MAX"))
        assertEquals("MAX", formatFastForwardSpeedLabel(16.0f, "MAX"))

        val root = resolveRepoRoot()
        val dsp = File(root, "core/src/storm_audio_dsp.cpp").readText(Charsets.UTF_8)
        assertTrue(dsp.contains("0.97f"))
        assertFalse(dsp.contains("mult > 4.0f"))
        val oboe = File(root, "core/jni/storm_oboe_audio.cpp").readText(Charsets.UTF_8)
        assertTrue(oboe.contains("android_audio_poll_xrun_recovery"))
        val coreCpp = File(root, "core/jni/storm_gbca_jni.cpp").readText(Charsets.UTF_8)
        assertTrue(coreCpp.contains("android_audio_poll_xrun_recovery"))
        val jni = File(root, "core/jni/storm_gbca_jni.cpp").readText(Charsets.UTF_8)
        assertTrue(jni.contains("ExceptionCheck"))
    }

    @Test
    fun uiE311BezelsPortPersistenceAutoSaveAndFocusContractsHold() {
        val root = resolveRepoRoot()
        val skinBezel = File(root, "app/src/main/java/com/stormgbca/emulator/ui/emulator/skin/UnifiedSkinBezelDialog.kt").readText(Charsets.UTF_8)
        assertFalse("E311: UnifiedSkinBezelDialog must not use horizontalScroll", skinBezel.contains(".horizontalScroll("))
        val skinPicker = File(root, "app/src/main/java/com/stormgbca/emulator/ui/emulator/skin/ConsoleSkinPickerDialog.kt").readText(Charsets.UTF_8)
        assertFalse("E311: ConsoleSkinPickerDialog must not use horizontalScroll", skinPicker.contains(".horizontalScroll("))
        val prefs = File(root, "app/src/main/java/com/stormgbca/emulator/data/GbcaPrefs.kt").readText(Charsets.UTF_8)
        assertTrue(prefs.contains("port.coerceIn(1, 2)"))
        assertTrue(prefs.contains("0.5f"))
        val act = File(root, "app/src/main/java/com/stormgbca/emulator/ui/emulator/EmulatorActivity.kt").readText(Charsets.UTF_8)
        assertTrue(act.contains("autoSaveOnExit"))
        assertTrue(act.contains("autoLoadOnStart"))
        assertTrue(act.contains("periodicAutoSaveMin"))
        assertTrue(act.contains("StormGbcaTeardown"))
        val components = File(root, "app/src/main/java/com/stormgbca/emulator/ui/common/WatermelonComponents.kt").readText(Charsets.UTF_8)
        assertTrue(components.contains("stormTvFocusRing"))
        val bezel = File(root, "app/src/main/assets/bezels/bezel_manifest.json").readText(Charsets.UTF_8)
        assertTrue(bezel.contains("gb_dmg__hardware_art") && bezel.contains("gbc__hardware_art"))
        assertTrue(bezel.contains("gba__hardware_art") && bezel.contains("pokemini__hardware_art"))
    }
}
