package com.example.shijian.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.shijian.R

@Composable
fun dynastyText(dynasty: String): String {
    return when (dynasty) {
        "唐" -> stringResource(R.string.dynasty_tang)
        "宋" -> stringResource(R.string.dynasty_song)
        "五代" -> stringResource(R.string.dynasty_five_dynasties)
        "元" -> stringResource(R.string.dynasty_yuan)
        "明" -> stringResource(R.string.dynasty_ming)
        "清" -> stringResource(R.string.dynasty_qing)
        "先秦" -> stringResource(R.string.dynasty_pre_qin)
        "汉" -> stringResource(R.string.dynasty_han)
        "魏晋" -> stringResource(R.string.dynasty_wei_jin)
        "南北朝" -> stringResource(R.string.dynasty_north_south)
        "隋" -> stringResource(R.string.dynasty_sui)
        else -> dynasty
    }
}

@Composable
fun styleText(style: String): String {
    return when (style) {
        "五言绝句" -> stringResource(R.string.style_five_jueju)
        "七言绝句" -> stringResource(R.string.style_seven_jueju)
        "五言律诗" -> stringResource(R.string.style_five_lvshi)
        "七言律诗" -> stringResource(R.string.style_seven_lvshi)
        "五言古诗" -> stringResource(R.string.style_five_gushi)
        "七言古诗" -> stringResource(R.string.style_seven_gushi)
        "乐府" -> stringResource(R.string.style_yuefu)
        "词" -> stringResource(R.string.style_ci)
        "曲" -> stringResource(R.string.style_qu)
        "古诗" -> stringResource(R.string.style_gushi)
        else -> style
    }
}
