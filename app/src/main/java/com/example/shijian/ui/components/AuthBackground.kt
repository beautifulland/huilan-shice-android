package com.example.shijian.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.shijian.R
import com.example.shijian.ui.theme.LocalInk

@Composable
fun AuthBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val ink = LocalInk.current
    val dark = (ink.paper.red * 0.299f + ink.paper.green * 0.587f + ink.paper.blue * 0.114f) < 0.5f

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.auth_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            if (dark) {
                // 深色的时候画太亮,压暗一点
                drawRect(color = ink.paper.copy(alpha = 0.84f))
            } else {
                val veil = Color(0xFFF3EEE2)
                drawRect(
                    brush = Brush.verticalGradient(
                        0.00f to veil.copy(alpha = 0.22f),
                        0.28f to veil.copy(alpha = 0.42f),
                        0.52f to veil.copy(alpha = 0.74f),
                        0.86f to veil.copy(alpha = 0.66f),
                        1.00f to veil.copy(alpha = 0.58f)
                    )
                )
            }
        }

        content()
    }
}
