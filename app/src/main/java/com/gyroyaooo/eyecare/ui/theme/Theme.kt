package com.gyroyaooo.eyecare.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Emerald,
    onPrimary = CardWhite,
    primaryContainer = EmeraldLight.copy(alpha = 0.2f),
    onPrimaryContainer = EmeraldDark,
    secondary = Teal,
    onSecondary = CardWhite,
    secondaryContainer = TealLight.copy(alpha = 0.2f),
    onSecondaryContainer = TealDark,
    tertiary = WarningAmber,
    onTertiary = CardWhite,
    background = SurfaceGray,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BorderLight,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    error = DangerCoral,
    onError = CardWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = DarkSurface,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldLight,
    secondary = TealLight,
    onSecondary = DarkSurface,
    secondaryContainer = TealDark,
    onSecondaryContainer = TealLight,
    tertiary = WarningAmber,
    onTertiary = DarkSurface,
    background = DarkSurface,
    onBackground = CardWhite,
    surface = DarkCard,
    onSurface = CardWhite,
    surfaceVariant = BorderWhiteTrans,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    error = DangerCoral,
    onError = DarkSurface
)

@Composable
fun EyeCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
