package com.example.showyourskill.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(

    primary      = BrandBlue,      // ou BrandBlue.copy(alpha = 0.95f) si tu veux adoucir
    onPrimary    = BrandOnBlue,
    secondary    = BrandOrange,
    onSecondary  = Color.Black,    // si l’orange est très clair
    tertiary     = BrandOrange,
    onTertiary   = Color.Black,
    background   = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface      = SurfaceDark,
    onSurface    = OnSurfaceDark

)

private val LightColorScheme = lightColorScheme(

    primary      = BrandBlue,
    onPrimary    = BrandOnBlue,
    secondary    = BrandOrange,
    onSecondary  = Color.White,
    tertiary     = BrandOrange,
    onTertiary   = Color.White,
    background   = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface      = SurfaceLight,
    onSurface    = OnSurfaceLight


)

@Composable
fun ShowYourSkillTheme(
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}