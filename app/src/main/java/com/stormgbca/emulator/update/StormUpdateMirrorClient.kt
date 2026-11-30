package com.stormgbca.emulator.update

import android.content.Context
import android.content.Intent
import com.stormgbca.emulator.BuildConfig
import com.stormgbca.emulator.sgw.SgwSmartDns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class UpdateAsset(
    val name: String,
    val url: String,
    val sizeBytes: Long,
)

data class UpdateReleaseInfo(
    val version: String,
    val title: String,
    val changelogMd: String,
    val publishedAt: String,
    val releasePageUrl: String,
    val sourceLabel: String,
    val apkAsset: UpdateAsset?,
)

data class UpdateCheckResult(
    val primary: UpdateReleaseInfo,
    val stormRelease: UpdateReleaseInfo?,
    val githubRelease: UpdateReleaseInfo?,
)

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(val bytesRead: Long, val totalBytes: Long, val speedBytesPerSec: Long) : UpdateDownloadState
    data class Ready(val apkFile: File) : UpdateDownloadState
    data class Error(val message: String) : UpdateDownloadState
}

object StormUpdateMirrorClient {
    private const val GITHUB_API = "https://api.github.com/repos/ReiKatari/STORM_GBCA/releases"
    private const val GITHUB_RELEASES_HTML = "https://github.com/ReiKatari/STORM_GBCA/releases"
    private const val SGW_API = "https://stormgamesworld.ru/api/programs/releases?repo=STORM_GBCA"
    private val USER_AGENT: String
        get() = "STORM-GBCA-Updater/${BuildConfig.VERSION_NAME.trim().removePrefix("v").removePrefix("V")}"

    private val client by lazy {
        SgwSmartDns.createHttpClient()
            .newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkLatestUpdate(
        preferredSource: String = "auto",
        updateChannel: String = "stable",
    ): UpdateCheckResult? = withContext(Dispatchers.IO) {
        val includePrerelease = updateChannel.equals("beta", ignoreCase = true)
        coroutineScope {
            val ghTask = async { fetchGitHubReleases(includePrerelease) }
            val sgwTask = async { fetchSgwReleases(includePrerelease) }

            val ghReleases = ghTask.await().filter { it.apkAsset != null && compareVersions(it.version, BuildConfig.VERSION_NAME) > 0 }
            val sgwReleases = sgwTask.await().filter { it.apkAsset != null && compareVersions(it.version, BuildConfig.VERSION_NAME) > 0 }

            val bestGh = ghReleases.maxWithOrNull { a, b -> compareVersions(a.version, b.version) }
            val bestSgw = sgwReleases.maxWithOrNull { a, b -> compareVersions(a.version, b.version) }
            if (bestGh == null && bestSgw == null) return@coroutineScope null

            val highestVer = when {
                bestGh != null && bestSgw != null ->
                    if (compareVersions(bestSgw.version, bestGh.version) >= 0) bestSgw.version else bestGh.version
                bestSgw != null -> bestSgw.version
                else -> bestGh!!.version
            }

            val sgwForHighest = bestSgw?.takeIf { compareVersions(it.version, highestVer) == 0 }
            val ghForHighest = bestGh?.takeIf { compareVersions(it.version, highestVer) == 0 }

            val primary = when {
                preferredSource.equals("github", ignoreCase = true) -> ghForHighest ?: sgwForHighest
                else -> sgwForHighest ?: ghForHighest
            } ?: return@coroutineScope null

            UpdateCheckResult(
                primary = primary,
                stormRelease = sgwForHighest,
                githubRelease = ghForHighest,
            )
        }
    }

    private fun fetchGitHubReleases(includePrerelease: Boolean = false): List<UpdateReleaseInfo> {
        return runCatching {
            val req = Request.Builder().url(GITHUB_API).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val arr = JSONArray(resp.body?.string() ?: "[]")
                val out = mutableListOf<UpdateReleaseInfo>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    if (obj.optBoolean("draft", false)) continue
                    if (!includePrerelease && obj.optBoolean("prerelease", false)) continue
                    val tag = obj.optString("tag_name", "").trim().removePrefix("v").removePrefix("V")
                    if (tag.isBlank()) continue
                    val assetsArr = obj.optJSONArray("assets")
                    var apk: UpdateAsset? = null
                    if (assetsArr != null) {
                        for (j in 0 until assetsArr.length()) {
                            val a = assetsArr.optJSONObject(j) ?: continue
                            val name = a.optString("name", "")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                apk = UpdateAsset(
                                    name = name,
                                    url = a.optString("browser_download_url", ""),
                                    sizeBytes = a.optLong("size", 0L),
                                )
                                break
                            }
                        }
                    }
                    out.add(
                        UpdateReleaseInfo(
                            version = tag,
                            title = obj.optString("name", "STORM GBCA $tag").ifBlank { "STORM GBCA $tag" },
                            changelogMd = obj.optString("body", ""),
                            publishedAt = obj.optString("published_at", ""),
                            releasePageUrl = obj.optString("html_url", GITHUB_RELEASES_HTML),
                            sourceLabel = "GitHub",
                            apkAsset = apk,
                        )
                    )
                }
                out
            }
        }.getOrDefault(emptyList())
    }

    private fun sanitizeSgwUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val fixedHost = trimmed
            .replace("https://0.0.0.0:4000", "https://stormgamesworld.ru")
            .replace("http://0.0.0.0:4000", "https://stormgamesworld.ru")
        return if (fixedHost.startsWith("/")) "https://stormgamesworld.ru$fixedHost" else fixedHost
    }

    private fun fetchSgwReleases(includePrerelease: Boolean = false): List<UpdateReleaseInfo> {
        return runCatching {
            val req = Request.Builder().url(SGW_API).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val root = JSONObject(resp.body?.string() ?: "{}")
                val repoObj = root.optJSONObject("repository")
                val arr = root.optJSONArray("releases")
                    ?: repoObj?.optJSONArray("releases")
                    ?: return@use emptyList()
                val out = mutableListOf<UpdateReleaseInfo>()
                for (i in 0 until arr.length()) {
                    val rel = arr.optJSONObject(i) ?: continue
                    if (!includePrerelease && rel.optBoolean("isPrerelease", false)) continue
                    val ver = rel.optString("version", "").trim().removePrefix("v").removePrefix("V")
                    if (ver.isBlank()) continue
                    val assetsArr = rel.optJSONArray("assets")
                    var apk: UpdateAsset? = null
                    if (assetsArr != null) {
                        for (j in 0 until assetsArr.length()) {
                            val a = assetsArr.optJSONObject(j) ?: continue
                            val name = a.optString("name", "")
                            if (name.endsWith(".apk", ignoreCase = true)) {
                                val rawDl = a.optString("downloadUrl", "")
                                    .ifBlank { a.optString("browser_download_url", "") }
                                val dlUrl = sanitizeSgwUrl(rawDl)
                                if (dlUrl.isNotBlank()) {
                                    apk = UpdateAsset(name, dlUrl, a.optLong("size", 0L))
                                    break
                                }
                            }
                        }
                    }
                    out.add(
                        UpdateReleaseInfo(
                            version = ver,
                            title = rel.optString("title", "STORM GBCA $ver").ifBlank { "STORM GBCA $ver" },
                            changelogMd = rel.optString("notes", ""),
                            publishedAt = rel.optString("publishedAt", rel.optString("createdAt", "")),
                            releasePageUrl = "https://stormgamesworld.ru/programs?repo=STORM_GBCA",
                            sourceLabel = "STORM GAMES WORLD",
                            apkAsset = apk,
                        )
                    )
                }
                out
            }
        }.getOrDefault(emptyList())
    }

    suspend fun downloadApk(
        context: Context,
        release: UpdateReleaseInfo,
        onProgress: (UpdateDownloadState) -> Unit,
    ) = withContext(Dispatchers.IO) {
        val notifier = UpdateNotificationHelper(context.applicationContext)
        val asset = release.apkAsset ?: run {
            val err = "APK asset not found"
            notifier.showFailed(err)
            onProgress(UpdateDownloadState.Error(err))
            return@withContext
        }
        runCatching {
            val req = Request.Builder().url(asset.url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body ?: error("Empty body")
                val total = body.contentLength().takeIf { it > 0 } ?: asset.sizeBytes
                val outFile = File(context.cacheDir, asset.name.ifBlank { "STORM_GBCA_${release.version}.apk" })
                val buf = ByteArray(16384)
                var readTotal = 0L
                var lastTickMs = System.currentTimeMillis()
                var bytesSinceTick = 0L
                var speed = 0L
                notifier.showDownloading(release.version, 0L, total)

                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        while (true) {
                            val r = input.read(buf)
                            if (r <= 0) break
                            output.write(buf, 0, r)
                            readTotal += r
                            bytesSinceTick += r
                            val now = System.currentTimeMillis()
                            val elapsed = now - lastTickMs
                            if (elapsed >= 300) {
                                speed = (bytesSinceTick * 1000L) / elapsed.coerceAtLeast(1L)
                                lastTickMs = now
                                bytesSinceTick = 0L
                                notifier.showDownloading(release.version, readTotal, total)
                                onProgress(UpdateDownloadState.Downloading(readTotal, total, speed))
                            }
                        }
                    }
                }
                notifier.showReadyToInstall(release.version, buildInstallApkIntent(context, outFile))
                onProgress(UpdateDownloadState.Ready(outFile))
            }
        }.onFailure { err ->
            val msg = err.message ?: "Download failed"
            notifier.showFailed(msg)
            onProgress(UpdateDownloadState.Error(msg))
        }
    }

    fun buildInstallApkIntent(context: Context, apkFile: File): Intent {
        val uri = UpdateContentProvider.getUpdateFileUri(context, apkFile)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun installApk(context: Context, apkFile: File) {
        UpdateNotificationHelper(context.applicationContext).cancel()
        context.startActivity(buildInstallApkIntent(context, apkFile))
    }

    fun compareVersions(a: String, b: String): Int {
        val pa = a.trim().removePrefix("v").removePrefix("V").split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val pb = b.trim().removePrefix("v").removePrefix("V").split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val max = maxOf(pa.size, pb.size)
        for (i in 0 until max) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
