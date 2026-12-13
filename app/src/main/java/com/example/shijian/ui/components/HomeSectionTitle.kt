package com.example.shijian.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.ui.theme.LocalInk
import com.example.shijian.R

@Composable
fun HomeSectionTitle(useBrush: Boolean, modifier: Modifier = Modifier) {
    val ink = LocalInk.current
    if (!useBrush) {
        Text(
            text = stringResource(R.string.home_daily_title),
            color = ink.ink,
            fontSize = 15.sp,
            letterSpacing = 6.sp,
            modifier = modifier
        )
        return
    }

    val chars = listOf("每", "日", "精", "选")
    // 让「日」比别的字低一点,别四个一样齐
    val shifts = listOf(0.dp, 3.5.dp, 0.dp, 0.dp)

    Row(modifier = modifier) {
        chars.forEachIndexed { index, ch ->
            Text(
                text = ch,
                color = ink.ink,
                fontSize = 24.sp,
                fontFamily = BrushFont,
                modifier = Modifier
                    .alignByBaseline()
                    .offset(y = shifts[index])
                    .padding(end = 2.dp)
            )
        }
    }
}
