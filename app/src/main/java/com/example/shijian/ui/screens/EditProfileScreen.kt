package com.example.shijian.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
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
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.shijian.util.AvatarStore
import com.example.shijian.R
import com.example.shijian.model.User
import com.example.shijian.ui.components.InkButton
import com.example.shijian.ui.components.InkTextField
import com.example.shijian.ui.theme.LocalInk
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun EditProfileScreen(
    user: User?,
    onSave: (nickname: String, signature: String) -> Unit,
    onBack: () -> Unit
) {
    val ink = LocalInk.current
    val context = LocalContext.current

    val nicknameState = remember { mutableStateOf(user?.nickname ?: "") }
    val signatureState = remember { mutableStateOf(user?.signature ?: "") }

    // 点换头像先问一句:拍照还是从相册挑
    var showAvatarChooser by remember { mutableStateOf(false) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    // 进来先看看有没有存过头像
    var avatarBitmap by remember { mutableStateOf(loadAvatar(context, user)) }
    // 拍照:让系统相机拍,回来存下来
    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val id = user?.id
        val uri = cameraUri
        if (saved && id != null && uri != null) {
            if (AvatarStore.save(context, id, uri)) {
                avatarBitmap = AvatarStore.load(context, id)
            } else {
                Toast.makeText(context, R.string.edit_avatar_failed, Toast.LENGTH_SHORT).show()
            }
        }
        // 临时文件用完删掉,不然越攒越多
        if (uri != null) {
            try {
                val path = uri.path
                if (path != null) {
                    java.io.File(path).delete()
                }
            } catch (e: Exception) {
                // 删不掉就算了
            }
        }
        cameraUri = null
    }

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val id = user?.id
        if (uri != null && id != null) {
            val ok = AvatarStore.save(context, id, uri)
            if (ok) {
                avatarBitmap = AvatarStore.load(context, id)
            } else {
                Toast.makeText(context, R.string.edit_avatar_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 26.dp)
    ) {
        // 标题放上面,返回放右边
        Spacer(Modifier.height(18.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // 毛笔字里「料」是错的,所以这四个字用宋体
            Text(
                text = stringResource(R.string.edit_title),
                color = ink.ink,
                fontSize = 26.sp,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.detail_back),
                color = ink.inkLight,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onBack() }.padding(vertical = 10.dp)
            )
        }

        Spacer(Modifier.height(24.dp))
        // 点一下去相册挑
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(ink.paperCard, CircleShape)
                    .border(0.9.dp, ink.line, CircleShape)
                    .clickable { showAvatarChooser = true },
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap!!.asImageBitmap(),
                        contentDescription = stringResource(R.string.edit_avatar_change),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(CircleShape)
                    )
                } else {
                    Text(
                        text = firstChar(user?.nickname),
                        color = ink.ink,
                        fontSize = 28.sp
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = stringResource(R.string.edit_avatar_change),
                    color = ink.cinnabar,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { showAvatarChooser = true }
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        // 和输入框下面那条线一样
        Box(Modifier.fillMaxWidth().height(0.8.dp).background(ink.line))
        Spacer(Modifier.height(20.dp))

        Text(stringResource(R.string.edit_nickname), color = ink.inkLight, fontSize = 12.sp)
        InkTextField(
            value = nicknameState.value,
            placeholder = stringResource(R.string.edit_nickname_hint),
            onValueChange = { nicknameState.value = it }
        )

        Spacer(Modifier.height(26.dp))
        Text(stringResource(R.string.edit_signature), color = ink.inkLight, fontSize = 12.sp)
        InkTextField(
            value = signatureState.value,
            placeholder = stringResource(R.string.edit_signature_hint),
            onValueChange = { signatureState.value = it }
        )

        Spacer(Modifier.height(40.dp))
        InkButton(text = stringResource(R.string.edit_save), onClick = {
            val nickname = nicknameState.value.trim()
            if (nickname.isEmpty()) {
                Toast.makeText(context, R.string.edit_toast_empty, Toast.LENGTH_SHORT).show()
            } else if (nickname.length > 12) {
                Toast.makeText(context, R.string.edit_toast_too_long, Toast.LENGTH_SHORT).show()
            } else {
                onSave(nickname, signatureState.value.trim())
            }
        })

        // 保存和取消
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.edit_cancel),
            color = ink.inkLight,
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() }
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Center
        )
    }

    if (showAvatarChooser) {
        AlertDialog(
            onDismissRequest = { showAvatarChooser = false },
            containerColor = ink.paperCard,
            titleContentColor = ink.ink,
            textContentColor = ink.inkLight,
            title = { Text(stringResource(R.string.edit_avatar_dialog_title), fontSize = 16.sp) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.edit_avatar_camera),
                        color = ink.ink,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAvatarChooser = false
                                val uri = newCameraUri(context)
                                if (uri == null) {
                                    Toast.makeText(
                                        context, R.string.edit_avatar_no_camera, Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    cameraUri = uri
                                    takePicture.launch(uri)
                                }
                            }
                            .padding(vertical = 14.dp)
                    )
                    Text(
                        text = stringResource(R.string.edit_avatar_gallery),
                        color = ink.ink,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAvatarChooser = false
                                pickImage.launch("image/*")
                            }
                            .padding(vertical = 14.dp)
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarChooser = false }) {
                    Text(
                        stringResource(R.string.edit_avatar_dialog_cancel),
                        color = ink.inkLight,
                        fontSize = 14.sp
                    )
                }
            }
        )
    }
}

private fun newCameraUri(context: android.content.Context): Uri? {
    return try {
        val dir = java.io.File(context.cacheDir, "camera")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val file = java.io.File(dir, "shot_" + System.currentTimeMillis() + ".jpg")
        androidx.core.content.FileProvider.getUriForFile(
            context, context.packageName + ".fileprovider", file
        )
    } catch (e: Exception) {
        null
    }
}

private fun loadAvatar(context: android.content.Context, user: com.example.shijian.model.User?): android.graphics.Bitmap? {
    if (user == null) {
        return null
    }
    return AvatarStore.load(context, user.id)
}

private fun firstChar(name: String?): String {
    if (name == null || name.isEmpty()) {
        return "?"
    }
    return name.substring(0, 1)
}
