package com.example.shijian.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.ui.theme.LocalInk
import com.example.shijian.R

private val logoFont = BrushFont

// 这四个字的位置和大小是对着效果图一点点挪出来的
// 毛笔字看着小,其实字比字号小一圈
private val charLayout = listOf(
    CharSlot("汇", size = 73.sp, x = 42.dp, y = 16.dp),
    CharSlot("澜", size = 67.sp, x = 73.dp, y = 76.dp),
    CharSlot("诗", size = 60.sp, x = 44.dp, y = 129.dp),
    CharSlot("册", size = 56.sp, x = 75.dp, y = 176.dp)
)

private data class CharSlot(
    val text: String,
    val size: TextUnit,
    val x: Dp,
    val y: Dp
)

@Composable
fun AuthLogo(modifier: Modifier = Modifier) {
    val ink = LocalInk.current
    Box(
        modifier = modifier
            .offset(x = 22.dp, y = (-79).dp)
            .width(228.dp)
            .height(150.dp)
    ) {
        for (slot in charLayout) {
            Text(
                text = slot.text,
                color = ink.ink,
                fontSize = slot.size,
                fontFamily = logoFont,
                lineHeight = slot.size,
                modifier = Modifier.offset(x = slot.x, y = slot.y)
            )
        }

        Image(
            painter = painterResource(id = R.drawable.seal_logo),
            contentDescription = stringResource(R.string.login_seal_desc),
            modifier = Modifier
                .offset(x = 136.dp, y = 174.dp)
                .size(42.dp)
        )
    }
}
