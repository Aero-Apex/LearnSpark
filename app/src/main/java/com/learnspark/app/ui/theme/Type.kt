package com.learnspark.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Friendly, chunky, rounded-feel sans (system default; swap in Nunito at runtime via res/font if desired).
private val Friendly = FontFamily.SansSerif

val SparkTypography = Typography(
    displayLarge   = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp),
    displayMedium  = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp),
    headlineLarge  = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp),
    headlineMedium = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Bold,      fontSize = 24.sp),
    titleLarge     = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Bold,      fontSize = 20.sp),
    titleMedium    = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Bold,      fontSize = 17.sp),
    bodyLarge      = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Medium,    fontSize = 17.sp),
    bodyMedium     = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Normal,    fontSize = 15.sp),
    labelLarge     = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
    labelMedium    = TextStyle(fontFamily = Friendly, fontWeight = FontWeight.Bold,      fontSize = 13.sp),
)
