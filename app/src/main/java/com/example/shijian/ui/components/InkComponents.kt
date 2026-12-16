package com.example.shijian.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.shijian.ui.theme.LocalInk

@Composable
fun InkTextField(
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val ink = LocalInk.current

    Column(modifier = modifier.fillMaxWidth()) {
        // 占位文字和输入框叠一起,这样点字也能点进去
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = ink.ink,
                    fontSize = 17.sp,
                    letterSpacing = 1.sp
                ),
                cursorBrush = SolidColor(ink.cinnabar),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth()
            )

            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = ink.inkLight.copy(alpha = 0.7f),
                    fontSize = 17.sp
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(ink.line)
        )
    }
}

@Composable
fun InkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val ink = LocalInk.current
    val dark = ink.paper.luminanceIsDark()
    val background = if (enabled) ink.ink else ink.line

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(background)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (dark) ink.paper else ink.paperCard,
            fontSize = 16.sp,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Seal(text: String, modifier: Modifier = Modifier) {
    val ink = LocalInk.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(ink.cinnabar)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = androidx.compose.ui.graphics.Color.White, fontSize = 13.sp)
    }
}

private fun androidx.compose.ui.graphics.Color.luminanceIsDark(): Boolean {
    return (red * 0.299f + green * 0.587f + blue * 0.114f) < 0.5f
}
