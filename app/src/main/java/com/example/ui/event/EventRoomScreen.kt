package com.example.ui.event

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.event.AdminParticipantRow
import com.example.data.event.DEFAULT_EVENT_DESCRIPTION
import com.example.data.event.DEFAULT_HOME_TICKER_MESSAGES
import com.example.data.event.EventConfig
import com.example.data.event.EventRepository
import com.example.data.event.EventScheduleStatus
import com.example.data.event.EventSubmission
import com.example.data.event.HomeBannerConfig
import com.example.data.event.MAX_HOME_BANNER_LENGTH
import com.example.data.event.MAX_HOME_BANNER_MESSAGES
import com.example.data.event.SubmissionStatus
import com.example.data.event.UiState
import com.example.data.event.formatCountdownMillis
import com.example.data.event.formatDurationSeconds
import com.example.ui.theme.AppThemeStyle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

@Composable
fun EventRoomRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        EventAuthGateScreen(
            onBack = onBack,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            modifier = modifier
        )
    } else {
        val uid = signedInUser.uid
        val email = signedInUser.email.orEmpty()
        val emailVerified = signedInUser.isEmailVerified
        key(uid) {
            val eventViewModel: EventViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        EventViewModel(
                            repository = EventRepository(context.applicationContext),
                            currentUserId = uid,
                            currentUserEmail = email,
                            isCurrentUserEmailVerified = emailVerified
                        )
                    }
                }
            )
            EventRoomContent(
                viewModel = eventViewModel,
                onBack = onBack,
                onSignOut = {
                    signOutFromEvent(credentialManager, scope) {
                        currentUser = null
                    }
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun EventRoomContent(
    viewModel: EventViewModel,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configState by viewModel.eventConfigState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val mySubmissionState by viewModel.mySubmissionState.collectAsStateWithLifecycle()
    val adminParticipantsState by viewModel.adminParticipantsState.collectAsStateWithLifecycle()

    val fullName by viewModel.participantFullName.collectAsStateWithLifecycle()
    val whatsapp by viewModel.participantWa.collectAsStateWithLifecycle()
    val examCode by viewModel.examCode.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.examElapsedSeconds.collectAsStateWithLifecycle()
    val lastGradeResult by viewModel.lastGradeResult.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isSavingConfig by viewModel.isSavingConfig.collectAsStateWithLifecycle()
    val homeBanner by viewModel.homeBannerState.collectAsStateWithLifecycle()
    val isSavingBanner by viewModel.isSavingBanner.collectAsStateWithLifecycle()
    val moderatingUid by viewModel.moderatingUid.collectAsStateWithLifecycle()

    var isInsideExam by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val activeConfig = when (val s = configState) {
        is UiState.Success -> s.data
        else -> EventConfig.defaultBab1(nowMillis)
    }

    if (isInsideExam) {
        EventExamScreen(
            eventTitle = activeConfig.title,
            participantName = fullName,
            code = examCode,
            elapsedSeconds = elapsedSeconds,
            isSubmitting = isSubmitting,
            gradeResult = lastGradeResult,
            onCodeChange = viewModel::updateExamCode,
            onSubmitConfirmed = { viewModel.submitExam {} },
            onBack = {
                isInsideExam = false
                if (lastGradeResult != null) {
                    selectedTab = 1
                }
            },
            modifier = modifier
        )
        return
    }

    val tabs = if (viewModel.isAdmin) listOf("Ujian", "Peringkat", "Admin") else listOf("Ujian", "Peringkat")

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("event_room_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                        Column {
                            Text(
                                text = "Room Event Ujian",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = viewModel.currentUserEmail.ifBlank { "Akun Google" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("event_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar akun Google"
                        )
                    }
                }

                TabRow(selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex)) {
                    tabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) },
                            icon = {
                                val icon = when (label) {
                                    "Ujian" -> Icons.Filled.EmojiEvents
                                    "Peringkat" -> Icons.Filled.Leaderboard
                                    else -> Icons.Filled.AdminPanelSettings
                                }
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.testTag("event_tab_$index")
                        )
                    }
                }
            }
        }

        if (statusBanner != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::clearBanner) {
                        Text("Tutup")
                    }
                }
            }
        }

        when (tabs.getOrNull(selectedTab)) {
            "Peringkat" -> LeaderboardTabContent(
                leaderboardState = leaderboardState,
                currentUserId = viewModel.currentUserId,
                winnerCount = activeConfig.winnerCount.toInt(),
                modifier = Modifier.weight(1f)
            )
            "Admin" -> AdminTabContent(
                currentConfig = activeConfig,
                homeBanner = homeBanner,
                nowMillis = nowMillis,
                adminParticipantsState = adminParticipantsState,
                isSavingConfig = isSavingConfig,
                isSavingBanner = isSavingBanner,
                moderatingUid = moderatingUid,
                onSaveConfig = viewModel::saveAdminConfig,
                onSaveHomeBanner = viewModel::saveHomeBannerMessages,
                onSaveAppThemeStyle = viewModel::saveAppThemeStyle,
                onDisqualify = viewModel::disqualifyParticipant,
                onRestore = viewModel::restoreParticipant,
                modifier = Modifier.weight(1f)
            )
            else -> when (val cfgState = configState) {
                is UiState.Loading -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = "Gagal memuat jadwal event: ${cfgState.message}",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> ExamLobbyTabContent(
                    config = cfgState.data,
                    isAdmin = viewModel.isAdmin,
                    mySubmissionState = mySubmissionState,
                    nowMillis = nowMillis,
                    fullName = fullName,
                    whatsapp = whatsapp,
                    onFullNameChange = viewModel::updateParticipantFullName,
                    onWhatsappChange = viewModel::updateParticipantWa,
                    onStartExam = {
                        val err = viewModel.startExamSession(fullName, whatsapp)
                        if (err == null) {
                            isInsideExam = true
                        }
                        err
                    },
                    onOpenLeaderboard = { selectedTab = 1 },
                    onOpenAdmin = { selectedTab = 2 },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExamLobbyTabContent(
    config: EventConfig,
    isAdmin: Boolean,
    mySubmissionState: UiState<EventSubmission?>,
    nowMillis: Long,
    fullName: String,
    whatsapp: String,
    onFullNameChange: (String) -> Unit,
    onWhatsappChange: (String) -> Unit,
    onStartExam: () -> String?,
    onOpenLeaderboard: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var formError by remember { mutableStateOf<String?>(null) }

    if (!config.published && !isAdmin) {
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_inactive_card")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "Belum Ada Event Aktif",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Saat ini belum ada event ujian yang dibuka. Tunggu pengumuman jadwal & hitung mundur event berikutnya di YouTube Asisten Editor 1!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onOpenLeaderboard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Leaderboard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lihat Arsip Papan Peringkat")
                        }
                    }
                }
            }
        }
        return
    }

    val effectiveStatus = when {
        config.scheduleStatus == EventScheduleStatus.CLOSED -> EventScheduleStatus.CLOSED
        config.scheduleStatus == EventScheduleStatus.OPEN && nowMillis <= config.closesAtEpochMillis -> EventScheduleStatus.OPEN
        config.scheduleStatus == EventScheduleStatus.OPEN && nowMillis > config.closesAtEpochMillis -> EventScheduleStatus.CLOSED
        nowMillis >= config.opensAtEpochMillis && nowMillis <= config.closesAtEpochMillis -> EventScheduleStatus.OPEN
        nowMillis > config.closesAtEpochMillis -> EventScheduleStatus.CLOSED
        else -> EventScheduleStatus.UPCOMING
    }

    val countdownText = when (effectiveStatus) {
        EventScheduleStatus.UPCOMING -> formatCountdownMillis(config.opensAtEpochMillis - nowMillis)
        EventScheduleStatus.OPEN -> formatCountdownMillis(config.closesAtEpochMillis - nowMillis)
        EventScheduleStatus.CLOSED -> "00:00:00"
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isAdmin && !config.published) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode Draft (Nonaktif untuk Peserta)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Atur Bab ujian & countdown, lalu aktifkan lewat tab Admin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(onClick = onOpenAdmin) {
                            Text("Buka Admin")
                        }
                    }
                }
            }
        }

        // Hero Countdown & Prize Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = when {
                                    !config.published -> MaterialTheme.colorScheme.outline
                                    effectiveStatus == EventScheduleStatus.OPEN -> MaterialTheme.colorScheme.secondary
                                    effectiveStatus == EventScheduleStatus.UPCOMING -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = if (!config.published) "Nonaktif (Draft)" else effectiveStatus.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = config.prizeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Sesi #${config.safeRoundNumber} • Materi: ${config.examRangeLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = config.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = config.displayDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                        )

                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = when (effectiveStatus) {
                                                EventScheduleStatus.UPCOMING -> "Dibuka dalam"
                                                EventScheduleStatus.OPEN -> "Waktu tersisa"
                                                EventScheduleStatus.CLOSED -> "Event selesai"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = countdownText,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Top ${config.winnerCount}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Pemenang",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // My Submission / Registration Card
        item {
            when (mySubmissionState) {
                is UiState.Loading -> {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Memeriksa status pendaftaran…")
                        }
                    }
                }

                is UiState.Error -> {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Gagal memuat status: ${mySubmissionState.message}",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    val mySub = mySubmissionState.data
                    if (mySub != null) {
                        val isDisq = mySub.submissionStatus == SubmissionStatus.DISQUALIFIED
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDisq) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isDisq) Icons.Filled.Block else Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isDisq) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isDisq) "Didiskualifikasi oleh Admin" else "Kamu Sudah Mengikuti Ujian!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = mySub.displayName,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Skor: ${mySub.score}/100 (${mySub.fixedCount}/${mySub.totalBugs} bug) • Durasi: ${formatDurationSeconds(mySub.durationSeconds)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (isDisq && !mySub.disqualifiedReason.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Alasan: ${mySub.disqualifiedReason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = onOpenLeaderboard,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Lihat Papan Peringkat")
                                }
                            }
                        }
                    } else if (effectiveStatus != EventScheduleStatus.OPEN) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (effectiveStatus == EventScheduleStatus.UPCOMING) {
                                            "Room Ujian Belum Dibuka"
                                        } else {
                                            "Room Ujian Sudah Ditutup"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (effectiveStatus == EventScheduleStatus.UPCOMING) {
                                            "Pantau hitung mundur di atas dan pelajari kembali ${config.examRangeLabel} sambil menunggu!"
                                        } else {
                                            "Cek tab Peringkat untuk melihat pemenang event kali ini."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        // Registration form (NO bank account collected here for privacy!)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Daftar Masuk Ujian",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Nomor rekening tidak diminta di sini demi keamanan. Jika kamu menang, admin akan menghubungi nomor WA di bawah untuk pencairan hadiah (nama rekening wajib sama dengan Nama Lengkap).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        onFullNameChange(it)
                                        formError = null
                                    },
                                    label = { Text("Nama Lengkap (sesuai rekening)") },
                                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("event_full_name_input")
                                )

                                OutlinedTextField(
                                    value = whatsapp,
                                    onValueChange = {
                                        onWhatsappChange(it)
                                        formError = null
                                    },
                                    label = { Text("Nomor WhatsApp Aktif") },
                                    placeholder = { Text("081234567890") },
                                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("event_whatsapp_input")
                                )

                                if (formError != null) {
                                    Text(
                                        text = formError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Button(
                                    onClick = { formError = onStartExam() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("start_event_exam_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mulai Ujian Sekarang", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardTabContent(
    leaderboardState: UiState<List<EventSubmission>>,
    currentUserId: String,
    winnerCount: Int,
    modifier: Modifier = Modifier
) {
    when (leaderboardState) {
        is UiState.Loading -> {
            Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(modifier = modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "Gagal memuat peringkat: ${leaderboardState.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        is UiState.Success -> {
            val entries = leaderboardState.data
            if (entries.isEmpty()) {
                Box(modifier = modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.Leaderboard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Belum ada peserta yang mengumpulkan ujian.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Jadilah yang pertama meraih nilai 100!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(entries, key = { _, item -> item.userId.ifBlank { item.id } }) { index, sub ->
                        val rank = index + 1
                        val isWinnerZone = rank <= winnerCount
                        val isMe = sub.userId == currentUserId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isWinnerZone) 1.5.dp else 1.dp,
                                color = if (isWinnerZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isWinnerZone) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$rank",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isWinnerZone) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${sub.displayName} (Kamu)" else sub.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${sub.fixedCount}/${sub.totalBugs} bug • ${formatDurationSeconds(sub.durationSeconds)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${sub.score}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTabContent(
    currentConfig: EventConfig,
    homeBanner: HomeBannerConfig,
    nowMillis: Long,
    adminParticipantsState: UiState<List<AdminParticipantRow>>,
    isSavingConfig: Boolean,
    isSavingBanner: Boolean,
    moderatingUid: String?,
    onSaveConfig: (EventConfig) -> Unit,
    onSaveHomeBanner: (List<String>) -> Unit,
    onSaveAppThemeStyle: (AppThemeStyle) -> Unit,
    onDisqualify: (String, String) -> Unit,
    onRestore: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var bannerSlot1 by remember(homeBanner.messages) { mutableStateOf(homeBanner.messages.getOrNull(0).orEmpty()) }
    var bannerSlot2 by remember(homeBanner.messages) { mutableStateOf(homeBanner.messages.getOrNull(1).orEmpty()) }
    var bannerSlot3 by remember(homeBanner.messages) { mutableStateOf(homeBanner.messages.getOrNull(2).orEmpty()) }
    var bannerSlot4 by remember(homeBanner.messages) { mutableStateOf(homeBanner.messages.getOrNull(3).orEmpty()) }
    var bannerSlot5 by remember(homeBanner.messages) { mutableStateOf(homeBanner.messages.getOrNull(4).orEmpty()) }

    var title by remember(currentConfig.id, currentConfig.title) { mutableStateOf(currentConfig.title) }
    var description by remember(currentConfig.id, currentConfig.description) {
        mutableStateOf(currentConfig.displayDescription)
    }
    var prizeText by remember(currentConfig.id, currentConfig.prizeText) { mutableStateOf(currentConfig.prizeText) }
    var winnerCountText by remember(currentConfig.id, currentConfig.winnerCount) { mutableStateOf(currentConfig.winnerCount.toString()) }
    var published by remember(currentConfig.id, currentConfig.published) { mutableStateOf(currentConfig.published) }
    var chapterStart by remember(currentConfig.id, currentConfig.chapterStart) { mutableIntStateOf(currentConfig.safeChapterStart) }
    var chapterEnd by remember(currentConfig.id, currentConfig.chapterEnd) { mutableIntStateOf(currentConfig.safeChapterEnd) }
    var roundNumber by remember(currentConfig.id, currentConfig.roundNumber) { mutableIntStateOf(currentConfig.safeRoundNumber) }
    var status by remember(currentConfig.id, currentConfig.status) { mutableStateOf(currentConfig.scheduleStatus) }
    var opensAt by remember(currentConfig.id, currentConfig.opensAtEpochMillis) { mutableLongStateOf(currentConfig.opensAtEpochMillis) }
    var closesAt by remember(currentConfig.id, currentConfig.closesAtEpochMillis) { mutableLongStateOf(currentConfig.closesAtEpochMillis) }

    val initialOpenMins = ((currentConfig.closesAtEpochMillis - currentConfig.opensAtEpochMillis).coerceAtLeast(60_000L) / 60_000L)
    var openDaysText by remember(currentConfig.id, currentConfig.opensAtEpochMillis, currentConfig.closesAtEpochMillis) {
        mutableStateOf((initialOpenMins / 1440L).toString())
    }
    var openHoursText by remember(currentConfig.id, currentConfig.opensAtEpochMillis, currentConfig.closesAtEpochMillis) {
        mutableStateOf(((initialOpenMins % 1440L) / 60L).toString())
    }
    var openMinutesText by remember(currentConfig.id, currentConfig.opensAtEpochMillis, currentConfig.closesAtEpochMillis) {
        mutableStateOf((initialOpenMins % 60L).toString())
    }

    var countdownDaysText by remember { mutableStateOf("0") }
    var countdownHoursText by remember { mutableStateOf("1") }
    var countdownMinutesText by remember { mutableStateOf("0") }

    fun currentOpenDurationMillis(): Long {
        val d = openDaysText.toLongOrNull() ?: 0L
        val h = openHoursText.toLongOrNull() ?: 0L
        val m = openMinutesText.toLongOrNull() ?: 0L
        return (((d * 86_400L) + (h * 3_600L) + (m * 60L)) * 1_000L).coerceAtLeast(60_000L)
    }

    var pendingDisqualifyRow by remember { mutableStateOf<AdminParticipantRow?>(null) }
    var disqualifyReason by remember { mutableStateOf("") }

    val previewRangeLabel = if (chapterStart == chapterEnd) {
        "Bab $chapterStart"
    } else {
        "Bab $chapterStart–$chapterEnd"
    }

    val previewCountdown = when (status) {
        EventScheduleStatus.UPCOMING -> "Dibuka dalam ${formatCountdownMillis(opensAt - nowMillis)}"
        EventScheduleStatus.OPEN -> "Sedang dibuka • Sisa ${formatCountdownMillis(closesAt - nowMillis)}"
        EventScheduleStatus.CLOSED -> "Status: Event ditutup"
    }
    val previewOpenDuration = formatCountdownMillis((closesAt - opensAt).coerceAtLeast(0L))

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kontrol Event (Khusus Admin)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // ON / OFF Master Toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (published) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (published) "Event AKTIF (Tampil di Peserta)" else "Event NONAKTIF (Disembunyikan)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (published) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = if (published) {
                                        "Peserta dapat melihat countdown & mengikuti jadwal ujian."
                                    } else {
                                        "Peserta hanya melihat info belum ada event aktif."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (published) {
                                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = published,
                                onCheckedChange = { published = it },
                                modifier = Modifier.testTag("admin_publish_toggle")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text("Judul Event") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(240) },
                        label = { Text("Deskripsi & Aturan Ujian") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_event_description_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prizeText,
                            onValueChange = { prizeText = it.take(60) },
                            label = { Text("Hadiah Uang") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = winnerCountText,
                            onValueChange = { winnerCountText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Pemenang") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider()

                    // Sesi / Gelombang Event (agar event berikutnya punya pendaftaran & peringkat baru)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Sesi / Edisi Event (Reset Ujian Baru)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Naikkan nomor sesi setiap mengadakan ujian ke-2, ke-3, dst. Peserta dari sesi sebelumnya bisa ikut 1× lagi dan papan peringkat dimulai baru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChapterStepperControl(
                                label = "Sesi Event",
                                value = roundNumber,
                                canDecrement = roundNumber > 1,
                                canIncrement = roundNumber < 999,
                                onDecrement = { roundNumber = (roundNumber - 1).coerceAtLeast(1) },
                                onIncrement = { roundNumber = (roundNumber + 1).coerceAtMost(999) },
                                testTagPrefix = "event_round",
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    roundNumber = (currentConfig.safeRoundNumber + 1).coerceAtMost(999)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_next_round_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Sesi Baru (#${(currentConfig.safeRoundNumber + 1).coerceAtMost(999)})",
                                    maxLines = 1
                                )
                            }
                        }
                        if (roundNumber != currentConfig.safeRoundNumber) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Sesi berubah (#${currentConfig.safeRoundNumber} → #$roundNumber). Tekan \"Simpan & Terapkan Event\" di bawah untuk membuka pendaftaran & peringkat baru.",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    // Rentang Bab Ujian
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Rentang Bab Ujian",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ChapterStepperControl(
                                label = "Dari Bab",
                                value = chapterStart,
                                canDecrement = chapterStart > 1,
                                canIncrement = chapterStart < 10,
                                onDecrement = {
                                    chapterStart = (chapterStart - 1).coerceAtLeast(1)
                                },
                                onIncrement = {
                                    val next = (chapterStart + 1).coerceAtMost(10)
                                    chapterStart = next
                                    if (chapterEnd < next) chapterEnd = next
                                },
                                testTagPrefix = "chapter_start",
                                modifier = Modifier.weight(1f)
                            )
                            ChapterStepperControl(
                                label = "Sampai Bab",
                                value = chapterEnd,
                                canDecrement = chapterEnd > chapterStart,
                                canIncrement = chapterEnd < 10,
                                onDecrement = {
                                    chapterEnd = (chapterEnd - 1).coerceAtLeast(chapterStart)
                                },
                                onIncrement = {
                                    chapterEnd = (chapterEnd + 1).coerceAtMost(10)
                                },
                                testTagPrefix = "chapter_end",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Cakupan: $previewRangeLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    // Status & Countdown Timer Controls
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Jadwal & Timer Hitung Mundur (Countdown)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            EventScheduleStatus.entries.forEach { opt ->
                                FilterChip(
                                    selected = status == opt,
                                    onClick = {
                                        status = opt
                                        val now = System.currentTimeMillis()
                                        if (opt == EventScheduleStatus.OPEN) {
                                            opensAt = now
                                            closesAt = now + currentOpenDurationMillis()
                                        }
                                    },
                                    label = { Text(opt.label, maxLines = 1, softWrap = false) }
                                )
                            }
                        }

                        Text(
                            text = "1. Hitung Mundur Sebelum Event Dibuka",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = countdownDaysText,
                                onValueChange = { countdownDaysText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Hari") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_countdown_days_input")
                            )
                            OutlinedTextField(
                                value = countdownHoursText,
                                onValueChange = { countdownHoursText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Jam") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_countdown_hours_input")
                            )
                            OutlinedTextField(
                                value = countdownMinutesText,
                                onValueChange = { countdownMinutesText = it.filter(Char::isDigit).take(3) },
                                label = { Text("Menit") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_countdown_minutes_input")
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val d = countdownDaysText.toLongOrNull() ?: 0L
                                val h = countdownHoursText.toLongOrNull() ?: 0L
                                val m = countdownMinutesText.toLongOrNull() ?: 0L
                                val totalMillis = ((d * 86_400L) + (h * 3_600L) + (m * 60L)) * 1_000L
                                val safeMillis = totalMillis.coerceAtLeast(60_000L)
                                val now = System.currentTimeMillis()
                                opensAt = now + safeMillis
                                closesAt = opensAt + currentOpenDurationMillis()
                                status = EventScheduleStatus.UPCOMING
                                published = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_apply_countdown_button")
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pasang Countdown & Aktifkan")
                        }

                        Text(
                            text = "Preset Cepat Waktu Buka:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    opensAt = now
                                    closesAt = now + currentOpenDurationMillis()
                                    status = EventScheduleStatus.OPEN
                                    published = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("Buka Skrg", maxLines = 1) }
                            OutlinedButton(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    opensAt = now + 600_000L
                                    closesAt = opensAt + currentOpenDurationMillis()
                                    status = EventScheduleStatus.UPCOMING
                                    published = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+10 Mnt", maxLines = 1) }
                            OutlinedButton(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    opensAt = now + 3_600_000L
                                    closesAt = opensAt + currentOpenDurationMillis()
                                    status = EventScheduleStatus.UPCOMING
                                    published = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+1 Jam", maxLines = 1) }
                            OutlinedButton(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    opensAt = now + 86_400_000L
                                    closesAt = opensAt + currentOpenDurationMillis()
                                    status = EventScheduleStatus.UPCOMING
                                    published = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("+1 Hari", maxLines = 1) }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "2. Durasi Event Sedang Dibuka (Lama Ujian Berlangsung)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = openDaysText,
                                onValueChange = {
                                    openDaysText = it.filter(Char::isDigit).take(2)
                                    val base = if (status == EventScheduleStatus.OPEN) System.currentTimeMillis().also { t -> opensAt = t } else opensAt
                                    closesAt = base + currentOpenDurationMillis()
                                },
                                label = { Text("Hari") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_open_days_input")
                            )
                            OutlinedTextField(
                                value = openHoursText,
                                onValueChange = {
                                    openHoursText = it.filter(Char::isDigit).take(2)
                                    val base = if (status == EventScheduleStatus.OPEN) System.currentTimeMillis().also { t -> opensAt = t } else opensAt
                                    closesAt = base + currentOpenDurationMillis()
                                },
                                label = { Text("Jam") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_open_hours_input")
                            )
                            OutlinedTextField(
                                value = openMinutesText,
                                onValueChange = {
                                    openMinutesText = it.filter(Char::isDigit).take(3)
                                    val base = if (status == EventScheduleStatus.OPEN) System.currentTimeMillis().also { t -> opensAt = t } else opensAt
                                    closesAt = base + currentOpenDurationMillis()
                                },
                                label = { Text("Menit") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_open_minutes_input")
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                Triple("30 Mnt", Triple("0", "0", "30"), 1_800_000L),
                                Triple("1 Jam", Triple("0", "1", "0"), 3_600_000L),
                                Triple("2 Jam", Triple("0", "2", "0"), 7_200_000L),
                                Triple("24 Jam", Triple("1", "0", "0"), 86_400_000L)
                            ).forEach { (label, parts, durMillis) ->
                                OutlinedButton(
                                    onClick = {
                                        openDaysText = parts.first
                                        openHoursText = parts.second
                                        openMinutesText = parts.third
                                        val base = if (status == EventScheduleStatus.OPEN) System.currentTimeMillis().also { opensAt = it } else opensAt
                                        closesAt = base + durMillis
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Preview: $previewCountdown",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Lama event dibuka: $previewOpenDuration",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveConfig(
                                currentConfig.copy(
                                    title = title,
                                    description = description.trim().ifBlank { DEFAULT_EVENT_DESCRIPTION },
                                    prizeText = prizeText,
                                    winnerCount = winnerCountText.toLongOrNull()?.coerceIn(1L, 100L) ?: 3L,
                                    status = status.wireValue,
                                    published = published,
                                    opensAtEpochMillis = opensAt,
                                    closesAtEpochMillis = closesAt,
                                    chapterStart = chapterStart.toLong(),
                                    chapterEnd = chapterEnd.toLong(),
                                    roundNumber = roundNumber.toLong()
                                )
                            )
                        },
                        enabled = !isSavingConfig,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_save_event_config_button")
                    ) {
                        if (isSavingConfig) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (published) "Simpan & Terapkan Event" else "Simpan sebagai Nonaktif"
                        )
                    }

                    if (currentConfig.published || published) {
                        OutlinedButton(
                            onClick = {
                                published = false
                                status = EventScheduleStatus.CLOSED
                                onSaveConfig(
                                    currentConfig.copy(
                                        title = title,
                                        description = description.trim().ifBlank { DEFAULT_EVENT_DESCRIPTION },
                                        prizeText = prizeText,
                                        winnerCount = winnerCountText.toLongOrNull()?.coerceIn(1L, 100L) ?: 3L,
                                        status = EventScheduleStatus.CLOSED.wireValue,
                                        published = false,
                                        opensAtEpochMillis = opensAt,
                                        closesAtEpochMillis = closesAt,
                                        chapterStart = chapterStart.toLong(),
                                        chapterEnd = chapterEnd.toLong(),
                                        roundNumber = roundNumber.toLong()
                                    )
                                )
                            },
                            enabled = !isSavingConfig,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_deactivate_event_button")
                        ) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nonaktifkan Event Sekarang")
                        }
                    }
                }
            }
        }

        item {
            val activeTheme = homeBanner.effectiveThemeStyle()
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Tema Tampilan Aplikasi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ganti tampilan seluruh aplikasi secara langsung tanpa update APK. Pilih Spesial Tahun Baru saat perayaan, lalu kembalikan ke Normal kapan saja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppThemeStyle.entries.forEach { style ->
                            val selected = activeTheme == style
                            FilterChip(
                                selected = selected,
                                enabled = !isSavingBanner,
                                onClick = {
                                    if (!selected) {
                                        onSaveAppThemeStyle(style)
                                    }
                                },
                                label = {
                                    val labelText = if (style == AppThemeStyle.NEW_YEAR) {
                                        "✨ ${style.label}"
                                    } else {
                                        style.label
                                    }
                                    Text(labelText, maxLines = 1, softWrap = false)
                                },
                                modifier = Modifier.testTag("admin_theme_chip_${style.wireValue}")
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Tema aktif saat ini: ${activeTheme.label}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Teks Ketikan Beranda (Maks. $MAX_HOME_BANNER_MESSAGES Kalimat)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tampil bergantian dengan efek ketikan pelan setiap 20 detik di bawah judul \"Belajar HTML Pemula\". Jika semua dikosongkan, aplikasi otomatis memakai 4 kalimat bawaan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val slots = listOf(
                        Triple(1, bannerSlot1) { v: String -> bannerSlot1 = v.take(MAX_HOME_BANNER_LENGTH) },
                        Triple(2, bannerSlot2) { v: String -> bannerSlot2 = v.take(MAX_HOME_BANNER_LENGTH) },
                        Triple(3, bannerSlot3) { v: String -> bannerSlot3 = v.take(MAX_HOME_BANNER_LENGTH) },
                        Triple(4, bannerSlot4) { v: String -> bannerSlot4 = v.take(MAX_HOME_BANNER_LENGTH) },
                        Triple(5, bannerSlot5) { v: String -> bannerSlot5 = v.take(MAX_HOME_BANNER_LENGTH) }
                    )

                    slots.forEach { (num, value, onChange) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = onChange,
                            label = { Text("Kalimat $num (opsional)") },
                            placeholder = {
                                Text(DEFAULT_HOME_TICKER_MESSAGES.getOrNull(num - 1) ?: "Tulis pesan atau imbauan...")
                            },
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_banner_slot_$num")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                bannerSlot1 = ""
                                bannerSlot2 = ""
                                bannerSlot3 = ""
                                bannerSlot4 = ""
                                bannerSlot5 = ""
                                onSaveHomeBanner(emptyList())
                            },
                            enabled = !isSavingBanner,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pakai Default")
                        }
                        Button(
                            onClick = {
                                onSaveHomeBanner(
                                    listOf(bannerSlot1, bannerSlot2, bannerSlot3, bannerSlot4, bannerSlot5)
                                )
                            },
                            enabled = !isSavingBanner,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("admin_save_banner_button")
                        ) {
                            if (isSavingBanner) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Simpan Teks")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Moderasi Peserta & Diskualifikasi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        when (adminParticipantsState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = "Gagal memuat peserta: ${adminParticipantsState.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is UiState.Success -> {
                val rows = adminParticipantsState.data
                if (rows.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada peserta masuk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(rows, key = { it.submission.userId.ifBlank { it.submission.id } }) { row ->
                        val sub = row.submission
                        val isDisq = sub.submissionStatus == SubmissionStatus.DISQUALIFIED
                        val isBusy = moderatingUid == sub.userId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDisq) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sub.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${sub.score}/100",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDisq) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }

                                Text(
                                    text = "${sub.fixedCount}/${sub.totalBugs} bug • ${formatDurationSeconds(sub.durationSeconds)} • ${sub.submissionStatus.label}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                row.contact?.let { contact ->
                                    Text(
                                        text = "WA: ${contact.whatsappNumber} | Email: ${contact.accountEmail ?: "-"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (row.duplicateWhatsapp || row.suspiciouslyFast) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        val flags = buildList {
                                            if (row.duplicateWhatsapp) add("No. WA ganda")
                                            if (row.suspiciouslyFast) add("Waktu sangat cepat (<25d)")
                                        }.joinToString(" • ")
                                        Text(
                                            text = "Perlu Cek: $flags",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (isDisq && !sub.disqualifiedReason.isNullOrBlank()) {
                                    Text(
                                        text = "Alasan: ${sub.disqualifiedReason}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    if (isDisq) {
                                        OutlinedButton(
                                            onClick = { onRestore(sub.userId) },
                                            enabled = !isBusy,
                                            modifier = Modifier.testTag("restore_user_${sub.userId}")
                                        ) {
                                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Pulihkan")
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                disqualifyReason = ""
                                                pendingDisqualifyRow = row
                                            },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.error
                                            ),
                                            modifier = Modifier.testTag("disqualify_user_${sub.userId}")
                                        ) {
                                            Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Diskualifikasi")
                                        }
                                    }

                                    val waDigits = row.contact?.whatsappNumber?.filter(Char::isDigit).orEmpty()
                                    if (waDigits.isNotBlank()) {
                                        val international = if (waDigits.startsWith("0")) "62${waDigits.drop(1)}" else waDigits
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://wa.me/$international")
                                                )
                                                runCatching { context.startActivity(intent) }
                                            }
                                        ) {
                                            Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Hubungi WA")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDisqualifyRow?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDisqualifyRow = null },
            title = { Text("Diskualifikasi ${target.submission.displayName}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Peserta ini akan otomatis dikeluarkan dari peringkat hadiah dan statusnya diubah menjadi Didiskualifikasi."
                    )
                    OutlinedTextField(
                        value = disqualifyReason,
                        onValueChange = { disqualifyReason = it.take(200) },
                        label = { Text("Alasan (opsional)") },
                        placeholder = { Text("Misal: Akun ganda / indikasi kecurangan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uid = target.submission.userId
                        val reason = disqualifyReason
                        pendingDisqualifyRow = null
                        onDisqualify(uid, reason)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Diskualifikasi")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDisqualifyRow = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ChapterStepperControl(
    label: String,
    value: Int,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedIconButton(
                    onClick = onDecrement,
                    enabled = canDecrement,
                    modifier = Modifier.testTag("${testTagPrefix}_dec_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Kurangi $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedIconButton(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    modifier = Modifier.testTag("${testTagPrefix}_inc_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Tambah $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
