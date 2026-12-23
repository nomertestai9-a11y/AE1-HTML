package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.BrandCardBorder
import com.example.ui.theme.BrandCardSurface
import com.example.ui.theme.BrandCyanGlow
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandNavyDeep
import com.example.ui.theme.BrandNavySoft
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeGlow
import com.example.ui.theme.BrandTextPrimary
import com.example.ui.theme.BrandTextSecondary
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalAppThemeStyle
import com.example.ui.theme.NewYearBackgroundDark
import com.example.ui.theme.NewYearCardBorder
import com.example.ui.theme.NewYearCardSurface
import com.example.ui.theme.NewYearCoralTertiary
import com.example.ui.theme.NewYearCyanSecondary
import com.example.ui.theme.NewYearGoldContainer
import com.example.ui.theme.NewYearGoldPrimary
import com.example.ui.theme.NewYearHeroMid
import com.example.ui.theme.NewYearHeroTop
import com.example.ui.theme.NewYearOnGold
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "IntroVideoScreen"

@Composable
fun IntroVideoScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnFinished by rememberUpdatedState(onFinished)

    val hasFinished = remember { AtomicBoolean(false) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    fun triggerFinish() {
        if (hasFinished.compareAndSet(false, true)) {
            currentOnFinished()
        }
    }

    fun releasePlayer() {
        val player = mediaPlayerRef
        mediaPlayerRef = null
        isPrepared = false
        try {
            if (player != null) {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing MediaPlayer", e)
        }
        try {
            surfaceRef?.release()
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing Surface", e)
        }
        surfaceRef = null
    }

    LaunchedEffect(isMuted, mediaPlayerRef) {
        val vol = if (isMuted) 0f else 1f
        try {
            mediaPlayerRef?.setVolume(vol, vol)
        } catch (_: Exception) {
            // Player might not be prepared yet
        }
    }

    LaunchedEffect(isPrepared, mediaPlayerRef) {
        while (isPrepared && !hasFinished.get()) {
            val player = mediaPlayerRef
            if (player != null) {
                try {
                    val dur = player.duration
                    if (dur > 0) {
                        progress = (player.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    }
                } catch (_: Exception) {
                    // Ignore transient state errors while shutting down
                }
            }
            delay(80L)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val player = mediaPlayerRef ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        if (isPrepared && player.isPlaying) {
                            player.pause()
                        }
                    } catch (_: Exception) {
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        if (isPrepared && !hasFinished.get() && !player.isPlaying) {
                            player.start()
                        }
                    } catch (_: Exception) {
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayer()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandNavyDeep)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = false
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var currentVideoWidth = 0
                        private var currentVideoHeight = 0

                        private fun applyAspectTransform(viewWidth: Int, viewHeight: Int) {
                            if (viewWidth <= 0 || viewHeight <= 0 || currentVideoWidth <= 0 || currentVideoHeight <= 0) {
                                return
                            }
                            val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
                            val videoRatio = currentVideoWidth.toFloat() / currentVideoHeight.toFloat()
                            val matrix = Matrix()

                            // On portrait phones, gently cover to feel full-bleed;
                            // on wide/tablet screens, fit cleanly without cropping the logo text.
                            val useCenterCrop = viewRatio <= 0.72f
                            if (useCenterCrop) {
                                val scaleX: Float
                                val scaleY: Float
                                if (videoRatio > viewRatio) {
                                    scaleX = videoRatio / viewRatio
                                    scaleY = 1f
                                } else {
                                    scaleX = 1f
                                    scaleY = viewRatio / videoRatio
                                }
                                matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                            } else {
                                val scaleX: Float
                                val scaleY: Float
                                if (videoRatio > viewRatio) {
                                    scaleX = 1f
                                    scaleY = viewRatio / videoRatio
                                } else {
                                    scaleX = videoRatio / viewRatio
                                    scaleY = 1f
                                }
                                matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
                            }
                            setTransform(matrix)
                        }

                        override fun onSurfaceTextureAvailable(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            if (hasFinished.get()) return
                            releasePlayer()
                            try {
                                val textureView = this@apply
                                val surface = Surface(surfaceTexture)
                                surfaceRef = surface
                                val afd = context.resources.openRawResourceFd(R.raw.intro_video)
                                val player = MediaPlayer().apply {
                                    setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .build()
                                    )
                                    setSurface(surface)
                                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                    isLooping = false
                                    setOnVideoSizeChangedListener { _, w, h ->
                                        currentVideoWidth = w
                                        currentVideoHeight = h
                                        applyAspectTransform(textureView.width, textureView.height)
                                    }
                                    setOnPreparedListener { mp ->
                                        if (hasFinished.get()) {
                                            releasePlayer()
                                            return@setOnPreparedListener
                                        }
                                        currentVideoWidth = mp.videoWidth
                                        currentVideoHeight = mp.videoHeight
                                        applyAspectTransform(textureView.width, textureView.height)
                                        val vol = if (isMuted) 0f else 1f
                                        mp.setVolume(vol, vol)
                                        isPrepared = true
                                        mp.start()
                                    }
                                    setOnCompletionListener {
                                        progress = 1f
                                        triggerFinish()
                                    }
                                    setOnErrorListener { _, what, extra ->
                                        Log.w(TAG, "Intro video playback error what=$what extra=$extra")
                                        triggerFinish()
                                        true
                                    }
                                }
                                afd.close()
                                mediaPlayerRef = player
                                player.prepareAsync()
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed to initialize intro video", e)
                                triggerFinish()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(
                            surfaceTexture: SurfaceTexture,
                            width: Int,
                            height: Int
                        ) {
                            applyAspectTransform(width, height)
                        }

                        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                            releasePlayer()
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                    }
                }
            }
        )

        if (!isPrepared) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_foreground),
                    contentDescription = stringResource(R.string.welcome_logo_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.intro_loading),
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandTextSecondary
                )
            }
        }

        // Top controls inside safe drawing insets
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = BrandNavyDeep.copy(alpha = 0.68f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier.testTag("intro_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = stringResource(
                            if (isMuted) R.string.intro_unmute else R.string.intro_mute
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                onClick = { triggerFinish() },
                shape = CircleShape,
                color = BrandNavyDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("intro_skip_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.intro_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Sleek video progress indicator along the bottom edge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(BrandCyanGlow, BrandOrangeGlow)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit,
    onReplayIntro: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "welcome_alpha"
    )

    val isNewYear = LocalAppThemeStyle.current == AppThemeStyle.NEW_YEAR
    val bgTop = if (isNewYear) NewYearBackgroundDark else BrandNavyDeep
    val bgMid = if (isNewYear) NewYearHeroTop else BrandNavy
    val bgBottom = if (isNewYear) NewYearHeroMid else BrandNavySoft
    val cardSurf = if (isNewYear) NewYearCardSurface else BrandCardSurface
    val cardBrd = if (isNewYear) NewYearCardBorder else BrandCardBorder
    val primaryGlow = if (isNewYear) NewYearGoldPrimary else BrandOrangeGlow
    val secondaryGlow = if (isNewYear) NewYearCyanSecondary else BrandCyanGlow
    val ctaContainer = if (isNewYear) NewYearGoldPrimary else BrandOrange
    val ctaContent = if (isNewYear) NewYearOnGold else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgMid, bgBottom)
                )
            )
    ) {
        // Subtle ambient glow accents matching the active theme
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (isNewYear) 0.28f else 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.22f),
                    radius = size.minDimension * 0.65f
                ),
                center = Offset(size.width * 0.2f, size.height * 0.22f),
                radius = size.minDimension * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = if (isNewYear) 0.24f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.36f),
                    radius = size.minDimension * 0.6f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.36f),
                radius = size.minDimension * 0.6f
            )
            if (isNewYear) {
                val stars = listOf(
                    Offset(0.14f, 0.12f) to NewYearGoldPrimary,
                    Offset(0.82f, 0.10f) to NewYearCyanSecondary,
                    Offset(0.32f, 0.08f) to Color.White,
                    Offset(0.90f, 0.24f) to NewYearGoldPrimary,
                    Offset(0.10f, 0.44f) to NewYearCyanSecondary,
                    Offset(0.75f, 0.56f) to NewYearCoralTertiary,
                    Offset(0.22f, 0.78f) to NewYearGoldPrimary,
                    Offset(0.86f, 0.82f) to NewYearCyanSecondary
                )
                stars.forEachIndexed { idx, (pos, col) ->
                    val center = Offset(size.width * pos.x, size.height * pos.y)
                    val radius = if (idx % 2 == 0) 4.dp.toPx() else 2.8.dp.toPx()
                    drawCircle(color = col.copy(alpha = 0.75f), radius = radius, center = center)
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .alpha(contentAlpha)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brand pill badge
                Surface(
                    shape = CircleShape,
                    color = if (isNewYear) NewYearGoldContainer.copy(alpha = 0.92f) else cardSurf.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (isNewYear) NewYearGoldPrimary.copy(alpha = 0.65f) else cardBrd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Code,
                            contentDescription = null,
                            tint = if (isNewYear) NewYearGoldPrimary else secondaryGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isNewYear) "✨ SPESIAL TAHUN BARU • ASISTEN EDITOR 1" else stringResource(R.string.welcome_badge),
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.0.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = BrandTextPrimary
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Framed Asisten Editor 1 Logo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(192.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(primaryGlow, secondaryGlow)
                            ),
                            shape = CircleShape
                        )
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(bgMid)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_foreground),
                        contentDescription = stringResource(R.string.welcome_logo_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = stringResource(R.string.welcome_title),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    color = BrandTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.titleMedium.copy(
                        lineHeight = 24.sp
                    ),
                    color = primaryGlow,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.welcome_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                Spacer(Modifier.height(26.dp))

                // Highlight pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WelcomeFeatureCard(
                        icon = Icons.Filled.School,
                        title = stringResource(R.string.welcome_feature_lessons),
                        subtitle = stringResource(R.string.welcome_feature_lessons_sub),
                        accent = secondaryGlow,
                        surfaceColor = cardSurf,
                        borderColor = cardBrd,
                        modifier = Modifier.weight(1f)
                    )
                    WelcomeFeatureCard(
                        icon = Icons.Filled.Visibility,
                        title = stringResource(R.string.welcome_feature_preview),
                        subtitle = stringResource(R.string.welcome_feature_preview_sub),
                        accent = primaryGlow,
                        surfaceColor = cardSurf,
                        borderColor = cardBrd,
                        modifier = Modifier.weight(1f)
                    )
                    WelcomeFeatureCard(
                        icon = Icons.Filled.Verified,
                        title = stringResource(R.string.welcome_feature_check),
                        subtitle = stringResource(R.string.welcome_feature_check_sub),
                        accent = secondaryGlow,
                        surfaceColor = cardSurf,
                        borderColor = cardBrd,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(32.dp))

                // Primary CTA: Mulai
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ctaContainer,
                        contentColor = ctaContent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("welcome_start_button")
                ) {
                    Text(
                        text = stringResource(R.string.welcome_start_button),
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Secondary action: Replay intro video
                TextButton(
                    onClick = onReplayIntro,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = BrandTextSecondary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("welcome_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.welcome_replay_intro),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    surfaceColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = BrandTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = BrandTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
