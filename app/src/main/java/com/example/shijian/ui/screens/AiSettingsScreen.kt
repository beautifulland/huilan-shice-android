package com.example.shijian.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shijian.R
import com.example.shijian.data.AiSettings
import com.example.shijian.ui.components.InkButton
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.theme.LocalInk
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun AiSettingsScreen(onBack: () -> Unit) {
    val ink = LocalInk.current
    val context = LocalContext.current
    val settings = remember { AiSettings(context) }

    val keyState = remember { mutableStateOf(settings.keyFromSettings()) }
    val modelState = remember { mutableStateOf(settings.model()) }
    val urlState = remember { mutableStateOf(settings.url()) }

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
            text = stringResource(R.string.ai_settings_title),
            color = ink.ink,
            fontSize = 26.sp,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(30.dp))

        // key、模型、地址,填完保存
        Text(stringResource(R.string.ai_settings_key), color = ink.inkLight, fontSize = 12.sp)
        InkTextField(
            value = keyState.value,
            placeholder = stringResource(R.string.ai_settings_key_hint),
            onValueChange = { keyState.value = it }
        )

        Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.ai_settings_model), color = ink.inkLight, fontSize = 12.sp)
        InkTextField(
            value = modelState.value,
            placeholder = "deepseek-chat",
            onValueChange = { modelState.value = it }
        )

        Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.ai_settings_url), color = ink.inkLight, fontSize = 12.sp)
        InkTextField(
            value = urlState.value,
            placeholder = "https://api.deepseek.com/chat/completions",
            onValueChange = { urlState.value = it }
        )

        Spacer(Modifier.height(28.dp))
        InkButton(text = stringResource(R.string.ai_settings_save), onClick = {
            settings.saveKey(keyState.value)
            settings.saveModel(modelState.value)
            settings.saveUrl(urlState.value)
            Toast.makeText(context, R.string.ai_settings_saved, Toast.LENGTH_SHORT).show()
            onBack()
        })

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.ai_settings_tip),
            color = ink.inkLight.copy(alpha = 0.75f),
            fontSize = 11.sp,
            lineHeight = 18.sp
        )
    }
}
