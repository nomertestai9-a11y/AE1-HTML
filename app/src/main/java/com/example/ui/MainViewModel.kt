package com.example.ui

import android.app.Application
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppUpdater
import com.example.data.ConfigFetchResult
import com.example.data.HtmlLesson
import com.example.data.LearningContent
import com.example.data.ProgressRepository
import com.example.data.RemoteAppConfig
import com.example.data.RemoteConfigRepository
import com.example.data.UpdateDownloadState
import com.example.data.event.DEFAULT_HOME_TICKER_MESSAGES
import com.example.data.event.EventConfig
import com.example.data.event.EventRepository
import com.example.engine.HtmlAnalysisResult
import com.example.engine.HtmlAnalyzer
import com.example.engine.HtmlIssue
import com.example.ui.theme.AppThemeStyle
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class LessonCheckFeedback(
    val passedAll: Boolean,
    val passedRequirementIds: Set<String>,
    val message: String
)

@OptIn(FlowPreview::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ProgressRepository(appContext)
    private val remoteConfigRepository = RemoteConfigRepository(appContext)
    private val eventRepository = EventRepository(appContext)

    val publicEventConfig: StateFlow<EventConfig?> = eventRepository.observePublicEventConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val homeTickerMessages: StateFlow<List<String>> = eventRepository.observeHomeBanner()
        .map { it.effectiveMessages() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DEFAULT_HOME_TICKER_MESSAGES
        )

    val appThemeStyle: StateFlow<AppThemeStyle> = eventRepository.observeHomeBanner()
        .map { it.effectiveThemeStyle() }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AppThemeStyle.ACTIVE_DEFAULT
        )

    val completedLessonIds: StateFlow<Set<String>> = repository.completedLessonIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val remoteConfig: StateFlow<RemoteAppConfig> = remoteConfigRepository.cachedConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RemoteAppConfig())

    private val _isCheckingConfig = MutableStateFlow(false)
    val isCheckingConfig: StateFlow<Boolean> = _isCheckingConfig.asStateFlow()

    private val _configStatusMessage = MutableStateFlow<String?>(null)
    val configStatusMessage: StateFlow<String?> = _configStatusMessage.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState.asStateFlow()

    private val _playgroundCode = MutableStateFlow(TextFieldValue(LearningContent.defaultPlaygroundCode))
    val playgroundCode: StateFlow<TextFieldValue> = _playgroundCode.asStateFlow()

    val playgroundAnalysis: StateFlow<HtmlAnalysisResult> = _playgroundCode
        .map { HtmlAnalyzer.analyze(it.text) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HtmlAnalyzer.analyze(LearningContent.defaultPlaygroundCode)
        )

    private val _playgroundBanner = MutableStateFlow<String?>(null)
    val playgroundBanner: StateFlow<String?> = _playgroundBanner.asStateFlow()

    // Lesson Workspace State
    private val _activeLesson = MutableStateFlow<HtmlLesson?>(null)
    val activeLesson: StateFlow<HtmlLesson?> = _activeLesson.asStateFlow()

    private val _lessonCode = MutableStateFlow(TextFieldValue(""))
    val lessonCode: StateFlow<TextFieldValue> = _lessonCode.asStateFlow()

    val lessonAnalysis: StateFlow<HtmlAnalysisResult> = _lessonCode
        .map { HtmlAnalyzer.analyze(it.text) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HtmlAnalyzer.analyze(""))

    private val _lessonFeedback = MutableStateFlow<LessonCheckFeedback?>(null)
    val lessonFeedback: StateFlow<LessonCheckFeedback?> = _lessonFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            val savedDraft = repository.playgroundDraft.first()
            _playgroundCode.value = TextFieldValue(savedDraft, TextRange(savedDraft.length))
        }

        viewModelScope.launch {
            _playgroundCode
                .debounce(600)
                .collect { tfv ->
                    repository.savePlaygroundDraft(tfv.text)
                }
        }

        // Silent background check against the embedded GitHub Raw config.json
        viewModelScope.launch {
            when (val result = remoteConfigRepository.fetchLatestConfig()) {
                is ConfigFetchResult.Success -> {
                    if (isNewerVersionAvailable(result.config)) {
                        _showUpdateDialog.value = true
                    }
                }
                else -> Unit
            }
        }
    }

    private fun isNewerVersionAvailable(config: RemoteAppConfig): Boolean {
        return config.latestVersionCode > BuildConfig.VERSION_CODE &&
            config.apkDownloadUrl.isNotBlank()
    }

    fun refreshRemoteConfig() {
        if (_isCheckingConfig.value) return
        viewModelScope.launch {
            _isCheckingConfig.value = true
            _configStatusMessage.value = null
            when (val result = remoteConfigRepository.fetchLatestConfig()) {
                is ConfigFetchResult.Success -> {
                    val cfg = result.config
                    if (isNewerVersionAvailable(cfg)) {
                        _configStatusMessage.value = "Pembaruan v${cfg.latestVersionName} tersedia! Pelajaran terbuka s/d #${cfg.maxReleasedLesson}."
                        _showUpdateDialog.value = true
                    } else {
                        _configStatusMessage.value = "Sinkron berhasil! Pelajaran terbuka s/d #${cfg.maxReleasedLesson}. Aplikasi sudah versi terbaru (v${BuildConfig.VERSION_NAME})."
                    }
                }
                is ConfigFetchResult.EmptyUrl -> {
                    _configStatusMessage.value = result.message
                }
                is ConfigFetchResult.Error -> {
                    _configStatusMessage.value = result.message
                }
            }
            _isCheckingConfig.value = false
        }
    }

    fun openUpdateDialog() {
        if (isNewerVersionAvailable(remoteConfig.value)) {
            _showUpdateDialog.value = true
        }
    }

    fun dismissUpdateDialog() {
        if (_updateDownloadState.value !is UpdateDownloadState.Downloading) {
            _showUpdateDialog.value = false
        }
    }

    fun startApkDownload() {
        val url = remoteConfig.value.apkDownloadUrl
        if (url.isBlank()) {
            _updateDownloadState.value = UpdateDownloadState.Error("URL unduhan APK belum diatur.")
            return
        }
        viewModelScope.launch {
            _updateDownloadState.value = UpdateDownloadState.Downloading(0, 0L, -1L)
            val result = AppUpdater.downloadApk(appContext, url) { pct, downloaded, total ->
                _updateDownloadState.value = UpdateDownloadState.Downloading(pct, downloaded, total)
            }
            result.onSuccess { apkFile ->
                proceedToSystemInstall(apkFile)
            }.onFailure { error ->
                _updateDownloadState.value = UpdateDownloadState.Error(
                    error.localizedMessage ?: "Gagal mengunduh file APK. Coba periksa koneksi internet."
                )
            }
        }
    }

    private fun proceedToSystemInstall(apkFile: File) {
        if (!AppUpdater.canInstallPackages(appContext)) {
            _updateDownloadState.value = UpdateDownloadState.PermissionRequired(apkFile)
            return
        }
        _updateDownloadState.value = UpdateDownloadState.ReadyToInstall(apkFile)
        AppUpdater.promptSystemInstall(appContext, apkFile)
    }

    fun retryApkInstall() {
        val apkFile = when (val state = _updateDownloadState.value) {
            is UpdateDownloadState.ReadyToInstall -> state.apkFile
            is UpdateDownloadState.PermissionRequired -> state.apkFile
            else -> return
        }
        proceedToSystemInstall(apkFile)
    }

    fun openInstallPermissionSettings() {
        AppUpdater.openInstallPermissionSettings(appContext)
    }

    fun onAppResumedForUpdate() {
        val state = _updateDownloadState.value
        if (state is UpdateDownloadState.PermissionRequired && AppUpdater.canInstallPackages(appContext)) {
            proceedToSystemInstall(state.apkFile)
        }
    }

    fun updatePlaygroundCode(value: TextFieldValue) {
        _playgroundCode.value = value
        _playgroundBanner.value = null
    }

    fun loadIntoPlayground(code: String, label: String? = null) {
        _playgroundCode.value = TextFieldValue(code, TextRange(0))
        _playgroundBanner.value = label?.let { "Dimuat: $it" }
    }

    fun applyPlaygroundFix(issue: HtmlIssue) {
        val current = _playgroundCode.value.text
        val fixed = HtmlAnalyzer.applyFix(current, issue)
        _playgroundCode.value = TextFieldValue(fixed, TextRange(fixed.length.coerceAtMost(current.length)))
        _playgroundBanner.value = "Diperbaiki: ${issue.title}"
    }

    fun applyAllPlaygroundFixes() {
        val current = _playgroundCode.value.text
        val beforeCount = HtmlAnalyzer.analyze(current).fixableCount
        val fixed = HtmlAnalyzer.applyAllFixes(current)
        _playgroundCode.value = TextFieldValue(fixed, TextRange(0))
        _playgroundBanner.value = if (beforeCount > 0) {
            "$beforeCount masalah sintaks berhasil diperbaiki otomatis!"
        } else {
            "Kode sudah rapi!"
        }
    }

    fun dismissPlaygroundBanner() {
        _playgroundBanner.value = null
    }

    fun openLesson(lessonId: String) {
        val lesson = LearningContent.lessons.find { it.id == lessonId } ?: return
        val maxReleased = remoteConfig.value.maxReleasedLesson
        if (lesson.number > maxReleased) {
            return
        }
        if (!LearningContent.isLessonUnlocked(lesson.number, completedLessonIds.value)) {
            return
        }
        _activeLesson.value = lesson
        _lessonCode.value = TextFieldValue(lesson.starterCode, TextRange(0))
        _lessonFeedback.value = null
    }

    fun updateLessonCode(value: TextFieldValue) {
        _lessonCode.value = value
        _lessonFeedback.value = null
    }

    fun resetActiveLesson() {
        val lesson = _activeLesson.value ?: return
        _lessonCode.value = TextFieldValue(lesson.starterCode, TextRange(0))
        _lessonFeedback.value = null
    }

    fun applyLessonFix(issue: HtmlIssue) {
        val current = _lessonCode.value.text
        val fixed = HtmlAnalyzer.applyFix(current, issue)
        _lessonCode.value = TextFieldValue(fixed, TextRange(0))
        _lessonFeedback.value = null
    }

    fun applyAllLessonFixes() {
        val current = _lessonCode.value.text
        val fixed = HtmlAnalyzer.applyAllFixes(current)
        _lessonCode.value = TextFieldValue(fixed, TextRange(0))
        _lessonFeedback.value = null
    }

    fun checkActiveLesson() {
        val lesson = _activeLesson.value ?: return
        val source = _lessonCode.value.text
        val analysis = HtmlAnalyzer.analyze(source)

        val passedIds = lesson.requirements
            .filter { req -> req.check(source, analysis) }
            .map { it.id }
            .toSet()

        val allPassed = passedIds.size == lesson.requirements.size
        if (allPassed) {
            viewModelScope.launch {
                repository.markLessonCompleted(lesson.id)
            }
            _lessonFeedback.value = LessonCheckFeedback(
                passedAll = true,
                passedRequirementIds = passedIds,
                message = "Hebat! Semua misi pelajaran selesai dan kode HTML kamu bersih tanpa kesalahan."
            )
        } else {
            val missingCount = lesson.requirements.size - passedIds.size
            val syntaxNote = if (analysis.issues.isNotEmpty()) {
                " Ditemukan ${analysis.issues.size} catatan sintaks pada kodenya."
            } else {
                ""
            }
            _lessonFeedback.value = LessonCheckFeedback(
                passedAll = false,
                passedRequirementIds = passedIds,
                message = "Masih ada $missingCount misi yang belum terpenuhi.$syntaxNote Cek daftar misi atau tekan Perbaiki Otomatis."
            )
        }
    }
}
