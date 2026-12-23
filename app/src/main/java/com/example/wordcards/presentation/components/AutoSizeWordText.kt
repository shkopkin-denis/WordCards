package com.example.wordcards.presentation.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun AutoSizeWordText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxFontSize: TextUnit = 56.sp,
    minFontSize: TextUnit = 20.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    style: TextStyle = LocalTextStyle.current
) {
    var currentFontSize by remember(text) { mutableStateOf(maxFontSize) }
    var readyToDraw by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier,
        color = if (readyToDraw) color else Color.Transparent,
        fontSize = currentFontSize,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        style = style,
        onTextLayout = { result ->
            if (result.didOverflowWidth && currentFontSize > minFontSize) {
                val nextSize = (currentFontSize.value * 0.9f).sp
                currentFontSize = if (nextSize < minFontSize) minFontSize else nextSize
            } else {
                readyToDraw = true
            }
        }
    )
}
