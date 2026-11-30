package com.stormgbca.emulator.sgw

import com.stormgbca.emulator.model.RomEntry
import java.util.Locale

object SgwVersionMatcher {
    private val PAREN_OR_BRACKET = Regex("""\([^)]*\)|\[[^\]]*]""")
    private val PAREN_OR_BRACKET_CAPTURE = Regex("""\(([^)]+)\)|\[([^\]]+)\]""")
    private val EM_EN_DASH_REGEX = Regex("""[\u2012\u2013\u2014\u2015]""")
    private val LEADING_V_PREFIX_REGEX = Regex("""^[vV]+(?:\s+|\.(?=\d)|(?=\d))""")
    private val DATE_DD_MM_YYYY_REGEX = Regex("""\b\d{1,2}\.\d{1,2}\.\d{4}\b""")
    private val DATE_YYYY_MM_DD_REGEX = Regex("""\b\d{4}\.\d{2}\.\d{2}\b""")
    private val YEAR_4_DIGITS_REGEX = Regex("""^(?:19|20)\d{2}$""")
    private val EXPLICIT_VERSION_REGEX = Regex("""(?i)(?:^|[\s._\-\[\(])(?:v|ver\.?|rev\.?|build)[\s._-]*\d+(?:\.\d+)*""")
    private val EXTRACT_TRANS_VERSION_REGEX = Regex(
        """(?i)(?:^|[\s._\-\(\[])(?:rus|ru|russian|перевод|русификатор|storm[\s._-]*team)[^)\]]{0,24}?(?:v|ver\.?|rev\.?)?[\s._-]*(\d+\.\d+(?:\.\d+)?)(?=$|[\s._\-\]\)\+,a-zA-Z])"""
    )
    private val EXTRACT_BRACKETED_VERSION_REGEX = Regex(
        """(?i)[\(\[]\s*(?:v|ver\.?)?\s*(\d+\.\d+(?:\.\d+)?)\s*[\)\]]"""
    )
    private val EXTRACT_EXPLICIT_VERSION_REGEX = Regex(
        """(?i)(?:^|[\s._\-\(\[])(?:v|ver\.?|rev\.?|build)[\s._-]*(\d+(?:\.\d+)*)(?=$|[\s._\-\]\)\+,a-zA-Z])"""
    )
    private val EXTRACT_DOTTED_VERSION_REGEX = Regex(
        """(?:^|[\s._\-\(\[])(\d+\.\d+(?:\.\d+)*)(?=$|[\s._\-\]\)\+,])"""
    )
    private val TRANSLATION_TAG_REGEX = Regex(
        """(?i)(?:^|[\s._\-\[\(\{+,/])(?:rus|ru|russian|rusub|перевод|русификатор|storm[\s._-]*team)(?:$|[\s._\-\]\)\}+,/])"""
    )
    private val STORM_TEAM_TAG_REGEX = Regex(
        """(?i)(?:^|[\s._\-\[\(\{+,/])storm[\s._-]*team(?:$|[\s._\-\]\)\}+,/])"""
    )
    private val CYRILLIC_REGEX = Regex("""[\u0400-\u04FF]""")
    private val FOUR_CHAR_GAME_CODE_REGEX = Regex("""(?:^|-)\s*([A-Z0-9]{4})\s*(?:-|$)""")

    fun stripVersionPrefix(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val noDash = EM_EN_DASH_REGEX.replace(raw, "-")
        return noDash.trim().replaceFirst(LEADING_V_PREFIX_REGEX, "").trim()
    }

    fun normalizeTitle(rawTitle: String): String {
        val withoutExt = rawTitle.replace(Regex("""(?i)\.(gb|gbc|gba|sgb|zip|7z|rar)$"""), "")
        val strippedMeta = PAREN_OR_BRACKET.replace(withoutExt, " ")
        val withoutVer = EXPLICIT_VERSION_REGEX.replace(strippedMeta, " ")
        return withoutVer
            .lowercase(Locale.ROOT)
            .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
            .trim()
    }

    fun extractVersion(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val sanitized = EM_EN_DASH_REGEX.replace(raw, "-")
            .let { DATE_DD_MM_YYYY_REGEX.replace(it, " ") }
            .let { DATE_YYYY_MM_DD_REGEX.replace(it, " ") }

        // 1) Explicit translation version tag
        for (match in EXTRACT_TRANS_VERSION_REGEX.findAll(sanitized)) {
            val candidate = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (candidate.isNotBlank() && !YEAR_4_DIGITS_REGEX.matches(candidate)) {
                return candidate
            }
        }
        // 2) Standalone parenthesized/bracketed version (last match wins, e.g. "(1.0 - AGB-...) (1.4)")
        EXTRACT_BRACKETED_VERSION_REGEX.findAll(sanitized)
            .mapNotNull { it.groupValues.getOrNull(1)?.trim()?.takeIf { v -> v.isNotBlank() && !YEAR_4_DIGITS_REGEX.matches(v) } }
            .lastOrNull()
            ?.let { return it }

        // 3) Explicit v/ver/rev tags
        for (match in EXTRACT_EXPLICIT_VERSION_REGEX.findAll(sanitized)) {
            val candidate = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (candidate.isNotBlank() && !YEAR_4_DIGITS_REGEX.matches(candidate)) {
                return candidate
            }
        }
        // 4) Fallback dotted version
        for (match in EXTRACT_DOTTED_VERSION_REGEX.findAll(sanitized)) {
            val candidate = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (candidate.isNotBlank()) {
                return candidate
            }
        }
        return null
    }

    fun hasTranslationMarker(raw: String?): Boolean {
        if (raw.isNullOrBlank()) return false
        return TRANSLATION_TAG_REGEX.containsMatchIn(raw) || CYRILLIC_REGEX.containsMatchIn(raw)
    }

    fun extractRegionsFromRom(gameCode: String?, fileName: String?, displayName: String?): List<String> {
        val out = LinkedHashSet<String>()
        for (source in listOfNotNull(fileName, displayName)) {
            if (source.isBlank()) continue
            for (match in PAREN_OR_BRACKET_CAPTURE.findAll(source)) {
                val inner = match.groupValues[1].ifBlank { match.groupValues[2] }
                for (token in inner.split(Regex("""[,/|]+"""))) {
                    mapExplicitRegionToken(token)?.let(out::add)
                }
            }
        }
        if (out.isEmpty()) {
            val code = gameCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (code.length == 4) {
                val codeRegion = when (code[3]) {
                    'E' -> "US"
                    'P', 'D', 'F', 'I', 'S', 'U', 'X', 'Y', 'H', 'V' -> "EU"
                    'J' -> "JP"
                    'W' -> "WW"
                    else -> null
                }
                if (codeRegion != null) {
                    out.add(codeRegion)
                }
            }
        }
        return out.toList()
    }

    fun effectiveVersion(entry: SgwGameEntry): String {
        return stripVersionPrefix(entry.translationVersion)
            .ifBlank { stripVersionPrefix(entry.version) }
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
        val clean = stripVersionPrefix(ver)
        return Regex("""\d+""").findAll(clean).mapNotNull { it.value.toIntOrNull() }.toList()
    }

    fun findMatchingUpdate(entry: SgwGameEntry, updates: List<SgwUpdateCandidate>): SgwUpdateCandidate? {
        return updates.firstOrNull { candidate ->
            val remote = candidate.remoteEntry
            remote.platform == entry.platform &&
                remote.id == entry.id &&
                (remote.translationReleaseId == entry.translationReleaseId || remote.sourceKind == entry.sourceKind)
        }
    }

    fun findInstalledRomForEntry(
        entry: SgwGameEntry,
        localRoms: List<RomEntry>,
        installedMetaByUri: Map<String, SgwInstalledMeta>,
    ): RomEntry? {
        if (localRoms.isEmpty()) return null

        val entryTargetVer = effectiveVersion(entry)
        val entryRegions = normalizeRegions(entry.regions)
        val metaByFileName = buildMetaByFileName(installedMetaByUri)

        for (rom in localRoms) {
            val romPlatform = SgwPlatform.fromNativePlatform(rom.platform)
            if (romPlatform != entry.platform) continue

            val exactMeta = installedMetaByUri[rom.uriString]
            val meta = (exactMeta ?: metaByFileName[rom.fileName.lowercase(Locale.ROOT)])
                ?.takeIf { it.platform == null || it.platform == entry.platform }

            // Check A: recorded SgwInstalledMeta
            if (meta != null && meta.gameId > 0) {
                if (meta.gameId == entry.id && meta.releaseId == (entry.translationReleaseId ?: 0)) {
                    val metaEffectiveVer = metaEffectiveVersion(meta)
                    if (!isRemoteNewer(metaEffectiveVer, entryTargetVer)) {
                        return rom
                    }
                }
                if (exactMeta != null && exactMeta.gameId > 0 && exactMeta.gameId != entry.id) {
                    continue
                }
            }

            // Check B: pre-existing local ROM without matching SGW meta
            val localTranslated = isRomTranslated(rom, meta)
            if (localTranslated != entry.hasTranslation) continue
            if (localTranslated && !translatorsCompatible(rom, meta, entry)) continue

            // Exact MD5 match proves identical ROM payload (not base-ROM CRC32 alone)
            val localMd5 = rom.md5.trim().lowercase(Locale.ROOT)
            val remoteMd5 = entry.md5?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (localMd5.isNotBlank() && remoteMd5.isNotBlank() && localMd5 == remoteMd5) {
                return rom
            }

            // Otherwise require strict identity + compatible region + exact version match
            if (!matchesIdentity(rom, entry)) continue

            val localRegions = resolveLocalRegions(rom, meta)
            if (!regionsCompatibleForExactMatch(localRegions, entryRegions)) continue

            val localVer = localVersionForRom(rom, meta)
            if (isRemoteNewer(localVer, entryTargetVer)) continue
            if (compareVersions(localVer ?: "1.0", entryTargetVer.ifBlank { "1.0" }) != 0) continue

            return rom
        }
        return null
    }

    fun findExistingRomForReplacement(
        entry: SgwGameEntry,
        localRoms: List<RomEntry>,
        installedMetaByUri: Map<String, SgwInstalledMeta>,
        updates: List<SgwUpdateCandidate> = emptyList(),
    ): RomEntry? {
        findMatchingUpdate(entry, updates)?.localRom?.let { return it }
        findInstalledRomForEntry(entry, localRoms, installedMetaByUri)?.let { return it }
        if (localRoms.isEmpty()) return null

        val entryRegions = normalizeRegions(entry.regions)
        val targetFileName = entry.fileName?.trim().orEmpty()
        val metaByFileName = buildMetaByFileName(installedMetaByUri)

        if (targetFileName.isNotBlank()) {
            for (rom in localRoms) {
                if (SgwPlatform.fromNativePlatform(rom.platform) != entry.platform) continue
                if (rom.fileName.equals(targetFileName, ignoreCase = true)) {
                    return rom
                }
            }
        }

        for (rom in localRoms) {
            if (SgwPlatform.fromNativePlatform(rom.platform) != entry.platform) continue
            val exactMeta = installedMetaByUri[rom.uriString]
            val meta = (exactMeta ?: metaByFileName[rom.fileName.lowercase(Locale.ROOT)])
                ?.takeIf { it.platform == null || it.platform == entry.platform }
            val sameGameId = meta != null && meta.gameId > 0 && meta.gameId == entry.id
            if (!sameGameId && !matchesIdentity(rom, entry)) continue

            val localRegions = resolveLocalRegions(rom, meta)
            if (!regionsCompatibleForExactMatch(localRegions, entryRegions)) continue

            val localTranslated = isRomTranslated(rom, meta)
            if (localTranslated != entry.hasTranslation) continue
            if (localTranslated && !translatorsCompatible(rom, meta, entry)) continue
            return rom
        }
        return null
    }

    fun evaluateEntryStatus(
        entry: SgwGameEntry,
        localRoms: List<RomEntry>,
        installedMetaByUri: Map<String, SgwInstalledMeta>,
        updates: List<SgwUpdateCandidate>,
    ): SgwEntryStatus {
        if (findMatchingUpdate(entry, updates) != null) {
            return SgwEntryStatus.UPDATE_AVAILABLE
        }
        if (findInstalledRomForEntry(entry, localRoms, installedMetaByUri) != null) {
            return SgwEntryStatus.INSTALLED
        }
        return SgwEntryStatus.NOT_INSTALLED
    }

    fun findUpdates(
        localRoms: List<RomEntry>,
        mainEntries: List<SgwGameEntry>,
        translationEntries: List<SgwGameEntry>,
        installedMetaByUri: Map<String, SgwInstalledMeta> = emptyMap(),
    ): List<SgwUpdateCandidate> {
        if (localRoms.isEmpty()) return emptyList()

        val allTransPool = (translationEntries + mainEntries.filter { it.hasTranslation })
            .distinctBy { it.entryKey }

        val mainByPlatformId = mainEntries.groupBy { it.platform to it.id }
        val mainByPlatformTitle = mainEntries.groupBy { it.platform to it.normalizedTitle }
        val mainByPlatformCode = indexByCode(mainEntries)
        val mainByPlatformHash = indexByHash(mainEntries)

        val transByPlatformId = allTransPool.groupBy { it.platform to it.id }
        val transByPlatformTitle = allTransPool.groupBy { it.platform to it.normalizedTitle }
        val transByPlatformCode = indexByCode(allTransPool)
        val transByPlatformHash = indexByHash(allTransPool)

        val metaByFileName = buildMetaByFileName(installedMetaByUri)
        val updates = ArrayList<SgwUpdateCandidate>()

        for (rom in localRoms) {
            val platform = SgwPlatform.fromNativePlatform(rom.platform)
            val exactMeta = installedMetaByUri[rom.uriString]
            val localMeta = (exactMeta ?: metaByFileName[rom.fileName.lowercase(Locale.ROOT)])
                ?.takeIf { it.platform == null || it.platform == platform }

            val localVer = localVersionForRom(rom, localMeta)
            val localTranslated = isRomTranslated(rom, localMeta)
            val localRegions = resolveLocalRegions(rom, localMeta)
            val localCode = rom.gameCode.trim().uppercase(Locale.ROOT)
            val key = normalizeTitle(rom.fileName)
                .ifBlank { normalizeTitle(rom.displayTitle) }
                .ifBlank { normalizeTitle(rom.internalTitle) }

            val hasMetaId = localMeta != null && localMeta.gameId > 0
            if (key.length < 2 && localCode.length != 4 && !hasMetaId) continue

            val transCandidates = if (localTranslated) {
                gatherCandidates(
                    rom = rom,
                    platform = platform,
                    key = key,
                    localCode = localCode,
                    localMeta = localMeta,
                    localRegions = localRegions,
                    byId = transByPlatformId,
                    byTitle = transByPlatformTitle,
                    byCode = transByPlatformCode,
                    byHash = transByPlatformHash,
                ).filter { entry ->
                    entry.hasTranslation && translatorsCompatible(rom, localMeta, entry)
                }
            } else {
                emptyList()
            }
            val mainCandidates = if (!localTranslated) {
                gatherCandidates(
                    rom = rom,
                    platform = platform,
                    key = key,
                    localCode = localCode,
                    localMeta = localMeta,
                    localRegions = localRegions,
                    byId = mainByPlatformId,
                    byTitle = mainByPlatformTitle,
                    byCode = mainByPlatformCode,
                    byHash = mainByPlatformHash,
                ).filter { entry -> !entry.hasTranslation }
            } else {
                emptyList()
            }

            val transMatch = pickBestMatchingEntry(transCandidates, rom, localMeta, localRegions)
            val mainMatch = pickBestMatchingEntry(mainCandidates, rom, localMeta, localRegions)

            val candidate = selectBestCandidate(
                rom = rom,
                localMeta = localMeta,
                localVer = localVer,
                localTranslated = localTranslated,
                mainMatch = mainMatch,
                transMatch = transMatch,
            )
            if (candidate != null) {
                updates.add(candidate)
            }
        }
        return updates
    }

    private fun gatherCandidates(
        rom: RomEntry,
        platform: SgwPlatform,
        key: String,
        localCode: String,
        localMeta: SgwInstalledMeta?,
        localRegions: List<String>,
        byId: Map<Pair<SgwPlatform, Int>, List<SgwGameEntry>>,
        byTitle: Map<Pair<SgwPlatform, String>, List<SgwGameEntry>>,
        byCode: Map<Pair<SgwPlatform, String>, List<SgwGameEntry>>,
        byHash: Map<Pair<SgwPlatform, String>, List<SgwGameEntry>>,
    ): List<SgwGameEntry> {
        val raw = LinkedHashMap<String, SgwGameEntry>()
        if (localMeta != null && localMeta.gameId > 0) {
            byId[platform to localMeta.gameId].orEmpty().forEach { raw[it.entryKey] = it }
        }
        if (key.length >= 2) {
            byTitle[platform to key].orEmpty().forEach { raw[it.entryKey] = it }
        }
        if (localCode.length == 4) {
            byCode[platform to localCode].orEmpty().forEach { raw[it.entryKey] = it }
        }
        val localCrc = romCrcHex(rom)
        if (localCrc.isNotBlank()) {
            byHash[platform to localCrc].orEmpty().forEach { raw[it.entryKey] = it }
        }
        val localMd5 = rom.md5.trim().lowercase(Locale.ROOT)
        if (localMd5.isNotBlank()) {
            byHash[platform to localMd5].orEmpty().forEach { raw[it.entryKey] = it }
        }

        return raw.values.filter { entry ->
            val idMatch = localMeta != null && localMeta.gameId > 0 && localMeta.gameId == entry.id
            if (idMatch) {
                true
            } else {
                val entryRegions = normalizeRegions(entry.regions)
                regionsCompatibleForExactMatch(localRegions, entryRegions)
            }
        }
    }

    private fun pickBestMatchingEntry(
        candidates: List<SgwGameEntry>,
        rom: RomEntry,
        localMeta: SgwInstalledMeta?,
        localRegions: List<String>,
    ): SgwGameEntry? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates[0]

        val localCode = rom.gameCode.trim().uppercase(Locale.ROOT)

        return candidates.maxWithOrNull { a, b ->
            val aIdMatch = if (localMeta != null && localMeta.gameId > 0 && localMeta.gameId == a.id) 1 else 0
            val bIdMatch = if (localMeta != null && localMeta.gameId > 0 && localMeta.gameId == b.id) 1 else 0
            if (aIdMatch != bIdMatch) return@maxWithOrNull aIdMatch.compareTo(bIdMatch)

            val aCodeMatch = if (localCode.length == 4 && a.codeName?.contains(localCode, ignoreCase = true) == true) 1 else 0
            val bCodeMatch = if (localCode.length == 4 && b.codeName?.contains(localCode, ignoreCase = true) == true) 1 else 0
            if (aCodeMatch != bCodeMatch) return@maxWithOrNull aCodeMatch.compareTo(bCodeMatch)

            val aRegs = normalizeRegions(a.regions)
            val bRegs = normalizeRegions(b.regions)
            val aRegScore = regionMatchScore(localRegions, aRegs)
            val bRegScore = regionMatchScore(localRegions, bRegs)
            if (aRegScore != bRegScore) return@maxWithOrNull aRegScore.compareTo(bRegScore)

            compareVersions(effectiveVersion(a), effectiveVersion(b))
        }
    }

    private fun regionMatchScore(localRegions: List<String>, entryRegions: List<String>): Int {
        if (localRegions.isNotEmpty() && entryRegions.isNotEmpty()) {
            if (localRegions.any { it in entryRegions }) return 2
            return 0
        }
        return if (entryRegions.isEmpty()) 1 else 0
    }

    private fun selectBestCandidate(
        rom: RomEntry,
        localMeta: SgwInstalledMeta?,
        localVer: String?,
        localTranslated: Boolean,
        mainMatch: SgwGameEntry?,
        transMatch: SgwGameEntry?,
    ): SgwUpdateCandidate? {
        // Strict same-track rule:
        // - Original ROMs can ONLY update to newer original ROMs (never cross-update to translations).
        // - Translated ROMs can ONLY update to newer versions on the same translation track
        //   (STORM TEAM -> STORM TEAM only; third-party -> same third-party track only).
        if (localTranslated) {
            if (transMatch != null &&
                transMatch.hasTranslation &&
                translatorsCompatible(rom, localMeta, transMatch) &&
                !isAlreadyUpToDate(rom, localMeta, localVer, true, transMatch)
            ) {
                val remoteVer = effectiveVersion(transMatch)
                if (isRemoteNewer(localVer, remoteVer)) {
                    return SgwUpdateCandidate(rom, localVer, transMatch, SgwUpdateReason.TRANSLATION_UPDATE)
                }
            }
            return null
        }

        if (mainMatch != null &&
            !mainMatch.hasTranslation &&
            !isAlreadyUpToDate(rom, localMeta, localVer, false, mainMatch)
        ) {
            val remoteVer = effectiveVersion(mainMatch)
            if (isRemoteNewer(localVer, remoteVer)) {
                return SgwUpdateCandidate(rom, localVer, mainMatch, SgwUpdateReason.NEWER_VERSION)
            }
        }
        return null
    }

    private fun isAlreadyUpToDate(
        rom: RomEntry,
        localMeta: SgwInstalledMeta?,
        localVer: String?,
        localTranslated: Boolean,
        match: SgwGameEntry,
    ): Boolean {
        val targetVer = effectiveVersion(match)
        if (localMeta != null && localMeta.gameId == match.id && localMeta.releaseId == (match.translationReleaseId ?: 0)) {
            val metaEffectiveVer = metaEffectiveVersion(localMeta)
            if (!isRemoteNewer(metaEffectiveVer, targetVer)) {
                return true
            }
        }
        if (rom.romSize > 0L && match.fileSizeBytes > 0L && rom.romSize == match.fileSizeBytes &&
            compareVersions(localVer ?: "1.0", targetVer.ifBlank { "1.0" }) == 0 &&
            localTranslated == match.hasTranslation
        ) {
            return true
        }
        if (localTranslated == match.hasTranslation && matchesExactFileHash(rom, match)) {
            return true
        }
        return false
    }

    private fun matchesExactFileHash(rom: RomEntry, remote: SgwGameEntry): Boolean {
        val localMd5 = rom.md5.trim().lowercase(Locale.ROOT)
        val remoteMd5 = remote.md5?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (localMd5.isNotBlank() && remoteMd5.isNotBlank() && localMd5 == remoteMd5) {
            return true
        }
        val remoteCrc = remote.crc?.trim()?.lowercase(Locale.ROOT)?.padStart(8, '0').orEmpty()
        val localCrc = romCrcHex(rom)
        if (localCrc.isNotBlank() && remoteCrc.isNotBlank() && remoteCrc != "00000000" && localCrc == remoteCrc) {
            return true
        }
        return false
    }

    private fun matchesIdentity(rom: RomEntry, entry: SgwGameEntry): Boolean {
        val localNorm = normalizeTitle(rom.fileName)
            .ifBlank { normalizeTitle(rom.displayTitle) }
            .ifBlank { normalizeTitle(rom.internalTitle) }
        if (localNorm.isNotBlank() && localNorm == entry.normalizedTitle) {
            return true
        }
        val localCode = rom.gameCode.trim().uppercase(Locale.ROOT)
        if (localCode.length == 4 && entry.codeName?.contains(localCode, ignoreCase = true) == true) {
            return true
        }
        val localCrc = romCrcHex(rom)
        val localMd5 = rom.md5.trim().lowercase(Locale.ROOT)
        val serial = entry.serialId?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (serial.isNotBlank()) {
            if (localCrc.isNotBlank() && serial.padStart(8, '0') == localCrc) return true
            if (localMd5.isNotBlank() && serial == localMd5) return true
        }
        return matchesExactFileHash(rom, entry)
    }

    private fun regionsCompatibleForExactMatch(localRegions: List<String>, entryRegions: List<String>): Boolean {
        if (localRegions.isEmpty() && entryRegions.isNotEmpty()) {
            return false
        }
        if (entryRegions == listOf("WW") && localRegions.any { it != "WW" }) {
            return false
        }
        if (localRegions.isNotEmpty() && entryRegions.isNotEmpty()) {
            return localRegions.any { it in entryRegions }
        }
        return true
    }

    private fun isRomTranslated(rom: RomEntry, meta: SgwInstalledMeta?): Boolean {
        return (meta?.isTranslated == true) ||
            (meta?.isRussian == true) ||
            (meta?.isStormTeam == true) ||
            rom.region.equals("Russia", ignoreCase = true) ||
            hasTranslationMarker(rom.fileName) ||
            hasTranslationMarker(rom.internalTitle) ||
            rom.softPatchUri.isNotBlank()
    }

    private fun isRomStormTeam(rom: RomEntry, meta: SgwInstalledMeta?): Boolean {
        if (meta != null) {
            if (meta.isStormTeam) return true
            if (meta.translatorTeam?.contains("STORM", ignoreCase = true) == true) return true
            if (!meta.translatorTeam.isNullOrBlank()) return false
        }
        return STORM_TEAM_TAG_REGEX.containsMatchIn(rom.fileName) ||
            STORM_TEAM_TAG_REGEX.containsMatchIn(rom.displayTitle) ||
            STORM_TEAM_TAG_REGEX.containsMatchIn(rom.internalTitle)
    }

    private fun translatorsCompatible(rom: RomEntry, meta: SgwInstalledMeta?, entry: SgwGameEntry): Boolean {
        if (!entry.hasTranslation) return false
        val localStorm = isRomStormTeam(rom, meta)
        if (localStorm != entry.isStormTeam) return false
        if (!localStorm) {
            val localTeam = meta?.translatorTeam?.trim().orEmpty()
            val remoteTeam = entry.translatorTeam?.trim().orEmpty()
            if (localTeam.isNotBlank() && remoteTeam.isNotBlank()) {
                return localTeam.equals(remoteTeam, ignoreCase = true)
            }
        }
        return true
    }

    private fun metaEffectiveVersion(meta: SgwInstalledMeta): String {
        return stripVersionPrefix(meta.translationVersion)
            .ifBlank { stripVersionPrefix(meta.version) }
    }

    private fun localVersionForRom(rom: RomEntry, meta: SgwInstalledMeta?): String? {
        val fromMeta = meta?.let(::metaEffectiveVersion)?.takeIf { it.isNotBlank() }
        if (fromMeta != null) return fromMeta
        return extractVersion(rom.fileName) ?: extractVersion(rom.internalTitle)
    }

    private fun resolveLocalRegions(rom: RomEntry, meta: SgwInstalledMeta?): List<String> {
        val extracted = extractRegionsFromRom(rom.gameCode, rom.fileName, rom.displayTitle)
        if (extracted.isNotEmpty()) return normalizeRegions(extracted)
        return normalizeRegions(meta?.regions.orEmpty())
    }

    private fun buildMetaByFileName(installedMetaByUri: Map<String, SgwInstalledMeta>): Map<String, SgwInstalledMeta> {
        val map = HashMap<String, SgwInstalledMeta>()
        for (meta in installedMetaByUri.values) {
            val name = meta.fileName.trim().lowercase(Locale.ROOT)
            if (name.isNotBlank()) {
                map[name] = meta
            }
        }
        return map
    }

    private fun indexByCode(entries: List<SgwGameEntry>): Map<Pair<SgwPlatform, String>, List<SgwGameEntry>> {
        val map = HashMap<Pair<SgwPlatform, String>, MutableList<SgwGameEntry>>()
        for (entry in entries) {
            val codeName = entry.codeName?.uppercase(Locale.ROOT).orEmpty()
            if (codeName.isBlank()) continue
            val m = FOUR_CHAR_GAME_CODE_REGEX.find(codeName)
            val code4 = m?.groupValues?.getOrNull(1) ?: codeName.takeIf { it.length == 4 }
            if (!code4.isNullOrBlank()) {
                map.getOrPut(entry.platform to code4) { ArrayList() }.add(entry)
            }
        }
        return map
    }

    private fun indexByHash(entries: List<SgwGameEntry>): Map<Pair<SgwPlatform, String>, List<SgwGameEntry>> {
        val map = HashMap<Pair<SgwPlatform, String>, MutableList<SgwGameEntry>>()
        for (entry in entries) {
            val serial = entry.serialId?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (serial.isNotBlank()) {
                val normSerial = if (serial.length <= 8) serial.padStart(8, '0') else serial
                map.getOrPut(entry.platform to normSerial) { ArrayList() }.add(entry)
            }
            val crc = entry.crc?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (crc.isNotBlank() && crc != "00000000") {
                map.getOrPut(entry.platform to crc.padStart(8, '0')) { ArrayList() }.add(entry)
            }
            val md5 = entry.md5?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (md5.isNotBlank()) {
                map.getOrPut(entry.platform to md5) { ArrayList() }.add(entry)
            }
        }
        return map
    }

    private fun romCrcHex(rom: RomEntry): String {
        if (rom.crc32 == 0L) return ""
        return rom.crc32.toString(16).lowercase(Locale.ROOT).padStart(8, '0')
    }

    internal fun normalizeRegions(regions: List<String>): List<String> {
        val out = LinkedHashSet<String>()
        for (item in regions) {
            for (part in item.split(Regex("""[,/|]+"""))) {
                mapExplicitRegionToken(part)?.let(out::add)
            }
        }
        return out.toList()
    }

    private fun mapExplicitRegionToken(raw: String): String? {
        return when (raw.trim().uppercase(Locale.ROOT)) {
            "US", "USA", "U" -> "US"
            "EU", "EUR", "EUROPE", "E" -> "EU"
            "JP", "JPN", "JAPAN", "J" -> "JP"
            "WW", "WORLD", "W" -> "WW"
            "AU", "AUS", "AUSTRALIA" -> "AU"
            "RU", "RUS", "RUSSIA" -> "RU"
            else -> null
        }
    }
}
