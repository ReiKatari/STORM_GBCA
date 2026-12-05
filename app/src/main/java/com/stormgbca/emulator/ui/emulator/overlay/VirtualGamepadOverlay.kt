package com.stormgbca.emulator.ui.emulator.overlay

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stormgbca.emulator.model.ConsoleSystem
import com.stormgbca.emulator.model.OverlayLayoutPreset
import com.stormgbca.emulator.model.SystemOverlayProfile
import com.stormgbca.emulator.ui.theme.SpaceGrotesk
import com.stormgbca.emulator.ui.theme.WatermelonMono
import ru.stormgames.gbca.NativeCore
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val DPAD_DIRECTION_MASK =
    NativeCore.KEY_UP or NativeCore.KEY_DOWN or NativeCore.KEY_LEFT or NativeCore.KEY_RIGHT

private fun resolveVibrator(context: Context): Vibrator? = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}.getOrNull()

private fun triggerHapticTick(vibrator: Vibrator?, enabled: Boolean) {
    if (!enabled || vibrator == null) return
    runCatching {
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(14L, 90))
        }
    }
}

private enum class QuickActionId {
    REWIND,
    FAST_FORWARD,
    QUICK_SAVE,
    QUICK_LOAD,
    MENU,
}

data class ResolvedControlRects(
    val dpadCenter: Offset,
    val dpadRadius: Float,
    val btnACenter: Offset,
    val btnBCenter: Offset,
    val btnRadius: Float,
    val turboACenter: Offset,
    val turboBCenter: Offset,
    val turboBtnRadius: Float,
    val selectCenter: Offset,
    val startCenter: Offset,
    val pillW: Float,
    val pillH: Float,
    val shoulderLCenter: Offset,
    val shoulderRCenter: Offset,
    val shoulderW: Float,
    val shoulderH: Float,
    val btnCCenter: Offset,
    val btnCRadius: Float,
    val powerCenter: Offset,
    val shakeCenter: Offset,
    val menuCenter: Offset,
    val rewindCenter: Offset,
    val fastForwardCenter: Offset,
    val quickSaveCenter: Offset,
    val quickLoadCenter: Offset,
    val quickBtnRadius: Float,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun VirtualGamepadOverlay(
    system: ConsoleSystem,
    profile: SystemOverlayProfile,
    fastForwardActive: Boolean,
    onKeyMaskChanged: (Int) -> Unit,
    onQuickSave: () -> Unit,
    onQuickLoad: () -> Unit,
    onToggleFastForward: () -> Unit,
    onRewindTap: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
    onTurboMaskChanged: (Int) -> Unit = {},
    hideGameplayControls: Boolean = false,
) {
    val context = LocalContext.current
    val vibrator = remember(context) { resolveVibrator(context) }
    val style = remember(profile.buttonStyle) { ButtonThemeManager.resolve(profile.buttonStyle) }
    val alpha = (profile.opacityPercent.coerceIn(20, 100) / 100f)
    val baseScale = (profile.scalePercent.coerceIn(70, 140) / 100f)
    val preset = OverlayLayoutPreset.fromKey(profile.layoutPreset)
    val isPokemonMini = system == ConsoleSystem.POKEMON_MINI
    val showShoulders = !isPokemonMini && (profile.showShoulders || system == ConsoleSystem.GBA)

    var activeTouchMask by remember { mutableIntStateOf(0) }
    val touchMaskProvider = remember { { activeTouchMask } }
    var activeTurboMask by remember { mutableIntStateOf(0) }
    val turboMaskProvider = remember { { activeTurboMask } }
    val pointerButtons = remember { mutableMapOf<Int, Int>() }
    val pointerTurboButtons = remember { mutableMapOf<Int, Int>() }
    val quickBounds = remember { mutableStateMapOf<QuickActionId, Rect>() }
    val pointerQuickButtons = remember { mutableMapOf<Int, QuickActionId>() }
    val quickCallbacks = remember { mutableMapOf<QuickActionId, () -> Unit>() }

    var stickDx by remember { mutableFloatStateOf(0f) }
    var stickDy by remember { mutableFloatStateOf(0f) }
    var stickPointerId by remember { mutableIntStateOf(-1) }
    val stickDxProvider = remember { { stickDx } }
    val stickDyProvider = remember { { stickDy } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val h = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val isLandscape = w > h
        val activeControls = if (isLandscape) profile.landscapeControls else profile.portraitControls

        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val safeDrawing = WindowInsets.displayCutout
        val safeLeftPx = safeDrawing.getLeft(density, layoutDirection).toFloat()
        val safeTopPx = safeDrawing.getTop(density).toFloat()
        val safeRightPx = safeDrawing.getRight(density, layoutDirection).toFloat()
        val safeBottomPx = safeDrawing.getBottom(density).toFloat()

        val rects = remember(
            w, h, isLandscape, preset, profile, baseScale, activeControls,
            safeLeftPx, safeTopPx, safeRightPx, safeBottomPx,
        ) {
            val minDim = minOf(w, h)
            val dpadR = (minDim * 0.150f * baseScale).coerceIn(82f, 174f)
            val abR = (minDim * 0.076f * baseScale).coerceIn(44f, 88f)
            val pillW = (minDim * 0.150f * baseScale).coerceIn(94f, 170f)
            val pillH = pillW * 0.39f
            val shW = (minDim * 0.230f * baseScale).coerceIn(136f, 265f)
            val shH = shW * 0.40f
            val btnCR = abR * 0.88f
            val qBtnR = (minDim * 0.046f * baseScale).coerceIn(32f, 58f)

            val dpadC: Offset
            val abBase: Offset
            val selectC: Offset
            val startC: Offset
            val lC: Offset
            val rC: Offset

            when (preset) {
                OverlayLayoutPreset.CUSTOM, OverlayLayoutPreset.CLASSIC_HANDHELD -> {
                    dpadC = Offset(w * activeControls.dpadPos.xFraction, h * activeControls.dpadPos.yFraction)
                    abBase = Offset(w * activeControls.abPos.xFraction, h * activeControls.abPos.yFraction)
                    selectC = Offset(w * activeControls.selectPos.xFraction, h * activeControls.selectPos.yFraction)
                    startC = Offset(w * activeControls.startPos.xFraction, h * activeControls.startPos.yFraction)
                    lC = Offset(w * activeControls.lPos.xFraction, h * activeControls.lPos.yFraction)
                    rC = Offset(w * activeControls.rPos.xFraction, h * activeControls.rPos.yFraction)
                }
                OverlayLayoutPreset.WIDE_GRIP -> {
                    dpadC = Offset(w * (if (isLandscape) 0.095f else 0.170f), h * (if (isLandscape) 0.605f else 0.740f))
                    abBase = Offset(w * (if (isLandscape) 0.905f else 0.830f), h * (if (isLandscape) 0.605f else 0.740f))
                    selectC = Offset(w * (if (isLandscape) 0.095f else 0.330f), h * (if (isLandscape) 0.905f else 0.922f))
                    startC = Offset(w * (if (isLandscape) 0.905f else 0.670f), h * (if (isLandscape) 0.905f else 0.922f))
                    lC = Offset(w * (if (isLandscape) 0.095f else 0.170f), h * (if (isLandscape) 0.335f else 0.560f))
                    rC = Offset(w * (if (isLandscape) 0.905f else 0.830f), h * (if (isLandscape) 0.335f else 0.560f))
                }
                OverlayLayoutPreset.COMPACT_MINIMAL -> {
                    dpadC = Offset(w * (if (isLandscape) 0.105f else 0.185f), h * (if (isLandscape) 0.635f else 0.760f))
                    abBase = Offset(w * (if (isLandscape) 0.895f else 0.815f), h * (if (isLandscape) 0.635f else 0.760f))
                    selectC = Offset(w * (if (isLandscape) 0.105f else 0.340f), h * (if (isLandscape) 0.915f else 0.930f))
                    startC = Offset(w * (if (isLandscape) 0.895f else 0.660f), h * (if (isLandscape) 0.915f else 0.930f))
                    lC = Offset(w * (if (isLandscape) 0.105f else 0.185f), h * (if (isLandscape) 0.365f else 0.580f))
                    rC = Offset(w * (if (isLandscape) 0.895f else 0.815f), h * (if (isLandscape) 0.365f else 0.580f))
                }
                OverlayLayoutPreset.FLOATING_GLASS -> {
                    dpadC = Offset(w * (if (isLandscape) 0.110f else 0.190f), h * (if (isLandscape) 0.610f else 0.745f))
                    abBase = Offset(w * (if (isLandscape) 0.890f else 0.810f), h * (if (isLandscape) 0.610f else 0.745f))
                    selectC = Offset(w * (if (isLandscape) 0.110f else 0.335f), h * (if (isLandscape) 0.900f else 0.920f))
                    startC = Offset(w * (if (isLandscape) 0.890f else 0.665f), h * (if (isLandscape) 0.900f else 0.920f))
                    lC = Offset(w * (if (isLandscape) 0.110f else 0.190f), h * (if (isLandscape) 0.340f else 0.565f))
                    rC = Offset(w * (if (isLandscape) 0.890f else 0.810f), h * (if (isLandscape) 0.340f else 0.565f))
                }
            }

            // Separate independent A & B positioning OR guaranteed non-overlapping diagonal cluster
            val btnA: Offset
            val btnB: Offset
            if (profile.separateABButtons) {
                btnA = Offset(
                    (w * activeControls.btnAPos.xFraction).coerceIn(abR + 8f, (w - abR - 8f).coerceAtLeast(abR + 8f)),
                    (h * activeControls.btnAPos.yFraction).coerceIn(abR + 8f, (h - abR - 8f).coerceAtLeast(abR + 8f)),
                )
                btnB = Offset(
                    (w * activeControls.btnBPos.xFraction).coerceIn(abR + 8f, (w - abR - 8f).coerceAtLeast(abR + 8f)),
                    (h * activeControls.btnBPos.yFraction).coerceIn(abR + 8f, (h - abR - 8f).coerceAtLeast(abR + 8f)),
                )
            } else {
                val spacingFactor = (profile.abSpacingPercent.coerceIn(100, 180) / 100f)
                val halfDist = abR * 1.08f * spacingFactor
                val dx = halfDist * 0.90f
                val dy = halfDist * 0.38f
                val maxCenterX = (w - abR - 10f - dx).coerceAtLeast(abR + dx + 10f)
                val clampedBaseX = abBase.x.coerceIn(abR + dx + 10f, maxCenterX)
                btnB = Offset(clampedBaseX - dx, (abBase.y + dy).coerceIn(abR + 8f, h - abR - 8f))
                btnA = Offset(clampedBaseX + dx, (abBase.y - dy).coerceIn(abR + 8f, h - abR - 8f))
            }

            val minQuickX = safeLeftPx + qBtnR + 6f
            val maxQuickX = (w - safeRightPx - qBtnR - 6f).coerceAtLeast(minQuickX)
            val minQuickY = safeTopPx + qBtnR + 6f
            val maxQuickY = (h - safeBottomPx - qBtnR - 6f).coerceAtLeast(minQuickY)

            fun clampQuick(xf: Float, yf: Float): Offset = Offset(
                (w * xf).coerceIn(minQuickX, maxQuickX),
                (h * yf).coerceIn(minQuickY, maxQuickY),
            )

            val turboR = (abR * 0.72f).coerceIn(32f, 64f)
            val turboA: Offset
            val turboB: Offset
            if (preset == OverlayLayoutPreset.CUSTOM) {
                turboA = Offset(
                    (w * activeControls.turboAPos.xFraction).coerceIn(turboR + 8f, (w - turboR - 8f).coerceAtLeast(turboR + 8f)),
                    (h * activeControls.turboAPos.yFraction).coerceIn(turboR + 8f, (h - turboR - 8f).coerceAtLeast(turboR + 8f)),
                )
                turboB = Offset(
                    (w * activeControls.turboBPos.xFraction).coerceIn(turboR + 8f, (w - turboR - 8f).coerceAtLeast(turboR + 8f)),
                    (h * activeControls.turboBPos.yFraction).coerceIn(turboR + 8f, (h - turboR - 8f).coerceAtLeast(turboR + 8f)),
                )
            } else {
                // Classic 4-button quad layout: TB directly above B, TA directly above A
                val gapY = abR + turboR + (minDim * 0.022f).coerceIn(14f, 28f)
                turboA = Offset(
                    btnA.x.coerceIn(turboR + 8f, (w - turboR - 8f).coerceAtLeast(turboR + 8f)),
                    (btnA.y - gapY).coerceIn(turboR + 8f, (h - turboR - 8f).coerceAtLeast(turboR + 8f)),
                )
                turboB = Offset(
                    btnB.x.coerceIn(turboR + 8f, (w - turboR - 8f).coerceAtLeast(turboR + 8f)),
                    (btnB.y - gapY).coerceIn(turboR + 8f, (h - turboR - 8f).coerceAtLeast(turboR + 8f)),
                )
            }

            ResolvedControlRects(
                dpadCenter = Offset(
                    dpadC.x.coerceIn(dpadR + 8f, (w - dpadR - 8f).coerceAtLeast(dpadR + 8f)),
                    dpadC.y.coerceIn(dpadR + 8f, (h - dpadR - 8f).coerceAtLeast(dpadR + 8f)),
                ),
                dpadRadius = dpadR,
                btnACenter = btnA,
                btnBCenter = btnB,
                btnRadius = abR,
                turboACenter = turboA,
                turboBCenter = turboB,
                turboBtnRadius = turboR,
                selectCenter = Offset(
                    selectC.x.coerceIn(pillW * 0.55f + 6f, (w - pillW * 0.55f - 6f).coerceAtLeast(pillW * 0.55f + 6f)),
                    selectC.y.coerceIn(pillH + 6f, (h - pillH - 6f).coerceAtLeast(pillH + 6f)),
                ),
                startCenter = Offset(
                    startC.x.coerceIn(pillW * 0.55f + 6f, (w - pillW * 0.55f - 6f).coerceAtLeast(pillW * 0.55f + 6f)),
                    startC.y.coerceIn(pillH + 6f, (h - pillH - 6f).coerceAtLeast(pillH + 6f)),
                ),
                pillW = pillW,
                pillH = pillH,
                shoulderLCenter = Offset(
                    lC.x.coerceIn(shW * 0.5f + 8f, (w - shW * 0.5f - 8f).coerceAtLeast(shW * 0.5f + 8f)),
                    lC.y.coerceIn(shH * 0.5f + 8f, (h - shH * 0.5f - 8f).coerceAtLeast(shH * 0.5f + 8f)),
                ),
                shoulderRCenter = Offset(
                    rC.x.coerceIn(shW * 0.5f + 8f, (w - shW * 0.5f - 8f).coerceAtLeast(shW * 0.5f + 8f)),
                    rC.y.coerceIn(shH * 0.5f + 8f, (h - shH * 0.5f - 8f).coerceAtLeast(shH * 0.5f + 8f)),
                ),
                shoulderW = shW,
                shoulderH = shH,
                btnCCenter = Offset(
                    (w * activeControls.btnCPos.xFraction).coerceIn(btnCR + 8f, (w - btnCR - 8f).coerceAtLeast(btnCR + 8f)),
                    (h * activeControls.btnCPos.yFraction).coerceIn(btnCR + 8f, (h - btnCR - 8f).coerceAtLeast(btnCR + 8f)),
                ),
                btnCRadius = btnCR,
                powerCenter = Offset(
                    (w * activeControls.powerPos.xFraction).coerceIn(pillW * 0.55f + 6f, (w - pillW * 0.55f - 6f).coerceAtLeast(pillW * 0.55f + 6f)),
                    (h * activeControls.powerPos.yFraction).coerceIn(pillH + 6f, (h - pillH - 6f).coerceAtLeast(pillH + 6f)),
                ),
                shakeCenter = Offset(
                    (w * activeControls.shakePos.xFraction).coerceIn(pillW * 0.55f + 6f, (w - pillW * 0.55f - 6f).coerceAtLeast(pillW * 0.55f + 6f)),
                    (h * activeControls.shakePos.yFraction).coerceIn(pillH + 6f, (h - pillH - 6f).coerceAtLeast(pillH + 6f)),
                ),
                menuCenter = clampQuick(activeControls.menuBtnPos.xFraction, activeControls.menuBtnPos.yFraction),
                rewindCenter = clampQuick(activeControls.rewindBtnPos.xFraction, activeControls.rewindBtnPos.yFraction),
                fastForwardCenter = clampQuick(activeControls.fastForwardBtnPos.xFraction, activeControls.fastForwardBtnPos.yFraction),
                quickSaveCenter = clampQuick(activeControls.quickSaveBtnPos.xFraction, activeControls.quickSaveBtnPos.yFraction),
                quickLoadCenter = clampQuick(activeControls.quickLoadBtnPos.xFraction, activeControls.quickLoadBtnPos.yFraction),
                quickBtnRadius = qBtnR,
            )
        }

        fun resolveDirectionalMask(dx: Float, dy: Float): Int {
            val dist = hypot(dx, dy)
            if (profile.useAnalogStick) {
                val deadzone = rects.dpadRadius * 0.14f
                if (dist < deadzone) return 0
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                if (angle < 0.0) angle += 360.0
                return when {
                    angle >= 337.5 || angle < 22.5 -> NativeCore.KEY_RIGHT
                    angle < 67.5 -> NativeCore.KEY_RIGHT or NativeCore.KEY_DOWN
                    angle < 112.5 -> NativeCore.KEY_DOWN
                    angle < 157.5 -> NativeCore.KEY_DOWN or NativeCore.KEY_LEFT
                    angle < 202.5 -> NativeCore.KEY_LEFT
                    angle < 247.5 -> NativeCore.KEY_LEFT or NativeCore.KEY_UP
                    angle < 292.5 -> NativeCore.KEY_UP
                    else -> NativeCore.KEY_UP or NativeCore.KEY_RIGHT
                }
            }
            val dead = rects.dpadRadius * 0.22f
            var mask = 0
            if (dx < -dead) mask = mask or NativeCore.KEY_LEFT
            if (dx > dead) mask = mask or NativeCore.KEY_RIGHT
            if (dy < -dead) mask = mask or NativeCore.KEY_UP
            if (dy > dead) mask = mask or NativeCore.KEY_DOWN
            return mask
        }

        fun updateStickDisplacement(dx: Float, dy: Float) {
            val maxTravel = rects.dpadRadius * 0.44f
            val dist = hypot(dx, dy)
            if (dist > maxTravel && dist > 0.001f) {
                val s = maxTravel / dist
                stickDx = dx * s
                stickDy = dy * s
            } else {
                stickDx = dx
                stickDy = dy
            }
        }

        fun resolveNonDpadMaskAt(pt: Offset): Int {
            fun distSqTo(c: Offset): Float {
                val cx = pt.x - c.x
                val cy = pt.y - c.y
                return cx * cx + cy * cy
            }
            val hitR2 = (rects.btnRadius * 1.16f) * (rects.btnRadius * 1.16f)
            val dA = distSqTo(rects.btnACenter)
            val dB = distSqTo(rects.btnBCenter)
            if (dA <= hitR2 && dB <= hitR2) {
                return if (dA <= dB) NativeCore.KEY_A else NativeCore.KEY_B
            }
            if (dA <= hitR2) return NativeCore.KEY_A
            if (dB <= hitR2) return NativeCore.KEY_B

            fun insideRect(c: Offset, rw: Float, rh: Float): Boolean {
                return abs(pt.x - c.x) <= rw * 0.60f && abs(pt.y - c.y) <= rh * 0.85f
            }
            if (isPokemonMini) {
                val cHitR2 = (rects.btnCRadius * 1.18f) * (rects.btnCRadius * 1.18f)
                if (distSqTo(rects.btnCCenter) <= cHitR2) return NativeCore.KEY_C
                if (insideRect(rects.powerCenter, rects.pillW, rects.pillH)) return NativeCore.KEY_POWER
                if (insideRect(rects.shakeCenter, rects.pillW, rects.pillH)) return NativeCore.KEY_SHAKE
            } else {
                if (insideRect(rects.selectCenter, rects.pillW, rects.pillH)) return NativeCore.KEY_SELECT
                if (insideRect(rects.startCenter, rects.pillW, rects.pillH)) return NativeCore.KEY_START
                if (showShoulders && insideRect(rects.shoulderLCenter, rects.shoulderW, rects.shoulderH)) return NativeCore.KEY_L
                if (showShoulders && insideRect(rects.shoulderRCenter, rects.shoulderW, rects.shoulderH)) return NativeCore.KEY_R
            }
            return 0
        }

        fun resolveTurboMaskAt(pt: Offset): Int {
            if (!profile.showTurboButtons) return 0
            fun distSqTo(c: Offset): Float {
                val cx = pt.x - c.x
                val cy = pt.y - c.y
                return cx * cx + cy * cy
            }
            val hitR2 = (rects.turboBtnRadius * 1.24f) * (rects.turboBtnRadius * 1.24f)
            if (distSqTo(rects.turboACenter) <= hitR2) return NativeCore.KEY_A
            if (distSqTo(rects.turboBCenter) <= hitR2) return NativeCore.KEY_B
            return 0
        }

        fun isInsideDpadArea(pt: Offset, radiusMultiplier: Float = 1.25f): Boolean {
            val dx = pt.x - rects.dpadCenter.x
            val dy = pt.y - rects.dpadCenter.y
            val hitR = rects.dpadRadius * radiusMultiplier
            return dx * dx + dy * dy <= hitR * hitR
        }

        fun dispatchQuickActionAt(pt: Offset): QuickActionId? {
            for ((id, rect) in quickBounds) {
                if (rect.contains(pt)) {
                    quickCallbacks[id]?.invoke()
                    return id
                }
            }
            return null
        }

        // Multi-touch surface capturing all physical-style virtual buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha)
                .pointerInteropFilter { ev ->
                    val action = ev.actionMasked
                    val idx = ev.actionIndex
                    var changed = false
                    when (action) {
                        MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                            val pid = ev.getPointerId(idx)
                            val pt = Offset(ev.getX(idx), ev.getY(idx))
                            val quickId = dispatchQuickActionAt(pt)
                            if (quickId != null) {
                                pointerQuickButtons[pid] = quickId
                            } else if (!hideGameplayControls) {
                                if (stickPointerId == -1 && isInsideDpadArea(pt, 1.25f)) {
                                    stickPointerId = pid
                                    val dx = pt.x - rects.dpadCenter.x
                                    val dy = pt.y - rects.dpadCenter.y
                                    updateStickDisplacement(dx, dy)
                                    pointerButtons[pid] = resolveDirectionalMask(dx, dy)
                                    changed = true
                                } else {
                                    val mask = resolveNonDpadMaskAt(pt)
                                    if (mask != 0) {
                                        pointerButtons[pid] = mask
                                        changed = true
                                    } else {
                                        val tMask = resolveTurboMaskAt(pt)
                                        if (tMask != 0) {
                                            pointerTurboButtons[pid] = tMask
                                            changed = true
                                        }
                                    }
                                }
                            }
                        }
                        MotionEvent.ACTION_MOVE -> {
                            for (i in 0 until ev.pointerCount) {
                                val pid = ev.getPointerId(i)
                                if (pid in pointerQuickButtons) continue
                                val pt = Offset(ev.getX(i), ev.getY(i))
                                if (pid == stickPointerId) {
                                    val dx = pt.x - rects.dpadCenter.x
                                    val dy = pt.y - rects.dpadCenter.y
                                    if (profile.useAnalogStick || isInsideDpadArea(pt, 1.32f)) {
                                        updateStickDisplacement(dx, dy)
                                        val mask = resolveDirectionalMask(dx, dy)
                                        val prev = pointerButtons[pid] ?: 0
                                        if (mask != prev) {
                                            pointerButtons[pid] = mask
                                            changed = true
                                        }
                                    } else {
                                        stickPointerId = -1
                                        stickDx = 0f
                                        stickDy = 0f
                                        val mask = resolveNonDpadMaskAt(pt)
                                        val prev = pointerButtons[pid] ?: 0
                                        if (mask != prev) {
                                            if (mask == 0) pointerButtons.remove(pid) else pointerButtons[pid] = mask
                                            changed = true
                                        }
                                    }
                                } else if (stickPointerId == -1 && isInsideDpadArea(pt, 1.25f)) {
                                    stickPointerId = pid
                                    val dx = pt.x - rects.dpadCenter.x
                                    val dy = pt.y - rects.dpadCenter.y
                                    updateStickDisplacement(dx, dy)
                                    val mask = resolveDirectionalMask(dx, dy)
                                    val prev = pointerButtons[pid] ?: 0
                                    if (mask != prev) {
                                        pointerButtons[pid] = mask
                                        changed = true
                                    }
                                } else {
                                    val mask = resolveNonDpadMaskAt(pt)
                                    val prev = pointerButtons[pid] ?: 0
                                    if (mask != prev) {
                                        if (mask == 0) pointerButtons.remove(pid) else pointerButtons[pid] = mask
                                        changed = true
                                    }
                                    val tMask = if (mask == 0) resolveTurboMaskAt(pt) else 0
                                    val prevTurbo = pointerTurboButtons[pid] ?: 0
                                    if (tMask != prevTurbo) {
                                        if (tMask == 0) pointerTurboButtons.remove(pid) else pointerTurboButtons[pid] = tMask
                                        changed = true
                                    }
                                }
                            }
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                            val pid = ev.getPointerId(idx)
                            pointerQuickButtons.remove(pid)
                            if (pid == stickPointerId) {
                                stickPointerId = -1
                                stickDx = 0f
                                stickDy = 0f
                            }
                            if (pointerButtons.remove(pid) != null) changed = true
                            if (pointerTurboButtons.remove(pid) != null) changed = true
                        }
                        MotionEvent.ACTION_CANCEL -> {
                            pointerQuickButtons.clear()
                            stickPointerId = -1
                            stickDx = 0f
                            stickDy = 0f
                            if (pointerButtons.isNotEmpty()) {
                                pointerButtons.clear()
                                changed = true
                            }
                            if (pointerTurboButtons.isNotEmpty()) {
                                pointerTurboButtons.clear()
                                changed = true
                            }
                        }
                    }
                    if (changed) {
                        var combined = 0
                        for (m in pointerButtons.values) combined = combined or m
                        val prevCombined = activeTouchMask
                        if (combined != prevCombined) {
                            val newlyPressed = combined and prevCombined.inv()
                            if (newlyPressed != 0) {
                                triggerHapticTick(vibrator, profile.hapticsEnabled)
                            }
                            activeTouchMask = combined
                            onKeyMaskChanged(combined)
                        }
                        var combinedTurbo = 0
                        for (m in pointerTurboButtons.values) combinedTurbo = combinedTurbo or m
                        if (combinedTurbo != activeTurboMask) {
                            if ((combinedTurbo and activeTurboMask.inv()) != 0) {
                                triggerHapticTick(vibrator, profile.hapticsEnabled)
                            }
                            activeTurboMask = combinedTurbo
                            onTurboMaskChanged(combinedTurbo)
                        }
                    }
                    pointerButtons.isNotEmpty() || pointerTurboButtons.isNotEmpty() || stickPointerId != -1 || pointerQuickButtons.isNotEmpty()
                },
        ) {
            if (!hideGameplayControls) {
            if (profile.useAnalogStick) {
                ModernAnalogStick(
                    center = rects.dpadCenter,
                    radius = rects.dpadRadius,
                    stickDxProvider = stickDxProvider,
                    stickDyProvider = stickDyProvider,
                    style = style,
                    touchMaskProvider = touchMaskProvider,
                )
            } else {
                Modern3DDpad(
                    center = rects.dpadCenter,
                    radius = rects.dpadRadius,
                    style = style,
                    touchMaskProvider = touchMaskProvider,
                )
            }

            ConcaveCircleButton(
                label = "B",
                center = rects.btnBCenter,
                radius = rects.btnRadius,
                topColor = style.btnBTop,
                bottomColor = style.btnBBottom,
                borderGlow = style.glow,
                textColor = style.labelColor,
                keyBit = NativeCore.KEY_B,
                touchMaskProvider = touchMaskProvider,
            )
            ConcaveCircleButton(
                label = "A",
                center = rects.btnACenter,
                radius = rects.btnRadius,
                topColor = style.btnATop,
                bottomColor = style.btnABottom,
                borderGlow = style.glow,
                textColor = style.labelColor,
                keyBit = NativeCore.KEY_A,
                touchMaskProvider = touchMaskProvider,
            )

            if (profile.showTurboButtons) {
                ConcaveCircleButton(
                    label = "TB",
                    center = rects.turboBCenter,
                    radius = rects.turboBtnRadius,
                    topColor = style.btnBTop.copy(alpha = 0.88f),
                    bottomColor = style.btnBBottom.copy(alpha = 0.88f),
                    borderGlow = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_B,
                    touchMaskProvider = turboMaskProvider,
                )
                ConcaveCircleButton(
                    label = "TA",
                    center = rects.turboACenter,
                    radius = rects.turboBtnRadius,
                    topColor = style.btnATop.copy(alpha = 0.88f),
                    bottomColor = style.btnABottom.copy(alpha = 0.88f),
                    borderGlow = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_A,
                    touchMaskProvider = turboMaskProvider,
                )
            }

            if (isPokemonMini) {
                ConcaveCircleButton(
                    label = "C",
                    center = rects.btnCCenter,
                    radius = rects.btnCRadius,
                    topColor = style.shoulderTop,
                    bottomColor = style.shoulderBottom,
                    borderGlow = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_C,
                    touchMaskProvider = touchMaskProvider,
                )
                PillButton(
                    label = "PWR",
                    center = rects.powerCenter,
                    widthPx = rects.pillW,
                    heightPx = rects.pillH,
                    bgColor = style.pillBg,
                    borderColor = style.dpadBorder,
                    glowColor = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_POWER,
                    touchMaskProvider = touchMaskProvider,
                )
                PillButton(
                    label = "SHAKE",
                    center = rects.shakeCenter,
                    widthPx = rects.pillW,
                    heightPx = rects.pillH,
                    bgColor = style.pillBg,
                    borderColor = style.dpadBorder,
                    glowColor = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_SHAKE,
                    touchMaskProvider = touchMaskProvider,
                )
            } else {
                PillButton(
                    label = "SELECT",
                    center = rects.selectCenter,
                    widthPx = rects.pillW,
                    heightPx = rects.pillH,
                    bgColor = style.pillBg,
                    borderColor = style.dpadBorder,
                    glowColor = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_SELECT,
                    touchMaskProvider = touchMaskProvider,
                )
                PillButton(
                    label = "START",
                    center = rects.startCenter,
                    widthPx = rects.pillW,
                    heightPx = rects.pillH,
                    bgColor = style.pillBg,
                    borderColor = style.dpadBorder,
                    glowColor = style.glow,
                    textColor = style.labelColor,
                    keyBit = NativeCore.KEY_START,
                    touchMaskProvider = touchMaskProvider,
                )

                if (showShoulders) {
                    ShoulderButton(
                        label = "L",
                        isLeft = true,
                        center = rects.shoulderLCenter,
                        widthPx = rects.shoulderW,
                        heightPx = rects.shoulderH,
                        topColor = style.shoulderTop,
                        bottomColor = style.shoulderBottom,
                        borderGlow = style.glow,
                        textColor = style.labelColor,
                        keyBit = NativeCore.KEY_L,
                        touchMaskProvider = touchMaskProvider,
                    )
                    ShoulderButton(
                        label = "R",
                        isLeft = false,
                        center = rects.shoulderRCenter,
                        widthPx = rects.shoulderW,
                        heightPx = rects.shoulderH,
                        topColor = style.shoulderTop,
                        bottomColor = style.shoulderBottom,
                        borderGlow = style.glow,
                        textColor = style.labelColor,
                        keyBit = NativeCore.KEY_R,
                        touchMaskProvider = touchMaskProvider,
                    )
                }
            }
            }
        }

        // 5 SEPARATE INDEPENDENTLY POSITIONABLE QUICK ACTION BUTTONS (STORM DS Parity!)
        val showAnyQuick = profile.showQuickStrip
        if (showAnyQuick && profile.showRewindBtn) {
            val cb = {
                triggerHapticTick(vibrator, profile.hapticsEnabled)
                onRewindTap()
            }
            quickCallbacks[QuickActionId.REWIND] = cb
            FloatingQuickActionButton(
                icon = Icons.Filled.History,
                center = rects.rewindCenter,
                radiusPx = rects.quickBtnRadius,
                accent = Color(0xFF94A3B8),
                borderGlow = style.glow,
                active = false,
                alpha = alpha,
                onBoundsChanged = { quickBounds[QuickActionId.REWIND] = it },
                onClick = cb,
            )
        } else {
            quickBounds.remove(QuickActionId.REWIND)
            quickCallbacks.remove(QuickActionId.REWIND)
        }
        if (showAnyQuick && profile.showFastForwardBtn) {
            val cb = {
                triggerHapticTick(vibrator, profile.hapticsEnabled)
                onToggleFastForward()
            }
            quickCallbacks[QuickActionId.FAST_FORWARD] = cb
            FloatingQuickActionButton(
                icon = Icons.Filled.FastForward,
                center = rects.fastForwardCenter,
                radiusPx = rects.quickBtnRadius,
                accent = style.glow,
                borderGlow = style.glow,
                active = fastForwardActive,
                alpha = alpha,
                onBoundsChanged = { quickBounds[QuickActionId.FAST_FORWARD] = it },
                onClick = cb,
            )
        } else {
            quickBounds.remove(QuickActionId.FAST_FORWARD)
            quickCallbacks.remove(QuickActionId.FAST_FORWARD)
        }
        if (showAnyQuick && profile.showQuickSaveBtn) {
            val cb = {
                triggerHapticTick(vibrator, profile.hapticsEnabled)
                onQuickSave()
            }
            quickCallbacks[QuickActionId.QUICK_SAVE] = cb
            FloatingQuickActionButton(
                icon = Icons.Filled.Save,
                center = rects.quickSaveCenter,
                radiusPx = rects.quickBtnRadius,
                accent = Color(0xFF38BDF8),
                borderGlow = style.glow,
                active = false,
                alpha = alpha,
                onBoundsChanged = { quickBounds[QuickActionId.QUICK_SAVE] = it },
                onClick = cb,
            )
        } else {
            quickBounds.remove(QuickActionId.QUICK_SAVE)
            quickCallbacks.remove(QuickActionId.QUICK_SAVE)
        }
        if (showAnyQuick && profile.showQuickLoadBtn) {
            val cb = {
                triggerHapticTick(vibrator, profile.hapticsEnabled)
                onQuickLoad()
            }
            quickCallbacks[QuickActionId.QUICK_LOAD] = cb
            FloatingQuickActionButton(
                icon = Icons.Filled.Upload,
                center = rects.quickLoadCenter,
                radiusPx = rects.quickBtnRadius,
                accent = Color(0xFFA855F7),
                borderGlow = style.glow,
                active = false,
                alpha = alpha,
                onBoundsChanged = { quickBounds[QuickActionId.QUICK_LOAD] = it },
                onClick = cb,
            )
        } else {
            quickBounds.remove(QuickActionId.QUICK_LOAD)
            quickCallbacks.remove(QuickActionId.QUICK_LOAD)
        }
        if (profile.showMenuBtn || !showAnyQuick) {
            val cb = {
                triggerHapticTick(vibrator, profile.hapticsEnabled)
                onOpenMenu()
            }
            quickCallbacks[QuickActionId.MENU] = cb
            FloatingQuickActionButton(
                icon = Icons.Filled.Menu,
                center = rects.menuCenter,
                radiusPx = rects.quickBtnRadius,
                accent = Color.White,
                borderGlow = style.glow,
                active = false,
                alpha = alpha.coerceAtLeast(0.55f),
                onBoundsChanged = { quickBounds[QuickActionId.MENU] = it },
                onClick = cb,
            )
        } else {
            quickBounds.remove(QuickActionId.MENU)
            quickCallbacks.remove(QuickActionId.MENU)
        }
    }
}

private fun buildUnifiedCrossPath(
    cx: Float,
    cy: Float,
    armWidth: Float,
    armLen: Float,
    outerCornerRadius: Float,
    innerFilletRadius: Float,
): Path {
    val hw = armWidth * 0.5f
    val hl = armLen * 0.5f
    val maxCorner = (hl - hw) * 0.45f
    val rOut = outerCornerRadius.coerceIn(1f, minOf(hw * 0.85f, maxCorner))
    val rIn = innerFilletRadius.coerceIn(1f, (hl - hw - rOut).coerceAtLeast(1f))

    val x0 = cx - hl
    val x1 = cx - hw
    val x2 = cx + hw
    val x3 = cx + hl
    val y0 = cy - hl
    val y1 = cy - hw
    val y2 = cy + hw
    val y3 = cy + hl

    return Path().apply {
        moveTo(x1 + rOut, y0)
        lineTo(x2 - rOut, y0)
        quadraticTo(x2, y0, x2, y0 + rOut)
        lineTo(x2, y1 - rIn)
        quadraticTo(x2, y1, x2 + rIn, y1)
        lineTo(x3 - rOut, y1)
        quadraticTo(x3, y1, x3, y1 + rOut)
        lineTo(x3, y2 - rOut)
        quadraticTo(x3, y2, x3 - rOut, y2)
        lineTo(x2 + rIn, y2)
        quadraticTo(x2, y2, x2, y2 + rIn)
        lineTo(x2, y3 - rOut)
        quadraticTo(x2, y3, x2 - rOut, y3)
        lineTo(x1 + rOut, y3)
        quadraticTo(x1, y3, x1, y3 - rOut)
        lineTo(x1, y2 + rIn)
        quadraticTo(x1, y2, x1 - rIn, y2)
        lineTo(x0 + rOut, y2)
        quadraticTo(x0, y2, x0, y2 - rOut)
        lineTo(x0, y1 + rOut)
        quadraticTo(x0, y1, x0 + rOut, y1)
        lineTo(x1 - rIn, y1)
        quadraticTo(x1, y1, x1, y1 - rIn)
        lineTo(x1, y0 + rOut)
        quadraticTo(x1, y0, x1 + rOut, y0)
        close()
    }
}

@Composable
private fun Modern3DDpad(
    center: Offset,
    radius: Float,
    style: GbcaButtonStyle,
    touchMaskProvider: () -> Int,
) {
    val density = LocalDensity.current
    val upPressed by remember { derivedStateOf { (touchMaskProvider() and NativeCore.KEY_UP) != 0 } }
    val downPressed by remember { derivedStateOf { (touchMaskProvider() and NativeCore.KEY_DOWN) != 0 } }
    val leftPressed by remember { derivedStateOf { (touchMaskProvider() and NativeCore.KEY_LEFT) != 0 } }
    val rightPressed by remember { derivedStateOf { (touchMaskProvider() and NativeCore.KEY_RIGHT) != 0 } }

    val dpadSpring = remember { spring<Float>(stiffness = 900f, dampingRatio = 0.70f) }
    val upAnim by animateFloatAsState(if (upPressed) 1f else 0f, dpadSpring, label = "dpadUp")
    val downAnim by animateFloatAsState(if (downPressed) 1f else 0f, dpadSpring, label = "dpadDown")
    val leftAnim by animateFloatAsState(if (leftPressed) 1f else 0f, dpadSpring, label = "dpadLeft")
    val rightAnim by animateFloatAsState(if (rightPressed) 1f else 0f, dpadSpring, label = "dpadRight")

    val wellR = radius * 1.04f
    val armWidth = radius * 0.56f
    val armLen = radius * 1.78f
    val outerCornerR = armWidth * 0.22f
    val innerFilletR = armWidth * 0.16f
    val centerDimpleRadius = armWidth * 0.34f
    val crossBoxHalf = radius * 1.15f
    val crossBoxDp = with(density) { (crossBoxHalf * 2f).toDp() }
    val normalStrokePx = with(density) { 1.5.dp.toPx() }
    val pressedStrokePx = with(density) { 2.4.dp.toPx() }

    val wellBrush = remember(center, wellR, style) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xBB05070D),
                style.dpadBgBottom.copy(alpha = 0.56f),
                style.dpadBgBottom.copy(alpha = 0.34f),
            ),
            center = center,
            radius = wellR,
        )
    }
    val crossBodyBrush = remember(crossBoxHalf, armLen, style) {
        Brush.verticalGradient(
            colors = listOf(style.dpadBgTop, style.dpadBgBottom),
            startY = crossBoxHalf - armLen * 0.5f,
            endY = crossBoxHalf + armLen * 0.5f,
        )
    }
    val crossPathLocal = remember(crossBoxHalf, armWidth, armLen, outerCornerR, innerFilletR) {
        buildUnifiedCrossPath(
            cx = crossBoxHalf,
            cy = crossBoxHalf,
            armWidth = armWidth,
            armLen = armLen,
            outerCornerRadius = outerCornerR,
            innerFilletRadius = innerFilletR,
        )
    }
    val baseChevronColor = remember(style) { style.labelColor.copy(alpha = 0.44f) }

    // 1. Grounded circular housing well + dynamic contact shadow shifting opposite pressed direction
    Canvas(modifier = Modifier.fillMaxSize()) {
        val tiltX = rightAnim - leftAnim
        val tiltY = downAnim - upAnim
        val press = maxOf(upAnim, downAnim, leftAnim, rightAnim)

        drawCircle(brush = wellBrush, radius = wellR, center = center)
        drawCircle(
            color = lerp(style.dpadBorder.copy(alpha = 0.48f), style.glow.copy(alpha = 0.72f), press * 0.45f),
            radius = wellR,
            center = center,
            style = Stroke(width = 2.4f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.12f),
            radius = wellR - 2.4f,
            center = center,
            style = Stroke(width = 1.2f),
        )

        // Contact shadow shifts opposite the depressed side (tighter under pressed arm, deeper under lifted arm)
        val shadowOffset = Offset(
            x = -tiltX * 3.4f,
            y = 4.2f * (1f - 0.35f * press) - tiltY * 2.6f,
        )
        val shadowPath = buildUnifiedCrossPath(
            cx = center.x + shadowOffset.x,
            cy = center.y + shadowOffset.y,
            armWidth = armWidth,
            armLen = armLen,
            outerCornerRadius = outerCornerR,
            innerFilletRadius = innerFilletR,
        )
        drawPath(
            path = shadowPath,
            color = Color.Black.copy(alpha = 0.58f - 0.10f * press),
        )
    }

    // 2. Physical 3D rocking cross body
    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (center.x - crossBoxHalf).roundToInt(),
                    (center.y - crossBoxHalf).roundToInt(),
                )
            }
            .size(crossBoxDp)
            .graphicsLayer {
                val press = maxOf(upAnim, downAnim, leftAnim, rightAnim)
                cameraDistance = 12f * this.density
                rotationX = (upAnim - downAnim) * 12f
                rotationY = (rightAnim - leftAnim) * 12f
                val s = 1f - 0.045f * press
                scaleX = s
                scaleY = s
                translationX = (rightAnim - leftAnim) * 2.5f
                translationY = 2.4f * press + (downAnim - upAnim) * 2.5f
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(crossBoxHalf, crossBoxHalf)
            val tiltX = rightAnim - leftAnim
            val tiltY = downAnim - upAnim
            val press = maxOf(upAnim, downAnim, leftAnim, rightAnim)
            val halfArmL = armLen * 0.5f
            val armDist = armLen * 0.33f
            val chevronWidth = armWidth * 0.30f
            val chevronDepth = armWidth * 0.16f

            clipPath(crossPathLocal) {
                // Unified cross body fill
                drawPath(path = crossPathLocal, brush = crossBodyBrush)

                // Dynamic rocker tilt shading: lifted edge highlight + depressed side darkening
                if (press > 0.005f) {
                    val vecMag = hypot(tiltX, tiltY).coerceAtLeast(0.001f)
                    val nx = tiltX / vecMag
                    val ny = tiltY / vecMag
                    val span = halfArmL * 0.92f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f * press),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.24f * press),
                            ),
                            start = Offset(c.x - nx * span, c.y - ny * span),
                            end = Offset(c.x + nx * span, c.y + ny * span),
                        ),
                        size = size,
                    )

                    // Smooth directional & diagonal accent glow sweeping along pressed arm(s)
                    val glowCenter = Offset(
                        c.x + tiltX * halfArmL * 0.56f,
                        c.y + tiltY * halfArmL * 0.56f,
                    )
                    val glowR = armLen * 0.58f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                style.glow.copy(alpha = 0.44f * press),
                                style.glow.copy(alpha = 0.14f * press),
                                Color.Transparent,
                            ),
                            center = glowCenter,
                            radius = glowR,
                        ),
                        radius = glowR,
                        center = glowCenter,
                    )
                }

                // Per-arm subtle depression tint for crisp cardinal & diagonal feedback
                fun drawArmDepression(anim: Float, armCenter: Offset) {
                    if (anim <= 0.005f) return
                    val r = armWidth * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                style.glow.copy(alpha = 0.24f * anim),
                                Color.Transparent,
                            ),
                            center = armCenter,
                            radius = r,
                        ),
                        radius = r,
                        center = armCenter,
                    )
                }
                drawArmDepression(upAnim, Offset(c.x, c.y - armDist))
                drawArmDepression(downAnim, Offset(c.x, c.y + armDist))
                drawArmDepression(leftAnim, Offset(c.x - armDist, c.y))
                drawArmDepression(rightAnim, Offset(c.x + armDist, c.y))

                // Specular rim lines along top and horizontal shoulders (brighter on lifted side)
                val topRimAlpha = (0.24f + 0.12f * downAnim - 0.10f * upAnim).coerceIn(0.08f, 0.36f)
                drawLine(
                    color = Color.White.copy(alpha = topRimAlpha),
                    start = Offset(c.x - armWidth * 0.32f, c.y - halfArmL + 2f),
                    end = Offset(c.x + armWidth * 0.32f, c.y - halfArmL + 2f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = (0.18f + 0.08f * rightAnim).coerceAtMost(0.28f)),
                    start = Offset(c.x - halfArmL + armWidth * 0.16f, c.y - armWidth * 0.5f + 2f),
                    end = Offset(c.x - armWidth * 0.5f - innerFilletR, c.y - armWidth * 0.5f + 2f),
                    strokeWidth = 1.6f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color.White.copy(alpha = (0.18f + 0.08f * leftAnim).coerceAtMost(0.28f)),
                    start = Offset(c.x + armWidth * 0.5f + innerFilletR, c.y - armWidth * 0.5f + 2f),
                    end = Offset(c.x + halfArmL - armWidth * 0.16f, c.y - armWidth * 0.5f + 2f),
                    strokeWidth = 1.6f,
                    cap = StrokeCap.Round,
                )
            }

            // Unified outer cross border transitioning smoothly from dpadBorder -> glow
            val borderCol = lerp(style.dpadBorder.copy(alpha = 0.62f), style.glow, press)
            val borderW = normalStrokePx + (pressedStrokePx - normalStrokePx) * press
            drawPath(
                path = crossPathLocal,
                color = borderCol,
                style = Stroke(width = borderW, join = StrokeJoin.Round),
            )

            // Molded directional chevron ribs integrated on each arm
            fun drawMoldedChevron(anim: Float, armCenter: Offset, dirX: Float, dirY: Float) {
                val px = -dirY
                val py = dirX
                val recessedCenter = Offset(
                    armCenter.x + dirX * (1.2f * anim),
                    armCenter.y + dirY * (1.2f * anim) + 1.1f * anim,
                )
                val tip = Offset(recessedCenter.x + dirX * chevronDepth, recessedCenter.y + dirY * chevronDepth)
                val leftWing = Offset(
                    recessedCenter.x - dirX * chevronDepth * 0.55f + px * chevronWidth * 0.5f,
                    recessedCenter.y - dirY * chevronDepth * 0.55f + py * chevronWidth * 0.5f,
                )
                val rightWing = Offset(
                    recessedCenter.x - dirX * chevronDepth * 0.55f - px * chevronWidth * 0.5f,
                    recessedCenter.y - dirY * chevronDepth * 0.55f - py * chevronWidth * 0.5f,
                )
                val ribPath = Path().apply {
                    moveTo(leftWing.x, leftWing.y)
                    lineTo(tip.x, tip.y)
                    lineTo(rightWing.x, rightWing.y)
                }
                // Subtle etched groove shadow
                val shadowPath = Path().apply {
                    moveTo(leftWing.x, leftWing.y + 1.2f)
                    lineTo(tip.x, tip.y + 1.2f)
                    lineTo(rightWing.x, rightWing.y + 1.2f)
                }
                drawPath(
                    path = shadowPath,
                    color = Color.Black.copy(alpha = 0.42f * (1f - 0.35f * anim)),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                    path = ribPath,
                    color = lerp(baseChevronColor, style.glow, anim),
                    style = Stroke(width = 2.1f + 0.7f * anim, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            drawMoldedChevron(upAnim, Offset(c.x, c.y - armDist), 0f, -1f)
            drawMoldedChevron(downAnim, Offset(c.x, c.y + armDist), 0f, 1f)
            drawMoldedChevron(leftAnim, Offset(c.x - armDist, c.y), -1f, 0f)
            drawMoldedChevron(rightAnim, Offset(c.x + armDist, c.y), 1f, 0f)

            // Sculpted concave center thumb pivot dimple with specular highlight shifting with (tiltX, tiltY)
            val dimpleFocus = Offset(
                c.x - tiltX * centerDimpleRadius * 0.22f,
                c.y + 1.5f - tiltY * centerDimpleRadius * 0.22f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.48f),
                        style.dpadBgBottom.copy(alpha = 0.76f),
                    ),
                    center = dimpleFocus,
                    radius = centerDimpleRadius,
                ),
                radius = centerDimpleRadius,
                center = c,
            )
            val specOffset = Offset(
                c.x + tiltX * centerDimpleRadius * 0.26f,
                c.y - centerDimpleRadius * 0.22f + tiltY * centerDimpleRadius * 0.26f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f + 0.08f * press),
                        Color.Transparent,
                    ),
                    center = specOffset,
                    radius = centerDimpleRadius * 0.75f,
                ),
                radius = centerDimpleRadius,
                center = c,
            )
            drawCircle(
                color = lerp(Color.White.copy(alpha = 0.14f), style.glow.copy(alpha = 0.36f), press * 0.5f),
                radius = centerDimpleRadius,
                center = c,
                style = Stroke(width = 1.2f),
            )
        }
    }
}

@Composable
private fun ModernAnalogStick(
    center: Offset,
    radius: Float,
    stickDxProvider: () -> Float,
    stickDyProvider: () -> Float,
    style: GbcaButtonStyle,
    touchMaskProvider: () -> Int,
) {
    val targetDx = stickDxProvider()
    val targetDy = stickDyProvider()
    val stickSpring = remember { spring<Float>(stiffness = 680f, dampingRatio = 0.68f) }
    val animDx by animateFloatAsState(targetDx, stickSpring, label = "stickDx")
    val animDy by animateFloatAsState(targetDy, stickSpring, label = "stickDy")

    val isDeflected by remember(radius) {
        derivedStateOf {
            hypot(stickDxProvider(), stickDyProvider()) > radius * 0.06f ||
                (touchMaskProvider() and DPAD_DIRECTION_MASK) != 0
        }
    }
    val activeGlowAnim by animateFloatAsState(
        targetValue = if (isDeflected) 1f else 0f,
        animationSpec = spring(stiffness = 680f, dampingRatio = 0.72f),
        label = "stickActiveGlow",
    )

    val socketR = radius * 0.98f
    val thumbR = radius * 0.52f

    val socketWellBrush = remember(center, socketR, style) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xCC04060B),
                style.dpadBgBottom.copy(alpha = 0.66f),
                style.dpadBgBottom.copy(alpha = 0.34f),
            ),
            center = center,
            radius = socketR,
        )
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        // 1. Recessed circular socket ring + metallic rim + 4 cardinal alignment ticks (N, S, E, W)
        drawCircle(brush = socketWellBrush, radius = socketR, center = center)
        drawCircle(
            color = lerp(style.dpadBorder.copy(alpha = 0.52f), style.glow.copy(alpha = 0.85f), activeGlowAnim * 0.55f),
            radius = socketR,
            center = center,
            style = Stroke(width = 2.4f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = socketR - 3f,
            center = center,
            style = Stroke(width = 1.1f),
        )

        val tickInner = socketR * 0.82f
        val tickOuter = socketR * 0.94f
        val tickColor = style.dpadBorder.copy(alpha = 0.68f)
        // North, South, East, West ticks
        drawLine(tickColor, Offset(center.x, center.y - tickInner), Offset(center.x, center.y - tickOuter), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(tickColor, Offset(center.x, center.y + tickInner), Offset(center.x, center.y + tickOuter), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(tickColor, Offset(center.x - tickInner, center.y), Offset(center.x - tickOuter, center.y), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawLine(tickColor, Offset(center.x + tickInner, center.y), Offset(center.x + tickOuter, center.y), strokeWidth = 2.4f, cap = StrokeCap.Round)

        // 2. Active directional radial rim glow along deflected direction
        val deflDist = hypot(animDx, animDy)
        if (activeGlowAnim > 0.02f && deflDist > 1f) {
            val nx = animDx / deflDist
            val ny = animDy / deflDist
            val rimGlowCenter = Offset(center.x + nx * socketR * 0.88f, center.y + ny * socketR * 0.88f)
            val rimGlowR = socketR * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.glow.copy(alpha = 0.42f * activeGlowAnim), Color.Transparent),
                    center = rimGlowCenter,
                    radius = rimGlowR,
                ),
                radius = rimGlowR,
                center = rimGlowCenter,
            )
        }

        // 3. 3D Thumb Cap at (c.x + animDx, c.y + animDy)
        val thumbCenter = Offset(center.x + animDx, center.y + animDy)

        // Dynamic offset drop shadow
        val shadowCenter = Offset(thumbCenter.x + animDx * 0.14f, thumbCenter.y + 5f + animDy * 0.14f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                center = shadowCenter,
                radius = thumbR * 1.15f,
            ),
            radius = thumbR * 1.15f,
            center = shadowCenter,
        )

        // Expanding active aura ring
        if (activeGlowAnim > 0.01f) {
            val auraR = thumbR * (1.08f + 0.12f * activeGlowAnim)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.glow.copy(alpha = 0.40f * activeGlowAnim), Color.Transparent),
                    center = thumbCenter,
                    radius = auraR,
                ),
                radius = auraR,
                center = thumbCenter,
            )
        }

        // 3D vertical dome gradient + glossy top bevel rim
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(style.dpadBgTop, style.dpadBgBottom),
                startY = thumbCenter.y - thumbR,
                endY = thumbCenter.y + thumbR,
            ),
            radius = thumbR,
            center = thumbCenter,
        )
        drawCircle(
            color = lerp(style.dpadBorder.copy(alpha = 0.72f), style.glow, activeGlowAnim),
            radius = thumbR,
            center = thumbCenter,
            style = Stroke(width = 2.0f + 1.0f * activeGlowAnim),
        )
        // Glossy top bevel highlight
        drawArc(
            color = Color.White.copy(alpha = 0.30f),
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(thumbCenter.x - thumbR + 2f, thumbCenter.y - thumbR + 2f),
            size = Size((thumbR - 2f) * 2f, (thumbR - 2f) * 2f),
            style = Stroke(width = 2.2f, cap = StrokeCap.Round),
        )

        // Inner concave thumb dish + inner rim highlight
        val dishR = thumbR * 0.66f
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(style.dpadBgBottom, style.dpadBgTop.copy(alpha = 0.92f)),
                startY = thumbCenter.y - dishR,
                endY = thumbCenter.y + dishR,
            ),
            radius = dishR,
            center = thumbCenter,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = dishR,
            center = thumbCenter,
            style = Stroke(width = 1.2f),
        )

        // Central grip ring
        val gripR = thumbR * 0.24f
        drawCircle(
            color = lerp(style.dpadBorder.copy(alpha = 0.45f), style.glow.copy(alpha = 0.90f), activeGlowAnim),
            radius = gripR,
            center = thumbCenter,
            style = Stroke(width = 1.8f),
        )
    }
}

@Composable
private fun FloatingQuickActionButton(
    icon: ImageVector,
    center: Offset,
    radiusPx: Float,
    accent: Color,
    borderGlow: Color,
    active: Boolean,
    alpha: Float,
    onBoundsChanged: (Rect) -> Unit,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    val diameterDp = with(density) { (radiusPx * 2f).toDp() }
    val iconDp = with(density) { (radiusPx * 1.05f).toDp() }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressAnim by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.68f),
        label = "quickBtnPress",
    )
    val bgBrush = remember(active, accent) {
        Brush.verticalGradient(
            if (active) {
                listOf(accent.copy(alpha = 0.42f), Color(0xDD0A0E1A))
            } else {
                listOf(Color(0xCC161C2E), Color(0xCC090C14))
            },
        )
    }
    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - radiusPx).roundToInt(), (center.y - radiusPx).roundToInt()) }
            .size(diameterDp)
            .onGloballyPositioned { coords -> onBoundsChanged(coords.boundsInParent()) }
            .graphicsLayer {
                val s = 1f - 0.13f * pressAnim
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                if (pressAnim > 0.01f) {
                    val ringR = radiusPx * (1.05f + 0.28f * pressAnim)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.42f * pressAnim), Color.Transparent),
                            center = Offset(radiusPx, radiusPx),
                            radius = ringR,
                        ),
                        radius = ringR,
                    )
                }
            }
            .alpha(if (active) 1f else alpha.coerceIn(0.45f, 0.96f))
            .shadow(if (active) 10.dp else 4.dp, CircleShape, spotColor = if (active) accent else borderGlow)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (active || isPressed) 1.8.dp else 1.1.dp,
                color = if (active || isPressed) accent else borderGlow.copy(alpha = 0.55f),
                shape = CircleShape,
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active || isPressed) accent else Color.White,
            modifier = Modifier.size(iconDp),
        )
    }
}

@Composable
private fun ConcaveCircleButton(
    label: String,
    center: Offset,
    radius: Float,
    topColor: Color,
    bottomColor: Color,
    borderGlow: Color,
    textColor: Color,
    keyBit: Int,
    touchMaskProvider: () -> Int,
) {
    val density = LocalDensity.current
    val diameterDp = with(density) { (radius * 2f).toDp() }
    val pressed by remember(keyBit) { derivedStateOf { (touchMaskProvider() and keyBit) != 0 } }
    val pressAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.70f),
        label = "circlePress_$label",
    )
    val normalStrokePx = with(density) { 1.6.dp.toPx() }
    val pressedStrokePx = with(density) { 2.7.dp.toPx() }

    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt()) }
            .size(diameterDp)
            .graphicsLayer {
                val s = 1f - 0.11f * pressAnim
                scaleX = s
                scaleY = s
                translationY = 3.5f * pressAnim
            }
            .drawBehind {
                val glowR = radius * (1.16f + 0.16f * pressAnim)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(borderGlow.copy(alpha = 0.22f + 0.34f * pressAnim), Color.Transparent),
                        center = Offset(radius, radius),
                        radius = glowR,
                    ),
                    radius = glowR,
                )
                val gradTop = lerp(topColor, bottomColor, pressAnim * 0.72f)
                val gradBottom = lerp(bottomColor, topColor, pressAnim * 0.50f)
                drawCircle(
                    brush = Brush.verticalGradient(listOf(gradTop, gradBottom), startY = 0f, endY = radius * 2f),
                    radius = radius,
                )
                // Glossy top-crescent highlight
                drawArc(
                    color = Color.White.copy(alpha = 0.28f * (1f - 0.45f * pressAnim)),
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(3f, 3f),
                    size = Size((radius - 3f) * 2f, (radius - 3f) * 2f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round),
                )
                val borderCol = lerp(borderGlow.copy(alpha = 0.72f), borderGlow, pressAnim)
                val strokeW = normalStrokePx + (pressedStrokePx - normalStrokePx) * pressAnim
                drawCircle(
                    color = borderCol,
                    radius = radius - 1f,
                    style = Stroke(width = strokeW),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontFamily = SpaceGrotesk,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PillButton(
    label: String,
    center: Offset,
    widthPx: Float,
    heightPx: Float,
    bgColor: Color,
    borderColor: Color,
    glowColor: Color,
    textColor: Color,
    keyBit: Int,
    touchMaskProvider: () -> Int,
) {
    val density = LocalDensity.current
    val wDp = with(density) { widthPx.toDp() }
    val hDp = with(density) { heightPx.toDp() }
    val pressed by remember(keyBit) { derivedStateOf { (touchMaskProvider() and keyBit) != 0 } }
    val pressAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.70f),
        label = "pillPress_$label",
    )
    val corner = remember(heightPx) { CornerRadius(heightPx / 2f, heightPx / 2f) }
    val normalStroke = with(density) { 1.2.dp.toPx() }
    val pressedStroke = with(density) { 2.0.dp.toPx() }

    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - widthPx / 2f).roundToInt(), (center.y - heightPx / 2f).roundToInt()) }
            .size(wDp, hDp)
            .rotate(-10f)
            .graphicsLayer {
                val s = 1f - 0.10f * pressAnim
                scaleX = s
                scaleY = s
                translationY = 2.5f * pressAnim
            }
            .drawBehind {
                if (pressAnim > 0.01f) {
                    val glowR = widthPx * 0.62f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.34f * pressAnim), Color.Transparent),
                            center = Offset(widthPx * 0.5f, heightPx * 0.5f),
                            radius = glowR,
                        ),
                        radius = glowR,
                    )
                }
                val fillCol = lerp(bgColor, glowColor.copy(alpha = 0.55f), pressAnim)
                val strokeCol = lerp(borderColor.copy(alpha = 0.85f), glowColor, pressAnim)
                drawRoundRect(color = fillCol, cornerRadius = corner)
                drawRoundRect(
                    color = strokeCol,
                    cornerRadius = corner,
                    style = Stroke(width = normalStroke + (pressedStroke - normalStroke) * pressAnim),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontFamily = WatermelonMono,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ShoulderButton(
    label: String,
    isLeft: Boolean,
    center: Offset,
    widthPx: Float,
    heightPx: Float,
    topColor: Color,
    bottomColor: Color,
    borderGlow: Color,
    textColor: Color,
    keyBit: Int,
    touchMaskProvider: () -> Int,
) {
    val density = LocalDensity.current
    val wDp = with(density) { widthPx.toDp() }
    val hDp = with(density) { heightPx.toDp() }
    val pressed by remember(keyBit) { derivedStateOf { (touchMaskProvider() and keyBit) != 0 } }
    val pressAnim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.70f),
        label = "shoulderPress_$label",
    )
    val normalStrokePx = with(density) { 1.5.dp.toPx() }
    val pressedStrokePx = with(density) { 2.5.dp.toPx() }

    val bumperPath = remember(isLeft, widthPx, heightPx) {
        val outerTopR = heightPx * 0.72f
        val innerTopR = heightPx * 0.28f
        val bottomR = heightPx * 0.26f
        val tl = if (isLeft) outerTopR else innerTopR
        val tr = if (isLeft) innerTopR else outerTopR
        Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, widthPx, heightPx),
                    topLeft = CornerRadius(tl, tl),
                    topRight = CornerRadius(tr, tr),
                    bottomRight = CornerRadius(bottomR, bottomR),
                    bottomLeft = CornerRadius(bottomR, bottomR),
                ),
            )
        }
    }

    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - widthPx / 2f).roundToInt(), (center.y - heightPx / 2f).roundToInt()) }
            .size(wDp, hDp)
            .graphicsLayer {
                val s = 1f - 0.08f * pressAnim
                scaleX = s
                scaleY = s
                translationY = 4f * pressAnim
            }
            .drawBehind {
                if (pressAnim > 0.01f) {
                    val glowR = widthPx * 0.60f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(borderGlow.copy(alpha = 0.36f * pressAnim), Color.Transparent),
                            center = Offset(widthPx * 0.5f, heightPx * 0.5f),
                            radius = glowR,
                        ),
                        radius = glowR,
                    )
                }
                val gradTop = lerp(topColor, bottomColor, pressAnim * 0.65f)
                val gradBottom = lerp(bottomColor, borderGlow.copy(alpha = 0.45f), pressAnim * 0.40f)
                drawPath(
                    path = bumperPath,
                    brush = Brush.verticalGradient(listOf(gradTop, gradBottom), startY = 0f, endY = heightPx),
                )
                // Top specular lip
                val lipLeft = if (isLeft) heightPx * 0.48f else heightPx * 0.22f
                val lipRight = widthPx - (if (isLeft) heightPx * 0.22f else heightPx * 0.48f)
                drawLine(
                    color = Color.White.copy(alpha = 0.26f * (1f - 0.4f * pressAnim)),
                    start = Offset(lipLeft, 2.5f),
                    end = Offset(lipRight, 2.5f),
                    strokeWidth = 2.0f,
                    cap = StrokeCap.Round,
                )
                drawPath(
                    path = bumperPath,
                    color = lerp(borderGlow.copy(alpha = 0.72f), borderGlow, pressAnim),
                    style = Stroke(
                        width = normalStrokePx + (pressedStrokePx - normalStrokePx) * pressAnim,
                        join = StrokeJoin.Round,
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontFamily = SpaceGrotesk,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}
