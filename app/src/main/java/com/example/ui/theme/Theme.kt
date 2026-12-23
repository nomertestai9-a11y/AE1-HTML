package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

enum class AppThemeStyle(val wireValue: String, val label: String) {
    DEFAULT("default", "Normal"),
    NEW_YEAR("new_year", "Spesial Tahun Baru");

    companion object {
        val ACTIVE_DEFAULT: AppThemeStyle = NEW_YEAR

        fun fromRaw(raw: String?): AppThemeStyle {
            val normalized = raw?.trim()?.lowercase().orEmpty()
            if (normalized.isEmpty()) return ACTIVE_DEFAULT
            return entries.firstOrNull { it.wireValue == normalized } ?: ACTIVE_DEFAULT
        }
    }
}

val LocalAppThemeStyle = staticCompositionLocalOf { AppThemeStyle.ACTIVE_DEFAULT }

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF3E1000),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = OnCoralContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = Color(0xFF003731),
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = Color(0xFF3F2000),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = StudioBackgroundDark,
    onBackground = StudioOnSurfaceDark,
    surface = StudioSurfaceDark,
    onSurface = StudioOnSurfaceDark,
    surfaceVariant = StudioSurfaceVariantDark,
    onSurfaceVariant = StudioOnSurfaceMutedDark,
    outline = StudioOutlineDark,
    outlineVariant = StudioOutlineDark.copy(alpha = 0.6f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val NewYearDarkColorScheme = darkColorScheme(
    primary = NewYearGoldPrimary,
    onPrimary = NewYearOnGold,
    primaryContainer = NewYearGoldContainer,
    onPrimaryContainer = NewYearOnGoldContainer,
    secondary = NewYearCyanSecondary,
    onSecondary = NewYearOnCyan,
    secondaryContainer = NewYearCyanContainer,
    onSecondaryContainer = NewYearOnCyanContainer,
    tertiary = NewYearCoralTertiary,
    onTertiary = NewYearOnCoral,
    tertiaryContainer = NewYearCoralContainer,
    onTertiaryContainer = NewYearOnCoralContainer,
    background = NewYearBackgroundDark,
    onBackground = NewYearOnSurfaceDark,
    surface = NewYearSurfaceDark,
    onSurface = NewYearOnSurfaceDark,
    surfaceVariant = NewYearSurfaceVariantDark,
    onSurfaceVariant = NewYearOnSurfaceMutedDark,
    outline = NewYearOutlineDark,
    outlineVariant = NewYearOutlineDark.copy(alpha = 0.65f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Suppress("unused")
private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = OnCoralContainerLight,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = OnTealContainerLight,
    tertiary = AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    background = StudioBackgroundLight,
    onBackground = StudioOnSurfaceLight,
    surface = StudioSurfaceLight,
    onSurface = StudioOnSurfaceLight,
    surfaceVariant = StudioSurfaceVariantLight,
    onSurfaceVariant = StudioOnSurfaceMutedLight,
    outline = StudioOutlineLight,
    outlineVariant = StudioOutlineLight.copy(alpha = 0.7f),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun KodingHtmlTheme(
    darkTheme: Boolean = true,
    themeStyle: AppThemeStyle = AppThemeStyle.ACTIVE_DEFAULT,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        !darkTheme -> LightColorScheme
        themeStyle == AppThemeStyle.NEW_YEAR -> NewYearDarkColorScheme
        else -> DarkColorScheme
    }
    val currentDensity = LocalDensity.current
    val lockedDensity = Density(density = currentDensity.density, fontScale = 1.0f)

    CompositionLocalProvider(
        LocalDensity provides lockedDensity,
        LocalAppThemeStyle provides themeStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}

