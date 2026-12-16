package com.example.shijian.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.shijian.R
import com.example.shijian.ui.theme.LocalInk
import kotlinx.coroutines.delay

val poemBackgrounds = listOf(
    R.drawable.poem_bg_1,
    R.drawable.poem_bg_2,
    R.drawable.poem_bg_3,
    R.drawable.poem_bg_4,
    R.drawable.poem_bg_5
)

// 背景图每 4 秒换一张,用 Crossfade 慢慢淡过去
@Composable
fun InkCarouselBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ink = LocalInk.current
    var index by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            index = (index + 1) % poemBackgrounds.size
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(targetState = index, animationSpec = tween(1500), label = "bg") { i ->
            Image(
                painter = painterResource(id = poemBackgrounds[i]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 盖一层纸色,不然字压在画上看不清
        Box(modifier = Modifier.fillMaxSize().background(ink.paper.copy(alpha = 0.68f)))

        content()
    }
}
