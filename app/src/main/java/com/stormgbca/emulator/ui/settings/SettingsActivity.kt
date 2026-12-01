package com.stormgbca.emulator.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import com.stormgbca.emulator.BuildConfig
import com.stormgbca.emulator.R
import com.stormgbca.emulator.data.BoxArtRepository
import com.stormgbca.emulator.data.GbcaPrefs
import com.stormgbca.emulator.data.RetroAchievementsClient
import com.stormgbca.emulator.data.RetroArchShaderPreset
import com.stormgbca.emulator.data.RomRepository
import com.stormgbca.emulator.data.ShaderRepository
import com.stormgbca.emulator.model.AppOrientation
import com.stormgbca.emulator.model.ConsoleSystem
import com.stormgbca.emulator.model.PhysicalAction
import com.stormgbca.emulator.ui.common.StormBottomBackBar
import com.stormgbca.emulator.ui.common.StormChoiceOption
import com.stormgbca.emulator.ui.common.StormPreferenceCardRow
import com.stormgbca.emulator.ui.common.StormSettingsChoiceDialog
import com.stormgbca.emulator.ui.common.WatermelonCard
import com.stormgbca.emulator.ui.common.WatermelonRowSeparator
import com.stormgbca.emulator.ui.common.WatermelonSectionLabel
import com.stormgbca.emulator.ui.common.WatermelonSwitch
import com.stormgbca.emulator.ui.common.stormHorizontalSafePadding
import com.stormgbca.emulator.ui.common.stormTopSystemBarPadding
import com.stormgbca.emulator.ui.emulator.MultiplayerPanelContent
import com.stormgbca.emulator.ui.emulator.overlay.LayoutEditorActivity
import com.stormgbca.emulator.ui.emulator.overlay.ButtonThemeManager
import com.stormgbca.emulator.ui.emulator.overlay.OverlayPickerDialog
import com.stormgbca.emulator.ui.emulator.skin.ConsoleSkinPickerDialog
import com.stormgbca.emulator.ui.emulator.skin.GbcaSkinId
import com.stormgbca.emulator.ui.ra.RetroAchievementsSettingsContent
import com.stormgbca.emulator.ui.theme.ACCENT_PRESETS
import com.stormgbca.emulator.ui.theme.AppOrientationManager
import com.stormgbca.emulator.ui.theme.AppThemeManager
import com.stormgbca.emulator.ui.theme.SpaceGrotesk
import com.stormgbca.emulator.ui.theme.StormWatermelonTheme
import com.stormgbca.emulator.ui.theme.Theme
import com.stormgbca.emulator.ui.theme.WatermelonMono
import com.stormgbca.emulator.ui.theme.findComponentActivity
import com.stormgbca.emulator.ui.theme.watermelon
import com.stormgbca.emulator.update.DualMirrorUpdateBundle
import com.stormgbca.emulator.update.StormUpdateDialog
import com.stormgbca.emulator.update.StormUpdateInfoDialog
import com.stormgbca.emulator.update.StormUpdateInfoMode
import com.stormgbca.emulator.update.StormUpdateMirrorClient
import com.stormgbca.emulator.update.StormUpdateProgressDialog
import com.stormgbca.emulator.update.StormUpdateSession
import com.stormgbca.emulator.update.UpdateCheckResult
import com.stormgbca.emulator.update.UpdateDownloadState
import com.stormgbca.emulator.vulkandriver.GraphicsTelemetry
import com.stormgbca.emulator.vulkandriver.VulkanDriverManager
import com.stormgbca.emulator.vulkandriver.VulkanDriverManagerSheet
import com.stormgbca.emulator.vulkandriver.VulkanDriverRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.stormgames.gbca.NativeCore
import kotlin.math.roundToInt

private enum class SettingsPage {
    HOME,
    SYSTEM,
    VIDEO,
    AUDIO,
    CONTROLS,
    GAMEPAD,
    MULTIPLAYER,
    RETROACHIEVEMENTS,
    LIBRARY,
    GENERAL,
    ABOUT,
}

class SettingsActivity : AppCompatActivity() {
    private val awaitingActionState = mutableStateOf<PhysicalAction?>(null)
    private var pendingBiosTarget: String? = null
    private var pendingShaderSystem: ConsoleSystem = ConsoleSystem.GBA
    private val shaderRefreshTick = mutableIntStateOf(0)

    private val biosPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val target = pendingBiosTarget ?: return@registerForActivityResult
        pendingBiosTarget = null
        if (uri != null) {
            lifecycleScope.launch {
                val f = RomRepository.materializeUriToCache(this@SettingsActivity, uri, "bios")
                if (f != null) {
                    GbcaPrefs.updateCoreConfig { cfg ->
                        when (target) {
                            "gb" -> cfg.copy(biosGbPath = f.absolutePath)
                            "gbc" -> cfg.copy(biosGbcPath = f.absolutePath)
                            "gba" -> cfg.copy(biosGbaPath = f.absolutePath)
                            "sgb" -> cfg.copy(biosSgbPath = f.absolutePath)
                            else -> cfg
                        }
                    }
                    Toast.makeText(this@SettingsActivity, "BIOS: ${f.name}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val shaderImportPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val docName = runCatching { DocumentFile.fromSingleUri(this@SettingsActivity, uri)?.name }.getOrNull()
                val imported = ShaderRepository.importCustomShader(this@SettingsActivity, uri, docName)
                if (imported != null) {
                    GbcaPrefs.updateOverlayProfile(pendingShaderSystem) { it.copy(retroArchShaderPath = imported.path) }
                    shaderRefreshTick.intValue++
                    Toast.makeText(this@SettingsActivity, "${pendingShaderSystem.label}: ${imported.name}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private val backupExportPicker = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.openOutputStream(uri)?.use { it.write(GbcaPrefs.exportAllPrefsJson().toByteArray()) }
                Toast.makeText(this, getString(R.string.export_backup), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val romFolderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            GbcaPrefs.addRomFolder(uri.toString())
            lifecycleScope.launch {
                RomRepository.scanFolders(this@SettingsActivity)
            }
            Toast.makeText(this, getString(R.string.add_rom_folder), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        AppThemeManager.applyEdgeToEdgeTheme(this)
        AppThemeManager.applyImmersiveFullscreen(this)

        setContent {
            StormWatermelonTheme {
                SettingsScreen(
                    awaitingAction = awaitingActionState.value,
                    shaderTick = shaderRefreshTick.intValue,
                    onCloseActivity = { finish() },
                    onPickBios = { target ->
                        pendingBiosTarget = target
                        biosPicker.launch(arrayOf("*/*"))
                    },
                    onImportShader = { sys ->
                        pendingShaderSystem = sys
                        shaderImportPicker.launch(arrayOf("*/*"))
                    },
                    onOpenLayoutEditor = { sys ->
                        val intent = Intent(this@SettingsActivity, LayoutEditorActivity::class.java).apply {
                            putExtra("system", sys.name)
                        }
                        startActivity(intent)
                    },
                    onStartBindKey = { action -> awaitingActionState.value = action },
                    onCancelBindKey = { awaitingActionState.value = null },
                    onExportBackup = { backupExportPicker.launch("storm_gbca_backup.json") },
                    onAddRomFolder = { romFolderPicker.launch(null) },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        supportActionBar?.hide()
        AppThemeManager.applyImmersiveFullscreen(this)
        StormUpdateSession.retryPendingInstallIfPermitted(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            AppThemeManager.applyImmersiveFullscreen(this)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val action = awaitingActionState.value
        if (action != null) {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                awaitingActionState.value = null
                return true
            }
            GbcaPrefs.setKeyCodeForAction(action, keyCode)
            awaitingActionState.value = null
            val cleanKey = KeyEvent.keyCodeToString(keyCode).replace("KEYCODE_", "").replace("BUTTON_", "").replace("_", " ")
            Toast.makeText(this, "${getString(actionLabelRes(action))}: $cleanKey", Toast.LENGTH_SHORT).show()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
private fun SettingsScreen(
    awaitingAction: PhysicalAction?,
    shaderTick: Int,
    onCloseActivity: () -> Unit,
    onPickBios: (String) -> Unit,
    onImportShader: (ConsoleSystem) -> Unit,
    onOpenLayoutEditor: (ConsoleSystem) -> Unit,
    onStartBindKey: (PhysicalAction) -> Unit,
    onCancelBindKey: () -> Unit,
    onExportBackup: () -> Unit,
    onAddRomFolder: () -> Unit,
) {
    val colors = watermelon
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cfg = GbcaPrefs.coreConfigState.value
    val displayRefreshHz = remember { readDisplayRefreshHz(context) }

    var currentPageName by rememberSaveable { mutableStateOf(SettingsPage.HOME.name) }
    val currentPage = remember(currentPageName) {
        runCatching { SettingsPage.valueOf(currentPageName) }.getOrDefault(SettingsPage.HOME)
    }
    var skinDialogSystem by remember { mutableStateOf<ConsoleSystem?>(null) }
    var overlayDialogSystem by remember { mutableStateOf<ConsoleSystem?>(null) }
    var shaderTabSystem by remember { mutableStateOf(ConsoleSystem.GBA) }
    var showVulkanDriverSheet by remember { mutableStateOf(false) }
    var showRendererChoice by remember { mutableStateOf(false) }
    var showFsrQualityChoice by remember { mutableStateOf(false) }
    var showDepth3dModeChoice by remember { mutableStateOf(false) }
    var showDepth3dStrengthChoice by remember { mutableStateOf(false) }
    var foundUpdate by remember { mutableStateOf<DualMirrorUpdateBundle?>(null) }
    var activeProgressVersion by remember { mutableStateOf<String?>(null) }
    var updateInfoDialog by remember { mutableStateOf<Pair<StormUpdateInfoMode, String?>?>(null) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    val sessionDownloadState by StormUpdateSession.state.collectAsState()
    val sessionBackgrounded by StormUpdateSession.isBackgrounded.collectAsState()
    val cleanAppVer = remember { BuildConfig.VERSION_NAME.trim().removePrefix("v").removePrefix("V") }
    val runManualUpdateCheck: () -> Unit = {
        updateStatus = context.getString(R.string.update_checking)
        scope.launch {
            when (
                val res = StormUpdateMirrorClient.checkLatestUpdateDetailed(
                    preferredSource = GbcaPrefs.coreConfigState.value.updateSourcePref,
                    updateChannel = GbcaPrefs.coreConfigState.value.updateChannel,
                )
            ) {
                is UpdateCheckResult.Available -> {
                    foundUpdate = res.bundle
                    val cleanRelVer = res.bundle.primary.version.trim().removePrefix("v").removePrefix("V")
                    updateStatus = context.getString(R.string.update_available_fmt, cleanRelVer)
                }
                is UpdateCheckResult.UpToDate -> {
                    updateStatus = context.getString(R.string.update_latest, cleanAppVer)
                    updateInfoDialog = StormUpdateInfoMode.UP_TO_DATE to null
                }
                is UpdateCheckResult.Error -> {
                    updateStatus = context.getString(R.string.update_error_title)
                    updateInfoDialog = StormUpdateInfoMode.ERROR to res.message
                }
            }
        }
    }

    var gfxTelemetry by remember {
        mutableStateOf(
            GraphicsTelemetry(
                vulkanSupported = false,
                gpuName = "",
                vulkanDeviceApi = "",
                vulkanInstanceApi = "",
                glesVersion = "3.0",
            )
        )
    }
    var librashaderReady by remember { mutableStateOf(false) }
    var shaderPresets by remember { mutableStateOf<List<RetroArchShaderPreset>>(emptyList()) }

    LaunchedEffect(Unit) {
        val (tel, libra) = withContext(Dispatchers.IO) {
            VulkanDriverRepository.readGraphicsTelemetry(context) to
                runCatching { NativeCore.nativeIsLibrashaderAvailable() }.getOrDefault(false)
        }
        gfxTelemetry = tel
        librashaderReady = libra
    }

    LaunchedEffect(shaderTick) {
        shaderPresets = withContext(Dispatchers.IO) {
            ShaderRepository.listPresets(context)
        }
    }

    val vkSupported = gfxTelemetry.vulkanSupported
    val vkGpuName = gfxTelemetry.gpuName

    val handleBack: () -> Unit = {
        if (awaitingAction != null) {
            onCancelBindKey()
        } else if (currentPage == SettingsPage.GAMEPAD) {
            currentPageName = SettingsPage.CONTROLS.name
        } else if (currentPage == SettingsPage.HOME) {
            onCloseActivity()
        } else {
            currentPageName = SettingsPage.HOME.name
        }
    }

    BackHandler(onBack = handleBack)

    val pageTitle = when (currentPage) {
        SettingsPage.HOME -> stringResource(R.string.settings)
        SettingsPage.SYSTEM -> stringResource(R.string.set_system_title)
        SettingsPage.VIDEO -> stringResource(R.string.set_video_title)
        SettingsPage.AUDIO -> stringResource(R.string.set_audio_title)
        SettingsPage.CONTROLS -> stringResource(R.string.set_controls_title)
        SettingsPage.GAMEPAD -> stringResource(R.string.ctrl_gamepad)
        SettingsPage.MULTIPLAYER -> stringResource(R.string.set_multiplayer_title)
        SettingsPage.RETROACHIEVEMENTS -> stringResource(R.string.set_ra_title)
        SettingsPage.LIBRARY -> stringResource(R.string.set_library_title)
        SettingsPage.GENERAL -> stringResource(R.string.set_general_title)
        SettingsPage.ABOUT -> stringResource(R.string.set_about_title)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        // STORM DS Header (Icon badge + Title + Version; back button is strictly at the bottom center!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .stormTopSystemBarPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .stormHorizontalSafePadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface2)
                        .border(1.dp, colors.line, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = null,
                        tint = colors.green,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = pageTitle,
                        color = colors.text,
                        fontFamily = SpaceGrotesk,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "STORM GBCA ${BuildConfig.VERSION_NAME.trimStart('v', 'V')}",
                        color = colors.green,
                        fontFamily = WatermelonMono,
                        fontSize = 11.sp,
                    )
                }
            }
            WatermelonRowSeparator()
        }

        // Scrollable vertical body (ZERO horizontal scrolling anywhere!)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .stormHorizontalSafePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            when (currentPage) {
                SettingsPage.HOME -> {
                    // 1. Emulation & Hardware (STORM DS category #1)
                    WatermelonSectionLabel(stringResource(R.string.cat_emulation_hardware))
                    WatermelonCard {
                        SettingsNavRow(Icons.Filled.Memory, stringResource(R.string.set_system_title), stringResource(R.string.set_system_summary)) {
                            currentPageName = SettingsPage.SYSTEM.name
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(Icons.Filled.Videocam, stringResource(R.string.set_video_title), stringResource(R.string.set_video_summary)) {
                            currentPageName = SettingsPage.VIDEO.name
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(Icons.Filled.GraphicEq, stringResource(R.string.set_audio_title), stringResource(R.string.set_audio_summary)) {
                            currentPageName = SettingsPage.AUDIO.name
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(Icons.Filled.Gamepad, stringResource(R.string.set_controls_title), stringResource(R.string.set_controls_summary)) {
                            currentPageName = SettingsPage.CONTROLS.name
                        }
                    }

                    // 2. Features & Tools (STORM DS category #2)
                    WatermelonSectionLabel(stringResource(R.string.cat_features_tools))
                    WatermelonCard {
                        SettingsNavRow(Icons.Filled.Cable, stringResource(R.string.set_multiplayer_title), stringResource(R.string.set_multiplayer_summary)) {
                            currentPageName = SettingsPage.MULTIPLAYER.name
                        }
                        WatermelonRowSeparator()
                        val raUser = GbcaPrefs.getRaUsername()
                        val raSub = if (raUser.isNotBlank() && GbcaPrefs.getRaToken().isNotBlank()) {
                            stringResource(R.string.ra_connected_as, "$raUser (${stringResource(R.string.unit_pts_fmt, GbcaPrefs.getRaPoints())})")
                        } else {
                            stringResource(R.string.ra_not_connected)
                        }
                        SettingsNavRow(Icons.Filled.EmojiEvents, stringResource(R.string.set_ra_title), raSub, Color(0xFFFACC15)) {
                            currentPageName = SettingsPage.RETROACHIEVEMENTS.name
                        }
                    }

                    // 3. Library & Data (STORM DS category #3)
                    WatermelonSectionLabel(stringResource(R.string.cat_library_data))
                    WatermelonCard {
                        SettingsNavRow(Icons.Filled.Folder, stringResource(R.string.set_library_title), stringResource(R.string.set_library_summary)) {
                            currentPageName = SettingsPage.LIBRARY.name
                        }
                    }

                    // 4. App & System (STORM DS category #4)
                    WatermelonSectionLabel(stringResource(R.string.cat_app_system))
                    WatermelonCard {
                        SettingsNavRow(Icons.Filled.Palette, stringResource(R.string.set_general_title), stringResource(R.string.set_general_summary)) {
                            currentPageName = SettingsPage.GENERAL.name
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(Icons.Filled.Info, stringResource(R.string.set_about_title), stringResource(R.string.set_about_summary)) {
                            currentPageName = SettingsPage.ABOUT.name
                        }
                    }
                }

                SettingsPage.SYSTEM -> {
                    // Device Optimization Profile (Old & New Devices)
                    WatermelonSectionLabel(stringResource(R.string.opt_profile_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val recLabel = if (GbcaPrefs.isLowEndDevice) stringResource(R.string.opt_lite) else stringResource(R.string.opt_balanced)
                            Text(
                                text = stringResource(R.string.opt_device_info_fmt, GbcaPrefs.detectedPrimaryAbi, GbcaPrefs.detectedTotalRamMb, recLabel),
                                color = colors.green,
                                fontFamily = WatermelonMono,
                                fontSize = 11.sp,
                            )
                            val activeOpt = GbcaPrefs.getEffectiveOptimizationProfile()
                            val optChoices = listOf(
                                NativeCore.OPT_LITE to stringResource(R.string.opt_lite),
                                NativeCore.OPT_BALANCED to stringResource(R.string.opt_balanced),
                                NativeCore.OPT_PERFORMANCE to stringResource(R.string.opt_performance),
                                NativeCore.OPT_HIGH_ACCURACY to stringResource(R.string.opt_accuracy),
                            )
                            optChoices.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { (id, label) ->
                                        GridSelectChip(label, activeOpt == id, Modifier.weight(1f)) {
                                            if (id == NativeCore.OPT_PERFORMANCE) {
                                                applyMaxPerformanceProfile()
                                            } else {
                                                GbcaPrefs.updateCoreConfig { c ->
                                                    when (id) {
                                                        NativeCore.OPT_LITE -> c.copy(
                                                            optimizationProfile = id,
                                                            rewindBufferMb = 4,
                                                            rewindInterval = 2,
                                                            runAheadFrames = 0,
                                                            audioInterpMode = NativeCore.INTERP_NEAREST,
                                                            lcdGhosting = 0,
                                                            resolutionScale = 1,
                                                        )
                                                        NativeCore.OPT_BALANCED -> c.copy(
                                                            optimizationProfile = id,
                                                            rewindBufferMb = 16,
                                                            rewindInterval = 1,
                                                            audioInterpMode = NativeCore.INTERP_LINEAR,
                                                        )
                                                        else -> c.copy(
                                                            optimizationProfile = id,
                                                            rewindBufferMb = 24,
                                                            rewindInterval = 1,
                                                            audioInterpMode = NativeCore.INTERP_HERMITE,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    WatermelonSectionLabel(stringResource(R.string.set_system_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CoreChoiceRow(stringResource(R.string.sys_core_gb), cfg.preferredCoreGb) { id ->
                                GbcaPrefs.updateCoreConfig { it.copy(preferredCoreGb = id) }
                            }
                            CoreChoiceRow(stringResource(R.string.sys_core_gbc), cfg.preferredCoreGbc) { id ->
                                GbcaPrefs.updateCoreConfig { it.copy(preferredCoreGbc = id) }
                            }

                            val raHardcoreLocked = RetroAchievementsClient.isLoggedIn() && RetroAchievementsClient.isHardcore()
                            var overclockSlider by remember(cfg.cpuOverclockPct, raHardcoreLocked) {
                                mutableFloatStateOf((if (raHardcoreLocked) 100 else cfg.cpuOverclockPct).toFloat())
                            }
                            val displayOverclock = if (raHardcoreLocked) {
                                100
                            } else {
                                ((overclockSlider / 25f).roundToInt() * 25).coerceIn(50, 400)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.sys_overclock), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (raHardcoreLocked) stringResource(R.string.set_overclock_hardcore) else "${displayOverclock}%",
                                    color = if (raHardcoreLocked) Color(0xFFFACC15) else colors.green,
                                    fontFamily = WatermelonMono,
                                    fontSize = 12.sp,
                                )
                            }
                            Slider(
                                value = if (raHardcoreLocked) 100f else overclockSlider,
                                enabled = !raHardcoreLocked,
                                onValueChange = { v ->
                                    if (!raHardcoreLocked) {
                                        overclockSlider = v
                                    }
                                },
                                onValueChangeFinished = {
                                    if (!raHardcoreLocked) {
                                        val snapped = ((overclockSlider / 25f).roundToInt() * 25).coerceIn(50, 400)
                                        overclockSlider = snapped.toFloat()
                                        GbcaPrefs.updateCoreConfig { it.copy(cpuOverclockPct = snapped) }
                                    }
                                },
                                valueRange = 50f..400f,
                                colors = SliderDefaults.colors(thumbColor = colors.green, activeTrackColor = colors.green),
                            )
                            if (raHardcoreLocked) {
                                Text(
                                    text = stringResource(R.string.ra_hardcore_blocked_overclock),
                                    color = Color(0xFFFACC15),
                                    fontSize = 11.sp,
                                )
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.sys_frame_skip), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (cfg.frameSkip == 0) stringResource(R.string.off_label) else "${cfg.frameSkip}", color = colors.green, fontFamily = WatermelonMono, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                (0..4).forEach { fs ->
                                    GridSelectChip("$fs", cfg.frameSkip == fs, Modifier.weight(1f)) {
                                        GbcaPrefs.updateCoreConfig { it.copy(frameSkip = fs) }
                                    }
                                }
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.sys_run_ahead), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("${cfg.runAheadFrames}", color = colors.green, fontFamily = WatermelonMono, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                (0..2).forEach { ra ->
                                    GridSelectChip("$ra", cfg.runAheadFrames == ra, Modifier.weight(1f)) {
                                        GbcaPrefs.updateCoreConfig { it.copy(runAheadFrames = ra) }
                                    }
                                }
                            }

                            SettingsSwitchRow(stringResource(R.string.sys_rewind), cfg.rewindEnabled) { c ->
                                GbcaPrefs.updateCoreConfig { it.copy(rewindEnabled = c) }
                            }
                            SettingsSwitchRow(stringResource(R.string.sys_skip_bios), cfg.skipBiosIntro) { c ->
                                GbcaPrefs.updateCoreConfig { it.copy(skipBiosIntro = c) }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                BiosChip("BIOS GB", cfg.biosGbPath.isNotBlank(), Modifier.weight(1f)) { onPickBios("gb") }
                                BiosChip("BIOS GBC", cfg.biosGbcPath.isNotBlank(), Modifier.weight(1f)) { onPickBios("gbc") }
                                BiosChip("BIOS GBA", cfg.biosGbaPath.isNotBlank(), Modifier.weight(1f)) { onPickBios("gba") }
                            }
                        }
                    }
                }

                SettingsPage.VIDEO -> {
                    val rendererOptions = listOf(
                        StormChoiceOption(title = "OpenGL ES 3.2", enabled = true),
                        StormChoiceOption(title = "Vulkan 1.1+", enabled = vkSupported),
                    )
                    val activeRendererSummary = rendererOptions[cfg.graphicsBackend.coerceIn(0, 1)].title

                    WatermelonSectionLabel(stringResource(R.string.vid_renderer_section))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StormPreferenceCardRow(
                                title = stringResource(R.string.vid_renderer_title),
                                summary = activeRendererSummary,
                                leadingIcon = Icons.Filled.Tv,
                                onClick = { showRendererChoice = true },
                            )

                            // Real Graphics API & GPU Info Card
                            val vkVer = gfxTelemetry.vulkanDeviceApi.ifBlank { gfxTelemetry.vulkanInstanceApi }.ifBlank { "1.1" }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surface2)
                                    .border(1.dp, colors.line, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.vid_gpu_info_title),
                                    color = colors.text2,
                                    fontFamily = WatermelonMono,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (vkGpuName.isNotBlank()) {
                                    Text(
                                        text = vkGpuName,
                                        color = colors.text,
                                        fontFamily = SpaceGrotesk,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.vid_min_gles_fmt, gfxTelemetry.glesVersion),
                                    color = colors.green,
                                    fontFamily = WatermelonMono,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (vkSupported) {
                                        stringResource(R.string.vid_min_vk_fmt, vkVer)
                                    } else {
                                        stringResource(R.string.vid_vk_not_supported)
                                    },
                                    color = if (vkSupported) Color(0xFF22C55E) else colors.text2,
                                    fontFamily = WatermelonMono,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            if (vkSupported || cfg.graphicsBackend == 1) {
                                val installedDrivers = GbcaPrefs.installedVulkanDriversState.value
                                val activeDriverObj = cfg.customVulkanDriverPath.takeIf { it.isNotBlank() }?.let { path ->
                                    installedDrivers.firstOrNull { it.soPath == path }
                                }
                                val activeDriverSub = if (cfg.customVulkanDriverPath.isBlank()) {
                                    stringResource(R.string.vid_driver_active_system)
                                } else {
                                    val name = activeDriverObj?.displayName ?: java.io.File(cfg.customVulkanDriverPath).name
                                    stringResource(R.string.vid_driver_active_custom_fmt, name)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StormPreferenceCardRow(
                                        title = stringResource(R.string.vk_mgr_title),
                                        summary = activeDriverSub,
                                        accentBorder = colors.green.copy(alpha = 0.65f),
                                        modifier = Modifier.weight(1f),
                                        onClick = { showVulkanDriverSheet = true },
                                    )
                                    if (cfg.customVulkanDriverPath.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.red.copy(alpha = 0.2f))
                                                .clickable { VulkanDriverManager.setSystemDriver() }
                                                .padding(horizontal = 10.dp, vertical = 14.dp),
                                        ) {
                                            Text(stringResource(R.string.reset), color = colors.red, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Text(stringResource(R.string.vid_scale), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(1, 2, 3, 4).forEach { sc ->
                                    GridSelectChip("${sc}x", cfg.resolutionScale == sc, Modifier.weight(1f)) {
                                        GbcaPrefs.updateCoreConfig {
                                            val mode = if (sc > 1 && it.upscaleMode == NativeCore.UPSCALE_NONE) NativeCore.UPSCALE_XBRZ else it.upscaleMode
                                            it.copy(resolutionScale = sc, upscaleMode = mode)
                                        }
                                    }
                                }
                            }

                            // 2x3 Upscaler Grid (ZERO horizontal scrolling!)
                            Text(stringResource(R.string.vid_upscaler), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            val upscalers = listOf(
                                NativeCore.UPSCALE_NONE to stringResource(R.string.upscaler_nearest),
                                NativeCore.UPSCALE_XBRZ to stringResource(R.string.upscaler_xbrz),
                                NativeCore.UPSCALE_SCALE_EPX to stringResource(R.string.upscaler_scale2x),
                                NativeCore.UPSCALE_MMPX to stringResource(R.string.upscaler_mmpx),
                                NativeCore.UPSCALE_LCD_HD to stringResource(R.string.upscaler_lcd_hd),
                                NativeCore.UPSCALE_CRT_HD to stringResource(R.string.upscaler_crt_hd),
                            )
                            upscalers.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { (id, title) ->
                                        GridSelectChip(title, cfg.upscaleMode == id, Modifier.weight(1f)) {
                                            GbcaPrefs.updateCoreConfig {
                                                val sc = if (id != NativeCore.UPSCALE_NONE && it.resolutionScale < 2) 2 else it.resolutionScale
                                                it.copy(upscaleMode = id, resolutionScale = sc)
                                            }
                                        }
                                    }
                                }
                            }

                            Text(stringResource(R.string.vid_aspect), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    0 to stringResource(R.string.vid_aspect_orig),
                                    1 to stringResource(R.string.vid_aspect_int),
                                    2 to stringResource(R.string.vid_aspect_full),
                                ).forEach { (id, label) ->
                                    GridSelectChip(label, cfg.aspectMode == id, Modifier.weight(1f)) {
                                        GbcaPrefs.updateCoreConfig { it.copy(aspectMode = id) }
                                    }
                                }
                            }
                        }
                    }

                    // AMD FSR 1/3, RCAS Sharpness & Frame Generation (60 -> 120 FPS)
                    val gbOverlay = GbcaPrefs.gbOverlayState.value
                    val gbcOverlay = GbcaPrefs.gbcOverlayState.value
                    val gbaOverlay = GbcaPrefs.gbaOverlayState.value
                    val activeTabSlangp = when (shaderTabSystem) {
                        ConsoleSystem.GB -> gbOverlay.retroArchShaderPath
                        ConsoleSystem.GBC -> gbcOverlay.retroArchShaderPath
                        ConsoleSystem.GBA -> gbaOverlay.retroArchShaderPath
                    }
                    val anySlangpPath = activeTabSlangp.ifBlank {
                        listOf(gbOverlay.retroArchShaderPath, gbcOverlay.retroArchShaderPath, gbaOverlay.retroArchShaderPath)
                            .firstOrNull { it.isNotBlank() }
                            .orEmpty()
                    }
                    val clearAllSlangp: () -> Unit = {
                        ConsoleSystem.entries.forEach { sys ->
                            GbcaPrefs.updateOverlayProfile(sys) { it.copy(retroArchShaderPath = "") }
                        }
                        runCatching { NativeCore.nativeSetRetroArchShader("") }
                    }
                    val interlock = computeVideoInterlockState(
                        cfg = cfg,
                        activeSlangpPath = anySlangpPath,
                        effectiveFilter = cfg.videoFilter,
                        isVulkan = cfg.graphicsBackend == 1,
                        displayRefreshHz = displayRefreshHz,
                        fsrQualityMode = cfg.fsrQualityMode,
                        fsrSharpness = cfg.fsrSharpness,
                    )

                    WatermelonSectionLabel(stringResource(R.string.vid_fsr_section))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            VideoInterlockBanner(
                                state = interlock,
                                onClearSlangp = clearAllSlangp,
                                onSwitchToBalanced = { applyBalancedProfile() },
                            )

                            Text(stringResource(R.string.vid_builtin_filter), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (interlock.builtinFiltersLocked) {
                                InterlockInlineHint(
                                    message = stringResource(R.string.video_interlock_locked_by_slangp),
                                    actionLabel = stringResource(R.string.video_interlock_clear_slangp),
                                    isWarning = true,
                                    onAction = clearAllSlangp,
                                )
                            }
                            val builtinFilters = listOf(
                                NativeCore.FILTER_RGB_SUBPIXEL to R.string.filter_rgb_subpixel,
                                NativeCore.FILTER_LCD_GRID to R.string.filter_lcd_grid,
                                NativeCore.FILTER_SHARP_BILINEAR to R.string.filter_sharp_bilinear,
                                NativeCore.FILTER_CRT_SCANLINES to R.string.filter_crt_scanlines,
                                NativeCore.FILTER_XBRZ_LITE to R.string.filter_xbrz_lite,
                                NativeCore.FILTER_NEAREST to R.string.filter_nearest,
                                NativeCore.FILTER_BILINEAR to R.string.filter_bilinear,
                                NativeCore.FILTER_FSR1 to R.string.filter_fsr1,
                                NativeCore.FILTER_FSR3 to R.string.filter_fsr3,
                            )
                            builtinFilters.forEach { (filterId, titleRes) ->
                                val selected = cfg.videoFilter == filterId
                                val isFsr3 = filterId == NativeCore.FILTER_FSR3
                                val lockedByMaxPerf = isFsr3 && interlock.isMaxPerformance
                                val rowEnabled = !interlock.builtinFiltersLocked && !lockedByMaxPerf
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(if (rowEnabled) 1f else 0.48f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) colors.green else colors.surface2)
                                        .border(1.dp, if (selected) colors.green else colors.line, RoundedCornerShape(10.dp))
                                        .clickable(enabled = rowEnabled) {
                                            GbcaPrefs.updateCoreConfig { it.copy(videoFilter = filterId) }
                                            ConsoleSystem.entries.forEach { sys ->
                                                GbcaPrefs.updateOverlayProfile(sys) { it.copy(shaderOverlay = filterId, retroArchShaderPath = "") }
                                            }
                                            runCatching { NativeCore.nativeSetRetroArchShader("") }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                ) {
                                    Text(
                                        text = stringResource(titleRes),
                                        color = if (selected) Color(0xFF05060A) else colors.text,
                                        fontFamily = SpaceGrotesk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (lockedByMaxPerf && !interlock.builtinFiltersLocked) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(11.dp))
                                            Text(
                                                text = stringResource(R.string.video_interlock_locked_by_max_perf_tag),
                                                color = Color(0xFFF59E0B),
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }

                            if (interlock.hasActiveSlangp) {
                                InterlockInlineHint(
                                    message = stringResource(R.string.video_interlock_locked_by_slangp),
                                    actionLabel = stringResource(R.string.video_interlock_clear_slangp),
                                    isWarning = true,
                                    onAction = clearAllSlangp,
                                )
                            } else if (!interlock.isFsrFilter) {
                                InterlockInlineHint(message = stringResource(R.string.fsr_interlock_requires_fsr))
                            }
                            val fsrQualities = listOf(
                                NativeCore.FSR_QUALITY_ULTRA to R.string.vid_fsr_q_quality,
                                NativeCore.FSR_QUALITY_QUALITY to R.string.vid_fsr_q_balanced,
                                NativeCore.FSR_QUALITY_BALANCED to R.string.vid_fsr_q_performance,
                                NativeCore.FSR_QUALITY_PERFORMANCE to R.string.vid_fsr_q_ultra,
                            )
                            val activeFsrQualityLabel = stringResource(
                                fsrQualities.getOrElse(cfg.fsrQualityMode.coerceIn(0, 3)) { fsrQualities.first() }.second,
                            )
                            StormPreferenceCardRow(
                                title = stringResource(R.string.vid_fsr_quality),
                                summary = activeFsrQualityLabel,
                                leadingIcon = Icons.Filled.GridView,
                                enabled = !interlock.fsrParamsLocked,
                                onClick = { showFsrQualityChoice = true },
                            )

                            var fsrSharpnessSlider by remember(cfg.fsrSharpness) {
                                mutableFloatStateOf(cfg.fsrSharpness.toFloat())
                            }
                            Column(modifier = Modifier.fillMaxWidth().alpha(if (interlock.fsrParamsLocked) 0.48f else 1f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(R.string.vid_fsr_sharpness), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${fsrSharpnessSlider.roundToInt().coerceIn(0, 100)}%", color = colors.green, fontFamily = WatermelonMono, fontSize = 12.sp)
                                }
                                Slider(
                                    value = fsrSharpnessSlider,
                                    onValueChange = { v -> fsrSharpnessSlider = v },
                                    onValueChangeFinished = {
                                        val clamped = fsrSharpnessSlider.roundToInt().coerceIn(0, 100)
                                        fsrSharpnessSlider = clamped.toFloat()
                                        GbcaPrefs.updateCoreConfig { it.copy(fsrSharpness = clamped) }
                                    },
                                    enabled = !interlock.fsrParamsLocked,
                                    valueRange = 0f..100f,
                                    colors = SliderDefaults.colors(thumbColor = colors.green, activeTrackColor = colors.green),
                                )
                            }

                            val frameGenEnabled = !interlock.frameGenLocked
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (frameGenEnabled) 1f else 0.48f)
                                    .clickable(enabled = frameGenEnabled) {
                                        GbcaPrefs.updateCoreConfig { it.copy(frameGenerationEnabled = !cfg.frameGenerationEnabled) }
                                    }
                                    .padding(vertical = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(stringResource(R.string.vid_frame_gen_title), color = colors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = stringResource(
                                            if (interlock.frameGenLocked) R.string.video_interlock_frame_gen_locked_max_perf
                                            else R.string.vid_frame_gen_sub
                                        ),
                                        color = if (interlock.frameGenLocked) Color(0xFFF59E0B) else colors.text2,
                                        fontSize = 11.sp,
                                    )
                                }
                                WatermelonSwitch(
                                    checked = cfg.frameGenerationEnabled && frameGenEnabled,
                                    enabled = frameGenEnabled,
                                    onCheckedChange = { c ->
                                        GbcaPrefs.updateCoreConfig { it.copy(frameGenerationEnabled = c) }
                                    },
                                )
                            }
                            if (interlock.showVulkanLowHzWarning) {
                                InterlockInlineHint(
                                    message = stringResource(R.string.video_interlock_frame_gen_vulkan_hz_warn),
                                    isWarning = true,
                                )
                            }
                        }
                    }

                    // 3D Depth, Effects and Color section (1:1 STORM DS)
                    val depthModeResList = listOf(
                        R.string.vid_depth3d_mode_off,
                        R.string.vid_depth3d_mode_gyro,
                        R.string.vid_depth3d_mode_anaglyph,
                        R.string.vid_depth3d_mode_sbs,
                    )
                    WatermelonSectionLabel(stringResource(R.string.vid_depth3d_section))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StormPreferenceCardRow(
                                title = stringResource(R.string.vid_depth3d_mode_title),
                                summary = stringResource(depthModeResList[cfg.depth3dMode.coerceIn(0, 3)]),
                                leadingIcon = Icons.Filled.GridView,
                                onClick = { showDepth3dModeChoice = true },
                            )
                            if (cfg.depth3dMode != 0) {
                                StormPreferenceCardRow(
                                    title = stringResource(R.string.vid_depth3d_strength_title),
                                    summary = "${cfg.depth3dStrength}%",
                                    leadingIcon = Icons.Filled.GridView,
                                    onClick = { showDepth3dStrengthChoice = true },
                                )
                            }
                        }
                    }

                    // RetroArch Shaders (Clean vertical list - ZERO horizontal scrolling!)
                    WatermelonSectionLabel(stringResource(R.string.vid_shaders))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = stringResource(if (librashaderReady) R.string.set_librashader_active else R.string.set_librashader_fallback),
                                    color = if (librashaderReady) Color(0xFF22C55E) else colors.text2,
                                    fontFamily = WatermelonMono,
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.greenDim)
                                        .border(1.dp, colors.green, RoundedCornerShape(8.dp))
                                        .clickable { onImportShader(shaderTabSystem) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(stringResource(R.string.vid_import_shader), color = colors.green, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ConsoleSystem.entries.forEach { sys ->
                                    GridSelectChip(sys.label, sys == shaderTabSystem, Modifier.weight(1f)) {
                                        shaderTabSystem = sys
                                    }
                                }
                            }

                            val activeShaderPath = when (shaderTabSystem) {
                                ConsoleSystem.GB -> gbOverlay.retroArchShaderPath
                                ConsoleSystem.GBC -> gbcOverlay.retroArchShaderPath
                                ConsoleSystem.GBA -> gbaOverlay.retroArchShaderPath
                            }
                            val shaderTabInterlock = computeVideoInterlockState(
                                cfg = cfg,
                                activeSlangpPath = activeShaderPath,
                                effectiveFilter = cfg.videoFilter,
                                isVulkan = cfg.graphicsBackend == 1,
                                displayRefreshHz = displayRefreshHz,
                                fsrQualityMode = cfg.fsrQualityMode,
                                fsrSharpness = cfg.fsrSharpness,
                            )
                            VideoInterlockBanner(
                                state = shaderTabInterlock,
                                compact = true,
                                onClearSlangp = {
                                    GbcaPrefs.updateOverlayProfile(shaderTabSystem) { it.copy(retroArchShaderPath = "") }
                                    runCatching { NativeCore.nativeSetRetroArchShader("") }
                                },
                                onSwitchToBalanced = { applyBalancedProfile() },
                            )
                            shaderPresets.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { preset ->
                                        val presetLabel = if (preset.displayNameRes != 0) stringResource(preset.displayNameRes) else preset.displayName
                                        GridSelectChip(presetLabel, activeShaderPath == preset.path, Modifier.weight(1f)) {
                                            GbcaPrefs.updateOverlayProfile(shaderTabSystem) { it.copy(retroArchShaderPath = preset.path) }
                                            runCatching { NativeCore.nativeSetRetroArchShader(preset.path) }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                SettingsPage.AUDIO -> {
                    WatermelonSectionLabel(stringResource(R.string.set_audio_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingsSwitchRow(stringResource(R.string.aud_mute), cfg.audioMuted) { m ->
                                GbcaPrefs.updateCoreConfig { it.copy(audioMuted = m) }
                            }
                            var masterVolSlider by remember(cfg.masterVolume) {
                                mutableFloatStateOf(cfg.masterVolume)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.aud_master), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("${(masterVolSlider * 100).roundToInt()}%", color = colors.green, fontFamily = WatermelonMono, fontSize = 12.sp)
                            }
                            Slider(
                                value = masterVolSlider,
                                onValueChange = { v -> masterVolSlider = v },
                                onValueChangeFinished = {
                                    GbcaPrefs.updateCoreConfig { it.copy(masterVolume = masterVolSlider) }
                                },
                                valueRange = 0f..1.5f,
                                colors = SliderDefaults.colors(thumbColor = colors.green, activeTrackColor = colors.green),
                            )

                            Text(stringResource(R.string.aud_highpass), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    NativeCore.HIGHPASS_OFF to stringResource(R.string.off_label),
                                    NativeCore.HIGHPASS_ACCURATE to stringResource(R.string.aud_hp_accurate),
                                    NativeCore.HIGHPASS_REMOVE_DC to stringResource(R.string.aud_hp_dc),
                                ).forEach { (id, label) ->
                                    GridSelectChip(label, cfg.audioHighpassMode == id, Modifier.weight(1f)) {
                                        GbcaPrefs.updateCoreConfig { it.copy(audioHighpassMode = id) }
                                    }
                                }
                            }

                            SettingsSwitchRow(stringResource(R.string.aud_drc), cfg.dynamicRateControl) { c ->
                                GbcaPrefs.updateCoreConfig { it.copy(dynamicRateControl = c) }
                            }
                        }
                    }
                }

                SettingsPage.CONTROLS -> {
                    ConsoleSystem.entries.forEach { sys ->
                        val ov = when (sys) {
                            ConsoleSystem.GB -> GbcaPrefs.gbOverlayState.value
                            ConsoleSystem.GBC -> GbcaPrefs.gbcOverlayState.value
                            ConsoleSystem.GBA -> GbcaPrefs.gbaOverlayState.value
                        }
                        val sectionTitleRes = when (sys) {
                            ConsoleSystem.GB -> R.string.ctrl_section_gb
                            ConsoleSystem.GBC -> R.string.ctrl_section_gbc
                            ConsoleSystem.GBA -> R.string.ctrl_section_gba
                        }
                        WatermelonSectionLabel(stringResource(sectionTitleRes))
                        WatermelonCard {
                            SettingsNavRow(
                                icon = Icons.Filled.AspectRatio,
                                title = stringResource(R.string.ctrl_screen_fmt, sys.label),
                                subtitle = if (ov.portraitScreen.useCustom || ov.landscapeScreen.useCustom) stringResource(R.string.screen_preset_custom) else stringResource(R.string.auto),
                            ) { onOpenLayoutEditor(sys) }
                            WatermelonRowSeparator()
                            SettingsNavRow(
                                icon = Icons.Filled.Devices,
                                title = stringResource(R.string.ctrl_skin_fmt, sys.label),
                                subtitle = "${GbcaSkinId.fromKey(GbcaPrefs.getSkinKey(sys), sys).localizedLabel()} (${GbcaPrefs.getSkinDimming(sys)}%)",
                            ) { skinDialogSystem = sys }
                            WatermelonRowSeparator()
                            SettingsNavRow(
                                icon = Icons.Filled.Gamepad,
                                title = stringResource(R.string.ctrl_overlay_fmt, sys.label),
                                subtitle = ButtonThemeManager.resolve(ov.buttonStyle).localizedLabel(),
                            ) { overlayDialogSystem = sys }
                            WatermelonRowSeparator()
                            SettingsSwitchSubRow(
                                title = stringResource(R.string.overlay_use_analog_stick),
                                subtitle = stringResource(R.string.overlay_use_analog_stick_sub),
                                checked = ov.useAnalogStick,
                            ) { c ->
                                GbcaPrefs.updateOverlayProfile(sys) { it.copy(useAnalogStick = c) }
                            }
                        }
                    }

                    WatermelonSectionLabel(stringResource(R.string.ctrl_gamepad))
                    WatermelonCard {
                        SettingsNavRow(
                            icon = Icons.Filled.Gamepad,
                            title = stringResource(R.string.ctrl_gamepad),
                            subtitle = stringResource(R.string.ctrl_gamepad_sub),
                        ) { currentPageName = SettingsPage.GAMEPAD.name }
                    }
                }

                SettingsPage.GAMEPAD -> {
                    PhysicalInputSetupContent(
                        awaitingAction = awaitingAction,
                        onStartBind = onStartBindKey,
                        onCancelBind = onCancelBindKey,
                    )
                }

                SettingsPage.MULTIPLAYER -> {
                    MultiplayerPanelContent(nativeHandle = 0L)
                }

                SettingsPage.RETROACHIEVEMENTS -> {
                    RetroAchievementsSettingsContent()
                }

                SettingsPage.LIBRARY -> {
                    // ROM Folders Management (multi-folder list + add/remove, matching STORM DS)
                    val romFolders = GbcaPrefs.romFoldersState.value
                    WatermelonSectionLabel(stringResource(R.string.rom_folders_section))
                    WatermelonCard {
                        if (romFolders.isEmpty()) {
                            Text(
                                text = stringResource(R.string.rom_folders_empty),
                                color = colors.text2,
                                fontSize = 12.5.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            )
                        } else {
                            romFolders.forEachIndexed { idx, uriStr ->
                                if (idx > 0) WatermelonRowSeparator()
                                val internalStorageLabel = stringResource(R.string.set_storage_internal)
                                val sdStorageLabel = stringResource(R.string.set_storage_sd)
                                val (folderTitle, folderSubtitle) = remember(uriStr, internalStorageLabel, sdStorageLabel) {
                                    formatSafFolderLabel(uriStr, internalStorageLabel, sdStorageLabel)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.green.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Filled.Folder,
                                            contentDescription = null,
                                            tint = colors.green,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = folderTitle,
                                            color = colors.text,
                                            fontFamily = SpaceGrotesk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = folderSubtitle,
                                            color = colors.text2,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching {
                                                context.contentResolver.releasePersistableUriPermission(
                                                    Uri.parse(uriStr),
                                                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                                                )
                                            }
                                            GbcaPrefs.removeRomFolder(uriStr)
                                        },
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = stringResource(R.string.remove_rom_folder),
                                            tint = colors.red,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(
                            icon = Icons.Filled.CreateNewFolder,
                            title = stringResource(R.string.add_rom_folder),
                            subtitle = stringResource(R.string.rom_folders_count_fmt, romFolders.size),
                        ) { onAddRomFolder() }
                    }

                    // Independent Cover Sources (ALL OFF BY DEFAULT - STORM DS Parity!)
                    WatermelonSectionLabel(stringResource(R.string.sec_covers))
                    WatermelonCard {
                        SettingsSwitchSubRow(
                            title = stringResource(R.string.toggle_libretro_covers),
                            subtitle = stringResource(R.string.toggle_libretro_covers_sub),
                            checked = cfg.showLibretroCovers,
                        ) { c -> GbcaPrefs.updateCoreConfig { it.copy(showLibretroCovers = c) } }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(
                            title = stringResource(R.string.toggle_ra_covers),
                            subtitle = stringResource(R.string.toggle_ra_covers_sub),
                            checked = cfg.showRaCovers,
                        ) { c -> GbcaPrefs.updateCoreConfig { it.copy(showRaCovers = c) } }
                        WatermelonRowSeparator()
                        SettingsNavRow(
                            icon = Icons.Filled.DeleteSweep,
                            title = stringResource(R.string.clear_cover_cache),
                            subtitle = "Libretro + RetroAchievements",
                        ) {
                            val removed = BoxArtRepository.clearAllCachedCovers(context)
                            GbcaPrefs.coverCacheGenState.value++
                            Toast.makeText(context, context.getString(R.string.toast_covers_cleared, removed), Toast.LENGTH_SHORT).show()
                        }
                    }

                    // Independent Card Badges (ALL OFF BY DEFAULT - STORM DS Parity!)
                    WatermelonSectionLabel(stringResource(R.string.sec_badges))
                    WatermelonCard {
                        SettingsSwitchSubRow(stringResource(R.string.toggle_platform_badge), "", cfg.showPlatformBadge) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(showPlatformBadge = c) }
                        }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(stringResource(R.string.toggle_region_badge), "", cfg.showRegionBadge) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(showRegionBadge = c) }
                        }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(stringResource(R.string.toggle_hw_badges), "", cfg.showHardwareBadges) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(showHardwareBadges = c) }
                        }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(stringResource(R.string.toggle_ra_badge), "", cfg.showRaBadge) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(showRaBadge = c) }
                        }
                    }

                    WatermelonSectionLabel(stringResource(R.string.card_style_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    "3d_boxart" to stringResource(R.string.card_style_3d),
                                    "glassmorphism" to stringResource(R.string.card_style_glass),
                                    "flat_minimal" to stringResource(R.string.card_style_minimal),
                                ).forEach { (k, label) ->
                                    GridSelectChip(label, AppThemeManager.cardStyleState.value == k, Modifier.weight(1f)) {
                                        AppThemeManager.updateCardStyle(context, k)
                                    }
                                }
                            }
                            Text(stringResource(R.string.display_name_mode), color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GridSelectChip(stringResource(R.string.display_name_file), cfg.romDisplayNameMode == 0, Modifier.weight(1f)) {
                                    GbcaPrefs.updateCoreConfig { it.copy(romDisplayNameMode = 0) }
                                }
                                GridSelectChip(stringResource(R.string.display_name_header), cfg.romDisplayNameMode == 1, Modifier.weight(1f)) {
                                    GbcaPrefs.updateCoreConfig { it.copy(romDisplayNameMode = 1) }
                                }
                            }
                        }
                    }
                }

                SettingsPage.GENERAL -> {
                    // 9 English Themes in clean 3x3 grid (ZERO horizontal scrolling!)
                    WatermelonSectionLabel(stringResource(R.string.themes_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Theme.entries.chunked(3).forEach { rowThemes ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowThemes.forEach { t ->
                                        GridSelectChip(t.displayName, AppThemeManager.themeState.value == t, Modifier.weight(1f)) {
                                            AppThemeManager.updateTheme(context, t)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 12 Accents in clean wrapped grid (ZERO horizontal scrolling!)
                    WatermelonSectionLabel(stringResource(R.string.accents_title))
                    WatermelonCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ACCENT_PRESETS.chunked(5).forEach { rowPresets ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    rowPresets.forEach { preset ->
                                        val selected = AppThemeManager.accentColorState.value == preset.key
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(preset.previewColor)
                                                .border(if (selected) 3.dp else 1.5.dp, if (selected) colors.text else colors.line, CircleShape)
                                                .clickable { AppThemeManager.updateAccent(context, preset.key) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 10 Languages in clean 2-column grid (ZERO horizontal scrolling!)
                    WatermelonSectionLabel(stringResource(R.string.language_title))
                    WatermelonCard {
                        val langs = listOf(
                            "system" to stringResource(R.string.language_system),
                            "en" to "English",
                            "ru" to "Русский",
                            "de" to "Deutsch",
                            "fr" to "Français",
                            "es" to "Español",
                            "it" to "Italiano",
                            "pt-BR" to "Português (BR)",
                            "ja" to "日本語",
                            "zh-Hans" to "简体中文",
                            "ko" to "한국어",
                            "hi" to "हिन्दी",
                        )
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            langs.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { (tag, label) ->
                                        GridSelectChip(label, cfg.appLanguage == tag, Modifier.weight(1f)) {
                                            GbcaPrefs.updateCoreConfig { it.copy(appLanguage = tag) }
                                            GbcaPrefs.applyAppLanguage(tag)
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Screen Orientation Lock (STORM DS 8.9.9 parity)
                    WatermelonSectionLabel(stringResource(R.string.app_orientation_title))
                    WatermelonCard {
                        val currentOrientation = AppOrientation.fromPrefValue(cfg.appOrientation)
                        val orientationOptions = listOf(
                            AppOrientation.AUTO to stringResource(R.string.app_orientation_auto),
                            AppOrientation.PORTRAIT to stringResource(R.string.app_orientation_portrait),
                            AppOrientation.LANDSCAPE to stringResource(R.string.app_orientation_landscape),
                        )
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.app_orientation_summary),
                                color = colors.text2,
                                fontSize = 11.5.sp,
                            )
                            orientationOptions.forEach { (option, label) ->
                                GridSelectChip(
                                    label = label,
                                    selected = currentOrientation == option,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    AppOrientationManager.applyAll(option)
                                }
                            }
                        }
                    }

                    WatermelonSectionLabel(stringResource(R.string.cat_app_system))
                    WatermelonCard {
                        SettingsNavRow(
                            icon = Icons.Filled.Restore,
                            title = stringResource(R.string.export_backup),
                            subtitle = stringResource(R.string.export_backup_sub),
                        ) { onExportBackup() }
                    }
                }

                SettingsPage.ABOUT -> {
                    val cleanCoreVer = runCatching { NativeCore.nativeVersion() }
                        .getOrDefault(cleanAppVer)
                        .trim()
                        .removePrefix("v")
                        .removePrefix("V")
                    WatermelonSectionLabel("STORM GBCA")
                    WatermelonCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("STORM GBCA $cleanAppVer", color = colors.text, fontFamily = SpaceGrotesk, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text("mGBA + SameBoy + rcheevos + librashader + Oboe", color = colors.green, fontFamily = WatermelonMono, fontSize = 11.5.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(R.string.set_android_ver_fmt, Build.VERSION.RELEASE, Build.VERSION.SDK_INT), color = colors.text2, fontFamily = WatermelonMono, fontSize = 11.5.sp)
                            Text(stringResource(R.string.set_abi_ram_fmt, GbcaPrefs.detectedPrimaryAbi, GbcaPrefs.detectedTotalRamMb), color = colors.text2, fontFamily = WatermelonMono, fontSize = 11.5.sp)
                            Text(stringResource(R.string.set_core_ver_fmt, cleanCoreVer), color = colors.text2, fontFamily = WatermelonMono, fontSize = 11.5.sp)
                        }
                    }

                    // STORM 3DS Updates section parity (pref_about.xml category_updates)
                    WatermelonSectionLabel(stringResource(R.string.pref_cat_updates))
                    WatermelonCard {
                        SettingsNavRow(
                            icon = Icons.Filled.Refresh,
                            title = stringResource(R.string.check_updates),
                            subtitle = updateStatus ?: stringResource(R.string.check_updates_summary),
                        ) {
                            runManualUpdateCheck()
                        }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(
                            title = stringResource(R.string.auto_check_updates),
                            subtitle = stringResource(R.string.auto_check_updates_summary),
                            checked = cfg.autoCheckUpdates,
                        ) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(autoCheckUpdates = c) }
                        }
                        if (cfg.autoCheckUpdates) {
                            WatermelonRowSeparator()
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.update_channel_title),
                                    color = colors.text,
                                    fontFamily = SpaceGrotesk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    GridSelectChip(
                                        label = stringResource(R.string.update_channel_stable),
                                        selected = cfg.updateChannel != "beta",
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        GbcaPrefs.updateCoreConfig { it.copy(updateChannel = "stable") }
                                    }
                                    GridSelectChip(
                                        label = stringResource(R.string.update_channel_beta),
                                        selected = cfg.updateChannel == "beta",
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        GbcaPrefs.updateCoreConfig { it.copy(updateChannel = "beta") }
                                    }
                                }
                            }
                        }
                        WatermelonRowSeparator()
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.update_source_default),
                                color = colors.text,
                                fontFamily = SpaceGrotesk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                GridSelectChip(
                                    label = stringResource(R.string.update_source_auto),
                                    selected = cfg.updateSourcePref == "auto",
                                    modifier = Modifier.weight(0.75f),
                                ) {
                                    GbcaPrefs.updateCoreConfig { it.copy(updateSourcePref = "auto") }
                                }
                                GridSelectChip(
                                    label = "STORM GAMES WORLD",
                                    selected = cfg.updateSourcePref == "storm",
                                    modifier = Modifier.weight(1.35f),
                                ) {
                                    GbcaPrefs.updateCoreConfig { it.copy(updateSourcePref = "storm") }
                                }
                                GridSelectChip(
                                    label = "GitHub",
                                    selected = cfg.updateSourcePref == "github",
                                    modifier = Modifier.weight(0.8f),
                                ) {
                                    GbcaPrefs.updateCoreConfig { it.copy(updateSourcePref = "github") }
                                }
                            }
                        }
                        WatermelonRowSeparator()
                        SettingsSwitchSubRow(
                            title = stringResource(R.string.auto_check_game_updates),
                            subtitle = stringResource(R.string.auto_check_game_updates_sub),
                            checked = cfg.autoCheckGameUpdates,
                        ) { c ->
                            GbcaPrefs.updateCoreConfig { it.copy(autoCheckGameUpdates = c) }
                        }
                    }

                    WatermelonSectionLabel(stringResource(R.string.about_legal_section))
                    WatermelonCard {
                        SettingsNavRow(
                            icon = Icons.Filled.Info,
                            title = stringResource(R.string.about_privacy_policy),
                            subtitle = stringResource(R.string.about_privacy_policy_sub),
                        ) {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/ReiKatari/STORM_GBCA/blob/main/PRIVACY_POLICY.md"),
                                    ),
                                )
                            }
                        }
                        WatermelonRowSeparator()
                        SettingsNavRow(
                            icon = Icons.Filled.Info,
                            title = stringResource(R.string.about_third_party_licenses),
                            subtitle = stringResource(R.string.about_third_party_licenses_sub),
                        ) {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/ReiKatari/STORM_GBCA/blob/main/THIRD_PARTY_LICENSES.md"),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // STORM DS Identical Bottom-Centered Circular Back Button Footer
        StormBottomBackBar(
            onBack = handleBack,
            backgroundColor = colors.bg,
            showDivider = true,
            applyNavigationBarPadding = true,
        )
    }

    skinDialogSystem?.let { sys ->
        ConsoleSkinPickerDialog(initialSystem = sys, onDismiss = { skinDialogSystem = null })
    }

    overlayDialogSystem?.let { sys ->
        OverlayPickerDialog(initialSystem = sys, onDismiss = { overlayDialogSystem = null })
    }

    if (showVulkanDriverSheet) {
        VulkanDriverManagerSheet(onDismiss = { showVulkanDriverSheet = false })
    }

    if (showRendererChoice) {
        StormSettingsChoiceDialog(
            title = stringResource(R.string.vid_renderer_title),
            icon = Icons.Filled.Tv,
            options = listOf(
                StormChoiceOption(title = "OpenGL ES 3.2", enabled = true),
                StormChoiceOption(title = "Vulkan 1.1+", enabled = vkSupported),
            ),
            selectedIndex = cfg.graphicsBackend.coerceIn(0, 1),
            onSelect = { idx -> GbcaPrefs.updateCoreConfig { it.copy(graphicsBackend = idx) } },
            onDismiss = { showRendererChoice = false },
        )
    }

    if (showFsrQualityChoice) {
        StormSettingsChoiceDialog(
            title = stringResource(R.string.vid_fsr_quality),
            icon = Icons.Filled.GridView,
            options = listOf(
                StormChoiceOption(title = stringResource(R.string.vid_fsr_q_quality)),
                StormChoiceOption(title = stringResource(R.string.vid_fsr_q_balanced)),
                StormChoiceOption(title = stringResource(R.string.vid_fsr_q_performance)),
                StormChoiceOption(title = stringResource(R.string.vid_fsr_q_ultra)),
            ),
            selectedIndex = cfg.fsrQualityMode.coerceIn(0, 3),
            onSelect = { idx -> GbcaPrefs.updateCoreConfig { it.copy(fsrQualityMode = idx) } },
            onDismiss = { showFsrQualityChoice = false },
        )
    }

    if (showDepth3dModeChoice) {
        StormSettingsChoiceDialog(
            title = stringResource(R.string.vid_depth3d_mode_title),
            icon = Icons.Filled.GridView,
            options = listOf(
                StormChoiceOption(title = stringResource(R.string.vid_depth3d_mode_off)),
                StormChoiceOption(title = stringResource(R.string.vid_depth3d_mode_gyro)),
                StormChoiceOption(title = stringResource(R.string.vid_depth3d_mode_anaglyph)),
                StormChoiceOption(title = stringResource(R.string.vid_depth3d_mode_sbs)),
            ),
            selectedIndex = cfg.depth3dMode.coerceIn(0, 3),
            onSelect = { idx -> GbcaPrefs.updateCoreConfig { it.copy(depth3dMode = idx) } },
            onDismiss = { showDepth3dModeChoice = false },
        )
    }

    if (showDepth3dStrengthChoice) {
        val strengths = listOf(25, 50, 75, 100)
        val selIdx = strengths.indexOf(cfg.depth3dStrength).let { if (it >= 0) it else 1 }
        StormSettingsChoiceDialog(
            title = stringResource(R.string.vid_depth3d_strength_title),
            icon = Icons.Filled.GridView,
            options = strengths.map { pct -> StormChoiceOption(title = "$pct%") },
            selectedIndex = selIdx,
            onSelect = { idx ->
                val chosen = strengths.getOrElse(idx) { 50 }
                GbcaPrefs.updateCoreConfig { it.copy(depth3dStrength = chosen) }
            },
            onDismiss = { showDepth3dStrengthChoice = false },
        )
    }

    val hostActivity = remember(context) { context.findComponentActivity() }
    val showProgModal = activeProgressVersion != null &&
        !sessionBackgrounded &&
        sessionDownloadState !is UpdateDownloadState.Idle

    if (showProgModal) {
        StormUpdateProgressDialog(
            version = activeProgressVersion ?: foundUpdate?.primary?.version.orEmpty(),
            downloadState = sessionDownloadState,
            onMoveToBackground = { StormUpdateSession.moveToBackground() },
            onCancelDownload = {
                StormUpdateSession.cancelDownload()
                activeProgressVersion = null
            },
            onInstallApk = { apk ->
                val act = hostActivity
                if (act != null) {
                    StormUpdateMirrorClient.installApkWithPermissionCheck(act, apk)
                } else {
                    StormUpdateMirrorClient.installApk(context, apk)
                }
            },
        )
    } else {
        foundUpdate?.let { res ->
            StormUpdateDialog(
                release = res.primary,
                stormRelease = res.stormRelease,
                githubRelease = res.githubRelease,
                preferredSource = cfg.updateSourcePref,
                downloadState = sessionDownloadState,
                onStartDownload = { selectedRel ->
                    activeProgressVersion = selectedRel.version
                    foundUpdate = null
                    StormUpdateSession.startDownload(context, res, selectedRel)
                },
                onInstallApk = { apk ->
                    val act = hostActivity
                    if (act != null) {
                        StormUpdateMirrorClient.installApkWithPermissionCheck(act, apk)
                    } else {
                        StormUpdateMirrorClient.installApk(context, apk)
                    }
                },
                onSkipVersion = {
                    GbcaPrefs.setSkippedUpdateVersion(res.primary.version)
                    foundUpdate = null
                },
                onDismiss = { foundUpdate = null },
            )
        }
    }

    updateInfoDialog?.let { (infoMode, infoMsg) ->
        StormUpdateInfoDialog(
            mode = infoMode,
            message = infoMsg,
            onRetry = if (infoMode == StormUpdateInfoMode.ERROR) runManualUpdateCheck else null,
            onDismiss = { updateInfoDialog = null },
        )
    }
}

@Composable
private fun GridSelectChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = watermelon
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.green else colors.surface2)
            .border(1.dp, if (selected) colors.green else colors.line, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (!enabled) colors.text2.copy(alpha = 0.45f) else if (selected) Color(0xFF05060A) else colors.text,
            fontFamily = SpaceGrotesk,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SettingsSwitchRow(title: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    val colors = watermelon
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChanged(!checked) }
            .padding(vertical = 4.dp),
    ) {
        Text(title, color = colors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        WatermelonSwitch(checked = checked, onCheckedChange = onChanged)
    }
}

@Composable
private fun SettingsSwitchSubRow(title: String, subtitle: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    val colors = watermelon
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChanged(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = colors.text2, fontSize = 11.5.sp)
            }
        }
        Spacer(Modifier.width(12.dp))
        WatermelonSwitch(checked = checked, onCheckedChange = onChanged)
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val colors = watermelon
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background((iconTint ?: colors.green).copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint ?: colors.green, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.text, fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = colors.text2, fontSize = 11.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = colors.text2, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CoreChoiceRow(title: String, selected: Int, onSelect: (Int) -> Unit) {
    val colors = watermelon
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GridSelectChip("mGBA", selected == NativeCore.CORE_MGBA, Modifier.weight(1f)) { onSelect(NativeCore.CORE_MGBA) }
            GridSelectChip("SameBoy", selected == NativeCore.CORE_SAMEBOY, Modifier.weight(1f)) { onSelect(NativeCore.CORE_SAMEBOY) }
        }
    }
}

@Composable
private fun BiosChip(label: String, loaded: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = watermelon
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (loaded) colors.greenDim else colors.surface2)
            .border(1.dp, if (loaded) colors.green else colors.line, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (loaded) stringResource(R.string.bios_ok_fmt, label) else label,
            color = if (loaded) colors.green else colors.text,
            fontFamily = WatermelonMono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun actionLabelRes(action: PhysicalAction): Int = when (action) {
    PhysicalAction.UP -> R.string.key_up
    PhysicalAction.DOWN -> R.string.key_down
    PhysicalAction.LEFT -> R.string.key_left
    PhysicalAction.RIGHT -> R.string.key_right
    PhysicalAction.A -> R.string.key_a
    PhysicalAction.B -> R.string.key_b
    PhysicalAction.L -> R.string.key_l
    PhysicalAction.R -> R.string.key_r
    PhysicalAction.START -> R.string.key_start
    PhysicalAction.SELECT -> R.string.key_select
    PhysicalAction.FAST_FORWARD -> R.string.key_ff
    PhysicalAction.REWIND -> R.string.key_rewind
    PhysicalAction.QUICK_SAVE -> R.string.key_qsave
    PhysicalAction.QUICK_LOAD -> R.string.key_qload
    PhysicalAction.SOLAR_UP -> R.string.key_solar_up
    PhysicalAction.SOLAR_DOWN -> R.string.key_solar_down
}

private fun formatSafFolderLabel(
    uriString: String,
    internalLabel: String,
    sdLabel: String,
): Pair<String, String> {
    val decoded = Uri.decode(uriString)
    val afterTree = decoded.substringAfter("/tree/", decoded).substringBefore("/document/")
    val colonIdx = afterTree.indexOf(':')
    if (colonIdx >= 0) {
        val volume = afterTree.substring(0, colonIdx)
        val relPath = afterTree.substring(colonIdx + 1).trim('/')
        val storageLabel = if (volume.equals("primary", ignoreCase = true)) internalLabel else sdLabel
        if (relPath.isEmpty()) {
            return storageLabel to storageLabel
        }
        val segments = relPath.split('/').filter { it.isNotBlank() }
        val title = segments.lastOrNull() ?: storageLabel
        val fullPath = (listOf(storageLabel) + segments).joinToString(" / ")
        return title to fullPath
    }
    val fallback = afterTree.substringAfterLast('/').ifBlank { decoded }
    return fallback to afterTree
}
