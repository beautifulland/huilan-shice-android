package com.example.shijian.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.ui.theme.LocalInk
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun StatsScreen(
    todayCount: Int,
    totalCount: Int,
    totalMinutes: Int,
    week: List<Int>,
    onBack: () -> Unit
) {
    val ink = LocalInk.current
    val maxValue = if (week.maxOrNull() == null || week.maxOrNull() == 0) 1 else week.maxOrNull()!!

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
            text = stringResource(R.string.stats_week),
            color = ink.inkLight,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(16.dp))

        // 七根柱子,高度按当天的篇数
        val barColor = ink.line
        val accentColor = ink.cinnabar
        // 刻度这里调了很久,数字总算和柱子对上了
        val step = niceStep(maxValue)
        val scaleMax = ((maxValue + step - 1) / step) * step
        val textMeasurer = rememberTextMeasurer()
        val tickStyle = androidx.compose.ui.text.TextStyle(color = ink.inkLight, fontSize = 9.sp)
        val unitText = stringResource(R.string.stats_unit_poem)
        // 日期也画在画布里,这样能和柱子对齐
        val dayNames = listOf(
            stringResource(R.string.stats_day_minus6),
            stringResource(R.string.stats_day_minus5),
            stringResource(R.string.stats_day_minus4),
            stringResource(R.string.stats_day_minus3),
            stringResource(R.string.stats_day_minus2),
            stringResource(R.string.stats_day_minus1),
            stringResource(R.string.stats_day_today)
        )

        Canvas(modifier = Modifier.fillMaxWidth().height(178.dp)) {
            val labelWidth = 24.dp.toPx()
            val chartLeft = labelWidth + 8.dp.toPx()
            val chartWidth = size.width - chartLeft
            // 下面留点地方给日期
            val bottom = size.height - 20.dp.toPx()
            // 上面留点地方写单位
            val top = 18.dp.toPx()
            val chartHeight = bottom - top

            // 单位写在这根轴顶上
            val unitLayout = textMeasurer.measure(
                text = androidx.compose.ui.text.AnnotatedString(unitText),
                style = tickStyle
            )
            drawText(
                textLayoutResult = unitLayout,
                topLeft = Offset(
                    x = labelWidth - unitLayout.size.width,
                    y = 0f
                )
            )

            // 刻度和横线
            var value = 0
            while (value <= scaleMax) {
                val y = bottom - chartHeight * (value.toFloat() / scaleMax)
                if (value > 0) {
                    drawLine(
                        color = ink.line.copy(alpha = 0.35f),
                        start = Offset(chartLeft, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
                val layout = textMeasurer.measure(
                    text = androidx.compose.ui.text.AnnotatedString(value.toString()),
                    style = tickStyle
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        x = labelWidth - layout.size.width,
                        y = y - layout.size.height / 2f
                    )
                )
                value += step
            }

            // 画柱子
            val gap = chartWidth / 7f
            val barWidth = gap * 0.34f
            for (i in week.indices) {
                val ratio = week[i].toFloat() / scaleMax
                val barHeight = chartHeight * ratio
                if (barHeight <= 0f) {
                    continue
                }
                val left = chartLeft + gap * i + (gap - barWidth) / 2f
                drawRect(
                    color = if (i == week.size - 1) accentColor else barColor,
                    topLeft = Offset(left, bottom - barHeight),
                    size = Size(barWidth, barHeight)
                )
            }

            // 底线
            drawLine(
                color = barColor,
                start = Offset(chartLeft, bottom),
                end = Offset(size.width, bottom),
                strokeWidth = 2f
            )

            // 日期按柱子的中心画,不能用布局凑
            for (i in dayNames.indices) {
                val layout = textMeasurer.measure(
                    text = androidx.compose.ui.text.AnnotatedString(dayNames[i]),
                    style = tickStyle
                )
                val centerX = chartLeft + gap * i + gap / 2f
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        x = centerX - layout.size.width / 2f,
                        y = bottom + 6.dp.toPx()
                    )
                )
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

private fun niceStep(maxValue: Int): Int {
    val candidates = listOf(1, 2, 5, 10, 20, 50, 100, 200, 500, 1000)
    for (step in candidates) {
        if (maxValue <= step * 4) {
            return step
        }
    }
    return 1000
}
