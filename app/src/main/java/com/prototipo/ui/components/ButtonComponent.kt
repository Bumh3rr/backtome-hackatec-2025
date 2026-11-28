package com.prototipo.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.ui.theme.BackgroundColorButton
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextButton
import com.prototipo.utils.MyFontFamily

class ButtonComponent {
    companion object {
        val FontFamily = MyFontFamily.fonts
        @Composable
        fun ButtonTransparent(
            str: String = "None",
            event: () -> Unit = {},
            modifierEnter: Modifier = Modifier,
            width: Int = 150,
            height: Int = 48,
            sizeText: Int = 14,
            radius: Int = 8,
            color: Color = ColorText,
        ) {
            androidx.compose.material3.Button(
                modifier = Modifier
                    .width(width.dp)
                    .height(height.dp)
                    .clip(RoundedCornerShape(radius.dp))
                    .then(modifierEnter),
                onClick = { event() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = color
                )
            ) {
                Text(
                    text = str,
                    modifier = Modifier
                        .fillMaxWidth(),
                    style = TextStyle(
                        fontFamily = FontFamily,
                        fontSize = sizeText.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        @Composable
        fun Button(
            str: String = "None",
            event: () -> Unit = {},
            modifierEnter: Modifier = Modifier,
            width: Int = 220,
            height: Int = 48,
            sizeText: Int = 14,
            radius: Int = 8,
            shadow: Int = 4,
            background: Color = BackgroundColorButton,
            colorText: Color = ColorTextButton,
        ) {
            androidx.compose.material3.Button(
                modifier = Modifier
                    .width(width.dp)
                    .height(height.dp)
                    .shadow(shadow.dp, RoundedCornerShape(radius.dp))
                    .clip(RoundedCornerShape(radius.dp))
                    .then(modifierEnter),
                onClick = { event() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = background,
                    contentColor = colorText
                )
            ) {
                Text(
                    text = str,
                    style = TextStyle(
                        fontFamily = FontFamily,
                        fontSize = sizeText.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                )
            }
        }
    }
}