package com.learnspark.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary             = SparkColors.Green,
    onPrimary           = SparkColors.BgLight,
    primaryContainer    = SparkColors.GreenSoft,
    onPrimaryContainer  = SparkColors.TextLight,
    secondary           = SparkColors.Blue,
    onSecondary         = SparkColors.BgLight,
    tertiary            = SparkColors.Gold,
    onTertiary          = SparkColors.TextLight,
    error               = SparkColors.Red,
    onError             = SparkColors.BgLight,
    background          = SparkColors.BgLight,
    onBackground        = SparkColors.TextLight,
    surface             = SparkColors.CardLight,
    onSurface           = SparkColors.TextLight,
    surfaceVariant      = SparkColors.Outline,
    onSurfaceVariant    = SparkColors.Muted,
    outline             = SparkColors.Outline,
)

private val DarkScheme = darkColorScheme(
    primary             = SparkColors.Green,
    onPrimary           = SparkColors.BgLight,
    primaryContainer    = SparkColors.GreenDark,
    onPrimaryContainer  = SparkColors.TextDark,
    secondary           = SparkColors.Blue,
    onSecondary         = SparkColors.BgLight,
    tertiary            = SparkColors.Gold,
    onTertiary          = SparkColors.TextLight,
    error               = SparkColors.Red,
    onError             = SparkColors.BgLight,
    background          = SparkColors.BgDark,
    onBackground        = SparkColors.TextDark,
    surface             = SparkColors.CardDark,
    onSurface           = SparkColors.TextDark,
    surfaceVariant      = SparkColors.OutlineDark,
    onSurfaceVariant    = SparkColors.Muted,
    outline             = SparkColors.OutlineDark,
)

@Composable
fun LearnSparkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography  = SparkTypography,
        content     = content
    )
}
