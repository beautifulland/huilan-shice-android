package com.example.shijian.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.DbHelper
import com.example.shijian.data.PoemDao
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.BrushCharText
import com.example.shijian.ui.theme.LocalInk
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

@Composable
fun MainScreen(
    userId: Int,
    account: String,
    themeMode: Int,
    onThemeChange: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val helper = remember { DbHelper(context) }
    val dao = remember { PoemDao(helper) }

    // 诗有一千多首,列表只读题目作者和正文
    // 读库放后台,首页先出来
    var poems by remember { mutableStateOf(listOf<Poem>()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        poems = withContext(Dispatchers.IO) { dao.getList() }
        loading = false
    }

    var userVersion by remember { mutableStateOf(0) }
    val user = remember(userVersion) { helper.getUser(userId) }
    val calendar = Calendar.getInstance()

    // 每天挑三首短一点的,太长的卡片放不下
    // 先找唐宋的,不够就用别的
    val pickPool = remember(poems) {
        val shortPoems = poems.filter { it.content.length <= 60 && it.content.split("\n").size <= 6 }
        val tangSong = shortPoems.filter { it.dynasty == "唐" || it.dynasty == "宋" }
        when {
            tangSong.isNotEmpty() -> tangSong
            shortPoems.isNotEmpty() -> shortPoems
            else -> poems
        }
    }

    // 换一批:把现在这三首排除掉再随机
    var pickRound by remember { mutableStateOf(0) }
    var pickedIds by remember { mutableStateOf(setOf<Int>()) }
    val picks = remember(pickRound, pickPool) {
        val random = if (pickRound == 0) {
            Random(calendar.get(Calendar.DAY_OF_YEAR))
        } else {
            Random(System.currentTimeMillis())
        }
        pickBatch(pickPool, 3, pickedIds, random)
    }

    fun shufflePicks() {
        pickedIds = picks.map { it.id }.toSet()
        pickRound = pickRound + 1
    }

    var tab by remember { mutableStateOf(0) }
    var openedPoem by remember { mutableStateOf<Poem?>(null) }
    var editingProfile by remember { mutableStateOf(false) }
    var showingStats by remember { mutableStateOf(false) }
    var showingAiSettings by remember { mutableStateOf(false) }
    var askingAi by remember { mutableStateOf(false) }
    // 收藏变了加一,详情页就刷新
    var favVersion by remember { mutableStateOf(0) }

    // 历史删了加一,藏诗页重新读
    var noteVersion by remember { mutableStateOf(0) }

    // 从我的点进来时,直接停在收藏或者历史
    var noteStartWithFavorites by remember { mutableStateOf(true) }

    // 返回键:先把上面盖着的页面一个个关掉
    BackHandler(
        enabled = askingAi || showingAiSettings || editingProfile || showingStats || openedPoem != null
    ) {
        if (askingAi) {
            askingAi = false
        } else if (showingAiSettings) {
            showingAiSettings = false
        } else if (editingProfile) {
            editingProfile = false
        } else if (showingStats) {
            showingStats = false
        } else {
            openedPoem = null
        }
    }

    if (editingProfile) {
        EditProfileScreen(
            user = user,
            onSave = { nickname, signature ->
                helper.updateUser(userId, nickname, signature)
                userVersion = userVersion + 1
                editingProfile = false
            },
            onBack = { editingProfile = false }
        )
        return
    }

    if (showingAiSettings) {
        AiSettingsScreen(onBack = { showingAiSettings = false })
        return
    }

    if (showingStats) {
        StatsScreen(
            todayCount = dao.todayReadCount(userId),
            totalCount = dao.totalReadCount(userId),
            totalMinutes = dao.totalMinutes(userId),
            week = dao.last7Days(userId),
            onBack = { showingStats = false }
        )
        return
    }

    val current = openedPoem
    if (current != null) {
        // 离开详情页,记一下这次看了多久
        DisposableEffect(current.id) {
            val startTime = System.currentTimeMillis()
            onDispose {
                val seconds = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                dao.addHistory(userId, current.id, seconds)
            }
        }
        if (askingAi) {
            AskAiScreen(poem = current, onBack = { askingAi = false })
            return
        }

        val isFav = remember(current.id, favVersion) { dao.isFavorite(userId, current.id) }
        PoemDetailScreen(
            poem = current,
            isFavorite = isFav,
            onBack = { openedPoem = null },
            onAskAi = { askingAi = true },
            onToggleFavorite = {
                if (dao.isFavorite(userId, current.id)) {
                    dao.removeFavorite(userId, current.id)
                } else {
                    dao.addFavorite(userId, current.id)
                }
                favVersion = favVersion + 1
            }
        )
        return
    }

    fun openPoem(poem: Poem) {
        // 列表里只有摘要,点开再从库里取完整的
        openedPoem = dao.getById(poem.id) ?: poem
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                0 -> if (loading) {
                    LoadingTip()
                } else {
                    HomeScreen(
                        poems = picks,
                        onOpenPoem = { openPoem(it) },
                        onShuffle = { shufflePicks() }
                    )
                }

                1 -> LibraryScreen(
                    poems = poems,
                    onOpenPoem = { openPoem(it) }
                )

                2 -> {
                    // noteVersion 一变,下面就会重新查库
                    val favorites = remember(noteVersion) { dao.getFavorites(userId) }
                    val history = remember(noteVersion) { dao.getHistory(userId) }
                    NoteScreen(
                        favorites = favorites,
                        history = history,
                        startWithFavorites = noteStartWithFavorites,
                        onOpenPoem = { openPoem(it) },
                        onDeleteHistory = { poem ->
                            dao.removeHistory(userId, poem.id)
                            noteVersion = noteVersion + 1
                        },
                        onDeleteFavorite = { poem ->
                            dao.removeFavorite(userId, poem.id)
                            noteVersion = noteVersion + 1
                        },
                        onClearHistory = {
                            dao.clearHistory(userId)
                            noteVersion = noteVersion + 1
                        }
                    )
                }

                3 -> MineScreen(
                    user = user,
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                    onEdit = { editingProfile = true },
                    onStats = { showingStats = true },
                    onAiSettings = { showingAiSettings = true },
                    onOpenFavorites = {
                        noteStartWithFavorites = true
                        tab = 2
                    },
                    onOpenHistory = {
                        noteStartWithFavorites = false
                        tab = 2
                    },
                    favoriteCount = remember(noteVersion) { dao.favoriteCount(userId) },
                    historyCount = remember(noteVersion) { dao.historyCount(userId) },
                    onLogout = onLogout
                )
            }
        }
        BottomBar(selected = tab, onSelect = {
            if (it == 2) noteStartWithFavorites = true
            tab = it
        })
    }
}

@Composable
private fun LoadingTip() {
    val ink = LocalInk.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.main_loading),
            color = ink.inkLight,
            fontSize = 13.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val ink = LocalInk.current
    val names = listOf(
        stringResource(R.string.tab_home_char),
        stringResource(R.string.tab_library_char),
        stringResource(R.string.tab_note_char),
        stringResource(R.string.tab_mine_char)
    )
    val labels = listOf(
        stringResource(R.string.tab_home),
        stringResource(R.string.tab_library),
        stringResource(R.string.tab_note),
        stringResource(R.string.tab_mine)
    )

    // 中文才用毛笔字
    val useBrush = LocalConfiguration.current.locales[0].language == "zh"

    Column(modifier = Modifier.fillMaxWidth().background(ink.paperCard)) {
        Box(Modifier.fillMaxWidth().height(0.8.dp).background(ink.line))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
            for (i in 0..3) {
                val color = if (i == selected) ink.ink else ink.inkLight
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BrushCharText(text = names[i], useBrush = useBrush, fontSize = 22.sp, color = color)
                    BrushCharText(text = labels[i], useBrush = useBrush, fontSize = 12.sp, color = color)
                }
            }
        }
    }
}

private fun pickBatch(
    pool: List<Poem>,
    count: Int,
    exclude: Set<Int>,
    random: Random
): List<Poem> {
    val result = ArrayList<Poem>()
    for (poem in pool.shuffled(random)) {
        if (poem.id in exclude) {
            continue
        }
        result.add(poem)
        if (result.size == count) {
            break
        }
    }
    return result
}
