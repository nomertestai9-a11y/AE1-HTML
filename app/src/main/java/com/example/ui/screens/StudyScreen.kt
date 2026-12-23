package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LearningContent
import com.example.data.RemoteAppConfig
import com.example.ui.components.ExternalLinkOpener
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.BrandCardBorder
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandCyanGlow
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeGlow
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.LocalAppThemeStyle
import com.example.ui.theme.NewYearCardBorder
import com.example.ui.theme.NewYearCardSurface
import com.example.ui.theme.NewYearCyanSecondary
import com.example.ui.theme.NewYearGoldContainer
import com.example.ui.theme.NewYearGoldPrimary
import com.example.ui.theme.NewYearHeroMid
import com.example.ui.theme.NewYearHeroTop
import com.example.ui.theme.NewYearOnGold

private data class StudyVideoItem(
    val episodeNumber: Int,
    val title: String,
    val subtitle: String,
    val videoUrl: String?,
    val isReleasedByAdmin: Boolean
)

@Composable
fun StudyScreen(
    remoteConfig: RemoteAppConfig,
    isCheckingConfig: Boolean,
    statusMessage: String?,
    onRefreshConfig: () -> Unit,
    onOpenLessonInApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val releasedLimit = remoteConfig.maxReleasedLesson

    val videoItems = remember(remoteConfig.episodeUrls, releasedLimit) {
        val knownNumbers = (remoteConfig.episodeUrls.keys + setOf(1, 2)).toSortedSet()
        knownNumbers.mapNotNull { epNum ->
            val lesson = LearningContent.lessons.find { it.number == epNum } ?: return@mapNotNull null
            StudyVideoItem(
                episodeNumber = epNum,
                title = lesson.title,
                subtitle = lesson.subtitle,
                videoUrl = remoteConfig.episodeUrls[epNum],
                isReleasedByAdmin = epNum <= releasedLimit
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Branded Channel Hero Card
        item {
            val isNewYear = LocalAppThemeStyle.current == AppThemeStyle.NEW_YEAR
            val heroBgTop = if (isNewYear) NewYearHeroTop else BrandNavyDeep
            val heroBgMid = if (isNewYear) NewYearHeroMid else BrandNavy
            val heroBgBottom = if (isNewYear) NewYearCardSurface else BrandCardSurface
            val heroBorder = if (isNewYear) NewYearCardBorder else BrandCardBorder
            val heroAccentA = if (isNewYear) NewYearGoldPrimary else BrandOrangeGlow
            val heroAccentB = if (isNewYear) NewYearCyanSecondary else BrandCyanGlow
            val badgeBg = if (isNewYear) NewYearGoldContainer else BrandCardSurface
            val badgeBrd = if (isNewYear) NewYearGoldPrimary.copy(alpha = 0.65f) else BrandCardBorder
            val badgeInk = if (isNewYear) NewYearGoldPrimary else BrandCyanGlow
            val ctaBg = if (isNewYear) NewYearGoldPrimary else BrandOrange
            val ctaInk = if (isNewYear) NewYearOnGold else Color.White

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = heroBgMid),
                border = if (isNewYear) BorderStroke(1.dp, NewYearGoldPrimary.copy(alpha = 0.45f)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(heroBgTop, heroBgMid, heroBgBottom)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        brush = Brush.linearGradient(listOf(heroAccentA, heroAccentB)),
                                        shape = CircleShape
                                    )
                                    .padding(3.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_launcher_foreground),
                                    contentDescription = "Logo Asisten Editor 1",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = badgeBg,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, badgeBrd)
                                ) {
                                    Text(
                                        text = if (isNewYear) "✨ SPESIAL TAHUN BARU • YOUTUBE" else "CHANNEL YOUTUBE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = badgeInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Asisten Editor 1",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = BrandTextPrimary
                                )
                                Text(
                                    text = "@AsistenEditor1 • Belajar Coding dari Nol",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    ExternalLinkOpener.openUrl(context, remoteConfig.youtubeChannelUrl)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ctaBg,
                                    contentColor = ctaInk
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("study_open_youtube_channel_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OndemandVideo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Buka Channel", maxLines = 1, softWrap = false)
                            }

                            OutlinedButton(
                                onClick = onRefreshConfig,
                                enabled = !isCheckingConfig,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, heroBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandTextPrimary),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("study_refresh_status_button")
                            ) {
                                if (isCheckingConfig) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = heroAccentB,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Cek materi baru",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Cek Baru", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = !statusMessage.isNullOrBlank()) {
                statusMessage?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Video Materi Study",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tonton penjelasan video lalu praktikkan langsung di aplikasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(videoItems, key = { it.episodeNumber }) { item ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_video_card_${item.episodeNumber}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (item.isReleasedByAdmin) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (item.isReleasedByAdmin) {
                                    Icons.Filled.PlayArrow
                                } else {
                                    Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = if (item.isReleasedByAdmin) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Episode #${item.episodeNumber} • ${item.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!item.videoUrl.isNullOrBlank() && item.isReleasedByAdmin) {
                            Button(
                                onClick = { ExternalLinkOpener.openUrl(context, item.videoUrl) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("study_watch_video_${item.episodeNumber}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Tonton Video", maxLines = 1, softWrap = false)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val lesson = LearningContent.lessons.find { it.number == item.episodeNumber }
                                if (lesson != null) onOpenLessonInApp(lesson.id)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("study_practice_lesson_${item.episodeNumber}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Latihan #${item.episodeNumber}", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // Info card for upcoming episodes
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (releasedLimit < 100) {
                                "Pelajaran #${releasedLimit + 1}–#100 Belum Dibuka"
                            } else {
                                "Materi Video Baru Terus Ditambahkan"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Video materi berikutnya akan otomatis muncul di sini saat tayang di channel YouTube Asisten Editor 1.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
