package com.mla.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.mla.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import com.mla.core.network.DohDns
import com.mla.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object AppUpdateConfig {
    const val GITHUB_REPO_URL = "https://github.com/N4chtF4ust/MLA"
    val updateRepository = BuildConfig.UPDATE_REPOSITORY
    val GITHUB_RELEASES_URL = if (updateRepository.isNotBlank()) "https://github.com/$updateRepository/releases" else "$GITHUB_REPO_URL/releases"
    val GITHUB_LATEST_API_URL = "https://api.github.com/repos/$updateRepository/releases/latest"
    val GITHUB_ALL_RELEASES_API_URL = "https://api.github.com/repos/$updateRepository/releases"

    fun isTrustedDownload(url: String): Boolean {
        val parsed = url.toHttpUrlOrNull() ?: return false
        return updateRepository.isNotBlank() && parsed.isHttps && parsed.host == "github.com" &&
            parsed.encodedPath.startsWith("/$updateRepository/releases/download/")
    }
}

@Immutable
data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val changelog: String,
    val publishedAt: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long = 0L,
    val isPrerelease: Boolean = false
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpdateAvailable(val release: ReleaseInfo, val currentVersion: String) : UpdateCheckState
    data class UpToDate(val currentVersion: String, val latestRelease: ReleaseInfo? = null) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(val progressFraction: Float, val downloadedBytes: Long, val totalBytes: Long) : ApkDownloadState
    data class ReadyToInstall(val apkFile: File) : ApkDownloadState
    data class Error(val message: String) : ApkDownloadState
}

fun isRemoteVersionNewer(currentVersion: String, remoteTag: String): Boolean {
    val cleanCurrent = currentVersion.trim().removePrefix("v").removePrefix("V")
    val cleanRemote = remoteTag.trim().removePrefix("v").removePrefix("V")

    val currentCore = cleanCurrent.substringBefore("-").substringBefore("+")
    val remoteCore = cleanRemote.substringBefore("-").substringBefore("+")

    val currentParts = currentCore.split(".").mapNotNull { it.toIntOrNull() }
    val remoteParts = remoteCore.split(".").mapNotNull { it.toIntOrNull() }

    val maxLen = maxOf(currentParts.size, remoteParts.size)
    for (i in 0 until maxLen) {
        val curr = currentParts.getOrElse(i) { 0 }
        val rem = remoteParts.getOrElse(i) { 0 }
        if (rem > curr) return true
        if (rem < curr) return false
    }

    val currentHasPreRelease = cleanCurrent.contains("-") && !cleanCurrent.contains("-stable", ignoreCase = true)
    val remoteHasPreRelease = cleanRemote.contains("-") && !cleanRemote.contains("-stable", ignoreCase = true)

    if (currentHasPreRelease && !remoteHasPreRelease) {
        return true
    }

    return false
}

class AppUpdateManager private constructor(private val context: Context) {

    private val preferencesRepository = PreferencesRepository.getInstance(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    private val _downloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    val downloadState: StateFlow<ApkDownloadState> = _downloadState.asStateFlow()

    private val _bannerDismissedForSession = MutableStateFlow(false)
    val bannerDismissedForSession: StateFlow<Boolean> = _bannerDismissedForSession.asStateFlow()

    private val _autoPopupShownForSession = MutableStateFlow(false)
    val autoPopupShownForSession: StateFlow<Boolean> = _autoPopupShownForSession.asStateFlow()

    fun getCurrentVersionName(): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }

    suspend fun checkForUpdates(forceManual: Boolean = false) {
        if (AppUpdateConfig.updateRepository.isBlank()) {
            _updateState.value = if (forceManual) UpdateCheckState.Error("MLA update repository is not configured") else UpdateCheckState.Idle
            return
        }
        _updateState.value = UpdateCheckState.Checking
        val currentVersion = getCurrentVersionName()

        withContext(Dispatchers.IO) {
            try {
                val includePrereleases = preferencesRepository.includePrereleases.first()
                val client = DohDns.sharedBaseClient.newBuilder().followSslRedirects(false).build()

                var releaseJson: JSONObject? = null

                if (!includePrereleases) {
                    val request = Request.Builder()
                        .url(AppUpdateConfig.GITHUB_LATEST_API_URL)
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "mla-App")
                        .build()

                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string()
                            if (!body.isNullOrBlank()) {
                                releaseJson = JSONObject(body)
                            }
                        }
                    }
                }

                // If latest release was not found (404, or prereleases requested), query all releases
                if (releaseJson == null) {
                    val request = Request.Builder()
                        .url(AppUpdateConfig.GITHUB_ALL_RELEASES_API_URL)
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "mla-App")
                        .build()

                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string()
                            if (!body.isNullOrBlank()) {
                                val array = JSONArray(body)
                                for (i in 0 until array.length()) {
                                    val obj = array.getJSONObject(i)
                                    if (obj.optBoolean("draft", false)) continue
                                    val isPre = obj.optBoolean("prerelease", false)
                                    if (includePrereleases || !isPre) {
                                        releaseJson = obj
                                        break
                                    }
                                }
                            }
                        }
                    }
                }

                preferencesRepository.setLastUpdateCheckTimestamp(System.currentTimeMillis())

                if (releaseJson == null) {
                    _updateState.value = UpdateCheckState.UpToDate(currentVersion, null)
                    return@withContext
                }

                val release = parseReleaseInfo(releaseJson)
                if (isRemoteVersionNewer(currentVersion, release.tagName)) {
                    _updateState.value = UpdateCheckState.UpdateAvailable(release, currentVersion)
                } else {
                    _updateState.value = UpdateCheckState.UpToDate(currentVersion, release)
                }
            } catch (e: Exception) {
                if (forceManual) {
                    _updateState.value = UpdateCheckState.Error(e.message ?: "Failed to check for updates")
                } else {
                    _updateState.value = UpdateCheckState.UpToDate(currentVersion, null)
                }
            }
        }
    }

    private fun parseReleaseInfo(json: JSONObject): ReleaseInfo {
        val tagName = json.optString("tag_name", "").ifBlank { "v1.0.0" }
        val versionName = tagName.removePrefix("v").removePrefix("V")
        val releaseTitle = json.optString("name", "").ifBlank { tagName }
        val changelog = json.optString("body", "").ifBlank { "Bug fixes and performance improvements." }
        val rawPublishedAt = json.optString("published_at", "")
        val publishedAt = formatPublishedDate(rawPublishedAt)
        val htmlUrl = json.optString("html_url", AppUpdateConfig.GITHUB_RELEASES_URL)
        val isPrerelease = json.optBoolean("prerelease", false)

        var apkDownloadUrl: String? = null
        var apkSizeBytes = 0L

        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val assetName = asset.optString("name", "")
                if (assetName.endsWith(".apk", ignoreCase = true)) {
                    val url = asset.optString("browser_download_url")
                    if (AppUpdateConfig.isTrustedDownload(url)) {
                        apkDownloadUrl = url
                        apkSizeBytes = asset.optLong("size", 0L)
                        break
                    }
                }
            }
        }

        return ReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            releaseTitle = releaseTitle,
            changelog = changelog,
            publishedAt = publishedAt,
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkDownloadUrl,
            apkSizeBytes = apkSizeBytes,
            isPrerelease = isPrerelease
        )
    }

    private fun formatPublishedDate(isoStr: String): String {
        if (isoStr.isBlank()) return "Recently"
        return try {
            val instant = Instant.parse(isoStr)
            val zdt = instant.atZone(ZoneId.systemDefault())
            DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.US).format(zdt)
        } catch (_: Exception) {
            isoStr.substringBefore("T")
        }
    }

    fun downloadAndInstallUpdate(release: ReleaseInfo) {
        val downloadUrl = release.apkDownloadUrl
        if (downloadUrl.isNullOrBlank() || !AppUpdateConfig.isTrustedDownload(downloadUrl)) {
            _downloadState.value = ApkDownloadState.Error("No trusted MLA APK download is available")
            return
        }

        scope.launch(Dispatchers.IO) {
            var downloadedApk: File? = null
            var verified = false
            try {
                _downloadState.value = ApkDownloadState.Downloading(0f, 0L, release.apkSizeBytes)
                val updatesDir = File(context.cacheDir, "updates")
                if (!updatesDir.exists()) {
                    updatesDir.mkdirs()
                }

                val apkFile = File.createTempFile("mla-update-", ".apk", updatesDir)
                downloadedApk = apkFile

                val client = DohDns.sharedBaseClient.newBuilder().followSslRedirects(false).build()
                val request = Request.Builder()
                    .url(downloadUrl)
                    .header("User-Agent", "mla-App")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        _downloadState.value = ApkDownloadState.Error("HTTP download error: ${response.code}")
                        return@launch
                    }

                    val body = response.body ?: run {
                        _downloadState.value = ApkDownloadState.Error("Empty response body from GitHub")
                        return@launch
                    }

                    val totalBytes = if (body.contentLength() > 0) body.contentLength() else release.apkSizeBytes
                    var downloadedBytes = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(apkFile).use { output ->
                            val buffer = ByteArray(8 * 1024)
                            var bytesRead: Int
                            var lastProgressUpdate = 0L

                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                downloadedBytes += bytesRead

                                val now = System.currentTimeMillis()
                                if (now - lastProgressUpdate > 100 || downloadedBytes == totalBytes) {
                                    lastProgressUpdate = now
                                    val fraction = if (totalBytes > 0) {
                                        (downloadedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                    _downloadState.value = ApkDownloadState.Downloading(fraction, downloadedBytes, totalBytes)
                                }
                            }
                            output.flush()
                        }
                    }
                }

                if (!isTrustedUpdate(apkFile)) {
                    apkFile.delete()
                    _downloadState.value = ApkDownloadState.Error("APK package, version, or signing certificate does not match MLA")
                    return@launch
                }
                verified = true
                _downloadState.value = ApkDownloadState.ReadyToInstall(apkFile)
                withContext(Dispatchers.Main) {
                    triggerInstallApk(apkFile, release.htmlUrl)
                }
            } catch (e: Exception) {
                _downloadState.value = ApkDownloadState.Error(e.message ?: "Download failed")
            } finally {
                if (!verified) downloadedApk?.delete()
            }
        }
    }

    fun triggerInstallApk(apkFile: File, fallbackUrl: String) {
        try {
            if (!isTrustedUpdate(apkFile)) {
                _downloadState.value = ApkDownloadState.Error("APK verification failed")
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!context.packageManager.canRequestPackageInstalls()) {
                    val settingsIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(settingsIntent)
                    return
                }
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(installIntent)
        } catch (_: Exception) {
            _downloadState.value = ApkDownloadState.Error("Unable to open the Android package installer")
        }
    }

    @Suppress("DEPRECATION")
    private fun isTrustedUpdate(apk: File): Boolean = runCatching {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = pm.getPackageInfo(context.packageName, flags)
        val candidate = pm.getPackageArchiveInfo(apk.absolutePath, flags) ?: return false
        val installedSignatures = if (Build.VERSION.SDK_INT >= 28) installed.signingInfo?.apkContentsSigners else installed.signatures
        val candidateSignatures = if (Build.VERSION.SDK_INT >= 28) candidate.signingInfo?.apkContentsSigners else candidate.signatures
        val installedVersion = if (Build.VERSION.SDK_INT >= 28) installed.longVersionCode else installed.versionCode.toLong()
        val candidateVersion = if (Build.VERSION.SDK_INT >= 28) candidate.longVersionCode else candidate.versionCode.toLong()
        candidate.packageName == context.packageName && candidateVersion > installedVersion &&
            !installedSignatures.isNullOrEmpty() && installedSignatures.toSet() == candidateSignatures?.toSet()
    }.getOrDefault(false)

    fun openInBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun dismissBannerForSession() {
        _bannerDismissedForSession.value = true
    }

    fun markAutoPopupShownForSession() {
        _autoPopupShownForSession.value = true
    }

    fun skipVersion(versionName: String) {
        scope.launch {
            preferencesRepository.setSkippedUpdateVersion(versionName)
        }
    }

    fun resetDownloadState() {
        _downloadState.value = ApkDownloadState.Idle
    }

    companion object {
        @Volatile
        private var instance: AppUpdateManager? = null

        fun getInstance(context: Context): AppUpdateManager {
            return instance ?: synchronized(this) {
                instance ?: AppUpdateManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
