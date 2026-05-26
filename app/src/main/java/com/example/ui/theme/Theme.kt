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
    primary = FoodPrimary,
    secondary = FoodSecondary,
    tertiary = FoodTertiary,
    background = FoodDarkBackground,
    surface = FoodDarkSurface,
    onBackground = FoodDarkOnSurface,
    onSurface = FoodDarkOnSurface,
    primaryContainer = FoodPrimary,
    onPrimaryContainer = FoodDarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = FoodPrimary,
    secondary = FoodSecondary,
    tertiary = FoodTertiary,
    background = FoodLightBackground,
    surface = FoodLightSurface,
    onBackground = FoodLightOnSurface,
    onSurface = FoodLightOnSurface,
    primaryContainer = FoodPrimary,
    onPrimaryContainer = FoodLightSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce our beautiful food-brand styling!
    content: @Composable () -> Unit,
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
