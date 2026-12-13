package com.example.shijian.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val serif = FontFamily.Serif

val InkTypography = Typography(
    displayLarge = TextStyle(fontFamily = serif, fontWeight = FontWeight.Normal, fontSize = 40.sp, lineHeight = 52.sp, letterSpacing = 4.sp),
    headlineMedium = TextStyle(fontFamily = serif, fontSize = 26.sp, lineHeight = 36.sp, letterSpacing = 2.sp),
    titleMedium = TextStyle(fontFamily = serif, fontSize = 19.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontFamily = serif, fontSize = 16.sp, lineHeight = 29.sp, letterSpacing = 0.6.sp),
    bodyMedium = TextStyle(fontFamily = serif, fontSize = 14.sp, lineHeight = 24.sp),
    labelSmall = TextStyle(fontFamily = serif, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 1.sp)
)

@Composable
fun ShiJianTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val ink = if (darkTheme) InkDark else InkLight

    // 只把用得到的几个颜色换成墨色
    val scheme = if (darkTheme) {
        darkColorScheme(
            background = ink.paper,
            surface = ink.paper,
            onBackground = ink.ink,
            onSurface = ink.ink,
            primary = ink.ink,
            secondary = ink.cinnabar
        )
    } else {
        lightColorScheme(
            background = ink.paper,
            surface = ink.paper,
            onBackground = ink.ink,
            onSurface = ink.ink,
            primary = ink.ink,
            secondary = ink.cinnabar
        )
    }

    CompositionLocalProvider(LocalInk provides ink) {
        MaterialTheme(
            colorScheme = scheme,
            typography = InkTypography,
            content = content
        )
    }
}
