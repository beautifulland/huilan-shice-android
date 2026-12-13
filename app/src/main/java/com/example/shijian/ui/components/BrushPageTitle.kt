package com.example.shijian.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.ui.theme.LocalInk

@Composable
fun BrushPageTitle(
    text: String,
    useBrush: Boolean,
    fontSize: TextUnit = 30.sp,
    letterSpacing: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ink = LocalInk.current
    if (!useBrush) {
        Text(
            text = text,
            color = ink.ink,
            fontSize = (fontSize.value * 0.87f).sp,
            letterSpacing = 4.sp,
            modifier = modifier
        )
        return
    }

    Row(modifier = modifier) {
        text.forEach { ch ->
            Text(
                text = ch.toString(),
                color = ink.ink,
                fontSize = fontSize,
                fontFamily = BrushFont,
                modifier = Modifier
                    .alignByBaseline()
                    .padding(end = if (letterSpacing) 2.dp else 0.dp)
            )
        }
    }
}

@Composable
fun BrushCharText(
    text: String,
    useBrush: Boolean,
    fontSize: TextUnit,
    color: Color
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontFamily = if (useBrush) BrushFont else FontFamily.Default
    )
}
