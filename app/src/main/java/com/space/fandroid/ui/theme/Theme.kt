package com.space.fandroid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.space.fandroid.data.preferences.ReaderTheme

private val VnoiLightColorScheme = lightColorScheme(
    primary = InkIndigoLight,
    onPrimary = OnInkIndigoLight,
    primaryContainer = InkIndigoContainerLight,
    onPrimaryContainer = OnInkIndigoContainerLight,
    secondary = EmeraldMasteryLight,
    onSecondary = OnEmeraldMasteryLight,
    secondaryContainer = EmeraldMasteryContainerLight,
    onSecondaryContainer = OnEmeraldMasteryContainerLight,
    tertiary = AmberGoldLight,
    onTertiary = OnAmberGoldLight,
    tertiaryContainer = AmberGoldContainerLight,
    onTertiaryContainer = OnAmberGoldContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val VnoiDarkColorScheme = darkColorScheme(
    primary = InkIndigoDark,
    onPrimary = OnInkIndigoDark,
    primaryContainer = InkIndigoContainerDark,
    onPrimaryContainer = OnInkIndigoContainerDark,
    secondary = EmeraldMasteryDark,
    onSecondary = OnEmeraldMasteryDark,
    secondaryContainer = EmeraldMasteryContainerDark,
    onSecondaryContainer = OnEmeraldMasteryContainerDark,
    tertiary = AmberGoldDark,
    onTertiary = OnAmberGoldDark,
    tertiaryContainer = AmberGoldContainerDark,
    onTertiaryContainer = OnAmberGoldContainerDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

private val VnoiAmoledColorScheme = VnoiDarkColorScheme.copy(
    background = AmoledBackground,
    surface = AmoledSurface,
    surfaceVariant = AmoledSurfaceVariant,
    surfaceContainerLowest = AmoledSurfaceContainerLowest,
    surfaceContainerLow = AmoledSurfaceContainerLow,
    surfaceContainer = AmoledSurfaceContainer,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    surfaceContainerHighest = AmoledSurfaceContainerHighest,
    outlineVariant = AmoledOutlineVariant,
)

private val VnoiSepiaColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = SepiaOnPrimary,
    primaryContainer = SepiaPrimaryContainer,
    onPrimaryContainer = SepiaOnPrimaryContainer,
    secondary = SepiaSecondary,
    onSecondary = SepiaOnSecondary,
    secondaryContainer = SepiaSecondaryContainer,
    onSecondaryContainer = SepiaOnSecondaryContainer,
    tertiary = SepiaTertiary,
    onTertiary = SepiaOnTertiary,
    tertiaryContainer = SepiaTertiaryContainer,
    onTertiaryContainer = SepiaOnTertiaryContainer,
    background = SepiaBackground,
    onBackground = SepiaOnBackground,
    surface = SepiaSurface,
    onSurface = SepiaOnSurface,
    surfaceVariant = SepiaSurfaceVariant,
    onSurfaceVariant = SepiaOnSurfaceVariant,
    surfaceContainerLowest = SepiaSurfaceContainerLowest,
    surfaceContainerLow = SepiaSurfaceContainerLow,
    surfaceContainer = SepiaSurfaceContainer,
    surfaceContainerHigh = SepiaSurfaceContainerHigh,
    surfaceContainerHighest = SepiaSurfaceContainerHighest,
    outline = SepiaOutline,
    outlineVariant = SepiaOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

/**
 * Returns true when the resolved theme uses a light surface so status & navigation bar icons
 * should use dark ink.
 */
fun isLightAppearance(readerTheme: ReaderTheme, isSystemDark: Boolean): Boolean =
    when (readerTheme) {
        ReaderTheme.SYSTEM -> !isSystemDark
        ReaderTheme.LIGHT, ReaderTheme.SEPIA -> true
        ReaderTheme.DARK, ReaderTheme.AMOLED -> false
    }

@Composable
fun VnoiStudyTheme(
    readerTheme: ReaderTheme = ReaderTheme.SYSTEM,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val supportsDynamic = useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current

    val colorScheme: ColorScheme = when (readerTheme) {
        ReaderTheme.SYSTEM -> {
            when {
                supportsDynamic && isSystemDark -> dynamicDarkColorScheme(context)
                supportsDynamic && !isSystemDark -> dynamicLightColorScheme(context)
                isSystemDark -> VnoiDarkColorScheme
                else -> VnoiLightColorScheme
            }
        }
        ReaderTheme.LIGHT -> {
            if (supportsDynamic) dynamicLightColorScheme(context) else VnoiLightColorScheme
        }
        ReaderTheme.SEPIA -> VnoiSepiaColorScheme
        ReaderTheme.DARK -> {
            if (supportsDynamic) dynamicDarkColorScheme(context) else VnoiDarkColorScheme
        }
        ReaderTheme.AMOLED -> {
            if (supportsDynamic) {
                dynamicDarkColorScheme(context).copy(
                    background = AmoledBackground,
                    surface = AmoledSurface,
                    surfaceVariant = AmoledSurfaceVariant,
                    surfaceContainerLowest = AmoledSurfaceContainerLowest,
                    surfaceContainerLow = AmoledSurfaceContainerLow,
                    surfaceContainer = AmoledSurfaceContainer,
                    surfaceContainerHigh = AmoledSurfaceContainerHigh,
                    surfaceContainerHighest = AmoledSurfaceContainerHighest,
                    outlineVariant = AmoledOutlineVariant,
                )
            } else {
                VnoiAmoledColorScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
