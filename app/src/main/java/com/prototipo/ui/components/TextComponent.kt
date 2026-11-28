package com.prototipo.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.prototipo.ui.theme.ColorText
import com.prototipo.utils.MyFontFamily

@Composable
fun TextComponent(
    str: String,
    size: Int = 14,
    color: Color = ColorText,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight : Float = 20f,
    modifier: Modifier = Modifier
) {
    Text(
        str,
        //maxLines = 1, // Este es para que si es muy largo no se pase de la linea
        //overflow = TextOverflow.Ellipsis, //Este es para que si es muy largo salga ...
        style = TextStyle(
            fontSize = size.sp,
            color = color,
            fontWeight = fontWeight,
            fontFamily = MyFontFamily.fonts
        ), modifier = Modifier.then(modifier)
    )
}