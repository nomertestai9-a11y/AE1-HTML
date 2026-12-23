package com.example.data.event

import androidx.annotation.Keep
import com.example.ui.theme.AppThemeStyle
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val DEFAULT_EVENT_ID = "bab_1"
const val HOME_BANNER_DOC_ID = "home_banner"
const val MAX_HOME_BANNER_MESSAGES = 5
const val MAX_HOME_BANNER_LENGTH = 180
const val BOOTSTRAP_ADMIN_EMAIL = "nomertestai9@gmail.com"
const val TOTAL_EXAM_BUGS = 20

const val DEFAULT_EVENT_DESCRIPTION =
    "Temukan dan perbaiki 20 kesalahan kode HTML secara mandiri. Setiap 1 jawaban benar bernilai 5 poin (maks. 100) — nilai tertinggi & tercepat jadi juara!"

private val LEGACY_EVENT_DESCRIPTIONS = setOf(
    "Temukan & perbaiki 20 kesalahan kode HTML tanpa tombol petunjuk atau perbaiki otomatis. 1 akun Google hanya dapat mengirim 1 jawaban.",
    "Temukan & perbaiki 20 kesalahan kode HTML tanpa tombol petunjuk atau perbaiki otomatis. Hadiah dikirim lewat konfirmasi WhatsApp."
)

val DEFAULT_HOME_TICKER_MESSAGES: List<String> = listOf(
    "Sudahkah kamu belajar HTML hari ini? Yuk lanjutkan satu pelajaran dulu!",
    "Waspada penipuan! Admin Asisten Editor 1 tidak pernah meminta biaya apa pun.",
    "Jangan takut salah koding! Dari error kecil kamu justru makin cepat paham HTML.",
    "Mau jago bikin web? Mulailah dari satu baris kode HTML hari ini bareng Asisten Editor 1!"
)

@Keep
@IgnoreExtraProperties
data class HomeBannerConfig(
    @DocumentId val id: String = HOME_BANNER_DOC_ID,
    val messages: List<String> = emptyList(),
    val themeMode: String = AppThemeStyle.ACTIVE_DEFAULT.wireValue,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveMessages(): List<String> {
        val cleaned = messages.map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_HOME_BANNER_MESSAGES)
        return cleaned.ifEmpty { DEFAULT_HOME_TICKER_MESSAGES }
    }

    fun effectiveThemeStyle(): AppThemeStyle {
        return AppThemeStyle.fromRaw(themeMode)
    }
}

enum class EventScheduleStatus(val wireValue: String, val label: String) {
    UPCOMING("UPCOMING", "Segera Dibuka"),
    OPEN("OPEN", "Sedang Dibuka"),
    CLOSED("CLOSED", "Ditutup");

    companion object {
        fun fromRaw(raw: String?): EventScheduleStatus {
            return enumValues<EventScheduleStatus>()
                .firstOrNull { it.wireValue == raw?.uppercase() } ?: UPCOMING
        }
    }
}

enum class SubmissionStatus(val wireValue: String, val label: String) {
    ACTIVE("ACTIVE", "Aktif"),
    DISQUALIFIED("DISQUALIFIED", "Didiskualifikasi");

    companion object {
        fun fromRaw(raw: String?): SubmissionStatus {
            return enumValues<SubmissionStatus>()
                .firstOrNull { it.wireValue == raw?.uppercase() } ?: ACTIVE
        }
    }
}

@Keep
@IgnoreExtraProperties
data class EventConfig(
    @DocumentId val id: String = DEFAULT_EVENT_ID,
    val title: String = "Event Ujian Bab 1: 20 Bug HTML",
    val description: String = DEFAULT_EVENT_DESCRIPTION,
    val prizeText: String = "Rp 100.000",
    val winnerCount: Long = 3L,
    val status: String = EventScheduleStatus.UPCOMING.wireValue,
    val published: Boolean = false,
    val opensAtEpochMillis: Long = System.currentTimeMillis() + 3_600_000L,
    val closesAtEpochMillis: Long = System.currentTimeMillis() + 86_400_000L,
    val durationMinutes: Long = 30L,
    val chapterStart: Long = 1L,
    val chapterEnd: Long = 1L,
    val roundNumber: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val scheduleStatus: EventScheduleStatus
        get() = EventScheduleStatus.fromRaw(status)

    val safeChapterStart: Int
        get() = chapterStart.toInt().coerceIn(1, 10)

    val safeChapterEnd: Int
        get() = chapterEnd.toInt().coerceIn(safeChapterStart, 10)

    val lessonStartNumber: Int
        get() = ((safeChapterStart - 1) * 10) + 1

    val lessonEndNumber: Int
        get() = safeChapterEnd * 10

    val displayDescription: String
        get() {
            val trimmed = description.trim()
            return if (trimmed.isEmpty() || trimmed in LEGACY_EVENT_DESCRIPTIONS) {
                DEFAULT_EVENT_DESCRIPTION
            } else {
                trimmed
            }
        }

    val safeRoundNumber: Int
        get() = roundNumber.toInt().coerceIn(1, 999)

    val submissionBucketId: String
        get() {
            val baseId = id.ifBlank { DEFAULT_EVENT_ID }
            return if (safeRoundNumber <= 1) baseId else "${baseId}_r$safeRoundNumber"
        }

    val examRangeLabel: String
        get() = if (safeChapterStart == safeChapterEnd) {
            "Bab $safeChapterStart"
        } else {
            "Bab $safeChapterStart–$safeChapterEnd"
        }

    companion object {
        fun defaultBab1(nowMillis: Long = System.currentTimeMillis()): EventConfig {
            return EventConfig(
                id = DEFAULT_EVENT_ID,
                title = "Event Ujian Bab 1: 20 Bug HTML",
                description = DEFAULT_EVENT_DESCRIPTION,
                prizeText = "Rp 100.000",
                winnerCount = 3L,
                status = EventScheduleStatus.UPCOMING.wireValue,
                published = false,
                opensAtEpochMillis = nowMillis + 3_600_000L,
                closesAtEpochMillis = nowMillis + 86_400_000L,
                durationMinutes = 30L,
                chapterStart = 1L,
                chapterEnd = 1L,
                roundNumber = 1L
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class EventSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventId: String = DEFAULT_EVENT_ID,
    val displayName: String = "",
    val score: Long = 0L,
    val fixedCount: Long = 0L,
    val totalBugs: Long = TOTAL_EXAM_BUGS.toLong(),
    val durationSeconds: Long = 0L,
    val status: String = SubmissionStatus.ACTIVE.wireValue,
    val disqualifiedReason: String? = null,
    @ServerTimestamp val submittedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val submissionStatus: SubmissionStatus
        get() = SubmissionStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class EventContact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventId: String = DEFAULT_EVENT_ID,
    val fullName: String = "",
    val whatsappNumber: String = "",
    val accountEmail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AdminParticipantRow(
    val submission: EventSubmission,
    val contact: EventContact?,
    val duplicateWhatsapp: Boolean,
    val suspiciouslyFast: Boolean
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun formatDurationSeconds(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return if (mins >= 60L) {
        val hours = mins / 60L
        val remMins = mins % 60L
        String.format("%dj %02dm %02dd", hours, remMins, secs)
    } else {
        String.format("%02dm %02dd", mins, secs)
    }
}

fun formatCountdownMillis(diffMillis: Long): String {
    val safeSec = (diffMillis.coerceAtLeast(0L)) / 1000L
    val days = safeSec / 86_400L
    val hours = (safeSec % 86_400L) / 3_600L
    val mins = (safeSec % 3_600L) / 60L
    val secs = safeSec % 60L
    return if (days > 0L) {
        String.format("%dh %02d:%02d:%02d", days, hours, mins, secs)
    } else {
        String.format("%02d:%02d:%02d", hours, mins, secs)
    }
}
