package com.codmcrosshair.app.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import com.codmcrosshair.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionName: String,
    val tagName: String,
    val notes: String,
    val releaseUrl: String,
    val apkUrl: String?,
    val publishedAt: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val versionName: String) : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Error(val message: String) : UpdateState
}

/**
 * Lightweight GitHub Releases updater.
 *
 * Checks the public release feed for Crosshair Studio, compares the release tag with
 * the installed version, and hands the APK download to Android's DownloadManager.
 * Android does not allow a sideloaded app to silently replace itself: after the APK
 * downloads, the user taps the download notification and confirms installation in the
 * system package installer.
 */
object AppUpdater {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/Schiwi27790/codm-crosshair-studio/releases/latest"
    private const val FALLBACK_RELEASE_URL =
        "https://github.com/Schiwi27790/codm-crosshair-studio/releases/latest"

    suspend fun checkLatest(currentVersion: String = BuildConfig.VERSION_NAME): UpdateState =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CrosshairStudio/$currentVersion")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                }
                val code = connection.responseCode
                if (code != HttpURLConnection.HTTP_OK) {
                    return@withContext UpdateState.Error("GitHub returned HTTP $code")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "")
                if (tag.isBlank()) {
                    return@withContext UpdateState.Error("No release tag found")
                }
                val latestVersion = tag.removePrefix("v").removePrefix("V")
                if (!isNewerVersion(latestVersion, currentVersion)) {
                    return@withContext UpdateState.UpToDate(currentVersion)
                }

                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            val url = asset.optString("browser_download_url", "")
                            if (url.isNotBlank()) {
                                apkUrl = url
                                break
                            }
                        }
                    }
                }

                UpdateState.Available(
                    UpdateInfo(
                        versionName = latestVersion,
                        tagName = tag,
                        notes = json.optString("body", ""),
                        releaseUrl = json.optString("html_url", "").ifBlank { FALLBACK_RELEASE_URL },
                        apkUrl = apkUrl,
                        publishedAt = json.optString("published_at", "")
                    )
                )
            } catch (e: Exception) {
                UpdateState.Error(e.message ?: "No connection")
            } finally {
                connection?.disconnect()
            }
        }

    /** Numeric dotted-version comparison, e.g. 1.10.0 > 1.9.1. */
    fun isNewerVersion(candidate: String, current: String): Boolean {
        val a = candidate.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val b = current.split(Regex("[^0-9]+")).filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
        val count = maxOf(a.size, b.size)
        for (i in 0 until count) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** Starts the APK download through Android's DownloadManager; returns false if it could not start. */
    fun enqueueDownload(context: Context, info: UpdateInfo): Boolean {
        val url = info.apkUrl ?: return false
        return try {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("Crosshair Studio ${info.versionName}")
                .setDescription("Downloading update — tap when complete to install")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
            manager.enqueue(request)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
