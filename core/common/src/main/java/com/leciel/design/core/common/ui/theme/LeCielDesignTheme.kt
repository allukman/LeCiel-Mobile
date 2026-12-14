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
    primary = androidx.compose.ui.graphics.Color(0xFFD4BEA7),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF2B2118),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF4D3E32),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFF3E7DC),
    secondary = androidx.compose.ui.graphics.Color(0xFFC8B9AA),
    background = androidx.compose.ui.graphics.Color(0xFF171513),
    onBackground = androidx.compose.ui.graphics.Color(0xFFF4F1EC),
    surface = androidx.compose.ui.graphics.Color(0xFF211E1B),
    onSurface = androidx.compose.ui.graphics.Color(0xFFF4F1EC),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF2F2B27),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFC9C1B8),
    outline = androidx.compose.ui.graphics.Color(0xFF8E857B),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF3E3832)
)

private val LightColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF9B8370),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF6E6259),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFEBE3DA),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF2B231D),
    background = androidx.compose.ui.graphics.Color(0xFFF6F4F0),
    onBackground = androidx.compose.ui.graphics.Color(0xFF1F1D1B),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurface = androidx.compose.ui.graphics.Color(0xFF1F1D1B),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFECE8E2),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF756E68),
    outline = androidx.compose.ui.graphics.Color(0xFFB5ACA3),
    outlineVariant = androidx.compose.ui.graphics.Color(0xFFE3DDD6)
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
