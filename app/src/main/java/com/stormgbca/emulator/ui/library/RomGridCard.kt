package com.stormgbca.emulator.ui.library

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.stormgbca.emulator.R
import com.stormgbca.emulator.data.GbcaPrefs
import com.stormgbca.emulator.model.RomEntry
import com.stormgbca.emulator.sgw.SgwInstalledMeta
import com.stormgbca.emulator.sgw.SgwUpdateCandidate
import com.stormgbca.emulator.sgw.SgwUpdateReason
import com.stormgbca.emulator.sgw.SgwVersionMatcher
import com.stormgbca.emulator.ui.theme.AppThemeManager
import com.stormgbca.emulator.ui.theme.Manrope
import com.stormgbca.emulator.ui.theme.SpaceGrotesk
import com.stormgbca.emulator.ui.theme.WatermelonColors
import com.stormgbca.emulator.ui.theme.WatermelonMono
import com.stormgbca.emulator.ui.theme.watermelon
import ru.stormgames.gbca.NativeCore
import java.io.File
import java.util.Locale
import kotlin.math.absoluteValue

fun platformBadgeColors(platform: Int): Pair<Color, Color> = when (platform) {
    NativeCore.PLATFORM_GB -> Color(0xFF8BAC0F) to Color(0xFF0F1704)
    NativeCore.PLATFORM_GBC -> Color(0xFF7B42F6) to Color(0xFFFFFFFF)
    NativeCore.PLATFORM_GBA -> Color(0xFF4F46E5) to Color(0xFFFFFFFF)
    NativeCore.PLATFORM_SGB -> Color(0xFFF59E0B) to Color(0xFF140C02)
    else -> Color(0xFF8BAC0F) to Color(0xFF0F1704)
}

fun resolveRomRegionBadge(rom: RomEntry): Pair<String, String> {
    val regions = SgwVersionMatcher.extractRegionsFromRom(rom.gameCode, rom.fileName, rom.displayTitle)
    val candidate = regions.firstOrNull() ?: rom.region
    return mapRegionToFlagAndCode(candidate)
}

private fun mapRegionToFlagAndCode(region: String): Pair<String, String> {
    return when (region.trim().uppercase(Locale.ROOT)) {
        "US", "USA" -> "🇺🇸" to "USA"
        "EU", "EUR", "EUROPE" -> "🇪🇺" to "EUR"
        "JP", "JPN", "JAPAN" -> "🇯🇵" to "JPN"
        "RU", "RUS", "RUSSIA" -> "🇷🇺" to "RUS"
        "AU", "AUS", "AUSTRALIA" -> "🇦🇺" to "AUS"
        "KR", "KOR", "KOREA" -> "🇰🇷" to "KOR"
        "CN", "CHN", "CHINA" -> "🇨🇳" to "CHN"
        "DE", "GER", "GERMANY" -> "🇩🇪" to "GER"
        "FR", "FRA", "FRANCE" -> "🇫🇷" to "FRA"
        "IT", "ITA", "ITALY" -> "🇮🇹" to "ITA"
        "ES", "SPA", "SPAIN" -> "🇪🇸" to "SPA"
        "WORLD", "WLD" -> "🌐" to "WLD"
        else -> "🌐" to "WLD"
    }
}

fun fallbackGradient(title: String): Brush {
    val hash = title.hashCode()
    val h1 = (hash.absoluteValue % 360).toFloat()
    val h2 = ((hash / 360).absoluteValue % 360).toFloat()
    return Brush.linearGradient(listOf(Color.hsl(h1, 0.65f, 0.44f), Color.hsl(h2, 0.58f, 0.24f)))
}

fun formatPlayTime(
    seconds: Long,
    hoursUnit: String = "h",
    minutesUnit: String = "m",
): String {
    if (seconds < 60L) return ""
    val mins = seconds / 60L
    val hours = mins / 60L
    val remMins = mins % 60L
    return if (hours > 0L) "${hours}${hoursUnit} ${remMins}${minutesUnit}" else "${remMins}${minutesUnit}"
}

private fun resolveRomVersionLabel(rom: RomEntry, installedMeta: SgwInstalledMeta?): String {
    val transVer = installedMeta?.translationVersion
        ?.let(SgwVersionMatcher::stripVersionPrefix)
        ?.takeIf { it.isNotBlank() }
    if (transVer != null) return transVer
    val baseVer = installedMeta?.version
        ?.let(SgwVersionMatcher::stripVersionPrefix)
        ?.takeIf { it.isNotBlank() }
    if (baseVer != null) return baseVer
    return SgwVersionMatcher.extractVersion(rom.fileName)
        ?.let(SgwVersionMatcher::stripVersionPrefix)
        ?.takeIf { it.isNotBlank() }
        .orEmpty()
}

@Composable
fun RegionBadge(
    flag: String,
    code: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.68f))
            .padding(horizontal = 4.5.dp, vertical = 2.dp),
    ) {
        Text(
            text = flag,
            fontSize = 10.sp,
            lineHeight = 11.sp,
        )
        Spacer(Modifier.width(2.5.dp))
        Text(
            text = code,
            color = Color(0xFFE2E8F0),
            fontFamily = WatermelonMono,
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
        )
    }
}

@Composable
fun PlatformBadge(
    platform: Int,
    label: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 8.5.sp,
) {
    val (platBg, platFg) = platformBadgeColors(platform)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(platBg)
            .padding(horizontal = 5.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            color = platFg,
            fontFamily = WatermelonMono,
            fontSize = fontSize,
            lineHeight = fontSize * 1.15f,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun RaTrophyBadge(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 8.sp,
    iconSize: androidx.compose.ui.unit.Dp = 10.dp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.85f))
            .border(0.7.dp, WatermelonColors.gold.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = WatermelonColors.gold,
                modifier = Modifier.size(iconSize),
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = "RA",
                color = WatermelonColors.gold,
                fontFamily = WatermelonMono,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun RusTranslatedBadge(modifier: Modifier = Modifier) {
    val colors = watermelon
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(colors.green)
            .padding(horizontal = 4.5.dp, vertical = 2.dp),
    ) {
        Text(
            text = stringResource(R.string.sgw_badge_rus),
            color = Color(0xFF05060A),
            fontFamily = WatermelonMono,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun HardwarePill(tag: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xCC0F172A))
            .border(0.7.dp, Color(0xFF00E5FF), RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(
            text = tag,
            color = Color(0xFF00E5FF),
            fontFamily = WatermelonMono,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun RomGridCard(
    rom: RomEntry,
    boxArtPath: String?,
    installedMeta: SgwInstalledMeta? = null,
    hasRaAchievements: Boolean = false,
    gameUpdate: SgwUpdateCandidate? = null,
    onSgwBadgeClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = watermelon
    val context = LocalContext.current
    val cfg = GbcaPrefs.coreConfigState.value
    val cardStyle = AppThemeManager.cardStyleState.value
    val title = rom.formattedTitle(cfg.romDisplayNameMode == 1)

    val corner = when (cardStyle) {
        "3d_boxart" -> 6.dp
        "flat_minimal" -> 3.dp
        else -> 14.dp
    }
    val shape = RoundedCornerShape(corner)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else if (focused) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_scale",
    )

    val (regFlag, regCode) = remember(rom.gameCode, rom.fileName, rom.region) { resolveRomRegionBadge(rom) }
    val isTranslated = remember(rom.fileName, installedMeta) {
        SgwVersionMatcher.hasTranslationMarker(rom.fileName) || installedMeta?.isRussian == true
    }
    val versionLabel = remember(rom.fileName, installedMeta) { resolveRomVersionLabel(rom, installedMeta) }
    val hwTags = remember(rom.hwFlags) {
        buildList {
            if (rom.hasRtc) add("RTC")
            if (rom.hasRumble) add("RUMBLE")
            if (rom.hasSolar) add("SOLAR")
            if (rom.hasGyro || rom.hasTilt) add("GYRO")
        }
    }

    val bgGradient = remember(title) { fallbackGradient(title) }

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(if (cardStyle == "flat_minimal") 0.dp else 10.dp, shape)
            .clip(shape)
            .background(bgGradient)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress,
            ),
    ) {
        if (!boxArtPath.isNullOrBlank()) {
            val imageRequest = remember(boxArtPath) {
                ImageRequest.Builder(context)
                    .data(File(boxArtPath))
                    .size(240, 240)
                    .allowRgb565(true)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val initials = title.split(' ', '-', '_').filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.take(1).uppercase() }.ifBlank { "GB" }
            Text(
                text = initials,
                color = Color.White.copy(alpha = 0.28f),
                fontFamily = SpaceGrotesk,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (cardStyle == "3d_boxart") {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(9.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.White.copy(alpha = 0.30f),
                                Color.Transparent,
                            )
                        )
                    ),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                        )
                    ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(if (focused) 2.5.dp else 1.2.dp, if (focused) colors.red else Color.White.copy(alpha = 0.24f), shape),
        )

        val showUpdateBadge = gameUpdate != null && gameUpdate.updateReason != SgwUpdateReason.RUSSIAN_TRANSLATION_AVAILABLE
        val topBadgeGap = if (showUpdateBadge) 22.dp else 7.dp

        // Top-Start Informational Badges (Region, Platform, RUS, RA, HW)
        val hasTopStartBadges = cfg.showRegionBadge ||
            cfg.showPlatformBadge ||
            isTranslated ||
            (cfg.showRaBadge && hasRaAchievements) ||
            (cfg.showHardwareBadges && hwTags.isNotEmpty())
        if (hasTopStartBadges) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 7.dp, top = topBadgeGap, end = 30.dp),
            ) {
                if (cfg.showRegionBadge) {
                    RegionBadge(flag = regFlag, code = regCode)
                }
                if (cfg.showPlatformBadge) {
                    PlatformBadge(platform = rom.platform, label = rom.platformLabel)
                }
                if (isTranslated) {
                    RusTranslatedBadge()
                }
                if (cfg.showRaBadge && hasRaAchievements) {
                    RaTrophyBadge()
                }
                if (cfg.showHardwareBadges && hwTags.isNotEmpty()) {
                    hwTags.forEach { tag -> HardwarePill(tag) }
                }
            }
        }

        // Top-Center Attached Update Tab (100% STORM DS RomGridCard parity)
        if (showUpdateBadge) {
            val badgeShape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(badgeShape)
                    .background(Color(0xD90A101C))
                    .border(0.85.dp, colors.green.copy(alpha = 0.85f), badgeShape)
                    .let { m -> if (onSgwBadgeClick != null) m.clickable(onClick = onSgwBadgeClick) else m }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdateAlt,
                        contentDescription = null,
                        tint = colors.green,
                        modifier = Modifier.size(9.dp),
                    )
                    Text(
                        text = stringResource(R.string.sgw_badge_update),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        maxLines = 1,
                    )
                }
            }
        }

        // Top-End Favorite Star
        if (rom.isFavorite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(start = 7.dp, end = 7.dp, top = topBadgeGap, bottom = 7.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = WatermelonColors.favoriteStar,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        // Bottom Title & Version / Playtime Strip
        val hoursUnit = stringResource(R.string.unit_hours_short)
        val minutesUnit = stringResource(R.string.unit_minutes_short)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f))))
                .padding(start = 8.dp, end = 8.dp, top = 22.dp, bottom = 7.dp),
        ) {
            Text(
                text = title,
                color = Color.White,
                fontFamily = SpaceGrotesk,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val pt = formatPlayTime(rom.totalPlaySeconds, hoursUnit, minutesUnit)
            val metaStrip = listOfNotNull(
                versionLabel.takeIf { it.isNotEmpty() },
                pt.takeIf { it.isNotEmpty() },
            ).joinToString(" | ")
            if (metaStrip.isNotEmpty()) {
                Text(
                    text = metaStrip,
                    color = Color.White.copy(alpha = 0.85f),
                    fontFamily = WatermelonMono,
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RomListRow(
    rom: RomEntry,
    boxArtPath: String?,
    installedMeta: SgwInstalledMeta? = null,
    hasRaAchievements: Boolean = false,
    gameUpdate: SgwUpdateCandidate? = null,
    onSgwBadgeClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = watermelon
    val context = LocalContext.current
    val cfg = GbcaPrefs.coreConfigState.value
    val title = rom.formattedTitle(cfg.romDisplayNameMode == 1)
    val (regFlag, regCode) = remember(rom.gameCode, rom.fileName, rom.region) { resolveRomRegionBadge(rom) }
    val isTranslated = remember(rom.fileName, installedMeta) {
        SgwVersionMatcher.hasTranslationMarker(rom.fileName) || installedMeta?.isRussian == true
    }
    val versionLabel = remember(rom.fileName, installedMeta) { resolveRomVersionLabel(rom, installedMeta) }
    val hwTags = remember(rom.hwFlags) {
        buildList {
            if (rom.hasRtc) add("RTC")
            if (rom.hasRumble) add("RUMBLE")
            if (rom.hasSolar) add("SOLAR")
            if (rom.hasGyro || rom.hasTilt) add("GYRO")
        }
    }

    val hoursUnit = stringResource(R.string.unit_hours_short)
    val minutesUnit = stringResource(R.string.unit_minutes_short)
    val showUpdateBadge = gameUpdate != null && gameUpdate.updateReason != SgwUpdateReason.RUSSIAN_TRANSLATION_AVAILABLE
    val subtitle = remember(rom.gameCode, rom.fileName, rom.totalPlaySeconds, versionLabel, hoursUnit, minutesUnit) {
        val pt = formatPlayTime(rom.totalPlaySeconds, hoursUnit, minutesUnit)
        val parts = listOfNotNull(
            rom.gameCode.takeIf { it.isNotBlank() },
            versionLabel.takeIf { it.isNotEmpty() },
            pt.takeIf { it.isNotEmpty() },
        )
        if (parts.isNotEmpty()) parts.joinToString(" | ") else rom.fileName
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(0.75.dp, colors.line, RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = if (showUpdateBadge) 18.dp else 8.dp, bottom = 8.dp),
        ) {
        // 1. 48.dp Cover Art with Favorite Star & RA Icon
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(remember(title) { fallbackGradient(title) }),
            contentAlignment = Alignment.Center,
        ) {
            if (!boxArtPath.isNullOrBlank()) {
                val imageRequest = remember(boxArtPath) {
                    ImageRequest.Builder(context)
                        .data(File(boxArtPath))
                        .size(240, 240)
                        .allowRgb565(true)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = imageRequest,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = rom.platformLabel,
                    color = Color.White,
                    fontFamily = WatermelonMono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (rom.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = WatermelonColors.favoriteStar,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
            if (cfg.showRaBadge && hasRaAchievements) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 2.dp, vertical = 1.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = WatermelonColors.gold,
                        modifier = Modifier.size(9.dp),
                    )
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        // 2. Title & Subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.text,
                fontFamily = SpaceGrotesk,
                fontSize = 13.5.sp,
                lineHeight = 17.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = colors.text3,
                    fontFamily = Manrope,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // 3. Right-Stacked Badges (RA, Region, Platform + RUS, HW pills)
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.5.dp),
        ) {
            if (cfg.showRaBadge && hasRaAchievements) {
                RaTrophyBadge(fontSize = 7.5.sp, iconSize = 9.dp)
            }
            if (cfg.showRegionBadge) {
                RegionBadge(flag = regFlag, code = regCode)
            }
            if (cfg.showPlatformBadge || isTranslated) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isTranslated) {
                        RusTranslatedBadge()
                    }
                    if (cfg.showPlatformBadge) {
                        PlatformBadge(platform = rom.platform, label = rom.platformLabel, fontSize = 8.sp)
                    }
                }
            }
            if (cfg.showHardwareBadges && hwTags.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    hwTags.forEach { tag -> HardwarePill(tag) }
                }
            }
        }

        // 4. Context menu action
        IconButton(
            onClick = onLongPress,
            modifier = Modifier.size(34.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = null,
                tint = colors.text3,
                modifier = Modifier.size(19.dp),
            )
        }
        }

        // Top-Center Attached Update Tab (100% STORM DS RomListRow parity)
        if (showUpdateBadge) {
            val badgeShape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(badgeShape)
                    .background(colors.surface2.copy(alpha = 0.94f))
                    .background(colors.green.copy(alpha = 0.16f))
                    .border(0.85.dp, colors.green.copy(alpha = 0.70f), badgeShape)
                    .let { m -> if (onSgwBadgeClick != null) m.clickable(onClick = onSgwBadgeClick) else m }
                    .padding(horizontal = 8.dp, vertical = 1.5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdateAlt,
                        contentDescription = null,
                        tint = colors.green,
                        modifier = Modifier.size(9.dp),
                    )
                    Text(
                        text = stringResource(R.string.sgw_badge_update),
                        color = colors.green,
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
