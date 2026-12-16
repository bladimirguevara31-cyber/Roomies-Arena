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
    primary = CobaltBlue,
    onPrimary = PureWhite,
    primaryContainer = ArenaSurfaceHighest,
    onPrimaryContainer = CobaltAccent,
    secondary = CobaltAccent,
    onSecondary = PureWhite,
    secondaryContainer = ArenaSurfaceElevated,
    onSecondaryContainer = PureWhite,
    tertiary = PureRed,
    onTertiary = PureWhite,
    error = PureRed,
    onError = PureWhite,
    errorContainer = Color(0xFF3A080C),
    onErrorContainer = PureRed,
    background = PureBlack,
    onBackground = PureWhite,
    surface = ArenaSurface,
    onSurface = PureWhite,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaSurfaceElevated,
    surfaceContainerHigh = ArenaSurfaceHighest,
    outline = ArenaBorder,
    outlineVariant = Color(0xFF1A202E)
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
