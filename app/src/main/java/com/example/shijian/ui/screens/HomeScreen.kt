package com.example.shijian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.HomeSectionTitle
import com.example.shijian.ui.components.Seal
import com.example.shijian.ui.dynastyText
import com.example.shijian.ui.styleText
import com.example.shijian.ui.theme.LocalInk
import java.util.Calendar

@Composable
fun HomeScreen(
    poems: List<Poem>,
    onOpenPoem: (Poem) -> Unit,
    onShuffle: () -> Unit
) {
    val ink = LocalInk.current
    val calendar = Calendar.getInstance()
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp)
    ) {
        Spacer(Modifier.height(18.dp))

        // 顶上一行日期
        Text(
            text = stringResource(R.string.home_date, month, day),
            color = ink.inkLight,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(26.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // 中文用毛笔字,英文没有这些字,退回宋体
            val useBrush = LocalConfiguration.current.locales[0].language == "zh"
            HomeSectionTitle(useBrush = useBrush)
            Spacer(Modifier.weight(1f))
            // 换一批
            Text(
                text = stringResource(R.string.home_shuffle),
                color = ink.cinnabar,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .clickable { onShuffle() }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(18.dp))

        if (poems.isEmpty()) {
            Text(text = stringResource(R.string.home_empty), color = ink.cinnabar, fontSize = 14.sp)
            return@Column
        }

        // 三张卡片
        for ((index, poem) in poems.withIndex()) {
            PoemCard(poem = poem, onOpenPoem = onOpenPoem)
            if (index != poems.size - 1) {
                Spacer(Modifier.height(18.dp))
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = stringResource(R.string.home_footer),
            color = ink.inkLight.copy(alpha = 0.7f),
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PoemCard(poem: Poem, onOpenPoem: (Poem) -> Unit) {
    val ink = LocalInk.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(ink.paperCard)
            .border(0.8.dp, ink.line, RoundedCornerShape(2.dp))
            .clickable { onOpenPoem(poem) }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Seal(styleText(poem.style))
            Spacer(Modifier.width(10.dp))
            Text(
                text = dynastyText(poem.dynasty) + " · " + poem.author,
                color = ink.inkLight,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = poem.title,
            color = ink.ink,
            fontSize = 20.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(12.dp))

        // 一句一行,太长的截一下,不然卡片太高
        val lines = poem.content.split("\n")
        val shown = if (lines.size > 4) lines.subList(0, 4) else lines
        for (line in shown) {
            Text(
                text = line,
                color = ink.ink,
                fontSize = 15.sp,
                lineHeight = 29.sp,
                letterSpacing = 1.2.sp
            )
        }
        if (lines.size > 4) {
            Text(text = "……", color = ink.inkLight, fontSize = 15.sp, lineHeight = 24.sp)
        }

        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.home_open_hint),
            color = ink.inkLight,
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
