package com.jaylizapp.hexrootfuzz.ui.theme

import android.app.Activity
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
    primary = HexAccent,
    secondary = HexPanel,
    tertiary = HexAccentLow,
    background = HexBg,
    surface = HexPanel,
    onPrimary = Color.White,
    onSecondary = HexText,
    onTertiary = Color.White,
    onBackground = HexText,
    onSurface = HexText,
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    secondary = Color.White,
    tertiary = LightAccentLow,
    background = LightBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
)

@Composable
fun HexRootFuzzTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
