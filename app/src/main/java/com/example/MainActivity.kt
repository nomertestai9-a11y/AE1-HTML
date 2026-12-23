package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LearningContent
import com.example.ui.MainViewModel
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.event.EventRoomRoute
import com.example.ui.screens.HowItWorksScreen
import com.example.ui.screens.IntroVideoScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.PitfallsScreen
import com.example.ui.screens.PlaygroundScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.KodingHtmlTheme

private enum class EntryStage {
    INTRO_VIDEO,
    WELCOME,
    MAIN
}

private const val ROUTE_LEARN = "learn"
private const val ROUTE_LESSON_DETAIL = "lesson/{lessonId}"
private const val ROUTE_PLAYGROUND = "playground"
private const val ROUTE_HOW_IT_WORKS = "how_it_works"
private const val ROUTE_PITFALLS = "pitfalls"
private const val ROUTE_STUDY = "study"
private const val ROUTE_SUPPORT = "support"
private const val ROUTE_EVENT_ROOM = "event_room"

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topDestinations = listOf(
    TopDestination(
        route = ROUTE_LEARN,
        label = "Belajar",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School
    ),
    TopDestination(
        route = ROUTE_PLAYGROUND,
        label = "Lab HTML",
        selectedIcon = Icons.Filled.Code,
        unselectedIcon = Icons.Outlined.Code
    ),
    TopDestination(
        route = ROUTE_STUDY,
        label = "Study",
        selectedIcon = Icons.Filled.OndemandVideo,
        unselectedIcon = Icons.Outlined.OndemandVideo
    ),
    TopDestination(
        route = ROUTE_SUPPORT,
        label = "Dukungan",
        selectedIcon = Icons.Filled.SupportAgent,
        unselectedIcon = Icons.Outlined.SupportAgent
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val appThemeStyle by mainViewModel.appThemeStyle.collectAsStateWithLifecycle()
            KodingHtmlTheme(themeStyle = appThemeStyle) {
                var entryStage by rememberSaveable { mutableStateOf(EntryStage.INTRO_VIDEO) }
                AnimatedContent(
                    targetState = entryStage,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(420)) togetherWith
                            fadeOut(animationSpec = tween(320))
                    },
                    label = "entry_stage_transition"
                ) { stage ->
                    when (stage) {
                        EntryStage.INTRO_VIDEO -> {
                            IntroVideoScreen(
                                onFinished = { entryStage = EntryStage.WELCOME }
                            )
                        }
                        EntryStage.WELCOME -> {
                            WelcomeScreen(
                                onStartClick = { entryStage = EntryStage.MAIN },
                                onReplayIntro = { entryStage = EntryStage.INTRO_VIDEO }
                            )
                        }
                        EntryStage.MAIN -> {
                            KodingHtmlApp(viewModel = mainViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KodingHtmlApp(
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val isInSubScreen = currentRoute == ROUTE_LESSON_DETAIL ||
        currentRoute == ROUTE_HOW_IT_WORKS ||
        currentRoute == ROUTE_PITFALLS ||
        currentRoute == ROUTE_EVENT_ROOM

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumedForUpdate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val playgroundCode by viewModel.playgroundCode.collectAsStateWithLifecycle()
    val playgroundAnalysis by viewModel.playgroundAnalysis.collectAsStateWithLifecycle()
    val playgroundBanner by viewModel.playgroundBanner.collectAsStateWithLifecycle()
    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val publicEventConfig by viewModel.publicEventConfig.collectAsStateWithLifecycle()
    val homeTickerMessages by viewModel.homeTickerMessages.collectAsStateWithLifecycle()

    val remoteConfig by viewModel.remoteConfig.collectAsStateWithLifecycle()
    val isCheckingConfig by viewModel.isCheckingConfig.collectAsStateWithLifecycle()
    val configStatusMessage by viewModel.configStatusMessage.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val updateDownloadState by viewModel.updateDownloadState.collectAsStateWithLifecycle()

    val activeLesson by viewModel.activeLesson.collectAsStateWithLifecycle()
    val lessonCode by viewModel.lessonCode.collectAsStateWithLifecycle()
    val lessonAnalysis by viewModel.lessonAnalysis.collectAsStateWithLifecycle()
    val lessonFeedback by viewModel.lessonFeedback.collectAsStateWithLifecycle()

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun isDestSelected(destRoute: String): Boolean {
        return currentDestination?.hierarchy?.any {
            it.route == destRoute ||
                (destRoute == ROUTE_LEARN && it.route == ROUTE_LESSON_DETAIL) ||
                (destRoute == ROUTE_PLAYGROUND &&
                    (it.route == ROUTE_HOW_IT_WORKS || it.route == ROUTE_PITFALLS))
        } == true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp
        val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !isInSubScreen && !isImeVisible) {
                    NavigationBar {
                        topDestinations.forEach { dest ->
                            val selected = isDestSelected(dest.route)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isInSubScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        topDestinations.forEach { dest ->
                            val selected = isDestSelected(dest.route)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_LEARN,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_LEARN) {
                        LearnScreen(
                            completedLessonIds = completedLessonIds,
                            maxReleasedLesson = remoteConfig.maxReleasedLesson,
                            youtubeChannelUrl = remoteConfig.youtubeChannelUrl,
                            publicEventConfig = publicEventConfig,
                            tickerMessages = homeTickerMessages,
                            onSelectLesson = { lessonId ->
                                viewModel.openLesson(lessonId)
                                navController.navigate("lesson/$lessonId")
                            },
                            onOpenEventRoom = {
                                navController.navigate(ROUTE_EVENT_ROOM)
                            }
                        )
                    }

                    composable(ROUTE_EVENT_ROOM) {
                        EventRoomRoute(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = ROUTE_LESSON_DETAIL,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val lessonId = backStackEntry.arguments?.getString("lessonId").orEmpty()
                        val lesson = activeLesson?.takeIf { it.id == lessonId }
                            ?: LearningContent.lessons.find { it.id == lessonId }
                            ?: LearningContent.lessons.first()

                        LaunchedEffect(lesson.id) {
                            if (activeLesson?.id != lesson.id) {
                                viewModel.openLesson(lesson.id)
                            }
                        }

                        val currentIndex = LearningContent.lessons.indexOfFirst { it.id == lesson.id }
                        val nextLesson = LearningContent.lessons.getOrNull(currentIndex + 1)
                        val canOpenNext = nextLesson != null && nextLesson.number <= remoteConfig.maxReleasedLesson

                        LessonDetailScreen(
                            lesson = lesson,
                            code = lessonCode,
                            analysis = lessonAnalysis,
                            feedback = lessonFeedback,
                            hasNextLesson = canOpenNext,
                            onBack = { navController.popBackStack() },
                            onCodeChange = viewModel::updateLessonCode,
                            onReset = viewModel::resetActiveLesson,
                            onCheckAnswer = viewModel::checkActiveLesson,
                            onApplySingleFix = viewModel::applyLessonFix,
                            onApplyAllFixes = viewModel::applyAllLessonFixes,
                            onNextLesson = {
                                if (nextLesson != null && canOpenNext) {
                                    viewModel.openLesson(nextLesson.id)
                                    navController.navigate("lesson/${nextLesson.id}") {
                                        popUpTo(ROUTE_LEARN)
                                    }
                                }
                            }
                        )
                    }

                    composable(ROUTE_PLAYGROUND) {
                        PlaygroundScreen(
                            code = playgroundCode,
                            analysis = playgroundAnalysis,
                            bannerMessage = playgroundBanner,
                            onCodeChange = viewModel::updatePlaygroundCode,
                            onApplySingleFix = viewModel::applyPlaygroundFix,
                            onApplyAllFixes = viewModel::applyAllPlaygroundFixes,
                            onLoadTemplate = { tplCode, tplTitle ->
                                viewModel.loadIntoPlayground(tplCode, tplTitle)
                            },
                            onDismissBanner = viewModel::dismissPlaygroundBanner,
                            onOpenHowItWorks = { navController.navigate(ROUTE_HOW_IT_WORKS) },
                            onOpenPitfalls = { navController.navigate(ROUTE_PITFALLS) }
                        )
                    }

                    composable(ROUTE_HOW_IT_WORKS) {
                        HowItWorksScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_PITFALLS) {
                        PitfallsScreen(
                            onTryInLab = { badCode, title ->
                                viewModel.loadIntoPlayground(badCode, "Latihan: $title")
                                navigateTop(ROUTE_PLAYGROUND)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_STUDY) {
                        StudyScreen(
                            remoteConfig = remoteConfig,
                            isCheckingConfig = isCheckingConfig,
                            statusMessage = configStatusMessage,
                            onRefreshConfig = { viewModel.refreshRemoteConfig() },
                            onOpenLessonInApp = { lessonId ->
                                viewModel.openLesson(lessonId)
                                navController.navigate("lesson/$lessonId")
                            }
                        )
                    }

                    composable(ROUTE_SUPPORT) {
                        SupportScreen(
                            remoteConfig = remoteConfig,
                            isCheckingConfig = isCheckingConfig,
                            statusMessage = configStatusMessage,
                            onCheckUpdates = { viewModel.refreshRemoteConfig() },
                            onShowUpdateDialog = viewModel::openUpdateDialog
                        )
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        UpdateAvailableDialog(
            config = remoteConfig,
            currentVersionName = BuildConfig.VERSION_NAME,
            downloadState = updateDownloadState,
            onStartDownload = viewModel::startApkDownload,
            onRetryInstall = viewModel::retryApkInstall,
            onGrantPermission = viewModel::openInstallPermissionSettings,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}
