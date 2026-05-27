package com.weappsinc.scanfood.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = FoodScannerTokens.PrimaryBlue,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = FoodScannerTokens.ScreenBackground,
    surface = FoodScannerTokens.CardBackground,
    onBackground = FoodScannerTokens.TitleText,
    onSurface = FoodScannerTokens.TitleText,
)

@Composable
fun Scan_foodTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}