package com.example.shijian.ui.screens

import android.content.Context
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.Settings
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.VerticalPoemText
import com.example.shijian.ui.dynastyText
import com.example.shijian.ui.styleText
import com.example.shijian.ui.theme.LocalInk
import com.example.shijian.util.TtsPlayer

@Composable
fun PoemDetailScreen(
    poem: Poem,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onAskAi: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val ink = LocalInk.current
    val context = LocalContext.current
    val lines = poem.content.split("\n")

    // 朗读就一个 player,页面关了要关掉它
    val player = remember { TtsPlayer(context) }
    var playing by remember { mutableStateOf(false) }
    var currentLine by remember { mutableStateOf(-1) }

    // 字号和横竖排会存到手机里
    val settings = remember { Settings(context) }
    var fontLevel by remember { mutableStateOf(settings.fontLevel()) }
    var vertical by remember { mutableStateOf(settings.isVertical()) }
    val bodySize = when (fontLevel) {
        0 -> 16.sp
        2 -> 22.sp
        else -> 19.sp
    }

    player.onLineStart = { index -> currentLine = index }
    player.onFinished = {
        playing = false
        currentLine = -1
    }
    // 念不了要说一声,不能点了没反应
    player.onError = { message ->
        playing = false
        currentLine = -1
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    DisposableEffect(Unit) {
        onDispose { player.shutdown() }
    }

    // 前面还有标题和正文,下面是注释这些
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp)
    ) {
        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.detail_back),
                color = ink.inkLight,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(
                    if (isFavorite) R.string.detail_favorited else R.string.detail_favorite
                ),
                color = ink.cinnabar,
                fontSize = 13.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.clickable { onToggleFavorite() }.padding(vertical = 10.dp)
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = poem.title,
            color = ink.ink,
            fontSize = 28.sp,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = dynastyText(poem.dynasty) + " · " + poem.author + " · " + styleText(poem.style),
            color = ink.inkLight,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(30.dp))

        // 竖排用 VerticalPoemText,横排就一句一行
        if (vertical) {
            VerticalPoemText(lines = lines, fontSize = bodySize, currentLine = currentLine)
        } else {
            for (i in lines.indices) {
                val color = if (i == currentLine) ink.cinnabar else ink.ink
                Text(
                    text = lines[i],
                    color = color,
                    fontSize = bodySize,
                    lineHeight = bodySize * 2f,
                    letterSpacing = 2.sp
                )
            }
        }

        // 字号加减、横竖排切换
        FontToolbar(
            fontLevel = fontLevel,
            onFontMinus = {
                if (fontLevel > 0) {
                    fontLevel = fontLevel - 1
                    settings.setFontLevel(fontLevel)
                }
            },
            onFontPlus = {
                if (fontLevel < 2) {
                    fontLevel = fontLevel + 1
                    settings.setFontLevel(fontLevel)
                }
            },
            vertical = vertical,
            onToggleVertical = {
                vertical = !vertical
                settings.setVertical(vertical)
            }
        )

        Spacer(Modifier.height(20.dp))
        // 朗读和问 AI
        ReadBar(
            playing = playing,
            currentLine = currentLine,
            onToggleRead = {
                if (playing) {
                    player.stop()
                    playing = false
                    currentLine = -1
                } else {
                    // 音量是 0 的话念了也听不见
                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    if (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
                        Toast.makeText(context, R.string.detail_volume_zero, Toast.LENGTH_LONG).show()
                    }
                    playing = true
                    player.speak(lines)
                }
            },
            onAskAi = onAskAi
        )

        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))
        Spacer(Modifier.height(6.dp))

        // 四段内容,哪段空着就不显示
        Section(
            mark = stringResource(R.string.detail_mark_note),
            title = stringResource(R.string.detail_note),
            text = poem.note
        )
        Section(
            mark = stringResource(R.string.detail_mark_translation),
            title = stringResource(R.string.detail_translation),
            text = poem.translation
        )
        Section(
            mark = stringResource(R.string.detail_mark_analysis),
            title = stringResource(R.string.detail_analysis),
            text = poem.analysis
        )
        Section(
            mark = stringResource(R.string.detail_mark_author),
            title = stringResource(R.string.detail_author),
            text = poem.authorIntro
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.detail_end),
            color = ink.inkLight.copy(alpha = 0.6f),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun Section(mark: String, title: String, text: String) {
    val ink = LocalInk.current
    if (text.isEmpty()) {
        return
    }

    Column(modifier = Modifier.padding(top = 22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(22.dp)
                    .background(ink.cinnabar),
                contentAlignment = Alignment.Center
            ) {
                Text(text = mark, color = ink.paperCard, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(text = title, color = ink.inkLight, fontSize = 12.sp, letterSpacing = 3.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = text,
            color = ink.ink,
            fontSize = 15.sp,
            lineHeight = 27.sp,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun FontToolbar(
    fontLevel: Int,
    onFontMinus: () -> Unit,
    onFontPlus: () -> Unit,
    vertical: Boolean,
    onToggleVertical: () -> Unit
) {
    val ink = LocalInk.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "A-",
            color = ink.inkLight,
            fontSize = 14.sp,
            modifier = Modifier.clickable { onFontMinus() }.padding(8.dp)
        )
        Text(
            text = "A+",
            color = ink.inkLight,
            fontSize = 14.sp,
            modifier = Modifier.clickable { onFontPlus() }.padding(8.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(if (vertical) R.string.detail_vertical else R.string.detail_horizontal),
            color = ink.bamboo,
            fontSize = 13.sp,
            modifier = Modifier.clickable { onToggleVertical() }.padding(8.dp)
        )
    }
}

@Composable
private fun ReadBar(
    playing: Boolean,
    currentLine: Int,
    onToggleRead: () -> Unit,
    onAskAi: () -> Unit
) {
    val ink = LocalInk.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(if (playing) R.string.detail_stop else R.string.detail_read),
            color = ink.cinnabar,
            fontSize = 14.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.clickable { onToggleRead() }.padding(vertical = 10.dp)
        )
        Spacer(Modifier.weight(1f))
        if (playing) {
            Text(
                text = stringResource(R.string.detail_reading_line, currentLine + 1),
                color = ink.inkLight,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = stringResource(R.string.detail_ask_ai),
            color = ink.cinnabar,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.clickable { onAskAi() }.padding(vertical = 10.dp)
        )
    }
}
