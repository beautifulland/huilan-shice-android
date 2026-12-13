package com.example.shijian.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.BrushPageTitle
import com.example.shijian.ui.theme.LocalInk

@Composable
fun NoteScreen(
    favorites: List<Poem>,
    history: List<Poem>,
    startWithFavorites: Boolean = true,
    onOpenPoem: (Poem) -> Unit,
    onDeleteHistory: (Poem) -> Unit = {},
    onDeleteFavorite: (Poem) -> Unit = {},
    onClearHistory: () -> Unit = {}
) {
    val ink = LocalInk.current
    // 现在看的是收藏还是历史
    var showFavorites by remember(startWithFavorites) { mutableStateOf(startWithFavorites) }
    // 管理模式,打开了每条后面才有删
    var managing by remember { mutableStateOf(false) }
    var askClear by remember { mutableStateOf(false) }
    val list = if (showFavorites) favorites else history

    // 换标签就退出管理,免得下次进来还在管理
    fun switchTo(favorites: Boolean) {
        showFavorites = favorites
        managing = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 26.dp)) {
            Spacer(Modifier.height(18.dp))
            BrushPageTitle(
                text = stringResource(R.string.note_title),
                useBrush = LocalConfiguration.current.locales[0].language == "zh",
                fontSize = 30.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.note_subtitle),
                color = ink.inkLight,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                TabText(stringResource(R.string.note_favorites, favorites.size), showFavorites) {
                    switchTo(true)
                }
                Spacer(Modifier.width(22.dp))
                TabText(stringResource(R.string.note_history, history.size), !showFavorites) {
                    switchTo(false)
                }
                Spacer(Modifier.weight(1f))
                // 有内容才显示管理
                if (list.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            if (managing) R.string.note_manage_done else R.string.note_manage
                        ),
                        color = if (managing) ink.ink else ink.cinnabar,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable { managing = !managing }
                            .padding(start = 10.dp, bottom = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))

            if (managing && !showFavorites && history.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.note_clear_history),
                    color = ink.cinnabar,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable { askClear = true }
                        .padding(vertical = 4.dp)
                )
            }
        }

        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (showFavorites) {
                        stringResource(R.string.note_no_favorites)
                    } else {
                        stringResource(R.string.note_no_history)
                    },
                    color = ink.inkLight,
                    fontSize = 13.sp
                )
            }
        } else {
            // 和上面一样,垫一层纸
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    ink.paper.copy(alpha = 0.55f),
                                    ink.paper.copy(alpha = 0.55f),
                                    Color.Transparent
                                ),
                                startY = 0f,
                                endY = 2400f
                            )
                        )
                )
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(list) { poem ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // 管理模式下点一下就删
                                    if (managing) {
                                        if (showFavorites) {
                                            onDeleteFavorite(poem)
                                        } else {
                                            onDeleteHistory(poem)
                                        }
                                    } else {
                                        onOpenPoem(poem)
                                    }
                                }
                                .padding(horizontal = 26.dp, vertical = 14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = poem.title,
                                    color = ink.ink,
                                    fontSize = 17.sp,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (managing) {
                                    Text(
                                        text = stringResource(R.string.note_delete_one),
                                        color = ink.cinnabar,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(start = 10.dp)
                                    )
                                } else {
                                    Text(text = poem.author, color = ink.inkLight, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = poem.content.split("\n")[0],
                                color = ink.inkLight,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(12.dp))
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

    if (askClear) {
        AlertDialog(
            onDismissRequest = { askClear = false },
            // 弹框默认是紫色的,和纸色不搭,改成纸色
            containerColor = ink.paperCard,
            titleContentColor = ink.ink,
            textContentColor = ink.inkLight,
            title = { Text(stringResource(R.string.note_clear_confirm_title), fontSize = 16.sp) },
            text = { Text(stringResource(R.string.note_clear_confirm_body), fontSize = 13.sp) },
            confirmButton = {
                TextButton(onClick = {
                    askClear = false
                    managing = false
                    onClearHistory()
                }) {
                    Text(stringResource(R.string.note_clear_confirm_ok), color = ink.cinnabar, fontSize = 14.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { askClear = false }) {
                    Text(stringResource(R.string.note_clear_confirm_cancel), color = ink.inkLight, fontSize = 14.sp)
                }
            }
        )
    }
}

@Composable
private fun TabText(text: String, selected: Boolean, onClick: () -> Unit) {
    val ink = LocalInk.current
    Text(
        text = text,
        color = if (selected) ink.ink else ink.inkLight,
        fontSize = 15.sp,
        letterSpacing = 1.sp,
        modifier = Modifier
            .clickable { onClick() }
            .padding(bottom = 6.dp)
    )
}
