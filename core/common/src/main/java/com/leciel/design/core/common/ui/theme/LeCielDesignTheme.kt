package com.leciel.design.core.common.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFE0C895),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF302713),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF554322),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFF1E2C4),
    secondary = androidx.compose.ui.graphics.Color(0xFFD4C5AD),
    background = androidx.compose.ui.graphics.Color(0xFF191815),
    onBackground = androidx.compose.ui.graphics.Color(0xFFF3EEE5),
    surface = androidx.compose.ui.graphics.Color(0xFF211F1B),
    onSurface = androidx.compose.ui.graphics.Color(0xFFF3EEE5),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF36332D),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFD2C9BA),
    outline = androidx.compose.ui.graphics.Color(0xFF9C9384)
)

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF715723),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF655B49),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFF1E2C4),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF2B210D),
    background = androidx.compose.ui.graphics.Color(0xFFFCF9F3),
    onBackground = androidx.compose.ui.graphics.Color(0xFF292722),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFCF7),
    onSurface = androidx.compose.ui.graphics.Color(0xFF292722),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFF0EADF),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF655F54),
    outline = androidx.compose.ui.graphics.Color(0xFF81786A)
)

object AppTheme {
    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = LocalTypography.current
}

@Composable
fun LeCielDesignTheme(
    typography: Typography = AppTheme.typography,
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalTypography provides typography)  {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = leCielMaterialTypography(typography),
            shapes = LeCielShapes,
            content = content
        )
    }
}
