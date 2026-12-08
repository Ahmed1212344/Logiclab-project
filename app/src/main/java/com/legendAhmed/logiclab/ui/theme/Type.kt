package com.legendAhmed.logiclab.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val UiFont = FontFamily.SansSerif
val TechMonoFont = FontFamily.Monospace

private fun adjustWeight(base: FontWeight, offset: Int): FontWeight {
    if (offset <= 0) return base
    return FontWeight((base.weight + offset).coerceIn(100, 900))
}

fun buildAppTypography(fontWeightOffset: Int = 0): Typography = Typography(
    displayLarge = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 32.sp, lineHeight = 40.sp),
    displayMedium = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 28.sp, lineHeight = 36.sp),
    displaySmall = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 24.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 22.sp, lineHeight = 28.sp),
    headlineMedium = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 20.sp, lineHeight = 26.sp),
    headlineSmall = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.SemiBold, fontWeightOffset), fontSize = 18.sp, lineHeight = 24.sp),
    titleLarge = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.SemiBold, fontWeightOffset), fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset), fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset), fontSize = 13.5.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Normal, fontWeightOffset), fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Bold, fontWeightOffset), fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.SemiBold, fontWeightOffset), fontSize = 11.5.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = UiFont, fontWeight = adjustWeight(FontWeight.Medium, fontWeightOffset), fontSize = 10.5.sp, lineHeight = 14.sp)
)

val Typography = buildAppTypography(0)