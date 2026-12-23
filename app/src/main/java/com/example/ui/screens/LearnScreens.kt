package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import com.example.R
import com.example.data.HtmlLesson
import com.example.data.LearningContent
import com.example.data.RemoteAppConfig
import com.example.data.event.DEFAULT_HOME_TICKER_MESSAGES
import com.example.data.event.EventConfig
import com.example.data.event.EventScheduleStatus
import com.example.data.event.formatCountdownMillis
import com.example.engine.HtmlAnalysisResult
import com.example.engine.HtmlIssue
import com.example.ui.LessonCheckFeedback
import com.example.ui.components.DiagnosticsList
import com.example.ui.components.ExternalLinkOpener
import com.example.ui.components.HtmlCodeEditor
import com.example.ui.components.HtmlWebViewPreview
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.LocalAppThemeStyle
import com.example.ui.theme.NewYearCoralTertiary
import com.example.ui.theme.NewYearCyanSecondary
import com.example.ui.theme.NewYearGoldContainer
import com.example.ui.theme.NewYearGoldPrimary
import com.example.ui.theme.NewYearHeroMid
import com.example.ui.theme.NewYearHeroTop
import com.example.ui.theme.NewYearOnGoldContainer
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LearnScreen(
    completedLessonIds: Set<String>,
    onSelectLesson: (String) -> Unit,
    onOpenEventRoom: () -> Unit = {},
    publicEventConfig: EventConfig? = null,
    tickerMessages: List<String> = DEFAULT_HOME_TICKER_MESSAGES,
    maxReleasedLesson: Int = RemoteAppConfig.DEFAULT_MAX_RELEASED_LESSON,
    youtubeChannelUrl: String = RemoteAppConfig.DEFAULT_YOUTUBE_CHANNEL_URL,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lessons = LearningContent.lessons
    val chapters = LearningContent.chapters
    val frontierLesson = remember(completedLessonIds, maxReleasedLesson) {
        lessons.firstOrNull {
            it.id !in completedLessonIds &&
                it.number <= maxReleasedLesson &&
                LearningContent.isLessonUnlocked(it.number, completedLessonIds)
        } ?: lessons.lastOrNull { it.number <= maxReleasedLesson } ?: lessons.first()
    }

    val haptics = LocalHapticFeedback.current
    val headerInteraction = remember { MutableInteractionSource() }
    var adminTapCount by remember { mutableIntStateOf(0) }
    var selectedChapter by remember { mutableStateOf<Int?>(null) }
    var lockedNoticeLessonNumber by remember { mutableStateOf<Int?>(null) }
    var unreleasedDialogLessonNumber by remember { mutableStateOf<Int?>(null) }
    var lockedEventDialogMessage by remember { mutableStateOf<String?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(adminTapCount) {
        if (adminTapCount > 0) {
            val timeoutMs = if (adminTapCount >= 7) 8_000L else 4_000L
            delay(timeoutMs)
            adminTapCount = 0
        }
    }

    LaunchedEffect(publicEventConfig?.id, publicEventConfig?.published) {
        if (publicEventConfig?.published == true) {
            while (true) {
                nowMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val effectiveEventStatus = remember(publicEventConfig, nowMillis) {
        val cfg = publicEventConfig
        if (cfg == null || !cfg.published) {
            null
        } else {
            when {
                cfg.scheduleStatus == EventScheduleStatus.CLOSED -> EventScheduleStatus.CLOSED
                cfg.scheduleStatus == EventScheduleStatus.OPEN && nowMillis <= cfg.closesAtEpochMillis -> EventScheduleStatus.OPEN
                cfg.scheduleStatus == EventScheduleStatus.OPEN && nowMillis > cfg.closesAtEpochMillis -> EventScheduleStatus.CLOSED
                nowMillis >= cfg.opensAtEpochMillis && nowMillis <= cfg.closesAtEpochMillis -> EventScheduleStatus.OPEN
                nowMillis > cfg.closesAtEpochMillis -> EventScheduleStatus.CLOSED
                else -> EventScheduleStatus.UPCOMING
            }
        }
    }

    val visibleLessons = remember(selectedChapter, lessons) {
        if (selectedChapter == null) lessons else lessons.filter { it.chapter == selectedChapter }
    }

    Column(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(visible = lockedNoticeLessonNumber != null) {
            lockedNoticeLessonNumber?.let { lockedNum ->
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Terkunci! Selesaikan Pelajaran ${lockedNum - 1} dulu untuk membuka Pelajaran $lockedNum.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                lockedNoticeLessonNumber = null
                                onSelectLesson(frontierLesson.id)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Buka #${frontierLesson.number}", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isNewYearTheme = LocalAppThemeStyle.current == AppThemeStyle.NEW_YEAR
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isNewYearTheme) {
                        NewYearGoldPrimary.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isNewYearTheme) {
                                    Brush.linearGradient(
                                        listOf(
                                            NewYearHeroTop,
                                            NewYearHeroMid,
                                            NewYearGoldContainer.copy(alpha = 0.85f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                        )
                                    )
                                }
                            )
                            .combinedClickable(
                                interactionSource = headerInteraction,
                                indication = null,
                                onClick = {
                                    if (adminTapCount < 7) {
                                        adminTapCount += 1
                                    }
                                },
                                onLongClick = {
                                    if (adminTapCount >= 7) {
                                        adminTapCount = 0
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onOpenEventRoom()
                                    }
                                }
                            )
                            .testTag("home_hero_header")
                    ) {
                        if (isNewYearTheme) {
                            NewYearFireworkOverlay(modifier = Modifier.matchParentSize())
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (isNewYearTheme) {
                                    Surface(
                                        shape = CircleShape,
                                        color = NewYearGoldContainer.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, NewYearGoldPrimary.copy(alpha = 0.65f))
                                    ) {
                                        Text(
                                            text = "✨ Edisi Spesial Tahun Baru",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NewYearOnGoldContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Belajar HTML Pemula",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isNewYearTheme) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Bersama Asisten Editor 1",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(14.dp)) {
                        TypewriterTickerText(
                            messages = tickerMessages,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Event Ujian Berhadiah Entry Card (Locked until event day; live countdown visible without login)
            run {
                val cfg = publicEventConfig
                val isEventOpen = effectiveEventStatus == EventScheduleStatus.OPEN
                val isEventUpcoming = effectiveEventStatus == EventScheduleStatus.UPCOMING && cfg != null
                val isEventClosed = effectiveEventStatus == EventScheduleStatus.CLOSED && cfg != null

                val cardContainer = when {
                    isEventOpen -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    isEventUpcoming -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                }
                val cardBorder = when {
                    isEventOpen -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    isEventUpcoming -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val contentTint = when {
                    isEventOpen -> MaterialTheme.colorScheme.onPrimaryContainer
                    isEventUpcoming -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val badgeBg = when {
                    isEventOpen -> MaterialTheme.colorScheme.primary
                    isEventUpcoming -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                }
                val badgeIconTint = when {
                    isEventOpen -> MaterialTheme.colorScheme.onPrimary
                    isEventUpcoming -> MaterialTheme.colorScheme.onTertiary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                val cardTitle = when {
                    isEventOpen -> "Uji Skill • Dibuka!"
                    isEventUpcoming -> "Uji Skill • ${formatCountdownMillis(cfg.opensAtEpochMillis - nowMillis)}"
                    isEventClosed -> "Uji Skill • Selesai"
                    else -> "Uji Skill HTML"
                }
                val cardSubtitle = when {
                    isEventOpen && cfg != null -> "Sisa ${formatCountdownMillis(cfg.closesAtEpochMillis - nowMillis)} • ${cfg.prizeText}"
                    isEventUpcoming -> "${cfg.examRangeLabel} • ${cfg.prizeText}"
                    isEventClosed -> "Lihat peringkat pemenang"
                    else -> "Belum ada jadwal"
                }

                Card(
                    onClick = {
                        when {
                            isEventOpen || isEventClosed -> onOpenEventRoom()
                            isEventUpcoming -> {
                                lockedEventDialogMessage =
                                    "Uji Skill (${cfg.examRangeLabel}) dibuka dalam ${formatCountdownMillis(cfg.opensAtEpochMillis - nowMillis)}. Login Google aktif saat waktu dimulai."
                            }
                            else -> {
                                lockedEventDialogMessage =
                                    "Belum ada jadwal Uji Skill saat ini. Pantau infonya di YouTube Asisten Editor 1."
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainer),
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_event_room_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    isEventOpen || isEventClosed -> Icons.Filled.EmojiEvents
                                    isEventUpcoming -> Icons.Filled.Timer
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = cardTitle,
                                tint = badgeIconTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cardTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = contentTint
                            )
                            Text(
                                text = cardSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = contentTint.copy(alpha = 0.86f)
                            )
                        }
                        if (isEventOpen || isEventClosed) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Masuk Room Event",
                                tint = contentTint.copy(alpha = 0.82f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Chapter Filter Chips (Pinned above lesson list)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedChapter == null,
                    onClick = { selectedChapter = null },
                    label = { Text("Semua (${lessons.size})") },
                    modifier = Modifier.testTag("chapter_filter_all")
                )
                chapters.forEach { ch ->
                    val chapterLessons = lessons.filter { it.chapter == ch.number }
                    val chDone = chapterLessons.count { it.id in completedLessonIds }
                    FilterChip(
                        selected = selectedChapter == ch.number,
                        onClick = {
                            selectedChapter = if (selectedChapter == ch.number) null else ch.number
                        },
                        label = { Text("${ch.shortTitle} ($chDone/${chapterLessons.size})") },
                        modifier = Modifier.testTag("chapter_filter_${ch.number}")
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleLessons, key = { it.id }) { lesson ->
                val isDone = lesson.id in completedLessonIds
                val isUnreleasedByAdmin = lesson.number > maxReleasedLesson
                val isUnlocked = !isUnreleasedByAdmin && LearningContent.isLessonUnlocked(lesson.number, completedLessonIds)
                val isCurrentFrontier = isUnlocked && !isDone && lesson.id == frontierLesson.id

                Card(
                    onClick = {
                        when {
                            isUnreleasedByAdmin -> {
                                lockedNoticeLessonNumber = null
                                unreleasedDialogLessonNumber = lesson.number
                            }
                            isUnlocked -> {
                                lockedNoticeLessonNumber = null
                                onSelectLesson(lesson.id)
                            }
                            else -> {
                                lockedNoticeLessonNumber = lesson.number
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                    ),
                    border = BorderStroke(
                        width = if (isCurrentFrontier) 1.5.dp else 1.dp,
                        color = when {
                            isDone -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            isCurrentFrontier -> MaterialTheme.colorScheme.primary
                            isUnlocked -> MaterialTheme.colorScheme.outlineVariant
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_card_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> MaterialTheme.colorScheme.secondaryContainer
                                        isUnlocked -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isDone -> {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selesai",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                isUnreleasedByAdmin -> {
                                    Icon(
                                        imageVector = Icons.Filled.OndemandVideo,
                                        contentDescription = "Belum Dibuka",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                !isUnlocked -> {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Terkunci",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                else -> {
                                    Text(
                                        text = lesson.number.toString().padStart(2, '0'),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "#${lesson.number} • ${lesson.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isUnlocked) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when {
                                    isUnreleasedByAdmin -> "Belum tayang — tunggu di YouTube Asisten Editor 1"
                                    isUnlocked -> lesson.subtitle
                                    else -> "Terkunci — Selesaikan #${lesson.number - 1} untuk membuka"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = when {
                                isDone -> MaterialTheme.colorScheme.secondaryContainer
                                isCurrentFrontier -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    isDone -> "Lulus"
                                    isCurrentFrontier -> "Mulai"
                                    isUnreleasedByAdmin -> "Segera"
                                    isUnlocked -> lesson.durationLabel
                                    else -> "Kunci"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    isDone -> MaterialTheme.colorScheme.onSecondaryContainer
                                    isCurrentFrontier -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    unreleasedDialogLessonNumber?.let { lessonNum ->
        AlertDialog(
            onDismissRequest = { unreleasedDialogLessonNumber = null },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Filled.OndemandVideo,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Pelajaran Belum Dibuka") },
            text = {
                Text(
                    text = "Video materi pelajaran #$lessonNum belum tayang. Pantau terus channel YouTube Asisten Editor 1 untuk menunggu pelajaran berikutnya!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        unreleasedDialogLessonNumber = null
                        ExternalLinkOpener.openUrl(context, youtubeChannelUrl)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("unreleased_open_youtube_button")
                ) {
                    Text("Buka YouTube")
                }
            },
            dismissButton = {
                TextButton(onClick = { unreleasedDialogLessonNumber = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    lockedEventDialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { lockedEventDialogMessage = null },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = { Text("Uji Skill Terkunci") },
            text = {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { lockedEventDialogMessage = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mengerti")
                }
            }
        )
    }
}

@Composable
private fun TypewriterTickerText(
    messages: List<String>,
    modifier: Modifier = Modifier
) {
    val safeMessages = remember(messages) {
        messages.map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { DEFAULT_HOME_TICKER_MESSAGES }
    }
    var currentIndex by remember(safeMessages) { mutableIntStateOf(0) }
    var visibleChars by remember(safeMessages) { mutableIntStateOf(0) }
    var showCursor by remember { mutableStateOf(true) }

    val activeMessage = safeMessages[currentIndex % safeMessages.size]

    LaunchedEffect(Unit) {
        while (true) {
            delay(500L)
            showCursor = !showCursor
        }
    }

    LaunchedEffect(safeMessages, currentIndex) {
        val target = safeMessages[currentIndex % safeMessages.size]
        visibleChars = 0
        val charDelayMs = 52L
        for (i in 1..target.length) {
            visibleChars = i
            delay(charDelayMs)
        }
        val elapsedTyping = target.length * charDelayMs
        val remainingHold = (20_000L - elapsedTyping).coerceAtLeast(4_000L)
        delay(remainingHold)
        currentIndex = (currentIndex + 1) % safeMessages.size
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier.heightIn(min = 68.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = activeMessage.take(visibleChars) + if (showCursor) " |" else "",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (safeMessages.size > 1) {
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${(currentIndex % safeMessages.size) + 1}/${safeMessages.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

enum class LessonWorkspaceTab(val label: String) {
    SPLIT("Split"),
    MATERI("Materi & Misi"),
    PREVIEW("Preview")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: HtmlLesson,
    code: TextFieldValue,
    analysis: HtmlAnalysisResult,
    feedback: LessonCheckFeedback?,
    hasNextLesson: Boolean,
    onBack: () -> Unit,
    onCodeChange: (TextFieldValue) -> Unit,
    onReset: () -> Unit,
    onCheckAnswer: () -> Unit,
    onApplySingleFix: (HtmlIssue) -> Unit,
    onApplyAllFixes: () -> Unit,
    onNextLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var activeTab by remember(lesson.id) { mutableStateOf(LessonWorkspaceTab.SPLIT) }
    var showHint by remember(lesson.id) { mutableStateOf(false) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val passedCount = remember(code.text, analysis) {
        lesson.requirements.count { it.check(code.text, analysis) }
    }
    val totalReqs = lesson.requirements.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("lesson_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke daftar pelajaran"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pelajaran ${lesson.number} • Misi $passedCount/$totalReqs",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onReset,
                modifier = Modifier.testTag("lesson_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Reset kode awal"
                )
            }
        }

        // Workspace Tab Switcher (Split / Materi & Misi / Preview)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LessonWorkspaceTab.entries.forEach { tab ->
                    androidx.compose.material3.FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        modifier = Modifier.testTag("lesson_tab_${tab.name.lowercase()}")
                    )
                }
            }

            if (isImeVisible) {
                androidx.compose.material3.AssistChip(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    },
                    label = {
                        Text(
                            text = "Selesai Ketik",
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    modifier = Modifier.testTag("lesson_hide_keyboard_chip")
                )
            } else if (analysis.fixableCount > 0) {
                androidx.compose.material3.AssistChip(
                    onClick = onApplyAllFixes,
                    label = {
                        Text(
                            text = "Perbaiki (${analysis.fixableCount})",
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    modifier = Modifier.testTag("lesson_quick_fix_chip")
                )
            }
        }

        // Compact Mission / Error Banner in Split Mode
        if (activeTab == LessonWorkspaceTab.SPLIT) {
            val topIssue = analysis.issues.firstOrNull()
            if (topIssue != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDiagnosticsSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Baris ${topIssue.line}: ${topIssue.title}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            if (!isImeVisible) {
                                Text(
                                    text = "Ketuk untuk baca kenapa gagal, atau tap Perbaiki",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (topIssue.canAutoFix) {
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = { onApplySingleFix(topIssue) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("lesson_inline_fix_button")
                            ) {
                                Text(
                                    text = "Perbaiki",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            } else {
                val nextPending = lesson.requirements.firstOrNull { !it.check(code.text, analysis) }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeTab = LessonWorkspaceTab.MATERI }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = nextPending?.let { "Misi berikutnya: ${it.label}" }
                                ?: "Semua misi terpenuhi! Tekan Cek Jawaban.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Main Content Area (Bounded weight so Editor + Preview never collapse!)
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isWide = maxWidth >= 640.dp

            when (activeTab) {
                LessonWorkspaceTab.SPLIT -> {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HtmlCodeEditor(
                                value = code,
                                onValueChange = onCodeChange,
                                issues = analysis.issues,
                                fillAvailableHeight = true,
                                minHeightDp = 160,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                            HtmlWebViewPreview(
                                htmlCode = code.text,
                                analysisResult = analysis,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HtmlCodeEditor(
                                value = code,
                                onValueChange = onCodeChange,
                                issues = analysis.issues,
                                fillAvailableHeight = true,
                                minHeightDp = 140,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (isImeVisible) 1.65f else 1.05f)
                            )
                            HtmlWebViewPreview(
                                htmlCode = code.text,
                                analysisResult = analysis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(if (isImeVisible) 0.55f else 0.95f)
                            )
                        }
                    }
                }

                LessonWorkspaceTab.MATERI -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Penjelasan Materi",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                Text(
                                    text = lesson.conceptSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp)) {
                                        Icon(
                                            imageVector = Icons.Filled.Visibility,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Cara Sistem Membacanya:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = lesson.howSystemReadsIt,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp)) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = lesson.watchOutTip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Daftar Misi Latihan ($passedCount/$totalReqs):",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                lesson.requirements.forEach { req ->
                                    val passedNow = req.check(code.text, analysis)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (passedNow) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (passedNow) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = req.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (passedNow) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { activeTab = LessonWorkspaceTab.SPLIT },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Kembali ke Editor & Preview")
                        }
                    }
                }

                LessonWorkspaceTab.PREVIEW -> {
                    HtmlWebViewPreview(
                        htmlCode = code.text,
                        analysisResult = analysis,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        AnimatedVisibility(visible = showHint) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Petunjuk: ${lesson.hint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        AnimatedVisibility(visible = feedback != null) {
            feedback?.let { fb ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (fb.passedAll) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = fb.message,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (fb.passedAll) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                        if (fb.passedAll && hasNextLesson) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onNextLesson,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("lesson_next_button")
                            ) {
                                Text("Lanjut Pelajaran Berikutnya", maxLines = 1, softWrap = false)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Row (hidden while keyboard is open so editor gets full room)
        if (!isImeVisible) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showHint = !showHint },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("lesson_hint_button")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Petunjuk", maxLines = 1, softWrap = false)
                }

                if (analysis.issues.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = { showDiagnosticsSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("lesson_inspect_button")
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cek (${analysis.issues.size})", maxLines = 1, softWrap = false)
                    }
                }

                Button(
                    onClick = onCheckAnswer,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lesson_check_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cek Jawaban", maxLines = 1, softWrap = false)
                }
            }
        }
    }

    if (showDiagnosticsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDiagnosticsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Koreksi Sintaks Pelajaran",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(8.dp))
                DiagnosticsList(
                    analysis = analysis,
                    onApplySingleFix = onApplySingleFix,
                    onApplyAllFixes = onApplyAllFixes
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun NewYearFireworkOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "new_year_sparkle")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "new_year_shimmer"
    )
    val burstPulse by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "new_year_burst"
    )

    Canvas(modifier = modifier) {
        fun drawBurst(centerXRatio: Float, centerYRatio: Float, radiusDp: Float, rays: Int, color: Color, alpha: Float) {
            val center = Offset(size.width * centerXRatio, size.height * centerYRatio)
            val maxR = radiusDp.dp.toPx() * burstPulse
            for (i in 0 until rays) {
                val angle = (i * (360f / rays)) * (Math.PI / 180.0)
                val inner = Offset(
                    center.x + (cos(angle) * maxR * 0.28f).toFloat(),
                    center.y + (sin(angle) * maxR * 0.28f).toFloat()
                )
                val outer = Offset(
                    center.x + (cos(angle) * maxR).toFloat(),
                    center.y + (sin(angle) * maxR).toFloat()
                )
                drawLine(
                    color = color.copy(alpha = alpha),
                    start = inner,
                    end = outer,
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color.copy(alpha = (alpha + 0.12f).coerceAtMost(1f)),
                    radius = 1.6.dp.toPx(),
                    center = outer
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.85f),
                radius = 2.2.dp.toPx(),
                center = center
            )
        }

        drawBurst(0.89f, 0.26f, 22f, 10, NewYearGoldPrimary, 0.42f * shimmer)
        drawBurst(0.74f, 0.72f, 15f, 8, NewYearCyanSecondary, 0.36f * shimmer)
        drawBurst(0.95f, 0.82f, 12f, 8, NewYearCoralTertiary, 0.34f * shimmer)

        val dots = listOf(
            Offset(0.18f, 0.16f) to NewYearGoldPrimary,
            Offset(0.46f, 0.14f) to NewYearCyanSecondary,
            Offset(0.64f, 0.24f) to Color.White,
            Offset(0.80f, 0.46f) to NewYearGoldPrimary,
            Offset(0.58f, 0.85f) to NewYearCyanSecondary
        )
        dots.forEachIndexed { idx, (pos, col) ->
            val r = if (idx % 2 == 0) 2.2.dp.toPx() else 1.5.dp.toPx()
            drawCircle(
                color = col.copy(alpha = 0.55f * shimmer),
                radius = r,
                center = Offset(size.width * pos.x, size.height * pos.y)
            )
        }
    }
}

