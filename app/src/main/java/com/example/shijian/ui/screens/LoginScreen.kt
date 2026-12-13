package com.example.shijian.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.DbHelper
import com.example.shijian.data.Session
import com.example.shijian.ui.components.InkButton
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.components.AuthLogo
import com.example.shijian.ui.theme.LocalInk

@Composable
fun LoginScreen(
    prefillAccount: String,
    onLoginSuccess: (account: String) -> Unit,
    onGoRegister: () -> Unit
) {
    val ink = LocalInk.current
    // 键盘一弹就往下滚,别把登录按钮挡住
    val scrollState = rememberScrollState()
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(imeBottom) {
        if (imeBottom > 0) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    val context = LocalContext.current
    val session = remember { Session(context) }

    // 刚注册完的话,账号先填好
    val startAccount = if (prefillAccount.isEmpty()) session.rememberAccount() else prefillAccount
    val startPassword = if (prefillAccount.isEmpty()) session.rememberPassword() else ""

    val accountState = remember { mutableStateOf(startAccount) }
    val passwordState = remember { mutableStateOf(startPassword) }
    val rememberState = remember { mutableStateOf(session.isRemember() || prefillAccount.isNotEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // 键盘弹出来页面能滚,输入框不会被挡
            .verticalScroll(scrollState)
            .imePadding()
            .padding(horizontal = 34.dp)
    ) {
        Spacer(Modifier.height(93.dp))

        // 书名用毛笔字错落排,旁边盖个小红章
        AuthLogo(modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(9.dp))
        Text(
            text = stringResource(R.string.login_subtitle),
            color = ink.inkLight,
            fontSize = 14.sp,
            letterSpacing = 3.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(44.dp))

        InkTextField(
            value = accountState.value,
            placeholder = stringResource(R.string.login_account_hint),
            onValueChange = { accountState.value = it }
        )
        Spacer(Modifier.height(22.dp))
        InkTextField(
            value = passwordState.value,
            placeholder = stringResource(R.string.login_password_hint),
            onValueChange = { passwordState.value = it },
            isPassword = true
        )

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 自己画的小方框,颜色才能跟主题一样
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .border(0.9.dp, ink.line)
                    .background(if (rememberState.value) ink.cinnabar else ink.paper)
                    .clickable { rememberState.value = !rememberState.value }
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.login_remember),
                color = ink.inkLight,
                fontSize = 13.sp,
                modifier = Modifier.clickable { rememberState.value = !rememberState.value }
            )
        }

        Spacer(Modifier.height(34.dp))
        InkButton(text = stringResource(R.string.login_button), onClick = {
            val account = accountState.value.trim()
            val password = passwordState.value

            if (account.isEmpty()) {
                Toast.makeText(context, R.string.login_toast_no_account, Toast.LENGTH_SHORT).show()
            } else if (password.isEmpty()) {
                Toast.makeText(context, R.string.login_toast_no_password, Toast.LENGTH_SHORT).show()
            } else {
                // 去用户表里核对账号密码
                val db = DbHelper(context)
                val userId = db.checkLogin(account, password)
                if (userId == -1) {
                    Toast.makeText(context, R.string.login_toast_wrong, Toast.LENGTH_SHORT).show()
                } else {
                    session.login(userId, account)
                    session.setRemember(rememberState.value, account, password)
                    Toast.makeText(context, R.string.login_toast_welcome, Toast.LENGTH_SHORT).show()
                    onLoginSuccess(account)
                }
            }
        })

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.login_go_register),
            color = ink.bamboo,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGoRegister() }
        )

        Spacer(Modifier.height(36.dp))
        Text(
            text = stringResource(R.string.login_footer),
            color = ink.inkLight.copy(alpha = 0.65f),
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
