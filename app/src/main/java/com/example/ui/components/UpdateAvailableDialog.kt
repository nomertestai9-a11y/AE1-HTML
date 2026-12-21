package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppUpdater
import com.example.data.RemoteAppConfig
import com.example.data.UpdateDownloadState

@Composable
fun UpdateAvailableDialog(
    config: RemoteAppConfig,
    currentVersionName: String,
    downloadState: UpdateDownloadState,
    onStartDownload: () -> Unit,
    onRetryInstall: () -> Unit,
    onGrantPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDownloading = downloadState is UpdateDownloadState.Downloading

    AlertDialog(
        onDismissRequest = {
            if (!isDownloading) onDismiss()
        },
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        when (downloadState) {
                            is UpdateDownloadState.Error -> MaterialTheme.colorScheme.errorContainer
                            is UpdateDownloadState.ReadyToInstall -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (downloadState) {
                        is UpdateDownloadState.Error -> Icons.Filled.ErrorOutline
                        is UpdateDownloadState.PermissionRequired -> Icons.Filled.Security
                        is UpdateDownloadState.ReadyToInstall -> Icons.Filled.CheckCircle
                        else -> Icons.Filled.SystemUpdate
                    },
                    contentDescription = null,
                    tint = when (downloadState) {
                        is UpdateDownloadState.Error -> MaterialTheme.colorScheme.error
                        is UpdateDownloadState.ReadyToInstall -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = when (downloadState) {
                    is UpdateDownloadState.Downloading -> "Mengunduh Pembaruan…"
                    is UpdateDownloadState.PermissionRequired -> "Izinkan Pembaruan Aplikasi"
                    is UpdateDownloadState.ReadyToInstall -> "Siap Diperbarui"
                    is UpdateDownloadState.Error -> "Unduhan Gagal"
                    UpdateDownloadState.Idle -> "Pembaruan Tersedia"
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Versi $currentVersionName → ${config.latestVersionName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Build #${config.latestVersionCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (config.releaseNotes.isNotBlank() && downloadState is UpdateDownloadState.Idle) {
                    Text(
                        text = config.releaseNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when (downloadState) {
                    is UpdateDownloadState.Idle -> {
                        Text(
                            text = "Tekan Unduh untuk mengambil pembaruan langsung di aplikasi (0%–100%). Setelah selesai, dialog sistem akan muncul untuk memilih Batal atau Update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is UpdateDownloadState.Downloading -> {
                        val animatedProgress by animateFloatAsState(
                            targetValue = downloadState.progressPercent.coerceIn(0, 100) / 100f,
                            animationSpec = tween(durationMillis = 160),
                            label = "update_progress_anim"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${downloadState.progressPercent}%",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (downloadState.totalBytes > 0L) {
                                        "${AppUpdater.formatBytes(downloadState.downloadedBytes)} / ${AppUpdater.formatBytes(downloadState.totalBytes)}"
                                    } else {
                                        AppUpdater.formatBytes(downloadState.downloadedBytes)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(99.dp))
                            )
                            Text(
                                text = "Jangan tutup aplikasi sampai unduhan mencapai 100%.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    is UpdateDownloadState.PermissionRequired -> {
                        Text(
                            text = "Unduhan selesai 100%! Supaya Android dapat memunculkan jendela Batal / Update, aktifkan izin \"Instal aplikasi tidak dikenal\" untuk Belajar HTML 1 sekali saja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is UpdateDownloadState.ReadyToInstall -> {
                        Text(
                            text = "File pembaruan sudah 100% selesai diunduh. Jika jendela Update sistem belum tampil, ketuk tombol Pasang Sekarang di bawah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is UpdateDownloadState.Error -> {
                        Text(
                            text = downloadState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (downloadState) {
                is UpdateDownloadState.Idle,
                is UpdateDownloadState.Error -> {
                    Button(
                        onClick = onStartDownload,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("update_download_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (downloadState is UpdateDownloadState.Error) "Coba Lagi" else "Unduh")
                    }
                }
                is UpdateDownloadState.PermissionRequired -> {
                    Button(
                        onClick = onGrantPermission,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("update_permission_button")
                    ) {
                        Text("Izinkan Instalasi")
                    }
                }
                is UpdateDownloadState.ReadyToInstall -> {
                    Button(
                        onClick = onRetryInstall,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("update_install_button")
                    ) {
                        Text("Pasang Sekarang")
                    }
                }
                is UpdateDownloadState.Downloading -> {
                    // Disabled while actively downloading
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mengunduh ${downloadState.progressPercent}%")
                    }
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("update_dismiss_button")
                ) {
                    Text("Nanti")
                }
            }
        }
    )
}
