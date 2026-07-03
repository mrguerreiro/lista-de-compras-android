package com.wilboor.listacompras.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Campo de texto preenchido com cor de fundo, no estilo do layout de referência.
 * Quando [bordered] é verdadeiro desenha o anel branco/preto do campo "Seu nome".
 */
@Composable
fun FilledField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fill: Color,
    modifier: Modifier = Modifier,
    bordered: Boolean = false,
    textColor: Color = Color.White,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val shape = RoundedCornerShape(16.dp)

    var base = modifier.fillMaxWidth()
    base = if (bordered) {
        base
            .clip(shape)
            .background(Color.White)
            .padding(4.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.Black)
            .padding(3.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(fill)
    } else {
        base.clip(shape).background(fill)
    }

    Box(
        modifier = base.padding(horizontal = 18.dp, vertical = 18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = textColor, fontSize = 22.sp),
            cursorBrush = SolidColor(Color.White),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = textColor.copy(alpha = 0.72f),
                        fontSize = 22.sp
                    )
                }
                inner()
            }
        )
    }
}
