package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorContainerNavyLight = androidx.compose.ui.graphics.Color(0xFFD9E6F2)
private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFFFCA5A5)
private val ColorErrorContainerDark = androidx.compose.ui.graphics.Color(0xFF451A1A)

private val LifeLinkLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = ColorContainerNavyLight,
    onPrimaryContainer = NavyPrimary,
    secondary = TealAccent,
    onSecondary = PureWhite,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = TealDark,
    tertiary = TealDark,
    onTertiary = PureWhite,
    tertiaryContainer = TealSoft,
    onTertiaryContainer = NavyPrimary,
    background = SoftAlabaster,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = SlateMuted,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = ErrorRose,
    onError = PureWhite,
    errorContainer = ErrorRoseContainer,
    onErrorContainer = ErrorRose
)

private val LifeLinkDarkColorScheme = darkColorScheme(
    primary = TealLuminous,
    onPrimary = NavyDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealSoft,
    secondary = TealAccent,
    onSecondary = NavyDark,
    secondaryContainer = NavyMedium,
    onSecondaryContainer = IceTextDark,
    tertiary = TealLuminous,
    onTertiary = NavyDark,
    tertiaryContainer = NavySurfaceDark,
    onTertiaryContainer = IceTextDark,
    background = NavyCanvasDark,
    onBackground = IceTextDark,
    surface = NavyPrimary,
    onSurface = IceTextDark,
    surfaceVariant = NavySurfaceDark,
    onSurfaceVariant = MutedTextDark,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    error = ColorErrorDark,
    onError = NavyDark,
    errorContainer = ColorErrorContainerDark,
    onErrorContainer = IceTextDark
)

val LifeLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LifeLinkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LifeLinkDarkColorScheme else LifeLinkLightColorScheme
    val typography = buildLifeLinkTypography(scaleFactor = if (largeText) 1.12f else 1.0f)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = LifeLinkShapes,
        content = content
    )
}
