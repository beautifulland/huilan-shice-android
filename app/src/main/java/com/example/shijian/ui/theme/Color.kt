package com.example.shijian.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class InkColors(
    val paper: Color,
    val paperCard: Color,
    val ink: Color,
    val inkLight: Color,
    val line: Color,
    val cinnabar: Color,
    val bamboo: Color
)

val InkLight = InkColors(
    paper = Color(0xFFF4EFE3),
    paperCard = Color(0xFFFBF7EC),
    ink = Color(0xFF24211D),
    inkLight = Color(0xFF6F6A61),
    line = Color(0xFFD6CCB8),
    cinnabar = Color(0xFFA33B2F),
    bamboo = Color(0xFF5B6E5D)
)

val InkDark = InkColors(
    paper = Color(0xFF15171A),
    paperCard = Color(0xFF1E2124),
    ink = Color(0xFFE8E2D4),
    inkLight = Color(0xFF9C968A),
    line = Color(0xFF34383C),
    cinnabar = Color(0xFFC05B4C),
    bamboo = Color(0xFF7D907D)
)

val LocalInk = staticCompositionLocalOf { InkLight }
