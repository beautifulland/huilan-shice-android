package com.example.shijian.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.shijian.R
import com.example.shijian.ui.theme.LocalInk
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

val poemBackgrounds = listOf(
    R.drawable.poem_bg_1,
    R.drawable.poem_bg_2,
    R.drawable.poem_bg_3,
    R.drawable.poem_bg_4,
    R.drawable.poem_bg_5
)

@Composable
fun InkCarouselBackdrop(
    modifier: Modifier = Modifier,
    images: List<Int> = poemBackgrounds,
    intervalMillis: Long = 3000L,
    fadeMillis: Int = 1600,
    content: @Composable () -> Unit
) {
    val ink = LocalInk.current
    val dark = (ink.paper.red * 0.299f + ink.paper.green * 0.587f + ink.paper.blue * 0.114f) < 0.5f

    var current by remember { mutableStateOf(0) }
    var previous by remember { mutableStateOf(-1) }
    // 0 到 1,表示这次换图换到哪了
    val fade = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(intervalMillis)
            previous = current
            current = (current + 1) % images.size
            fade.snapTo(0f)
            fade.animateTo(1f, animationSpec = tween(durationMillis = fadeMillis, easing = LinearEasing))
            previous = -1
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 上一张慢慢淡出去
        if (previous >= 0) {
            BackgroundPhoto(
                imageId = images[previous],
                alpha = { 1f - fade.value },
                zoom = { 1f }
            )
        }
        BackgroundPhoto(
            imageId = images[current],
            alpha = { if (previous >= 0) fade.value else 1f },
            zoom = { if (previous >= 0) 1.06f - 0.06f * fade.value else 1f }
        )

        // 上面盖的纸色蒙版,还有换图时散开的墨
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 浅色用偏深的纸色,画才看得清,字也不会糊
            val scrim = if (dark) ink.paper else Color(0xFFE6DAC1)
            drawRect(color = scrim.copy(alpha = if (dark) 0.86f else 0.56f))

            if (previous >= 0) {
                val progress = fade.value
                // 中间浓、两头淡,像墨化开
                val strength = sin(progress * PI).toFloat()
                inkBloom(
                    center = Offset(size.width * 0.22f, size.height * 0.16f),
                    radius = size.minDimension * (0.55f + 0.75f * progress),
                    color = ink.ink.copy(alpha = 0.10f * strength)
                )
                inkBloom(
                    center = Offset(size.width * 0.82f, size.height * 0.46f),
                    radius = size.minDimension * (0.50f + 0.60f * progress),
                    color = ink.bamboo.copy(alpha = 0.09f * strength)
                )
                inkBloom(
                    center = Offset(size.width * 0.40f, size.height * 0.86f),
                    radius = size.minDimension * (0.60f + 0.70f * progress),
                    color = ink.ink.copy(alpha = 0.07f * strength)
                )
            }
        }

        content()
    }
}

@Composable
private fun BackgroundPhoto(
    imageId: Int,
    alpha: () -> Float,
    zoom: () -> Float
) {
    Image(
        painter = painterResource(id = imageId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            // 稍微糊一点,背景就不抢正文了
            .blur(2.dp)
            // 换图的时候别卡
            .graphicsLayer {
                this.alpha = alpha()
                val scale = zoom()
                scaleX = scale
                scaleY = scale
            }
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.inkBloom(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}
