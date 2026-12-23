package com.example.ui.event

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.event.AdminParticipantRow
import com.example.data.event.BOOTSTRAP_ADMIN_EMAIL
import com.example.data.event.DEFAULT_EVENT_ID
import com.example.data.event.EventConfig
import com.example.data.event.EventExamData
import com.example.data.event.EventRepository
import com.example.data.event.EventSubmission
import com.example.data.event.ExamGradeResult
import com.example.data.event.HomeBannerConfig
import com.example.data.event.SubmissionStatus
import com.example.data.event.UiState
import com.example.ui.theme.AppThemeStyle
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)

class EventViewModel(
    private val repository: EventRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isCurrentUserEmailVerified: Boolean,
    private val eventId: String = DEFAULT_EVENT_ID
) : ViewModel() {

    val isAdmin: Boolean =
        isCurrentUserEmailVerified && currentUserEmail.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)

    val eventConfigState: StateFlow<UiState<EventConfig>> = repository.observeEventConfig(eventId)
        .map<EventConfig?, UiState<EventConfig>> { remote ->
            UiState.Success(remote ?: EventConfig.defaultBab1())
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(UiState.Error(root.message ?: "Gagal memuat jadwal event."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val activeBucketIdFlow: Flow<String> = eventConfigState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.submissionBucketId
                is UiState.Error -> eventId
                is UiState.Loading -> null
            }
        }
        .filterNotNull()
        .distinctUntilChanged()

    private fun currentSubmissionBucketId(): String {
        return (eventConfigState.value as? UiState.Success)?.data?.submissionBucketId ?: eventId
    }

    val leaderboardState: StateFlow<UiState<List<EventSubmission>>> =
        activeBucketIdFlow
            .flatMapLatest { bucketId ->
                repository.observeLeaderboard(eventId = bucketId, includeDisqualifiedForAdmin = false)
                    .map<List<EventSubmission>, UiState<List<EventSubmission>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(UiState.Error(root.message ?: "Gagal memuat papan peringkat."))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val mySubmissionState: StateFlow<UiState<EventSubmission?>> =
        activeBucketIdFlow
            .flatMapLatest { bucketId ->
                repository.observeMySubmission(bucketId)
                    .map<EventSubmission?, UiState<EventSubmission?>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(UiState.Error(root.message ?: "Gagal memuat status ujianmu."))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val adminParticipantsState: StateFlow<UiState<List<AdminParticipantRow>>> = if (isAdmin) {
        activeBucketIdFlow
            .flatMapLatest { bucketId ->
                combine(
                    repository.observeLeaderboard(eventId = bucketId, includeDisqualifiedForAdmin = true),
                    repository.observeAdminContacts(bucketId)
                ) { submissions, contactsByUid ->
                    val waCounts = contactsByUid.values
                        .map { normalizePhone(it.whatsappNumber) }
                        .filter { it.isNotBlank() }
                        .groupingBy { it }
                        .eachCount()

                    val rows = submissions.map { sub ->
                        val contact = contactsByUid[sub.userId.ifBlank { sub.id }]
                        val normalizedWa = contact?.whatsappNumber?.let(::normalizePhone).orEmpty()
                        val dupWa = normalizedWa.isNotBlank() && (waCounts[normalizedWa] ?: 0) > 1
                        val fast = sub.score >= 95L && sub.durationSeconds < 25L
                        AdminParticipantRow(
                            submission = sub,
                            contact = contact,
                            duplicateWhatsapp = dupWa,
                            suspiciouslyFast = fast
                        )
                    }
                    UiState.Success(rows) as UiState<List<AdminParticipantRow>>
                }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val root = firestoreError ?: error
                        emit(UiState.Error(root.message ?: "Gagal memuat data peserta admin."))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    } else {
        MutableStateFlow<UiState<List<AdminParticipantRow>>>(UiState.Success(emptyList())).asStateFlow()
    }

    // Registration & exam session state
    private val _participantFullName = MutableStateFlow("")
    val participantFullName: StateFlow<String> = _participantFullName.asStateFlow()

    private val _participantWa = MutableStateFlow("")
    val participantWa: StateFlow<String> = _participantWa.asStateFlow()

    private val _examCode = MutableStateFlow(TextFieldValue(EventExamData.BAB1_BROKEN_HTML))
    val examCode: StateFlow<TextFieldValue> = _examCode.asStateFlow()

    private val _examElapsedSeconds = MutableStateFlow(0L)
    val examElapsedSeconds: StateFlow<Long> = _examElapsedSeconds.asStateFlow()

    private val _examStartedAtMillis = MutableStateFlow<Long?>(null)
    val examStartedAtMillis: StateFlow<Long?> = _examStartedAtMillis.asStateFlow()

    private val _lastGradeResult = MutableStateFlow<ExamGradeResult?>(null)
    val lastGradeResult: StateFlow<ExamGradeResult?> = _lastGradeResult.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSavingConfig = MutableStateFlow(false)
    val isSavingConfig: StateFlow<Boolean> = _isSavingConfig.asStateFlow()

    val homeBannerState: StateFlow<HomeBannerConfig> = repository.observeHomeBanner()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = HomeBannerConfig()
        )

    private val _isSavingBanner = MutableStateFlow(false)
    val isSavingBanner: StateFlow<Boolean> = _isSavingBanner.asStateFlow()

    private val _moderatingUid = MutableStateFlow<String?>(null)
    val moderatingUid: StateFlow<String?> = _moderatingUid.asStateFlow()

    private var timerJob: Job? = null

    fun updateParticipantFullName(value: String) {
        _participantFullName.value = value.take(60)
    }

    fun updateParticipantWa(value: String) {
        _participantWa.value = value.take(20)
    }

    fun updateExamCode(value: TextFieldValue) {
        _examCode.value = value
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun startExamSession(fullName: String, whatsapp: String): String? {
        val cleanName = fullName.trim()
        val cleanWa = whatsapp.trim()
        if (cleanName.length !in 3..60) {
            return "Masukkan Nama Lengkap (minimal 3 karakter, sesuai nama rekening jika menang)."
        }
        if (cleanWa.length !in 8..20 || !Regex("""^[+0-9][0-9\s\-]{7,19}$""").matches(cleanWa)) {
            return "Masukkan Nomor WhatsApp aktif yang valid (contoh: 081234567890)."
        }
        _participantFullName.value = cleanName
        _participantWa.value = cleanWa
        _examCode.value = TextFieldValue(EventExamData.BAB1_BROKEN_HTML)
        _lastGradeResult.value = null
        val startMillis = System.currentTimeMillis()
        _examStartedAtMillis.value = startMillis
        _examElapsedSeconds.value = 0L

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val started = _examStartedAtMillis.value ?: break
                _examElapsedSeconds.value = ((System.currentTimeMillis() - started) / 1000L).coerceAtLeast(1L)
            }
        }
        return null
    }

    fun submitExam(onSubmitted: () -> Unit) {
        if (_isSubmitting.value) return
        val started = _examStartedAtMillis.value ?: System.currentTimeMillis()
        val durationSec = ((System.currentTimeMillis() - started) / 1000L).coerceAtLeast(1L)
        val grade = EventExamData.gradeBab1Exam(_examCode.value.text)
        val bucketId = currentSubmissionBucketId()

        _isSubmitting.value = true
        _statusBanner.value = null
        viewModelScope.launch {
            val result = repository.submitExamResult(
                eventId = bucketId,
                fullName = _participantFullName.value,
                whatsappNumber = _participantWa.value,
                fixedCount = grade.fixedCount,
                durationSeconds = durationSec
            )
            _isSubmitting.value = false
            result.onSuccess {
                timerJob?.cancel()
                timerJob = null
                _lastGradeResult.value = grade
                _examElapsedSeconds.value = durationSec
                _statusBanner.value = "Jawaban terkumpul! Skor kamu: ${grade.score}/100 (${grade.fixedCount}/${grade.totalBugs} bug)."
                onSubmitted()
            }.onFailure { err ->
                _statusBanner.value = "Gagal mengirim jawaban: ${err.localizedMessage ?: "Coba lagi."}"
            }
        }
    }

    fun saveAdminConfig(config: EventConfig) {
        if (!isAdmin || _isSavingConfig.value) return
        val previousRound = (eventConfigState.value as? UiState.Success)?.data?.safeRoundNumber ?: 1
        _isSavingConfig.value = true
        _statusBanner.value = null
        viewModelScope.launch {
            val result = repository.saveEventConfig(config.copy(id = eventId))
            _isSavingConfig.value = false
            result.onSuccess {
                if (config.safeRoundNumber != previousRound) {
                    _lastGradeResult.value = null
                }
                _statusBanner.value = if (config.published) {
                    "Event berhasil disimpan & AKTIF (Sesi #${config.safeRoundNumber} • ${config.examRangeLabel})!"
                } else {
                    "Event Sesi #${config.safeRoundNumber} disimpan sebagai NONAKTIF (disembunyikan dari peserta)."
                }
            }.onFailure { err ->
                _statusBanner.value = "Gagal menyimpan pengaturan: ${err.localizedMessage ?: "Periksa koneksi."}"
            }
        }
    }

    fun saveHomeBannerMessages(messages: List<String>) {
        if (!isAdmin || _isSavingBanner.value) return
        _isSavingBanner.value = true
        _statusBanner.value = null
        val currentThemeWire = homeBannerState.value.effectiveThemeStyle().wireValue
        viewModelScope.launch {
            val result = repository.saveHomeBanner(messages, currentThemeWire)
            _isSavingBanner.value = false
            result.onSuccess {
                val filledCount = messages.count { it.trim().isNotEmpty() }
                _statusBanner.value = if (filledCount == 0) {
                    "Teks Beranda dikosongkan — otomatis kembali memakai 4 kalimat bawaan!"
                } else {
                    "Teks ketikan Beranda berhasil disimpan ($filledCount kalimat aktif)."
                }
            }.onFailure { err ->
                _statusBanner.value = "Gagal menyimpan teks Beranda: ${err.localizedMessage ?: "Periksa koneksi."}"
            }
        }
    }

    fun saveAppThemeStyle(style: AppThemeStyle) {
        if (!isAdmin || _isSavingBanner.value) return
        _isSavingBanner.value = true
        _statusBanner.value = null
        val existingMessages = homeBannerState.value.messages
        viewModelScope.launch {
            val result = repository.saveHomeBanner(existingMessages, style.wireValue)
            _isSavingBanner.value = false
            result.onSuccess {
                _statusBanner.value = "Tema tampilan aplikasi diubah ke \"${style.label}\"!"
            }.onFailure { err ->
                _statusBanner.value = "Gagal mengubah tema aplikasi: ${err.localizedMessage ?: "Periksa koneksi."}"
            }
        }
    }

    fun disqualifyParticipant(targetUserId: String, reason: String) {
        if (!isAdmin) return
        val bucketId = currentSubmissionBucketId()
        _moderatingUid.value = targetUserId
        viewModelScope.launch {
            val finalReason = reason.trim().ifBlank { "Indikasi kecurangan / akun ganda" }
            val result = repository.updateSubmissionModeration(
                eventId = bucketId,
                targetUserId = targetUserId,
                newStatus = SubmissionStatus.DISQUALIFIED,
                reason = finalReason
            )
            _moderatingUid.value = null
            result.onSuccess {
                _statusBanner.value = "Peserta berhasil didiskualifikasi & dikeluarkan dari peringkat hadiah."
            }.onFailure { err ->
                _statusBanner.value = "Gagal mendiskualifikasi peserta: ${err.localizedMessage ?: "Coba lagi."}"
            }
        }
    }

    fun restoreParticipant(targetUserId: String) {
        if (!isAdmin) return
        val bucketId = currentSubmissionBucketId()
        _moderatingUid.value = targetUserId
        viewModelScope.launch {
            val result = repository.updateSubmissionModeration(
                eventId = bucketId,
                targetUserId = targetUserId,
                newStatus = SubmissionStatus.ACTIVE,
                reason = null
            )
            _moderatingUid.value = null
            result.onSuccess {
                _statusBanner.value = "Status peserta berhasil dipulihkan ke peringkat aktif."
            }.onFailure { err ->
                _statusBanner.value = "Gagal memulihkan peserta: ${err.localizedMessage ?: "Coba lagi."}"
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("62") -> "0" + digits.removePrefix("62")
            else -> digits
        }
    }
}
