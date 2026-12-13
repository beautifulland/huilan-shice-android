package com.example.shijian.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.shijian.ui.theme.LocalInk

// TODO 长一点的词竖排会超出屏幕,以后再说
@Composable
fun VerticalPoemText(
    lines: List<String>,
    fontSize: TextUnit,
    currentLine: Int
) {
    val ink = LocalInk.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 4.dp)
    ) {
        // 从右边开始摆,最后一句在最左边
        for (i in lines.size - 1 downTo 0) {
            val color = if (i == currentLine) ink.cinnabar else ink.ink
            Column(modifier = Modifier.padding(end = 16.dp)) {
                for (ch in lines[i]) {
                    Text(
                        text = ch.toString(),
                        color = color,
                        fontSize = fontSize,
                        lineHeight = fontSize * 1.25f,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
