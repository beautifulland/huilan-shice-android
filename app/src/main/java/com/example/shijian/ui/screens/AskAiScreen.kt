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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.AiAnswer
import com.example.shijian.data.AiRepository
import com.example.shijian.data.AiSettings
import com.example.shijian.model.Poem
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.theme.LocalInk
import kotlinx.coroutines.launch

private data class Turn(val question: String, val answer: AiAnswer?)

@Composable
fun AskAiScreen(
    poem: Poem,
    onBack: () -> Unit
) {
    val ink = LocalInk.current
    val context = LocalContext.current
    val repository = remember { AiRepository(context) }
    val aiSettings = remember { AiSettings(context) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var turns by remember { mutableStateOf(listOf<Turn>()) }
    var input by remember { mutableStateOf("") }
    var waiting by remember { mutableStateOf(false) }
    val hasKey = remember { aiSettings.isConfigured() }

    fun ask(question: String) {
        val q = question.trim()
        if (q.isEmpty() || waiting) {
            return
        }
        input = ""
        waiting = true
        turns = turns + Turn(q, null)
        scope.launch {
            val answer = repository.ask(poem, q)
            // 答完把最后那条的答案补上
            val newList = ArrayList<Turn>(turns)
            if (newList.isNotEmpty()) {
                newList[newList.size - 1] = Turn(q, answer)
            }
            turns = newList
            waiting = false
        }
    }

    // 有新消息就滚到底下
    LaunchedEffect(turns.size) {
        if (turns.isNotEmpty()) {
            listState.animateScrollToItem(turns.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.detail_back),
                color = ink.inkLight,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (hasKey) stringResource(R.string.ai_online) else stringResource(R.string.ai_offline),
                color = if (hasKey) ink.cinnabar else ink.inkLight,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.ai_title),
            color = ink.ink,
            fontSize = 22.sp,
            letterSpacing = 2.sp
        )
        Text(
            text = stringResource(R.string.ai_subtitle, poem.title),
            color = ink.inkLight,
            fontSize = 12.sp
        )

        if (!hasKey) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.ai_no_key),
                color = ink.inkLight.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))

        // 上面是聊天记录
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState
        ) {
            if (turns.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.ai_empty),
                        color = ink.inkLight,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                }
            }
            items(turns.size) { index ->
                val turn = turns[index]
                Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    // 我问的问题靠右显示
                    Text(
                        text = turn.question,
                        color = ink.bamboo,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val answer = turn.answer
                    if (answer == null) {
                        Text(
                            text = stringResource(R.string.ai_thinking),
                            color = ink.inkLight,
                            fontSize = 12.sp
                        )
                    } else {
                        AnswerCard(answer)
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }

        // 还没聊过,先给三个现成的问题
        if (turns.isEmpty()) {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                PresetChip(stringResource(R.string.ai_preset1)) { ask(it) }
                Spacer(Modifier.width(10.dp))
                PresetChip(stringResource(R.string.ai_preset2)) { ask(it) }
                Spacer(Modifier.width(10.dp))
                PresetChip(stringResource(R.string.ai_preset3)) { ask(it) }
            }
            Spacer(Modifier.height(6.dp))
        }

        // 输入框和发送
        InkTextField(
            value = input,
            placeholder = stringResource(R.string.ai_placeholder),
            onValueChange = { input = it }
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.ai_send),
                color = if (waiting) ink.inkLight else ink.cinnabar,
                fontSize = 14.sp,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .clickable(enabled = !waiting) { ask(input) }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun AnswerCard(answer: AiAnswer) {
    val ink = LocalInk.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ink.paperCard, RoundedCornerShape(2.dp))
            .border(0.7.dp, ink.line, RoundedCornerShape(2.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(if (answer.online) R.string.ai_online else R.string.ai_offline),
                color = if (answer.online) ink.cinnabar else ink.inkLight,
                fontSize = 10.sp,
                letterSpacing = 1.sp
            )
            if (answer.note.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Text(text = answer.note, color = ink.inkLight, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = answer.text,
            color = ink.ink,
            fontSize = 14.sp,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun PresetChip(text: String, onClick: (String) -> Unit) {
    val ink = LocalInk.current
    Text(
        text = text,
        color = ink.inkLight,
        fontSize = 12.sp,
        modifier = Modifier
            .background(ink.paperCard, RoundedCornerShape(2.dp))
            .border(0.7.dp, ink.line, RoundedCornerShape(2.dp))
            .clickable { onClick(text) }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}
