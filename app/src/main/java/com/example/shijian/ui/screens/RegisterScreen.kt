package com.example.shijian.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.DbHelper
import com.example.shijian.ui.components.InkButton
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.theme.LocalInk

@Composable
fun RegisterScreen(
    onRegisterSuccess: (account: String, password: String) -> Unit,
    onBack: () -> Unit
) {
    val ink = LocalInk.current
    // 键盘弹出来别把注册按钮挡住
    val scrollState = rememberScrollState()
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(imeBottom) {
        if (imeBottom > 0) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    val context = LocalContext.current

    val accountState = remember { mutableStateOf("") }
    val nicknameState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    val confirmState = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // 输入框多,键盘一弹就要能滚
            .verticalScroll(scrollState)
            .imePadding()
            .padding(horizontal = 34.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "←",
                color = ink.inkLight,
                fontSize = 20.sp,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(end = 10.dp)
            )
            Text(
                text = stringResource(R.string.register_back),
                color = ink.inkLight,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = stringResource(R.string.register_title),
            color = ink.ink,
            fontSize = 34.sp,
            letterSpacing = 6.sp
        )
        Spacer(Modifier.height(34.dp))

        // 四个输入框,昵称可以不填
        InkTextField(
            value = accountState.value,
            placeholder = stringResource(R.string.register_account_hint),
            onValueChange = { accountState.value = it }
        )
        Spacer(Modifier.height(20.dp))
        InkTextField(
            value = nicknameState.value,
            placeholder = stringResource(R.string.register_nickname_hint),
            onValueChange = { nicknameState.value = it }
        )
        Spacer(Modifier.height(20.dp))
        InkTextField(
            value = passwordState.value,
            placeholder = stringResource(R.string.register_password_hint),
            onValueChange = { passwordState.value = it },
            isPassword = true
        )
        Spacer(Modifier.height(20.dp))
        InkTextField(
            value = confirmState.value,
            placeholder = stringResource(R.string.register_confirm_hint),
            onValueChange = { confirmState.value = it },
            isPassword = true
        )

        Spacer(Modifier.height(40.dp))
        InkButton(text = stringResource(R.string.register_button), onClick = {
            val account = accountState.value.trim()
            val nickname = nicknameState.value.trim()
            val password = passwordState.value
            val confirm = confirmState.value

            if (account.isEmpty()) {
                Toast.makeText(context, R.string.login_toast_no_account, Toast.LENGTH_SHORT).show()
            } else if (account.length < 3 || account.length > 12) {
                Toast.makeText(context, R.string.register_toast_account_length, Toast.LENGTH_SHORT).show()
            } else if (password.length < 6) {
                Toast.makeText(context, R.string.register_toast_password_length, Toast.LENGTH_SHORT).show()
            } else if (password != confirm) {
                Toast.makeText(context, R.string.register_toast_not_same, Toast.LENGTH_SHORT).show()
            } else {
                val db = DbHelper(context)
                if (db.hasAccount(account)) {
                    Toast.makeText(context, R.string.register_toast_taken, Toast.LENGTH_SHORT).show()
                } else {
                    // 没填昵称就用账号当昵称
                    val realNickname = if (nickname.isEmpty()) account else nickname
                    val id = db.addUser(account, password, realNickname)
                    if (id == -1L) {
                        Toast.makeText(context, R.string.register_toast_failed, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, R.string.register_toast_ok, Toast.LENGTH_SHORT).show()
                        onRegisterSuccess(account, password)
                    }
                }
            }
        })

    }
}
