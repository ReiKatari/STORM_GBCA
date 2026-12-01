package com.stormgbca.emulator.ui

import com.stormgbca.emulator.update.StormUpdateMirrorClient
import com.stormgbca.emulator.vulkandriver.DriverRepoCategory
import com.stormgbca.emulator.vulkandriver.VulkanDriverRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifies 1:1 STORM DS parity invariants across Vulkan driver repositories,
 * STORM GAMES WORLD mirror sanitization, 10 Android locale resources, and Windows GbcaLoc.
 */
class StormDsParityAndUpdaterTest {

    private val forbiddenDashes = listOf('\u2014', '\u2013', '\u2012', '\u2015')

    private fun resolveRepoRoot(): File {
        var cur: File? = File(".").canonicalFile
        while (cur != null) {
            if (File(cur, "app/src/main/res/values/strings.xml").isFile) {
                return cur
            }
            cur = cur.parentFile
        }
        error("Could not locate STORM GBCA repository root from ${File(".").canonicalPath}")
    }

    @Test
    fun vulkanRepositoriesMatchStormDs15Catalog() {
        val repos = VulkanDriverRepository.ALL_REPOSITORIES
        assertEquals(15, repos.size)
        val ids = repos.map { it.id }.toSet()
        listOf(
            "storm_driver", "kimchi", "balemuni", "mrpurple", "weabchan",
            "whitebelyash", "crueter_8elite", "amaral", "winnative", "ak_turnip",
            "stevenmx_ci", "the412banner", "vauzi_710", "stevenmx_tools", "malisx2"
        ).forEach { expectedId ->
            assertTrue("Missing STORM DS repository $expectedId", expectedId in ids)
        }
        assertEquals(
            setOf(
                DriverRepoCategory.ALL,
                DriverRepoCategory.STORM,
                DriverRepoCategory.TURNIP,
                DriverRepoCategory.QUALCOMM_8XX,
                DriverRepoCategory.ADRENO_710,
            ),
            DriverRepoCategory.entries.toSet()
        )
    }

    @Test
    fun stormUpdateMirrorSanitizesUrlsCorrectly() {
        assertEquals(
            "https://stormgamesworld.ru/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk",
            StormUpdateMirrorClient.sanitizeSgwUrl("/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk")
        )
        assertEquals(
            "https://stormgamesworld.ru/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk",
            StormUpdateMirrorClient.sanitizeSgwUrl("https://0.0.0.0:4000/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk")
        )
        assertEquals(
            "https://stormgamesworld.ru/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk",
            StormUpdateMirrorClient.sanitizeSgwUrl("http://0.0.0.0:4000/uploads/programs/storm_gbca/STORM_GBCA_1.9.8.apk")
        )
        assertEquals(
            "https://stormgamesworld.ru/api/programs/releases?repo=STORM_GBCA",
            StormUpdateMirrorClient.sanitizeSgwUrl("https://stormgamesworld.ru/api/programs/releases?repo=STORM_GBCA")
        )
        assertEquals("", StormUpdateMirrorClient.sanitizeSgwUrl(""))
        assertEquals("", StormUpdateMirrorClient.sanitizeSgwUrl("null"))
    }

    @Test
    fun androidLocaleStringsContainCanonicalStormDsLabelsWithoutForbiddenDashes() {
        val repoRoot = resolveRepoRoot()
        val resRoot = File(repoRoot, "app/src/main/res")
        val valueDirs = resRoot.listFiles { f -> f.isDirectory && f.name.startsWith("values") }
            ?.sortedBy { it.name }
            ?: emptyList()
        assertEquals("Expected 11 Android locale values directories", 11, valueDirs.size)

        valueDirs.forEach { dir ->
            val xml = File(dir, "strings.xml").readText(Charsets.UTF_8)
            forbiddenDashes.forEach { ch ->
                assertFalse("Forbidden dash U+${ch.code.toString(16)} in ${dir.name}/strings.xml", xml.contains(ch))
            }
        }

        val ruXml = File(resRoot, "values-b+ru/strings.xml").readText(Charsets.UTF_8)
        listOf(
            "Пресет качества FSR",
            "Ультра качество (3.0x)",
            "Качество (2.5x)",
            "Баланс (2.0x)",
            "Производительность (1.5x)",
            "Режим 3D-глубины",
            "Гироскопический 3D-параллакс (окно в глубину)",
            "Стереоскопический 3D-анаглиф (красный / голубой)",
            "Стереоскопический 3D горизонтальная стереопара (XR / VR)",
            "Центр драйверов Vulkan",
            "Для вашего ГПУ",
            "Системный драйвер ГПУ",
            "Очистить кэш шейдеров",
            "Что нового:",
            "Источник скачивания",
            "Обновить сейчас",
            "В фоновый режим",
        ).forEach { expected ->
            assertTrue("Missing canonical Russian STORM DS string '$expected' in values-b+ru", ruXml.contains(expected))
        }
    }

    @Test
    fun windowsLocalizationHasStormDsLabelsAndNoForbiddenDashes() {
        val repoRoot = resolveRepoRoot()
        val locFile = File(repoRoot, "windows/src/StormGbca.Core/Localization/GbcaLoc.cs")
        val locText = locFile.readText(Charsets.UTF_8)
        forbiddenDashes.forEach { ch ->
            assertFalse("Forbidden dash U+${ch.code.toString(16)} in GbcaLoc.cs", locText.contains(ch))
        }
        listOf(
            "Пресет качества FSR",
            "Режим 3D-глубины",
            "3D-параллакс (окно в глубину)",
            "ActionCancel",
            "UpdateOkBtn",
            "Depth3dSection",
        ).forEach { marker ->
            assertTrue("Missing '$marker' in GbcaLoc.cs", locText.contains(marker))
        }
    }

    @Test
    fun v200ConsolesSkinsButtonStylesAndNativeKeysPresent() {
        val systems = com.stormgbca.emulator.model.ConsoleSystem.entries
        assertEquals(6, systems.size)
        systems.forEach { sys ->
            val skins = com.stormgbca.emulator.ui.emulator.skin.GbcaSkinId.forSystem(sys)
            assertTrue("Expected >= 4 skins for $sys", skins.size >= 4)
        }
        assertEquals(55, com.stormgbca.emulator.ui.emulator.skin.GbcaSkinId.entries.size)
        assertEquals(19, com.stormgbca.emulator.ui.emulator.overlay.ButtonThemeManager.STYLES.size)
        assertTrue(ru.stormgames.gbca.NativeCore.KEY_C != 0)
        assertTrue(ru.stormgames.gbca.NativeCore.KEY_POWER != 0)
        assertTrue(ru.stormgames.gbca.NativeCore.KEY_SHAKE != 0)
    }
}
