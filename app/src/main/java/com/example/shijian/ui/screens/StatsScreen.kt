package com.example.shijian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.ui.theme.LocalInk

@Composable
fun StatsScreen(
    todayCount: Int,
    totalCount: Int,
    totalMinutes: Int,
    week: List<Int>,
    onBack: () -> Unit
) {
    val ink = LocalInk.current

    // 找最高的那根柱子,其他柱子按比例画
    var maxCount = 1
    for (n in week) {
        if (n > maxCount) {
            maxCount = n
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.detail_back),
            color = ink.inkLight,
            fontSize = 13.sp,
            modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp)
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.stats_title),
            color = ink.ink,
            fontSize = 26.sp,
            letterSpacing = 4.sp
        )
        Spacer(Modifier.height(30.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            StatCell(stringResource(R.string.stats_today), stringResource(R.string.stats_count, todayCount))
            StatCell(stringResource(R.string.stats_total), stringResource(R.string.stats_count, totalCount))
            StatCell(stringResource(R.string.stats_duration), stringResource(R.string.stats_minutes, totalMinutes))
        }

        Spacer(Modifier.height(40.dp))
        Text(
            text = stringResource(R.string.stats_week) + "(" + stringResource(R.string.stats_unit_poem) + ")",
            color = ink.inkLight,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(16.dp))

        // 七根柱子,高度按当天读了几首来算
        val dayNames = listOf(
            stringResource(R.string.stats_day_minus6),
            stringResource(R.string.stats_day_minus5),
            stringResource(R.string.stats_day_minus4),
            stringResource(R.string.stats_day_minus3),
            stringResource(R.string.stats_day_minus2),
            stringResource(R.string.stats_day_minus1),
            stringResource(R.string.stats_day_today)
        )
        Row(modifier = Modifier.fillMaxWidth().height(170.dp)) {
            for (i in 0..6) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = week[i].toString(), color = ink.inkLight, fontSize = 10.sp)
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (week[i] > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(week[i].toFloat() / maxCount)
                                    .width(18.dp)
                                    .background(if (i == 6) ink.cinnabar else ink.line)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = dayNames[i], color = ink.inkLight, fontSize = 10.sp)
                }
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun StatCell(title: String, value: String) {
    val ink = LocalInk.current
    Column(modifier = Modifier.padding(end = 26.dp)) {
        Text(text = title, color = ink.inkLight, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Text(text = value, color = ink.ink, fontSize = 19.sp, letterSpacing = 1.sp)
    }
}
