package com.example.data.event

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EventRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Silakan masuk dengan Google terlebih dahulu untuk mengakses Room Event.")
    }

    private fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeEventConfig(eventId: String = DEFAULT_EVENT_ID): Flow<EventConfig?> = flow {
        val uid = requireUserId()
        val path = "event_configs/$eventId"
        val query = if (isCurrentUserAdmin()) {
            db.collection("event_configs")
        } else {
            db.collection("event_configs").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .firstOrNull { it.id == eventId }
                        ?.toObject(EventConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Public read-only stream of a published event config for Beranda countdown & lock state.
     * Works without forcing regular users to sign in with Google first.
     */
    fun observePublicEventConfig(eventId: String = DEFAULT_EVENT_ID): Flow<EventConfig?> =
        db.collection("event_configs")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .firstOrNull { it.id == eventId }
                    ?.toObject(EventConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(null)
            }

    /**
     * Public read-only stream of custom rotating typewriter sentences shown on Beranda.
     * Falls back to DEFAULT_HOME_TICKER_MESSAGES when empty or missing.
     */
    fun observeHomeBanner(): Flow<HomeBannerConfig> =
        db.collection("app_settings")
            .document(HOME_BANNER_DOC_ID)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        HomeBannerConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: HomeBannerConfig()
                } else {
                    HomeBannerConfig()
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(HomeBannerConfig())
            }

    suspend fun saveHomeBanner(
        messages: List<String>,
        themeMode: String? = null
    ): Result<Unit> {
        val cleaned = messages
            .map { it.trim().take(MAX_HOME_BANNER_LENGTH) }
            .filter { it.isNotEmpty() }
            .take(MAX_HOME_BANNER_MESSAGES)
        val safeThemeMode = com.example.ui.theme.AppThemeStyle.fromRaw(themeMode).wireValue

        val docPath = "app_settings/$HOME_BANNER_DOC_ID"
        return try {
            requireUserId()
            val payload = mapOf(
                "messages" to cleaned,
                "themeMode" to safeThemeMode,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_settings").document(HOME_BANNER_DOC_ID).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(
        eventId: String = DEFAULT_EVENT_ID,
        includeDisqualifiedForAdmin: Boolean = false
    ): Flow<List<EventSubmission>> = flow {
        val uid = requireUserId()
        val path = "events/$eventId/submissions"
        val baseCollection = db.collection("events").document(eventId).collection("submissions")
        val query = if (includeDisqualifiedForAdmin && isCurrentUserAdmin()) {
            baseCollection.whereEqualTo("eventId", eventId)
        } else {
            baseCollection
                .whereEqualTo("eventId", eventId)
                .whereEqualTo("status", SubmissionStatus.ACTIVE.wireValue)
        }

        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EventSubmission::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<EventSubmission> { it.submissionStatus == SubmissionStatus.DISQUALIFIED }
                            .thenByDescending { it.score }
                            .thenBy { it.durationSeconds }
                            .thenBy { it.submittedAt?.toDate()?.time ?: Long.MAX_VALUE }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMySubmission(eventId: String = DEFAULT_EVENT_ID): Flow<EventSubmission?> = flow {
        val uid = requireUserId()
        val path = "events/$eventId/submissions/$uid"
        emitAll(
            db.collection("events").document(eventId).collection("submissions").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            EventSubmission::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminContacts(eventId: String = DEFAULT_EVENT_ID): Flow<Map<String, EventContact>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyMap())
            return@flow
        }
        val path = "events/$eventId/contacts"
        emitAll(
            db.collection("events").document(eventId).collection("contacts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EventContact::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.userId.ifBlank { it.id } }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitExamResult(
        eventId: String = DEFAULT_EVENT_ID,
        fullName: String,
        whatsappNumber: String,
        fixedCount: Int,
        durationSeconds: Long
    ): Result<EventSubmission> {
        val cleanName = fullName.trim()
        val cleanWa = whatsappNumber.trim()
        val safeFixed = fixedCount.coerceIn(0, TOTAL_EXAM_BUGS)
        val safeScore = safeFixed * 5
        val safeDuration = durationSeconds.coerceIn(1L, 86_400L)

        if (cleanName.length !in 3..60) {
            return Result.failure(IllegalArgumentException("Nama lengkap harus 3–60 karakter."))
        }
        if (cleanWa.length !in 8..20 || !Regex("""^[+0-9][0-9\s\-]{7,19}$""").matches(cleanWa)) {
            return Result.failure(IllegalArgumentException("Nomor WhatsApp tidak valid (contoh: 081234567890)."))
        }

        var path = "events/$eventId/submissions"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email?.take(120)
            val eventRef = db.collection("events").document(eventId)
            val submissionRef = eventRef.collection("submissions").document(uid)
            val contactRef = eventRef.collection("contacts").document(uid)
            path = submissionRef.path

            val submissionMap = mapOf(
                "userId" to uid,
                "eventId" to eventId,
                "displayName" to cleanName,
                "score" to safeScore,
                "fixedCount" to safeFixed,
                "totalBugs" to TOTAL_EXAM_BUGS,
                "durationSeconds" to safeDuration,
                "status" to SubmissionStatus.ACTIVE.wireValue,
                "submittedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val contactMap = mapOf(
                "userId" to uid,
                "eventId" to eventId,
                "fullName" to cleanName,
                "whatsappNumber" to cleanWa,
                "accountEmail" to email,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.runBatch { batch ->
                batch.set(contactRef, contactMap)
                batch.set(submissionRef, submissionMap)
            }.await()

            Result.success(
                EventSubmission(
                    id = uid,
                    userId = uid,
                    eventId = eventId,
                    displayName = cleanName,
                    score = safeScore.toLong(),
                    fixedCount = safeFixed.toLong(),
                    totalBugs = TOTAL_EXAM_BUGS.toLong(),
                    durationSeconds = safeDuration,
                    status = SubmissionStatus.ACTIVE.wireValue
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEventConfig(config: EventConfig): Result<Unit> {
        val eventId = config.id.ifBlank { DEFAULT_EVENT_ID }
        val cleanTitle = config.title.trim()
        val cleanDesc = config.description.trim()
        val cleanPrize = config.prizeText.trim()

        if (cleanTitle.length !in 3..80) {
            return Result.failure(IllegalArgumentException("Judul event harus 3–80 karakter."))
        }
        if (cleanDesc.length > 500) {
            return Result.failure(IllegalArgumentException("Deskripsi maksimal 500 karakter."))
        }
        if (cleanPrize.length !in 1..60) {
            return Result.failure(IllegalArgumentException("Teks hadiah harus 1–60 karakter."))
        }
        if (config.closesAtEpochMillis < config.opensAtEpochMillis) {
            return Result.failure(IllegalArgumentException("Waktu tutup tidak boleh sebelum waktu buka."))
        }

        val docPath = "event_configs/$eventId"
        return try {
            requireUserId()
            val safeStart = config.chapterStart.coerceIn(1L, 10L)
            val safeEnd = config.chapterEnd.coerceIn(safeStart, 10L)
            val payload = mapOf(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "prizeText" to cleanPrize,
                "winnerCount" to config.winnerCount.coerceIn(1L, 100L),
                "status" to EventScheduleStatus.fromRaw(config.status).wireValue,
                "published" to config.published,
                "opensAtEpochMillis" to config.opensAtEpochMillis.coerceAtLeast(0L),
                "closesAtEpochMillis" to config.closesAtEpochMillis.coerceAtLeast(config.opensAtEpochMillis),
                "durationMinutes" to config.durationMinutes.coerceIn(5L, 240L),
                "chapterStart" to safeStart,
                "chapterEnd" to safeEnd,
                "roundNumber" to config.safeRoundNumber.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("event_configs").document(eventId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSubmissionModeration(
        eventId: String = DEFAULT_EVENT_ID,
        targetUserId: String,
        newStatus: SubmissionStatus,
        reason: String?
    ): Result<Unit> {
        if (targetUserId.isBlank()) {
            return Result.failure(IllegalArgumentException("ID peserta tidak valid."))
        }
        val cleanReason = reason?.trim()?.take(200).orEmpty()
        val docPath = "events/$eventId/submissions/$targetUserId"
        return try {
            requireUserId()
            val updatePayload = mutableMapOf<String, Any>(
                "status" to newStatus.wireValue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newStatus == SubmissionStatus.DISQUALIFIED && cleanReason.isNotBlank()) {
                updatePayload["disqualifiedReason"] = cleanReason
            } else if (newStatus == SubmissionStatus.ACTIVE) {
                updatePayload["disqualifiedReason"] = FieldValue.delete()
            }
            db.collection("events").document(eventId).collection("submissions").document(targetUserId)
                .update(updatePayload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
