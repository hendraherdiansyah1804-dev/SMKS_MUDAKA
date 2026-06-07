package com.example.ui.theme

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
    primary = SchoolOrange,
    secondary = SchoolBlue,
    tertiary = SchoolAmber,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    primaryContainer = SchoolOrange,
    onPrimaryContainer = DarkOnBackground,
    secondaryContainer = SchoolBlue,
    onSecondaryContainer = DarkOnBackground
)

private val LightColorScheme = lightColorScheme(
    primary = SchoolOrange,
    secondary = SchoolBlue,
    tertiary = SchoolAmber,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface,
    primaryContainer = SchoolOrange,
    onPrimaryContainer = LightSurface,
    secondaryContainer = SchoolBlue,
    onSecondaryContainer = LightSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
