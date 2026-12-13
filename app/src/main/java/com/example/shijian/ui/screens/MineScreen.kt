package com.example.shijian.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.shijian.util.AvatarStore
import com.example.shijian.R
import com.example.shijian.model.User
import com.example.shijian.ui.components.BrushPageTitle
import com.example.shijian.ui.theme.LocalInk
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun MineScreen(
    user: User?,
    themeMode: Int,
    onThemeChange: (Int) -> Unit,
    onEdit: () -> Unit,
    onStats: () -> Unit,
    onAiSettings: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    favoriteCount: Int,
    historyCount: Int,
    onLogout: () -> Unit
) {
    val ink = LocalInk.current
    val context = LocalContext.current
    val nickname = user?.nickname ?: ""
    val signature = user?.signature ?: ""
    val avatarChar = if (nickname.isEmpty()) (user?.account ?: "?").take(1) else nickname.take(1)

    // 页面压在画上,垫一层纸
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ink.paper.copy(alpha = 0.50f),
                            ink.paper.copy(alpha = 0.50f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = 2400f
                    )
                )
        )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp)
    ) {
        // 上半部分:头像、名字、签名
        Spacer(Modifier.height(30.dp))
        BrushPageTitle(
            text = stringResource(R.string.mine_title),
            useBrush = LocalConfiguration.current.locales[0].language == "zh",
            fontSize = 30.sp
        )
        Spacer(Modifier.height(28.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // 有头像显示图片,没有就用名字第一个字
            val avatarBitmap = remember(user?.id) {
                if (user == null) null else AvatarStore.load(context, user.id)
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(ink.paperCard, CircleShape)
                    .border(0.9.dp, ink.line, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.mine_avatar_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(CircleShape)
                    )
                } else {
                    Text(text = avatarChar, color = ink.ink, fontSize = 26.sp)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = nickname, color = ink.ink, fontSize = 20.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.mine_account, user?.account ?: ""),
                    color = ink.inkLight,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = if (signature.isEmpty()) stringResource(R.string.mine_no_signature) else signature,
            color = ink.inkLight,
            fontSize = 13.sp,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(36.dp))
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line))
        Spacer(Modifier.height(20.dp))

        // 下面是一列设置
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { onEdit() }) {
            Text(stringResource(R.string.mine_edit), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.mine_edit_hint), color = ink.inkLight, fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))

        // 显示模式三个选项
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Text(stringResource(R.string.mine_theme), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Row {
                ThemeChoice(stringResource(R.string.mine_theme_system), themeMode == 0) { onThemeChange(0) }
                Spacer(Modifier.width(18.dp))
                ThemeChoice(stringResource(R.string.mine_theme_light), themeMode == 1) { onThemeChange(1) }
                Spacer(Modifier.width(18.dp))
                ThemeChoice(stringResource(R.string.mine_theme_dark), themeMode == 2) { onThemeChange(2) }
            }
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenFavorites() }
                .padding(vertical = 12.dp)
        ) {
            Text(stringResource(R.string.mine_favorites), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.mine_count, favoriteCount), color = ink.inkLight, fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenHistory() }
                .padding(vertical = 12.dp)
        ) {
            Text(stringResource(R.string.mine_history), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.mine_count, historyCount), color = ink.inkLight, fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { onStats() }) {
            Text(stringResource(R.string.mine_stats), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.mine_stats_hint), color = ink.inkLight, fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { onAiSettings() }) {
            Text(stringResource(R.string.mine_ai), color = ink.ink, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.mine_ai_hint), color = ink.inkLight, fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().height(0.6.dp).background(ink.line.copy(alpha = 0.7f)))

        Spacer(Modifier.height(40.dp))
        // 退出登录
        Text(
            text = stringResource(R.string.mine_logout),
            color = ink.cinnabar,
            fontSize = 14.sp,
            letterSpacing = 2.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogout() }
                .padding(vertical = 12.dp),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.mine_version, context.getString(R.string.app_name)),
            color = ink.inkLight.copy(alpha = 0.6f),
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
    }
    }
}

@Composable
private fun ThemeChoice(text: String, selected: Boolean, onClick: () -> Unit) {
    val ink = LocalInk.current
    Text(
        text = text,
        color = if (selected) ink.cinnabar else ink.inkLight,
        fontSize = 13.sp,
        letterSpacing = 1.sp,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 2.dp)
    )
}
