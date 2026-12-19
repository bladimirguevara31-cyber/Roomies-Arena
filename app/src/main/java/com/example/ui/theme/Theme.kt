package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ArenaDarkColorScheme = darkColorScheme(
    primary = RoyalBlueBright,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = RoyalBlueLight,
    secondary = RoyalBlue,
    onSecondary = PureWhite,
    secondaryContainer = ArenaSurfaceElevated,
    onSecondaryContainer = PureWhite,
    tertiary = AlertRedBright,
    onTertiary = PureWhite,
    error = AlertRed,
    onError = PureWhite,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = AlertRedBright,
    background = PureBlack,
    onBackground = TextPrimary,
    surface = ArenaSurface,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaSurfaceElevated,
    surfaceContainerHigh = ArenaSurfaceHighest,
    outline = ArenaBorder,
    outlineVariant = Color(0xFF1E2533)
)

val ArenaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RoomiesArenaTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(it, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = ArenaTypography,
        shapes = ArenaShapes,
        content = content
    )
}
