package com.machikoro.translator.ui.theme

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

// Machi Koro card type colors
val BlueCard = Color(0xFF4A90D9)
val GreenCard = Color(0xFF5CB85C)
val RedCard = Color(0xFFD9534F)
val PurpleCard = Color(0xFF9B59B6)
val LandmarkGold = Color(0xFFF0AD4E)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6C9BD2),
    secondary = Color(0xFF7BC67B),
    tertiary = Color(0xFFD4A76A)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4A90D9),
    secondary = Color(0xFF5CB85C),
    tertiary = Color(0xFFF0AD4E)
)

@Composable
fun MachiKoroTranslatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
        content = content
    )
}
