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

    @Test
    fun androidTopBarFollowsStormDsOrderWithoutSystemUpdate() {
        val repoRoot = resolveRepoRoot()
        val browserFile = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/library/RomBrowserScreen.kt")
        val content = browserFile.readText(Charsets.UTF_8)
        val headerStart = content.indexOf("fun WatermelonLibraryHeader(")
        assertTrue("WatermelonLibraryHeader not found in RomBrowserScreen.kt", headerStart >= 0)
        val headerEnd = content.indexOf("private fun WatermelonChip(", startIndex = headerStart)
        assertTrue("End of WatermelonLibraryHeader not found", headerEnd > headerStart)
        val headerBody = content.substring(headerStart, headerEnd)

        val groupsIdx = headerBody.indexOf("Icons.Filled.Groups")
        val sgwIdx = headerBody.indexOf("Icons.Filled.CloudDownload")
        assertTrue("Icons.Filled.Groups missing in WatermelonLibraryHeader", groupsIdx >= 0)
        assertTrue("Icons.Filled.CloudDownload missing in WatermelonLibraryHeader", sgwIdx >= 0)
        assertTrue("Groups must precede CloudDownload in WatermelonLibraryHeader", groupsIdx < sgwIdx)
        assertFalse("SystemUpdate must not be in WatermelonLibraryHeader TopAppBar", headerBody.contains("SystemUpdate"))
    }

    @Test
    fun stormDsUiComponentsAndBottomBackBarDefaultExist() {
        val repoRoot = resolveRepoRoot()
        val components = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/common/WatermelonComponents.kt")
            .readText(Charsets.UTF_8)
        val backBarStart = components.indexOf("fun StormBottomBackBar(")
        assertTrue("StormBottomBackBar not found", backBarStart >= 0)
        val backBarSig = components.substring(backBarStart, (backBarStart + 350).coerceAtMost(components.length))
        assertTrue("StormBottomBackBar must default to showDivider = false", backBarSig.contains("showDivider: Boolean = false"))

        listOf(
            "fun StormDsSwitch(",
            "fun StormDsPreferenceCard(",
            "fun StormDsDialogScaffold(",
        ).forEach { sig ->
            assertTrue("Missing $sig in WatermelonComponents.kt", components.contains(sig))
        }

        val raUi = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/ra/RetroAchievementsUi.kt")
            .readText(Charsets.UTF_8)
        listOf(
            "fun RetroAchievementsProfileCard(",
            "fun WatermelonAchievementCard(",
            "fun AchievementDetailOverlay(",
        ).forEach { sig ->
            assertTrue("Missing $sig in RetroAchievementsUi.kt", raUi.contains(sig))
        }

        val mpUi = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/emulator/MultiplayerDialog.kt")
            .readText(Charsets.UTF_8)
        assertTrue("Missing fun MultiplayerHubOverlay( in MultiplayerDialog.kt", mpUi.contains("fun MultiplayerHubOverlay("))
    }

    @Test
    fun windowsNavRailMatchesStormDsTabOrder() {
        val repoRoot = resolveRepoRoot()
        val navRail = File(repoRoot, "windows/src/StormGbca.UI/Views/Navigation/NavRailView.cs")
            .readText(Charsets.UTF_8)

        val expectedKinds = listOf(
            "NavSectionKind.Achievements",
            "NavSectionKind.Netplay",
            "NavSectionKind.Catalog",
            "NavSectionKind.SkinsAndOverlays",
            "NavSectionKind.Settings",
        )

        val addItemIndices = expectedKinds.map { kind ->
            navRail.indexOf("AddItem(").let {
                val pattern = Regex("""AddItem\([^,]+,\s*${Regex.escape(kind)}\b""")
                pattern.find(navRail)?.range?.first ?: -1
            }
        }
        assertTrue("Missing NavSectionKind in NavRailView AddItem calls: $addItemIndices", addItemIndices.all { it >= 0 })
        assertEquals("NavRailView AddItem order must match STORM DS", addItemIndices.sorted(), addItemIndices)

        val dockIndices = expectedKinds.map { kind ->
            val pattern = Regex("""AddDockBtn\([^,]+,\s*${Regex.escape(kind)}\b""")
            pattern.find(navRail)?.range?.first ?: -1
        }
        assertTrue("Missing NavSectionKind in NavRailView AddDockBtn calls: $dockIndices", dockIndices.all { it >= 0 })
        assertEquals("NavRailView AddDockBtn order must match STORM DS", dockIndices.sorted(), dockIndices)
    }

    @Test
    fun stormDs220DialogScaffoldsAndCanonicalNamesMatch() {
        val repoRoot = resolveRepoRoot()

        val components = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/common/WatermelonComponents.kt")
            .readText(Charsets.UTF_8)
        assertTrue(components.contains(".fillMaxHeight(maxHeightFraction)"))
        assertTrue(components.contains("0.82f"))
        assertTrue(components.contains("Slider("))

        val updateDialogs = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/update/StormUpdateDialogs.kt")
            .readText(Charsets.UTF_8)
        assertTrue(updateDialogs.contains("fun StormUpdateDialogCardShell("))

        listOf(
            "app/src/main/java/com/stormgbca/emulator/ui/emulator/PauseMenuOverlay.kt",
            "app/src/main/java/com/stormgbca/emulator/ui/emulator/RamCheatFinderDialog.kt",
            "app/src/main/java/com/stormgbca/emulator/ui/emulator/overlay/LayoutEditorActivity.kt",
            "app/src/main/java/com/stormgbca/emulator/ui/library/MainActivity.kt",
            "app/src/main/java/com/stormgbca/emulator/ui/romdetails/RomDetailsActivity.kt",
            "app/src/main/java/com/stormgbca/emulator/vulkandriver/VulkanDriverManagerSheet.kt",
            "app/src/main/java/com/stormgbca/emulator/ui/settings/SettingsActivity.kt",
        ).forEach { rel ->
            val src = File(repoRoot, rel).readText(Charsets.UTF_8)
            assertFalse("Legacy StormModalDialog found in $rel", src.contains("StormModalDialog("))
        }

        val ruXml = File(repoRoot, "app/src/main/res/values-b+ru/strings.xml").readText(Charsets.UTF_8)
        listOf(
            "Система и BIOS",
            "Видео и графика",
            "Звуковые настройки",
            "Управление и геймпады",
            "Папки и список игр",
            "Сохранения",
            "Основные",
            "О программе и благодарности",
            "Внутреннее разрешение",
            "%dx Нативное",
            "Графический рендерер",
            "Фильтрация текстур",
            "Резкость FSR RCAS",
            "Включить звук",
            "Громкость",
            "Задержка звука",
            "Стиль карточек игр",
            "Тема оформления",
            "Акцентный цвет темы",
            "Язык приложения",
            "Источник загрузки обновлений по умолчанию",
        ).forEach { expected ->
            assertTrue("Missing RU canonical STORM DS label '$expected'", ruXml.contains(expected))
        }

        val enXml = File(repoRoot, "app/src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        listOf(
            "Internal resolution",
            "%dx Native",
            "Enable sound",
            "Appearance and themes",
            "Library card style",
            "Accent color",
        ).forEach { expected ->
            assertTrue("Missing EN canonical STORM DS label '$expected'", enXml.contains(expected))
        }

        val gbcaLoc = File(repoRoot, "windows/src/StormGbca.Core/Localization/GbcaLoc.cs").readText(Charsets.UTF_8)
        listOf(
            "Система и BIOS",
            "Видео и графика",
            "Звуковые настройки",
            "Управление и геймпады",
            "Основные",
            "О программе и благодарности",
            "Внутреннее разрешение:",
            "1x Нативное",
            "Графический рендерер:",
            "Фильтрация текстур:",
            "Резкость FSR RCAS:",
            "Тема оформления",
            "Акцентный цвет темы",
            "Язык приложения:",
        ).forEach { expected ->
            assertTrue("Missing Windows GbcaLoc RU label '$expected'", gbcaLoc.contains(expected))
        }
    }

    @Test
    fun unifiedCoreSettingsResponsiveTopBarAndOptimizationsPresent() {
        val repoRoot = resolveRepoRoot()

        val defaultCfg = com.stormgbca.emulator.model.GbcaCoreConfig()
        assertFalse(
            "Multiplayer icon should be hidden from TopAppBar by default for clean small-screen fit",
            defaultCfg.showMultiplayerInTopBar,
        )

        val browserSrc = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/library/RomBrowserScreen.kt")
            .readText(Charsets.UTF_8)
        assertTrue(browserSrc.contains("showMultiplayerInTopBar"))
        assertTrue(browserSrc.contains(".weight(1f)"))
        assertTrue(browserSrc.contains("TextOverflow.Ellipsis"))
        assertTrue(browserSrc.contains("menu_multiplayer"))

        val settingsSrc = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/settings/SettingsActivity.kt")
            .readText(Charsets.UTF_8)
        assertTrue(settingsSrc.contains("controlsTabSystem"))
        assertTrue(settingsSrc.contains("vid_color_correction_title"))
        assertTrue(settingsSrc.contains("vid_dmg_palette_title"))
        assertTrue(settingsSrc.contains("mp_show_topbar_title"))
        assertFalse(settingsSrc.contains("showGbCoreChoice"))
        assertFalse(settingsSrc.contains("showGbcCoreChoice"))

        val pauseSrc = File(repoRoot, "app/src/main/java/com/stormgbca/emulator/ui/emulator/PauseMenuOverlay.kt")
            .readText(Charsets.UTF_8)
        assertFalse(pauseSrc.contains("CoreEngineDialog"))

        val coreMentionRegex = Regex("""(mGBA|SameBoy|PokeMini)""", RegexOption.IGNORE_CASE)
        val xmlStrRegex = Regex("""<string\s+[^>]*name="([^"]+)"[^>]*>(.*?)</string>""")
        listOf(
            "app/src/main/res/values/strings.xml",
            "app/src/main/res/values-b+ru/strings.xml",
        ).forEach { rel ->
            File(repoRoot, rel).readLines(Charsets.UTF_8).forEachIndexed { idx, line ->
                val m = xmlStrRegex.find(line)
                if (m != null) {
                    val key = m.groupValues[1]
                    val value = m.groupValues[2]
                    if (!key.contains("about_third_party_licenses") && !key.contains("credits")) {
                        assertFalse("Core mention outside credits in $rel:${idx + 1} ($key): $value", coreMentionRegex.containsMatchIn(value))
                    }
                }
            }
        }
        val kvRegex = Regex("""\["([^"]+)"\]\s*=\s*"([^"]*)"""")
        File(repoRoot, "windows/src/StormGbca.Core/Localization/GbcaLoc.cs")
            .readLines(Charsets.UTF_8)
            .forEachIndexed { idx, line ->
                val m = kvRegex.find(line)
                if (m != null && m.groupValues[1] != "AboutCreditsBody") {
                    assertFalse(
                        "Core mention outside credits in GbcaLoc.cs:${idx + 1} (${m.groupValues[1]})",
                        coreMentionRegex.containsMatchIn(m.groupValues[2]),
                    )
                }
            }

        val internalHpp = File(repoRoot, "core/src/storm_internal.hpp").readText(Charsets.UTF_8)
        assertTrue("Missing RGB555 Color LUT optimization in storm_internal.hpp", internalHpp.contains("rgb555_lut"))
        assertTrue("Missing O(1) Rewind tail_idx_ optimization in storm_internal.hpp", internalHpp.contains("tail_idx_"))
        assertTrue("Missing lock-free std::atomic ring cursors in storm_internal.hpp", internalHpp.contains("std::atomic"))
    }
}
