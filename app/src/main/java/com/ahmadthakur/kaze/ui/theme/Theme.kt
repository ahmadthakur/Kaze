package com.ahmadthakur.kaze.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Windy,
    onPrimary = Color(0xFF162021),
    primaryContainer = Color(0xFF334445),
    onPrimaryContainer = Windy,
    secondary = SalmonSmoke,
    onSecondary = Color(0xFF261918),
    secondaryContainer = Color(0xFF4A3837),
    onSecondaryContainer = SalmonSmoke,
    tertiary = TamedBeauty,
    onTertiary = Color(0xFF231923),
    tertiaryContainer = Color(0xFF473646),
    onTertiaryContainer = TamedBeauty,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SoftKind
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3F5859), // Deep readable teal matching Windy
    onPrimary = Color.White,
    primaryContainer = Windy,
    onPrimaryContainer = Color(0xFF162324),
    secondary = Color(0xFF6B4C4B), // Deep cozy salmon matching SalmonSmoke
    onSecondary = Color.White,
    secondaryContainer = SalmonSmoke,
    onSecondaryContainer = Color(0xFF281A19),
    tertiary = Color(0xFF6A4D68), // Deep cozy mauve matching TamedBeauty
    onTertiary = Color.White,
    tertiaryContainer = TamedBeauty,
    onTertiaryContainer = Color(0xFF261725),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant
)

@Composable
fun KazeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default dynamicColor to false so our cozy theme colors take effect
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