package com.prototipo.view.section1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.prototipo.R
import com.prototipo.ui.components.TextComponent
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText

@Preview(showBackground = true)
@Composable
fun FormRegisterSuccess(onHomeClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .wrapContentSize(Alignment.Center)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.success)
            )
            LottieAnimation(
                composition,
                iterations = 1,
                modifier = Modifier.size(200.dp)
            )
            TextComponent(
                "Registration Successful",
                size = 24,
                fontWeight = FontWeight.Bold,
                color = ColorText
            )
            TextComponent(
                "Thank you for registering!",
                size = 16,
                color = Color.Gray
            )
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(1500)
                onHomeClick()
            }
        }
    }
}