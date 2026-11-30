package com.stormgbca.emulator.sgw

import android.content.Context
import com.stormgbca.emulator.data.GbcaPrefs
import com.stormgbca.emulator.model.RomEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object SgwCatalogRepository {
    private val _snapshot = MutableStateFlow(SgwCatalogSnapshot())
    val snapshot: StateFlow<SgwCatalogSnapshot> = _snapshot.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val refreshMutex = Mutex()

    suspend fun refreshCatalog(localRoms: List<RomEntry>, forceRefresh: Boolean = false): SgwCatalogSnapshot {
        return refreshMutex.withLock {
            val current = _snapshot.value
            val now = System.currentTimeMillis()
            val hasCachedCatalog = current.gbGames.isNotEmpty() ||
                current.gbcGames.isNotEmpty() ||
                current.gbaGames.isNotEmpty() ||
                current.translations.isNotEmpty()
            if (!forceRefresh && current.fetchedAtEpochMs > 0L && hasCachedCatalog && now - current.fetchedAtEpochMs < 15 * 60_000L) {
                val installedMeta = GbcaPrefs.getSgwInstalledMeta()
                val updates = withContext(Dispatchers.Default) {
                    SgwVersionMatcher.findUpdates(
                        localRoms = localRoms,
                        mainEntries = current.gbGames + current.gbcGames + current.gbaGames,
                        translationEntries = current.translations,
                        installedMetaByUri = installedMeta,
                    )
                }
                val updated = current.copy(updates = updates)
                _snapshot.value = updated
                return@withLock updated
            }

            _isLoading.value = true
            try {
                val fetched = withContext(Dispatchers.IO) {
                    coroutineScope {
                        val gbDeferred = async { SgwApiClient.fetchGames(SgwPlatform.GB) }
                        val gbcDeferred = async { SgwApiClient.fetchGames(SgwPlatform.GBC) }
                        val gbaDeferred = async { SgwApiClient.fetchGames(SgwPlatform.GBA) }
                        val gbTransDeferred = async { SgwApiClient.fetchTranslatedGames(SgwPlatform.GB) }
                        val gbcTransDeferred = async { SgwApiClient.fetchTranslatedGames(SgwPlatform.GBC) }
                        val gbaTransDeferred = async { SgwApiClient.fetchTranslatedGames(SgwPlatform.GBA) }
                        val overviewDeferred = async { SgwApiClient.fetchTranslationsOverview() }

                        val gbRes = gbDeferred.await()
                        val gbcRes = gbcDeferred.await()
                        val gbaRes = gbaDeferred.await()
                        val gbTransRes = gbTransDeferred.await()
                        val gbcTransRes = gbcTransDeferred.await()
                        val gbaTransRes = gbaTransDeferred.await()
                        val overviewRes = overviewDeferred.await()

                        val rawGb = gbRes.getOrDefault(emptyList()).distinctBy { it.platform to it.id }
                        val rawGbc = gbcRes.getOrDefault(emptyList()).distinctBy { it.platform to it.id }
                        val rawGba = gbaRes.getOrDefault(emptyList()).distinctBy { it.platform to it.id }

                        val perPlatformTranslations = (
                            gbTransRes.getOrDefault(emptyList()) +
                                gbcTransRes.getOrDefault(emptyList()) +
                                gbaTransRes.getOrDefault(emptyList())
                            )
                        val overviewTranslations = overviewRes.getOrDefault(emptyList())
                        val rawTranslations = (perPlatformTranslations + overviewTranslations)
                            .distinctBy { it.platform to it.id }

                        val transByPlatformId = rawTranslations.associateBy { it.platform to it.id }
                        val transById = rawTranslations.associateBy { it.id }
                        val allMain = rawGb + rawGbc + rawGba
                        val mainByPlatformId = allMain.associateBy { it.platform to it.id }
                        val mainById = allMain.associateBy { it.id }

                        val gb = rawGb.map { main ->
                            val trans = transByPlatformId[main.platform to main.id] ?: transById[main.id]
                            enrichMainWithTranslation(main, trans)
                        }
                        val gbc = rawGbc.map { main ->
                            val trans = transByPlatformId[main.platform to main.id] ?: transById[main.id]
                            enrichMainWithTranslation(main, trans)
                        }
                        val gba = rawGba.map { main ->
                            val trans = transByPlatformId[main.platform to main.id] ?: transById[main.id]
                            enrichMainWithTranslation(main, trans)
                        }
                        val translations = rawTranslations.map { trans ->
                            val main = mainByPlatformId[trans.platform to trans.id] ?: mainById[trans.id]
                            enrichTranslationWithMain(trans, main)
                        }

                        val errors = listOfNotNull(
                            gbRes.exceptionOrNull()?.message,
                            gbcRes.exceptionOrNull()?.message,
                            gbaRes.exceptionOrNull()?.message,
                            gbTransRes.exceptionOrNull()?.message,
                            gbcTransRes.exceptionOrNull()?.message,
                            gbaTransRes.exceptionOrNull()?.message,
                        )
                        val err = errors.takeIf {
                            gb.isEmpty() && gbc.isEmpty() && gba.isEmpty() && translations.isEmpty()
                        }?.firstOrNull()

                        val installedMeta = GbcaPrefs.getSgwInstalledMeta()
                        val updates = withContext(Dispatchers.Default) {
                            SgwVersionMatcher.findUpdates(
                                localRoms = localRoms,
                                mainEntries = gb + gbc + gba,
                                translationEntries = translations,
                                installedMetaByUri = installedMeta,
                            )
                        }
                        SgwCatalogSnapshot(
                            gbGames = gb,
                            gbcGames = gbc,
                            gbaGames = gba,
                            translations = translations,
                            updates = updates,
                            fetchedAtEpochMs = if (errors.isEmpty()) System.currentTimeMillis() else 0L,
                            errorMessage = err,
                        )
                    }
                }
                _snapshot.value = fetched
                fetched
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun recomputeUpdates(localRoms: List<RomEntry>) {
        val current = _snapshot.value
        if (current.gbGames.isEmpty() && current.gbcGames.isEmpty() && current.gbaGames.isEmpty() && current.translations.isEmpty()) {
            return
        }
        val installedMeta = GbcaPrefs.getSgwInstalledMeta()
        val updates = withContext(Dispatchers.Default) {
            SgwVersionMatcher.findUpdates(
                localRoms = localRoms,
                mainEntries = current.gbGames + current.gbcGames + current.gbaGames,
                translationEntries = current.translations,
                installedMetaByUri = installedMeta,
            )
        }
        _snapshot.value = current.copy(updates = updates)
    }

    suspend fun downloadEntry(
        context: Context,
        entry: SgwGameEntry,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        isCancelled: () -> Boolean,
    ): SgwReplaceResult {
        return RomFileReplacementManager.downloadNewRom(context, entry, onProgress, isCancelled)
    }

    suspend fun updateLocalRom(
        context: Context,
        candidate: SgwUpdateCandidate,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        isCancelled: () -> Boolean,
    ): SgwReplaceResult {
        return RomFileReplacementManager.downloadAndReplaceRom(
            context = context,
            oldRom = candidate.localRom,
            entry = candidate.remoteEntry,
            onProgress = onProgress,
            isCancelled = isCancelled,
        )
    }

    private fun enrichMainWithTranslation(main: SgwGameEntry, trans: SgwGameEntry?): SgwGameEntry {
        if (trans == null) return main
        val combinedUrls = (
            listOf(trans.downloadUrl) +
                trans.fallbackDownloadUrls +
                listOfNotNull(trans.fallbackDownloadUrl) +
                listOf(main.downloadUrl) +
                main.fallbackDownloadUrls +
                listOfNotNull(main.fallbackDownloadUrl) +
                listOfNotNull(
                    trans.translationReleaseId?.takeIf { it > 0 }?.let { "${SgwApiClient.BASE_URL}/dl/$it" },
                    "${SgwApiClient.BASE_URL}/dl/game/${main.id}",
                    "${SgwApiClient.BASE_URL}/api/games/${main.id}/download",
                )
            )
            .filter { it.isNotBlank() }
            .distinct()
        val primaryUrl = combinedUrls.firstOrNull() ?: main.downloadUrl
        val fallbacks = combinedUrls.drop(1)
        return main.copy(
            version = main.version.ifBlank { trans.version },
            coverUrl = main.coverUrl ?: trans.coverUrl,
            downloadUrl = primaryUrl,
            fallbackDownloadUrl = fallbacks.firstOrNull(),
            fallbackDownloadUrls = fallbacks,
            hasTranslation = true,
            translationReleaseId = trans.translationReleaseId ?: main.translationReleaseId,
            translatorTeam = trans.translatorTeam?.takeIf { it.isNotBlank() } ?: main.translatorTeam,
            translationVersion = trans.translationVersion?.takeIf { it.isNotBlank() } ?: main.translationVersion,
            translationType = trans.translationType?.takeIf { it.isNotBlank() } ?: main.translationType,
            translationProgress = trans.translationProgress ?: main.translationProgress,
            translationNotes = trans.translationNotes?.takeIf { it.isNotBlank() } ?: main.translationNotes,
            isStormTeam = trans.isStormTeam || main.isStormTeam,
            fileSizeBytes = if (main.fileSizeBytes > 0L) main.fileSizeBytes else trans.fileSizeBytes,
            regions = main.regions.ifEmpty { trans.regions },
            codeName = main.codeName ?: trans.codeName,
            serialId = main.serialId ?: trans.serialId,
            md5 = main.md5 ?: trans.md5,
            crc = main.crc ?: trans.crc,
            fileName = trans.fileName?.takeIf { it.isNotBlank() } ?: main.fileName,
        )
    }

    private fun enrichTranslationWithMain(trans: SgwGameEntry, main: SgwGameEntry?): SgwGameEntry {
        if (main == null) return trans
        val combinedUrls = (
            listOf(trans.downloadUrl) +
                trans.fallbackDownloadUrls +
                listOfNotNull(trans.fallbackDownloadUrl) +
                listOf(main.downloadUrl) +
                main.fallbackDownloadUrls +
                listOfNotNull(main.fallbackDownloadUrl)
            )
            .filter { it.isNotBlank() }
            .distinct()
        val primaryUrl = combinedUrls.firstOrNull() ?: trans.downloadUrl
        val fallbacks = combinedUrls.drop(1)
        return trans.copy(
            codeName = trans.codeName ?: main.codeName,
            serialId = trans.serialId ?: main.serialId,
            regions = trans.regions.ifEmpty { main.regions },
            coverUrl = trans.coverUrl ?: main.coverUrl,
            version = trans.version.ifBlank { main.version },
            translationVersion = trans.translationVersion?.takeIf { it.isNotBlank() } ?: main.translationVersion,
            fileSizeBytes = if (trans.fileSizeBytes > 0L) trans.fileSizeBytes else main.fileSizeBytes,
            downloadUrl = primaryUrl,
            fallbackDownloadUrl = fallbacks.firstOrNull(),
            fallbackDownloadUrls = fallbacks,
            md5 = trans.md5 ?: main.md5,
            crc = trans.crc ?: main.crc,
            fileName = trans.fileName?.takeIf { it.isNotBlank() } ?: main.fileName,
        )
    }
}
