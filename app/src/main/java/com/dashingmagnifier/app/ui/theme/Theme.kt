package com.dashingmagnifier.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Teal80,
    onPrimary = Teal20,
    primaryContainer = Teal30,
    onPrimaryContainer = TealLight,
    secondary = TealGrey80,
    onSecondary = TealGrey20,
    secondaryContainer = TealGrey30,
    surface = Neutral10,
    onSurface = Neutral90,
    onSurfaceVariant = NeutralVariant80,
    outline = NeutralVariant80,
    outlineVariant = NeutralVariant30,
    error = Error80,
    onError = Error20,
)

private val LightColorScheme = lightColorScheme(
    primary = Teal30,
    onPrimary = Neutral90,
    primaryContainer = TealLight,
    onPrimaryContainer = Teal20,
    secondary = TealGrey30,
    onSecondary = Neutral90,
    secondaryContainer = TealGrey80,
    surface = Neutral90,
    onSurface = Neutral10,
    onSurfaceVariant = NeutralVariant30,
    outline = NeutralVariant30,
    outlineVariant = NeutralVariant80,
    error = Error20,
    onError = Error80,
)

@Composable
fun DashingMagnifierTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
