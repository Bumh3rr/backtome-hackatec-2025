package com.prototipo.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumh3r.components.drawer.model.CustomDrawerState
import com.bumh3r.components.drawer.model.opposite
import com.prototipo.R
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText
import com.prototipo.utils.MyFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarComponent(text:String,onDrawerClick: (drawerState: CustomDrawerState) -> Unit, drawerState: CustomDrawerState) {
    TopAppBar(
        title = { Text(text = text, style = TextStyle(fontFamily = MyFontFamily.fonts, fontSize = 19.sp, fontWeight = FontWeight.Bold)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BackgroundColor,
            titleContentColor = ColorText
        ),
        modifier = Modifier
            .padding(8.dp)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC4C3C3).copy(alpha = 0.4f),
                        Color(0xFFC4C3C3).copy(alpha = 0.8f)
                    ),
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        navigationIcon = {
            IconButton(onClick = { onDrawerClick(drawerState.opposite()) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_menu),
                    contentDescription = "Menu Icon",
                    tint = Color.Black
                )
            }
        }
    )
}