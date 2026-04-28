package com.example.glareshield.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BrightYellow,
    onPrimary = PureBlack,
    secondary = BrightYellow,
    onSecondary = PureBlack,
    tertiary = SuccessGreen,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DarkGray,
    onSurface = PureWhite,
    surfaceVariant = PureBlack,
    onSurfaceVariant = SoftGray,
    error = ErrorRed,
    outline = SoftGray
)

private val LightColorScheme = lightColorScheme(
    primary = PureBlack, // Use Black for contrast against white
    onPrimary = PureWhite,
    secondary = BrightYellow,
    onSecondary = PureBlack,
    tertiary = SuccessGreen,
    background = PureWhite, // Pure Bright White for all parts
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = OffWhite,
    onSurfaceVariant = DarkGray,
    error = ErrorRed,
    outline = DarkGray
)

@Composable
fun GlareShieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
