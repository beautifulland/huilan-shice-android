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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange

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

    // 输入的内容自己也存一份,不然不知道光标在哪
    var input by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var focused by remember { mutableStateOf(false) }

    // 外面把它清空的时候,这里也要跟着清
    LaunchedEffect(value) {
        if (input.text != value) {
            input = input.copy(text = value, selection = TextRange(value.length))
        }
    }

    // 光标一闪一闪的,不闪看着太死
    val blink = rememberInfiniteTransition(label = "caret")
    val caretAlpha by blink.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caretAlpha"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // 占位文字和输入框叠一起,这样点字也能点进去
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            BasicTextField(
                value = input,
                onValueChange = {
                    input = it
                    onValueChange(it.text)
                },
                singleLine = true,
                textStyle = TextStyle(
                    color = ink.ink,
                    fontSize = 17.sp,
                    letterSpacing = 1.sp
                ),
                // 光标这块折腾最久,差点就不管它了
            // 系统那个光标先藏起来,下面自己画
                cursorBrush = SolidColor(Color.Transparent),
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                onTextLayout = { layoutResult = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )

            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = ink.inkLight.copy(alpha = 0.7f),
                    fontSize = 17.sp
                )
            }

            // 自己画一根:系统光标比字高,看着不齐
            val result = layoutResult
            if (focused && result != null) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val index = input.selection.end.coerceIn(0, input.text.length)
                    val cursorLeft = result.getCursorRect(index).left
                    val baseline = result.getLineBaseline(0).toFloat()
                    val oneChar = 17.sp.toPx()
                    drawRect(
                        color = ink.cinnabar.copy(alpha = caretAlpha),
                        topLeft = Offset(cursorLeft, baseline - oneChar * 0.88f),
                        size = Size(1.6.dp.toPx(), oneChar)
                    )
                }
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
