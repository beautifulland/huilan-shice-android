package com.example.shijian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.dynastyText
import com.example.shijian.ui.styleText
import com.example.shijian.ui.components.BrushPageTitle
import com.example.shijian.ui.theme.LocalInk

@Composable
fun LibraryScreen(
    poems: List<Poem>,
    onOpenPoem: (Poem) -> Unit
) {
    val ink = LocalInk.current

    var keyword by remember { mutableStateOf("") }
    var dynasty by remember { mutableStateOf("全部") }
    var style by remember { mutableStateOf("全部") }

    // 把诗里出现过的朝代、文体都收集起来当选项
    val dynasties = ArrayList<String>()
    dynasties.add("全部")
    for (poem in poems) {
        if (!dynasties.contains(poem.dynasty)) {
            dynasties.add(poem.dynasty)
        }
    }

    val styles = ArrayList<String>()
    styles.add("全部")
    for (poem in poems) {
        if (!styles.contains(poem.style)) {
            styles.add(poem.style)
        }
    }

    val result = ArrayList<Poem>()
    for (poem in poems) {
        val okDynasty = dynasty == "全部" || poem.dynasty == dynasty
        val okStyle = style == "全部" || poem.style == style
        val kw = keyword.trim()
        val okKeyword = kw.isEmpty() ||
                poem.title.contains(kw) ||
                poem.author.contains(kw) ||
                poem.content.contains(kw)
        if (okDynasty && okStyle && okKeyword) {
            result.add(poem)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 26.dp)) {
            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BrushPageTitle(
                    text = stringResource(R.string.library_title),
                    useBrush = LocalConfiguration.current.locales[0].language == "zh",
                    fontSize = 30.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.library_count, result.size),
                    color = ink.inkLight,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(6.dp))
            InkTextField(
                value = keyword,
                placeholder = stringResource(R.string.library_search_hint),
                onValueChange = { keyword = it }
            )

            // 本来想在数据库里搜,后来发现就一千多首,直接在内存里筛也一样快
            // 两排筛选:上面朝代,下面文体
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                for (item in dynasties) {
                    val label = if (item == "全部") stringResource(R.string.filter_all) else dynastyText(item)
                    FilterChip(label, dynasty == item) {
                        dynasty = item
                        // 点全部就把搜索词也清掉,不然看不到全部
                        if (item == "全部") keyword = ""
                    }
                    Spacer(Modifier.width(14.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                for (item in styles) {
                    val label = if (item == "全部") stringResource(R.string.filter_all) else styleText(item)
                    FilterChip(label, style == item) {
                        style = item
                        if (item == "全部") keyword = ""
                    }
                    Spacer(Modifier.width(14.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))
        }

        if (result.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = stringResource(R.string.library_empty), color = ink.inkLight, fontSize = 13.sp)
            }
        } else {
            // 列表后面垫一层纸,不然小字压在画上看不清
            Box(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxSize().background(ink.paper.copy(alpha = 0.35f)))
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(result) { poem ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPoem(poem) }
                                .padding(horizontal = 26.dp, vertical = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = poem.title,
                                    color = ink.ink,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(text = dynastyText(poem.dynasty), color = ink.inkLight, fontSize = 11.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(text = styleText(poem.style), color = ink.inkLight, fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = poem.author + " · " + poem.content.split("\n")[0],
                                color = ink.inkLight,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(14.dp))
                            Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))
                        }
                    }
                    item {
                        Spacer(Modifier.height(90.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val ink = LocalInk.current
    Text(
        text = text,
        color = if (selected) ink.cinnabar else ink.inkLight,
        fontSize = 13.sp,
        textDecoration = if (selected) TextDecoration.Underline else TextDecoration.None,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    )
}
