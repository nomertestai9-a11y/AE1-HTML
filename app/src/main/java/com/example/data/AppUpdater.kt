package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState
    data class PermissionRequired(val apkFile: File) : UpdateDownloadState
    data class ReadyToInstall(val apkFile: File) : UpdateDownloadState
    data class Error(val message: String) : UpdateDownloadState
}

object AppUpdater {
    private const val UPDATES_DIR = "updates"
    private const val UPDATE_FILENAME = "belajar_html_1_update.apk"

    suspend fun downloadApk(
        context: Context,
        rawUrl: String,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = DirectUrlHelper.toDirectDownloadUrl(rawUrl)
        if (!DirectUrlHelper.isSafeHttpUrl(downloadUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Link unduhan APK tidak valid."))
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
        val targetFile = File(updatesDir, UPDATE_FILENAME)
        if (targetFile.exists()) {
            targetFile.delete()
        }

        var connection: HttpURLConnection? = null
        try {
            connection = openFollowingRedirects(downloadUrl, maxRedirects = 5)
            val contentType = connection.contentType.orEmpty().lowercase()
            if (contentType.contains("text/html")) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "Server mengembalikan halaman HTML bukan file APK. Jika memakai Google Drive, gunakan file kecil atau pindah ke GitHub Releases."
                    )
                )
            }

            val totalBytes = connection.contentLengthLong.coerceAtLeast(-1L)
            var downloadedBytes = 0L
            var lastReportedPct = -1

            connection.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        val pct = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            // Indeterminate fallback progression clamped below 99% until done
                            ((downloadedBytes / (100L * 1024L)).toInt()).coerceIn(1, 95)
                        }
                        if (pct != lastReportedPct || pct == 100) {
                            lastReportedPct = pct
                            onProgress(pct, downloadedBytes, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            if (!targetFile.exists() || targetFile.length() < 1024L) {
                return@withContext Result.failure(IllegalStateException("File APK hasil unduhan tidak lengkap."))
            }

            onProgress(100, targetFile.length(), if (totalBytes > 0L) totalBytes else targetFile.length())
            Result.success(targetFile)
        } catch (e: Exception) {
            targetFile.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    private fun openFollowingRedirects(startUrl: String, maxRedirects: Int): HttpURLConnection {
        var currentUrl = startUrl
        var redirects = 0
        while (redirects <= maxRedirects) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 12000
                readTimeout = 20000
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code in listOf(
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308
                )
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect URL kosong (kode $code).")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                redirects++
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw IllegalStateException("Gagal mengunduh APK (kode HTTP $code).")
            }
            return conn
        }
        throw IllegalStateException("Terlalu banyak pengalihan saat mengunduh APK.")
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun promptSystemInstall(context: Context, apkFile: File): Boolean {
        return runCatching {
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
            true
        }.getOrDefault(false)
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) {
            String.format("%.1f MB", kb / 1024.0)
        } else {
            String.format("%.0f KB", kb)
        }
    }
}
