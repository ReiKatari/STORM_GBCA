package com.stormgbca.emulator.sgw

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import android.system.Os
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.stormgbca.emulator.R
import com.stormgbca.emulator.data.BoxArtRepository
import com.stormgbca.emulator.data.GbcaPrefs
import com.stormgbca.emulator.data.RomRepository
import com.stormgbca.emulator.model.RomEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

object RomFileReplacementManager {
    private const val TAG = "RomFileReplacement"
    private const val MIN_VALID_ROM_BYTES = 512L
    private val romExtensions = setOf("gb", "gbc", "gba", "sgb")

    suspend fun downloadNewRom(
        context: Context,
        entry: SgwGameEntry,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        isCancelled: () -> Boolean,
    ): SgwReplaceResult = withContext(Dispatchers.IO) {
        val targetDirDoc = resolveInstallDirectoryDoc(context)
            ?: return@withContext SgwReplaceResult(success = false, errorMessage = "No writable ROM folder configured")

        val workDir = File(context.cacheDir, "sgw_stage").apply { mkdirs() }
        val partFile = File(workDir, "entry_${entry.id}_${entry.translationReleaseId ?: 0}.part")
        var extractedTempFile: File? = null

        try {
            val outcome = SgwApiClient.downloadWithResume(entry, partFile, onProgress, isCancelled)
            if (!outcome.success) {
                return@withContext SgwReplaceResult(
                    success = false,
                    httpStatusCode = outcome.httpStatusCode,
                    errorMessage = if (outcome.httpStatusCode == 404) {
                        context.getString(R.string.sgw_err_file_missing_on_server)
                    } else {
                        outcome.errorMessage ?: "Download failed"
                    },
                )
            }

            if (isCancelled() || !currentCoroutineContext().isActive) {
                return@withContext SgwReplaceResult(success = false, errorMessage = "Cancelled by user")
            }

            val (romPayload, finalFileName) = prepareRomPayload(partFile, outcome.suggestedFileName, entry)
            extractedTempFile = if (romPayload.absolutePath != partFile.absolutePath) romPayload else null
            verifyRomPayload(romPayload)

            if (isCancelled() || !currentCoroutineContext().isActive) {
                return@withContext SgwReplaceResult(success = false, errorMessage = "Cancelled by user")
            }

            val writtenDoc = writeFileIntoDocumentDir(context, targetDirDoc, romPayload, finalFileName)
                ?: return@withContext SgwReplaceResult(success = false, errorMessage = "Failed to write ROM file")

            if (writtenDoc.length() < MIN_VALID_ROM_BYTES) {
                runCatching { writtenDoc.delete() }
                return@withContext SgwReplaceResult(success = false, errorMessage = "Written ROM file is invalid or empty")
            }

            val resolvedName = writtenDoc.name ?: finalFileName
            val inspected = RomRepository.inspectUri(context, writtenDoc.uri, resolvedName)
            if (inspected == null) {
                runCatching { writtenDoc.delete() }
                return@withContext SgwReplaceResult(success = false, errorMessage = "Downloaded file is not a valid GB/GBC/GBA ROM")
            }

            val updatedCached = GbcaPrefs.getCachedRoms().toMutableList()
            val existingIdx = updatedCached.indexOfFirst { it.uriString == inspected.uriString }
            if (existingIdx >= 0) updatedCached[existingIdx] = inspected else updatedCached.add(inspected)
            GbcaPrefs.saveCachedRoms(updatedCached.distinctBy { it.uriString })

            val recordedVer = entry.translationVersion?.let(SgwApiClient::stripVersionPrefix)?.takeIf { it.isNotBlank() }
                ?: SgwApiClient.stripVersionPrefix(entry.version).ifBlank { "1.0" }
            GbcaPrefs.saveSgwInstalledMeta(
                SgwInstalledMeta(
                    uriString = inspected.uriString,
                    gameId = entry.id,
                    releaseId = entry.translationReleaseId ?: 0,
                    version = recordedVer,
                    internalBuild = 0,
                    md5 = inspected.md5.ifBlank { entry.md5.orEmpty() },
                    isRussian = entry.hasTranslation,
                )
            )

            partFile.delete()
            extractedTempFile?.delete()
            RomRepository.scanFolders(context)

            SgwReplaceResult(
                success = true,
                newRomUri = writtenDoc.uri,
                newFileName = resolvedName,
            )
        } catch (t: Throwable) {
            SgwReplaceResult(success = false, errorMessage = t.message ?: t::class.java.simpleName)
        } finally {
            extractedTempFile?.takeIf { it.exists() }?.delete()
        }
    }

    suspend fun downloadAndReplaceRom(
        context: Context,
        oldRom: RomEntry,
        entry: SgwGameEntry,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
        isCancelled: () -> Boolean,
    ): SgwReplaceResult = withContext(Dispatchers.IO) {
        val oldUri = runCatching { Uri.parse(oldRom.uriString) }.getOrNull()
        val parentDirDoc = resolveParentDirectoryForRom(context, oldUri)
            ?: return@withContext SgwReplaceResult(
                success = false,
                errorMessage = "ROM folder is read-only or unavailable",
            )

        val workDir = File(context.cacheDir, "sgw_stage").apply { mkdirs() }
        val partFile = File(workDir, "replace_${entry.id}_${entry.translationReleaseId ?: 0}.part")
        var extractedTempFile: File? = null

        try {
            val outcome = SgwApiClient.downloadWithResume(entry, partFile, onProgress, isCancelled)
            if (!outcome.success) {
                // Critical safety check: never touch or delete oldRom on HTTP 404 or download failure
                return@withContext SgwReplaceResult(
                    success = false,
                    httpStatusCode = outcome.httpStatusCode,
                    errorMessage = if (outcome.httpStatusCode == 404) {
                        context.getString(R.string.sgw_err_file_missing_on_server)
                    } else {
                        outcome.errorMessage ?: "Download failed"
                    },
                )
            }

            if (isCancelled() || !currentCoroutineContext().isActive) {
                return@withContext SgwReplaceResult(success = false, errorMessage = "Cancelled by user")
            }

            val (romPayload, suggestedName) = prepareRomPayload(partFile, outcome.suggestedFileName, entry)
            extractedTempFile = if (romPayload.absolutePath != partFile.absolutePath) romPayload else null
            verifyRomPayload(romPayload)

            if (isCancelled() || !currentCoroutineContext().isActive) {
                return@withContext SgwReplaceResult(success = false, errorMessage = "Cancelled by user")
            }

            val defaultExt = defaultExtFor(entry.platform)
            val cleanTargetName = resolveCleanTargetFileName(oldRom.fileName, suggestedName, defaultExt)
            val plannedFileName = avoidFileCollision(parentDirDoc, cleanTargetName, defaultExt, ignoreUri = oldUri)
            val tempExt = plannedFileName.substringAfterLast('.', defaultExt).lowercase()
            val tempFileName = "sgw_tmp_${System.currentTimeMillis()}_${entry.id}.$tempExt"

            val tempDoc = writeFileIntoDocumentDir(context, parentDirDoc, romPayload, tempFileName)
                ?: return@withContext SgwReplaceResult(success = false, errorMessage = "Failed to write replacement ROM")

            if (tempDoc.length() < MIN_VALID_ROM_BYTES) {
                runCatching { tempDoc.delete() }
                return@withContext SgwReplaceResult(success = false, errorMessage = "Replacement ROM verification failed")
            }

            val tempResolvedName = tempDoc.name ?: tempFileName
            val inspectedTemp = RomRepository.inspectUri(context, tempDoc.uri, tempResolvedName)
            if (inspectedTemp == null) {
                runCatching { tempDoc.delete() }
                return@withContext SgwReplaceResult(success = false, errorMessage = "Replacement ROM is not a valid GB/GBC/GBA file")
            }

            val tempRom = inspectedTemp.copy(
                isFavorite = oldRom.isFavorite,
                coreOverride = oldRom.coreOverride,
                softPatchUri = if (entry.hasTranslation) "" else oldRom.softPatchUri,
                lastPlayedEpochMs = oldRom.lastPlayedEpochMs,
                totalPlaySeconds = oldRom.totalPlaySeconds,
            )

            val (migratedSaves, migratedStates) = migrateRomData(context, oldRom, tempRom)

            if (isCancelled() || !currentCoroutineContext().isActive) {
                runCatching { tempDoc.delete() }
                return@withContext SgwReplaceResult(success = false, errorMessage = "Cancelled by user")
            }

            // Delete old ROM strictly AFTER verified temp creation and full save migration
            if (oldUri != null && oldUri.toString() != tempDoc.uri.toString()) {
                val oldDeleted = deleteDocumentSafely(context, oldUri)
                if (!oldDeleted) {
                    Log.w(TAG, "Failed to delete old ROM after replacement: ${oldRom.uriString}")
                }
            }

            // Now rename temp -> clean target name (or _updated only if target still collides)
            val finalTargetName = avoidFileCollision(parentDirDoc, plannedFileName, defaultExt)
            val finalDoc = renameOrCopyTempToTarget(
                context = context,
                parentDirDoc = parentDirDoc,
                tempDoc = tempDoc,
                romPayload = romPayload,
                targetFileName = finalTargetName,
            )
            val resolvedNewName = finalDoc.name ?: finalTargetName
            val finalRom = (RomRepository.inspectUri(context, finalDoc.uri, resolvedNewName) ?: inspectedTemp).copy(
                fileName = resolvedNewName,
                uriString = finalDoc.uri.toString(),
                isFavorite = oldRom.isFavorite,
                coreOverride = oldRom.coreOverride,
                softPatchUri = if (entry.hasTranslation) "" else oldRom.softPatchUri,
                lastPlayedEpochMs = oldRom.lastPlayedEpochMs,
                totalPlaySeconds = oldRom.totalPlaySeconds,
            )
            if (finalRom.uriString != tempRom.uriString && finalRom.md5.isBlank()) {
                migrateRomData(context, tempRom, finalRom)
            }

            // Update cached ROM list and installed SGW metadata
            val existingCached = GbcaPrefs.getCachedRoms().toMutableList()
            val idx = existingCached.indexOfFirst { it.uriString == oldRom.uriString }
            if (idx >= 0) {
                existingCached[idx] = finalRom
            } else {
                existingCached.add(finalRom)
            }
            GbcaPrefs.saveCachedRoms(existingCached.distinctBy { it.uriString })
            GbcaPrefs.removeSgwInstalledMeta(oldRom.uriString)

            val recordedVer = entry.translationVersion?.let(SgwApiClient::stripVersionPrefix)?.takeIf { it.isNotBlank() }
                ?: SgwApiClient.stripVersionPrefix(entry.version).ifBlank { "1.0" }
            GbcaPrefs.saveSgwInstalledMeta(
                SgwInstalledMeta(
                    uriString = finalRom.uriString,
                    gameId = entry.id,
                    releaseId = entry.translationReleaseId ?: 0,
                    version = recordedVer,
                    internalBuild = 0,
                    md5 = finalRom.md5.ifBlank { entry.md5.orEmpty() },
                    isRussian = entry.hasTranslation,
                )
            )

            partFile.delete()
            extractedTempFile?.delete()
            RomRepository.scanFolders(context)

            SgwReplaceResult(
                success = true,
                newRomUri = finalDoc.uri,
                newFileName = resolvedNewName,
                migratedSavesCount = migratedSaves,
                migratedStatesCount = migratedStates,
            )
        } catch (t: Throwable) {
            SgwReplaceResult(success = false, errorMessage = t.message ?: t::class.java.simpleName)
        } finally {
            extractedTempFile?.takeIf { it.exists() }?.delete()
        }
    }

    private fun prepareRomPayload(partFile: File, suggestedName: String?, entry: SgwGameEntry): Pair<File, String> {
        val isZip = isZipFile(partFile) || (suggestedName?.endsWith(".zip", ignoreCase = true) == true)
        if (isZip) {
            ZipInputStream(FileInputStream(partFile).buffered()).use { zis ->
                var zipEntry = zis.nextEntry
                while (zipEntry != null) {
                    if (!zipEntry.isDirectory) {
                        val cleanName = sanitizeArchiveRomEntryName(zipEntry.name.orEmpty())
                        if (cleanName != null) {
                            val ext = cleanName.substringAfterLast('.').lowercase()
                            val outTemp = File(partFile.parentFile, "extracted_${entry.id}_${entry.translationReleaseId ?: 0}.$ext")
                            FileOutputStream(outTemp, false).use { out ->
                                zis.copyTo(out)
                                out.flush()
                            }
                            if (outTemp.length() > 0L) {
                                return outTemp to cleanName
                            }
                        }
                    }
                    zipEntry = zis.nextEntry
                }
            }
            throw IllegalStateException("ZIP archive contains no .gb/.gbc/.gba/.sgb ROM file")
        }

        val is7z = isSevenZFile(partFile) || (suggestedName?.endsWith(".7z", ignoreCase = true) == true)
        if (is7z) {
            SevenZFile.builder().setFile(partFile).get().use { sevenZ ->
                var sevenZEntry = sevenZ.nextEntry
                while (sevenZEntry != null) {
                    if (!sevenZEntry.isDirectory) {
                        val cleanName = sanitizeArchiveRomEntryName(sevenZEntry.name.orEmpty())
                        if (cleanName != null) {
                            val ext = cleanName.substringAfterLast('.').lowercase()
                            val outTemp = File(partFile.parentFile, "extracted_${entry.id}_${entry.translationReleaseId ?: 0}.$ext")
                            sevenZ.getInputStream(sevenZEntry).use { input ->
                                FileOutputStream(outTemp, false).use { out ->
                                    input.copyTo(out)
                                    out.flush()
                                }
                            }
                            if (outTemp.length() > 0L) {
                                return outTemp to cleanName
                            }
                        }
                    }
                    sevenZEntry = sevenZ.nextEntry
                }
            }
            throw IllegalStateException("7z archive contains no .gb/.gbc/.gba/.sgb ROM file")
        }

        val defaultExt = defaultExtFor(entry.platform)
        val rawCandidate = suggestedName?.trim()?.takeIf { it.isNotBlank() }
            ?: entry.fileName?.trim()?.takeIf { it.isNotBlank() }
            ?: "${entry.title}.$defaultExt"
        val name = normalizeRomFilename(rawCandidate, defaultExt)
        return partFile to name
    }

    private fun defaultExtFor(platform: SgwPlatform): String = when (platform) {
        SgwPlatform.GB -> "gb"
        SgwPlatform.GBC -> "gbc"
        SgwPlatform.GBA -> "gba"
    }

    private fun sanitizeArchiveRomEntryName(rawEntryName: String): String? {
        val normalized = rawEntryName.replace('\\', '/')
        val segments = normalized.split('/').filter { it.isNotBlank() }
        if (segments.isEmpty() || segments.any { it == ".." }) {
            return null
        }
        val base = segments.last().replace(Regex("""[\\/:*?"<>|]"""), "_").trim()
        if (base.isBlank()) return null
        val ext = base.substringAfterLast('.', "").lowercase()
        return if (ext in romExtensions) base else null
    }

    private fun verifyRomPayload(payload: File) {
        if (!payload.isFile || payload.length() < MIN_VALID_ROM_BYTES) {
            throw IllegalStateException("ROM payload is missing or smaller than $MIN_VALID_ROM_BYTES bytes")
        }
        if (isZipFile(payload) || isSevenZFile(payload)) {
            throw IllegalStateException("ROM payload is still an unextracted archive")
        }
        val head = ByteArray(64)
        val read = FileInputStream(payload).use { it.read(head) }
        if (read > 0) {
            val headText = String(head, 0, read, Charsets.UTF_8).trimStart().lowercase()
            if (
                headText.startsWith("<html") ||
                headText.startsWith("<!doc") ||
                headText.startsWith("<?xml") ||
                headText.startsWith("<head") ||
                headText.startsWith("<body") ||
                headText.startsWith("<script")
            ) {
                throw IllegalStateException("Downloaded payload is HTML/XML instead of a ROM")
            }
        }
    }

    private fun isZipFile(file: File): Boolean {
        if (!file.isFile || file.length() < 4L) return false
        return runCatching {
            FileInputStream(file).use { fis ->
                val sig = ByteArray(4)
                fis.read(sig) == 4 && sig[0] == 0x50.toByte() && sig[1] == 0x4B.toByte()
            }
        }.getOrDefault(false)
    }

    private fun isSevenZFile(file: File): Boolean {
        if (!file.isFile || file.length() < 6L) return false
        return runCatching {
            FileInputStream(file).use { fis ->
                val sig = ByteArray(6)
                fis.read(sig) == 6 &&
                    sig[0] == 0x37.toByte() &&
                    sig[1] == 0x7A.toByte() &&
                    sig[2] == 0xBC.toByte() &&
                    sig[3] == 0xAF.toByte() &&
                    sig[4] == 0x27.toByte() &&
                    sig[5] == 0x1C.toByte()
            }
        }.getOrDefault(false)
    }

    private fun normalizeRomFilename(rawName: String, fallbackExt: String): String {
        val clean = rawName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("""[\\/:*?"<>|]"""), "_").trim()
        val ext = clean.substringAfterLast('.', "").lowercase()
        val base = clean.substringBeforeLast('.').trim()
        return if (ext in romExtensions && base.isNotBlank()) clean else "${base.ifBlank { "game" }}.$fallbackExt"
    }

    private fun resolveCleanTargetFileName(
        oldFileName: String,
        suggestedName: String?,
        defaultExt: String,
    ): String {
        val clean = suggestedName?.trim()?.takeIf { it.isNotBlank() }
            ?.let { normalizeRomFilename(it, defaultExt) }
        if (!clean.isNullOrBlank()) {
            return clean
        }
        val oldBase = oldFileName.substringBeforeLast('.').trim().ifBlank { "game" }
        val oldExt = oldFileName.substringAfterLast('.', defaultExt).lowercase().takeIf { it in romExtensions } ?: defaultExt
        return "${oldBase}_updated.$oldExt"
    }

    private fun findFileIgnoreCase(dirDoc: DocumentFile, fileName: String): DocumentFile? {
        if (dirDoc.uri.scheme == "file" && !dirDoc.uri.path.isNullOrBlank()) {
            val dir = File(dirDoc.uri.path!!)
            val match = dir.listFiles()?.firstOrNull { it.name.equals(fileName, ignoreCase = true) }
            return match?.let(DocumentFile::fromFile)
        }
        return dirDoc.findFile(fileName)
            ?: dirDoc.listFiles().firstOrNull { !it.isDirectory && it.name.equals(fileName, ignoreCase = true) }
    }

    private fun isSameDocument(a: DocumentFile, bUri: Uri?): Boolean {
        if (bUri == null) return false
        if (a.uri == bUri) return true
        if (a.uri.scheme == "file" && bUri.scheme == "file") {
            return a.uri.path == bUri.path
        }
        val aId = runCatching { DocumentsContract.getDocumentId(a.uri) }.getOrNull()
        val bId = runCatching { DocumentsContract.getDocumentId(bUri) }.getOrNull()
        return aId != null && bId != null && aId == bId
    }

    private fun avoidFileCollision(
        dirDoc: DocumentFile,
        candidateName: String,
        defaultExt: String,
        ignoreUri: Uri? = null,
    ): String {
        fun isFree(name: String): Boolean {
            val match = findFileIgnoreCase(dirDoc, name) ?: return true
            return ignoreUri != null && isSameDocument(match, ignoreUri)
        }
        if (isFree(candidateName)) return candidateName
        val base = candidateName.substringBeforeLast('.')
        val ext = candidateName.substringAfterLast('.', defaultExt)
        val updatedName = "${base}_updated.$ext"
        if (isFree(updatedName)) return updatedName
        for (idx in 2 until 100) {
            val numbered = "${base}_updated_$idx.$ext"
            if (isFree(numbered)) return numbered
        }
        return "${base}_updated_${System.currentTimeMillis()}.$ext"
    }

    private fun renameOrCopyTempToTarget(
        context: Context,
        parentDirDoc: DocumentFile,
        tempDoc: DocumentFile,
        romPayload: File,
        targetFileName: String,
    ): DocumentFile {
        if (parentDirDoc.uri.scheme == "file" && !parentDirDoc.uri.path.isNullOrBlank()) {
            val dir = File(parentDirDoc.uri.path!!)
            val srcFile = tempDoc.uri.path?.let(::File)
            val dstFile = File(dir, targetFileName)
            if (srcFile != null && srcFile.exists() && srcFile.renameTo(dstFile) && dstFile.exists()) {
                return DocumentFile.fromFile(dstFile)
            }
        } else {
            val renamedOk = runCatching { tempDoc.renameTo(targetFileName) }.getOrDefault(false)
            if (renamedOk) {
                return tempDoc
            }
        }
        val copiedDoc = writeFileIntoDocumentDir(context, parentDirDoc, romPayload, targetFileName)
        if (copiedDoc != null && copiedDoc.length() >= MIN_VALID_ROM_BYTES) {
            runCatching { tempDoc.delete() }
            return copiedDoc
        }
        return tempDoc
    }

    private fun resolveInstallDirectoryDoc(context: Context): DocumentFile? {
        for (folderStr in GbcaPrefs.getRomFoldersList()) {
            val dirUri = runCatching { Uri.parse(folderStr) }.getOrNull() ?: continue
            val doc = resolveDirectoryDocumentAccurately(context, dirUri)
            if (doc != null && doc.exists() && doc.canWrite()) return doc
        }
        val fallbackDir = RomRepository.getDefaultFallbackRomsDir(context)
        if (fallbackDir.isDirectory && fallbackDir.canWrite()) {
            return DocumentFile.fromFile(fallbackDir)
        }
        val internalFallback = File(context.filesDir, "roms").apply { mkdirs() }
        return if (internalFallback.isDirectory && internalFallback.canWrite()) {
            DocumentFile.fromFile(internalFallback)
        } else {
            null
        }
    }

    private fun resolveParentDirectoryForRom(context: Context, oldUri: Uri?): DocumentFile? {
        if (oldUri != null) {
            if (oldUri.scheme == "file") {
                val parent = oldUri.path?.let(::File)?.parentFile
                if (parent != null && parent.isDirectory && parent.canWrite()) {
                    return DocumentFile.fromFile(parent)
                }
            } else if (oldUri.scheme == "content") {
                val safParent = findSafParentDirectory(context, oldUri)
                if (safParent != null && safParent.exists() && safParent.canWrite()) {
                    return safParent
                }
            }
        }
        return resolveInstallDirectoryDoc(context)
    }

    private fun resolveDirectoryDocumentAccurately(context: Context, uri: Uri): DocumentFile? {
        if (uri.scheme == "file" || uri.scheme == null) {
            val dir = uri.path?.let(::File)
            return if (dir != null && dir.isDirectory) DocumentFile.fromFile(dir) else null
        }
        val treeRoot = runCatching { DocumentFile.fromTreeUri(context, uri) }.getOrNull()
        val treeDocId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
        val docId = if (DocumentsContract.isDocumentUri(context, uri)) {
            runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
        } else {
            null
        }
        if (treeRoot != null && treeDocId != null && docId != null && docId != treeDocId && docId.startsWith(treeDocId)) {
            val rel = docId.removePrefix(treeDocId).trimStart('/', ':')
            var current: DocumentFile? = treeRoot
            for (segment in rel.split('/').filter { it.isNotEmpty() }) {
                current = current?.findFile(segment)?.takeIf { it.isDirectory }
                if (current == null) break
            }
            if (current != null && current.exists()) {
                return current
            }
        }
        return treeRoot
    }

    private fun findSafParentDirectory(context: Context, childUri: Uri): DocumentFile? {
        val childId = runCatching { DocumentsContract.getDocumentId(childUri) }.getOrNull()
        for (folderStr in GbcaPrefs.getRomFoldersList()) {
            val treeUri = runCatching { Uri.parse(folderStr) }.getOrNull() ?: continue
            if (treeUri.scheme == "file") continue
            val rootDoc = runCatching { DocumentFile.fromTreeUri(context, treeUri) }.getOrNull() ?: continue
            if (!rootDoc.exists() || !rootDoc.isDirectory) continue
            val found = findParentInTree(rootDoc, childUri, childId, depth = 0)
            if (found != null) return found
        }
        return null
    }

    private fun findParentInTree(
        dir: DocumentFile,
        targetUri: Uri,
        targetDocId: String?,
        depth: Int,
    ): DocumentFile? {
        if (depth > 8) return null
        for (child in dir.listFiles()) {
            if (child.isDirectory) {
                findParentInTree(child, targetUri, targetDocId, depth + 1)?.let { return it }
            } else {
                if (child.uri == targetUri) return dir
                if (targetDocId != null) {
                    val cId = runCatching { DocumentsContract.getDocumentId(child.uri) }.getOrNull()
                    if (cId == targetDocId) return dir
                }
            }
        }
        return null
    }

    private fun writeFileIntoDocumentDir(
        context: Context,
        dirDoc: DocumentFile,
        source: File,
        fileName: String,
    ): DocumentFile? {
        if (dirDoc.uri.scheme == "file" && !dirDoc.uri.path.isNullOrBlank()) {
            val dest = File(dirDoc.uri.path!!, fileName)
            source.inputStream().use { input ->
                FileOutputStream(dest, false).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }
            return DocumentFile.fromFile(dest)
        }

        val existing = dirDoc.findFile(fileName)
        val created = existing ?: dirDoc.createFile("application/octet-stream", fileName) ?: return null
        val outStream = runCatching { context.contentResolver.openOutputStream(created.uri, "wt") }.getOrNull()
            ?: runCatching { context.contentResolver.openOutputStream(created.uri, "rwt") }.getOrNull()
            ?: runCatching {
                val pfd = context.contentResolver.openFileDescriptor(created.uri, "rw") ?: return@runCatching null
                try {
                    Os.ftruncate(pfd.fileDescriptor, 0L)
                    ParcelFileDescriptor.AutoCloseOutputStream(pfd)
                } catch (t: Throwable) {
                    runCatching { pfd.close() }
                    throw t
                }
            }.getOrNull()
            ?: return null

        outStream.use { out ->
            source.inputStream().use { input ->
                input.copyTo(out)
                out.flush()
            }
        }
        return created
    }

    private fun migrateRomData(context: Context, oldRom: RomEntry, newRom: RomEntry): Pair<Int, Int> {
        var migratedSaves = 0
        var migratedStates = 0
        val oldKey = RomRepository.getRomStorageKey(oldRom)
        val newKey = RomRepository.getRomStorageKey(newRom)
        if (oldKey != newKey) {
            val saveDir = RomRepository.getSaveDir(context)
            val oldSave = File(saveDir, "$oldKey.sav")
            val newSave = File(saveDir, "$newKey.sav")
            if (oldSave.isFile && oldSave.length() > 0L) {
                if (runCatching { oldSave.copyTo(newSave, overwrite = true) }.isSuccess) {
                    migratedSaves++
                }
            }

            val stateDir = RomRepository.getStateDir(context)
            for (slot in 0..10) {
                val oldSs = File(stateDir, "${oldKey}_slot$slot.ss")
                val newSs = File(stateDir, "${newKey}_slot$slot.ss")
                if (oldSs.isFile && oldSs.length() > 0L) {
                    if (runCatching { oldSs.copyTo(newSs, overwrite = true) }.isSuccess) {
                        migratedStates++
                    }
                }
                val oldPng = File(stateDir, "${oldKey}_slot$slot.png")
                val newPng = File(stateDir, "${newKey}_slot$slot.png")
                if (oldPng.isFile) {
                    runCatching { oldPng.copyTo(newPng, overwrite = true) }
                }
                val oldRaProg = File(stateDir, "${oldKey}_slot$slot.ss.raprog")
                val newRaProg = File(stateDir, "${newKey}_slot$slot.ss.raprog")
                if (oldRaProg.isFile) {
                    runCatching { oldRaProg.copyTo(newRaProg, overwrite = true) }
                }
            }

            val oldCheats = GbcaPrefs.getCheatsForRom(oldKey)
            if (oldCheats.isNotEmpty()) {
                GbcaPrefs.saveCheatsForRom(newKey, oldCheats)
            }

            val oldCover = BoxArtRepository.getCustomCoverFile(context, oldRom)
            val newCover = BoxArtRepository.getCustomCoverFile(context, newRom)
            if (oldCover.isFile && oldCover.length() > 128L && oldCover.absolutePath != newCover.absolutePath) {
                runCatching { oldCover.copyTo(newCover, overwrite = true) }
            }
        }
        return migratedSaves to migratedStates
    }

    private fun deleteDocumentSafely(context: Context, uri: Uri): Boolean {
        return runCatching {
            if (uri.scheme == "file") {
                val f = uri.path?.let(::File) ?: return false
                return !f.exists() || f.delete()
            }
            val singleDoc = DocumentFile.fromSingleUri(context, uri)
            if (singleDoc?.delete() == true) return true
            val parent = findSafParentDirectory(context, uri)
            val targetId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
            val matchedChild = parent?.listFiles()?.firstOrNull { c ->
                c.uri == uri || (targetId != null && runCatching { DocumentsContract.getDocumentId(c.uri) }.getOrNull() == targetId)
            }
            if (matchedChild?.delete() == true) return true
            DocumentFile.fromSingleUri(context, uri)?.exists() != true
        }.getOrDefault(false)
    }
}
