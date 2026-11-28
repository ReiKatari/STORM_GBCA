package com.stormgbca.emulator.sgw

import com.stormgbca.emulator.model.RomEntry
import java.util.Locale

object SgwVersionMatcher {
    private val PAREN_OR_BRACKET = Regex("""\([^)]*\)|\[[^\]]*]""")
    private val EXPLICIT_VERSION_REGEX = Regex("""(?i)(?:^|[\s._\-\[\(])(?:v|ver|rev|build)[\s._-]*\d+(?:\.\d+)*""")
    private val EXTRACT_EXPLICIT_VERSION_REGEX = Regex("""(?i)(?:^|[\s._\-\[\(])(?:v|ver|rev)[\s._-]*(\d+(?:\.\d+)*)""")
    private val EXTRACT_DOTTED_VERSION_REGEX = Regex("""(?:^|[\s._\-\[\(])(\d+\.\d+(?:\.\d+)*)(?:$|[\s._\-\]\)])""")
    private val TRANSLATION_TAG_REGEX = Regex(
        """(?i)(?:^|[\s._\-\[\(\{+,/])(?:rus|ru|russian|rusub|перевод|русификатор|storm[\s._-]*team)(?:$|[\s._\-\]\)\}+,/])"""
    )
    private val CYRILLIC_REGEX = Regex("""[\u0400-\u04FF]""")

    fun normalizeTitle(rawTitle: String): String {
        val withoutExt = rawTitle.replace(Regex("""(?i)\.(gb|gbc|gba|sgb|zip|7z|rar)$"""), "")
        val strippedMeta = PAREN_OR_BRACKET.replace(withoutExt, " ")
        val withoutVer = EXPLICIT_VERSION_REGEX.replace(strippedMeta, " ")
        return withoutVer
            .lowercase(Locale.ROOT)
            .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
            .trim()
    }

    fun extractVersion(rawNameOrTitle: String): String? {
        val m = EXTRACT_EXPLICIT_VERSION_REGEX.find(rawNameOrTitle)
            ?: EXTRACT_DOTTED_VERSION_REGEX.find(rawNameOrTitle)
        return m?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    fun hasTranslationMarker(rawName: String): Boolean {
        return TRANSLATION_TAG_REGEX.containsMatchIn(rawName) || CYRILLIC_REGEX.containsMatchIn(rawName)
    }

    fun compareVersions(a: String?, b: String?): Int {
        val aParts = parseVersionParts(a)
        val bParts = parseVersionParts(b)
        if (aParts.isEmpty() && bParts.isEmpty()) return 0
        if (aParts.isEmpty()) return -1
        if (bParts.isEmpty()) return 1

        val len = maxOf(aParts.size, bParts.size)
        for (i in 0 until len) {
            val av = aParts.getOrElse(i) { 0 }
            val bv = bParts.getOrElse(i) { 0 }
            if (av != bv) return av.compareTo(bv)
        }
        return 0
    }

    fun isRemoteNewer(localVer: String?, remoteVer: String?): Boolean {
        if (parseVersionParts(remoteVer).isEmpty()) return false
        if (localVer.isNullOrBlank()) {
            return compareVersions("1.0", remoteVer) < 0
        }
        return compareVersions(localVer, remoteVer) < 0
    }

    private fun parseVersionParts(ver: String?): List<Int> {
        if (ver.isNullOrBlank()) return emptyList()
        val clean = ver.trim().removePrefix("v").removePrefix("V")
        return Regex("""\d+""").findAll(clean).mapNotNull { it.value.toIntOrNull() }.toList()
    }

    fun findUpdates(
        localRoms: List<RomEntry>,
        mainEntries: List<SgwGameEntry>,
        translationEntries: List<SgwGameEntry>,
        installedMetaByUri: Map<String, SgwInstalledMeta> = emptyMap(),
    ): List<SgwUpdateCandidate> {
        if (localRoms.isEmpty()) return emptyList()

        val mainByPlatformId = mainEntries.associateBy { it.platform to it.id }
        val transByPlatformId = translationEntries.associateBy { it.platform to it.id }
        val mainByPlatformTitle = mainEntries.groupBy { it.platform to it.normalizedTitle }
        val transByPlatformTitle = translationEntries.groupBy { it.platform to it.normalizedTitle }

        val updates = ArrayList<SgwUpdateCandidate>()

        for (rom in localRoms) {
            val platform = SgwPlatform.fromNativePlatform(rom.platform)
            val localMeta = installedMetaByUri[rom.uriString]
            val localVer = localMeta?.version?.let(SgwApiClient::stripVersionPrefix)?.takeIf { it.isNotBlank() }
                ?: extractVersion(rom.fileName)
                ?: extractVersion(rom.internalTitle)
            val localTranslated = (localMeta?.isRussian == true) ||
                rom.region.equals("Russia", ignoreCase = true) ||
                hasTranslationMarker(rom.fileName) ||
                hasTranslationMarker(rom.internalTitle) ||
                rom.softPatchUri.isNotBlank()

            val key = normalizeTitle(rom.fileName)
                .ifBlank { normalizeTitle(rom.displayTitle) }
                .ifBlank { normalizeTitle(rom.internalTitle) }
            if (key.length < 2 && (localMeta == null || localMeta.gameId <= 0)) continue

            val transMatch: SgwGameEntry?
            val mainMatch: SgwGameEntry?
            if (localMeta != null && localMeta.gameId > 0) {
                transMatch = transByPlatformId[platform to localMeta.gameId]
                mainMatch = mainByPlatformId[platform to localMeta.gameId]
            } else {
                val lookupKey = platform to key
                transMatch = pickBestMatchingEntry(transByPlatformTitle[lookupKey].orEmpty(), rom)
                mainMatch = pickBestMatchingEntry(mainByPlatformTitle[lookupKey].orEmpty(), rom)
            }

            val candidate = selectBestCandidate(rom, localMeta, localVer, localTranslated, mainMatch, transMatch)
            if (candidate != null) {
                updates.add(candidate)
            }
        }
        return updates
    }

    private fun pickBestMatchingEntry(candidates: List<SgwGameEntry>, rom: RomEntry): SgwGameEntry? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates[0]

        val localCode = rom.gameCode.trim().uppercase(Locale.ROOT)
        val localRegion = normalizeRegionCode(rom.region, rom.fileName)

        return candidates.maxWithOrNull { a, b ->
            val aCodeMatch = if (localCode.length >= 3 && a.codeName?.contains(localCode, ignoreCase = true) == true) 1 else 0
            val bCodeMatch = if (localCode.length >= 3 && b.codeName?.contains(localCode, ignoreCase = true) == true) 1 else 0
            if (aCodeMatch != bCodeMatch) return@maxWithOrNull aCodeMatch.compareTo(bCodeMatch)

            val aRegMatch = if (localRegion.isNotBlank() && a.regions.any { normalizeRegionCode(it, "") == localRegion }) 1 else 0
            val bRegMatch = if (localRegion.isNotBlank() && b.regions.any { normalizeRegionCode(it, "") == localRegion }) 1 else 0
            if (aRegMatch != bRegMatch) return@maxWithOrNull aRegMatch.compareTo(bRegMatch)

            compareVersions(effectiveVersion(a), effectiveVersion(b))
        }
    }

    private fun effectiveVersion(entry: SgwGameEntry): String {
        return entry.translationVersion?.let(SgwApiClient::stripVersionPrefix)?.takeIf { it.isNotBlank() }
            ?: SgwApiClient.stripVersionPrefix(entry.version)
    }

    private fun matchesLocalHashOrMeta(
        rom: RomEntry,
        localMeta: SgwInstalledMeta?,
        remote: SgwGameEntry,
    ): Boolean {
        val localMd5 = rom.md5.trim().lowercase(Locale.ROOT)
        val remoteMd5 = remote.md5?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (localMd5.isNotBlank() && remoteMd5.isNotBlank() && localMd5 == remoteMd5) {
            return true
        }
        val remoteCrc = remote.crc?.trim()?.lowercase(Locale.ROOT)?.padStart(8, '0').orEmpty()
        val localCrc = rom.crc32.toString(16).lowercase(Locale.ROOT).padStart(8, '0')
        if (remoteCrc.isNotBlank() && remoteCrc != "00000000" && localCrc == remoteCrc) {
            return true
        }
        if (localMeta != null && localMeta.gameId == remote.id) {
            val remoteVer = effectiveVersion(remote)
            if (remote.translationReleaseId != null &&
                localMeta.releaseId > 0 &&
                localMeta.releaseId == remote.translationReleaseId &&
                compareVersions(localMeta.version, remoteVer) >= 0
            ) {
                return true
            }
        }
        return false
    }

    private fun selectBestCandidate(
        rom: RomEntry,
        localMeta: SgwInstalledMeta?,
        localVer: String?,
        localTranslated: Boolean,
        mainMatch: SgwGameEntry?,
        transMatch: SgwGameEntry?,
    ): SgwUpdateCandidate? {
        if (transMatch != null && !matchesLocalHashOrMeta(rom, localMeta, transMatch)) {
            val remoteVer = effectiveVersion(transMatch)
            if (!localTranslated) {
                return SgwUpdateCandidate(rom, localVer, transMatch, SgwUpdateReason.RUSSIAN_TRANSLATION_AVAILABLE)
            }
            if (isRemoteNewer(localVer, remoteVer)) {
                return SgwUpdateCandidate(rom, localVer, transMatch, SgwUpdateReason.TRANSLATION_UPDATE)
            }
        }
        if (mainMatch != null && !matchesLocalHashOrMeta(rom, localMeta, mainMatch)) {
            val remoteVer = SgwApiClient.stripVersionPrefix(mainMatch.version)
            if (isRemoteNewer(localVer, remoteVer)) {
                return SgwUpdateCandidate(rom, localVer, mainMatch, SgwUpdateReason.NEWER_VERSION)
            }
        }
        return null
    }

    private fun normalizeRegionCode(region: String, fileName: String): String {
        val u = "$region $fileName".uppercase(Locale.ROOT)
        return when {
            "USA" in u || "(U)" in u || "[U]" in u || "[US]" in u || region.equals("US", true) -> "US"
            "EUR" in u || "EUROPE" in u || "(E)" in u || "[E]" in u || "[EU]" in u || region.equals("EU", true) -> "EU"
            "JPN" in u || "JAPAN" in u || "(J)" in u || "[J]" in u || "[JP]" in u || region.equals("JP", true) -> "JP"
            else -> ""
        }
    }
}
