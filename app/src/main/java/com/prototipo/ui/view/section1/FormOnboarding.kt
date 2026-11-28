package com.prototipo.view.section1

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.prototipo.R
import com.prototipo.ui.components.ButtonComponent
import com.prototipo.nav.NavItem
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.viewModel.OnboardingViewModel
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(nav: NavHostController, viewModel: OnboardingViewModel = viewModel()) {
    val show = viewModel.showOnboarding.collectAsState()

    if (show.value) {
        OnboardingContent(
            onFinish = {
                viewModel.finishOnboarding()
                nav.navigate(NavItem.login.route) {
                    popUpTo(NavItem.onboarding.route) {
                        inclusive = true
                    }
                }
            }
        )
    } else {
        //nav.navigate(NavItem.Login.route)
    }
}

@Composable
fun OnboardingContent(onFinish: () -> Unit) {
    val animations = listOf(
        R.drawable.welcome1, R.drawable.welcome2, R.drawable.welcome3, R.drawable.welcome4
    )

    val title = listOf(
        "¡Bienvenido!",
        "Análisis Inteligente de Textos",
        "Privacidad y Ética Clínica",
        "Comienza tu viaje con nosotros"
    )

    val description = listOf(
        "Detección rápida de señales emocionales.",
        "Sube notas; genera reportes interpretativos listos para tu proxima sesión.",
        "Protegemos los datos con protocolos éticos y seguridad avanzada.",
        "¡Vamos allá! Crea tu perfil en un minuto y descubre lo que las notas dicen de ti. Empieza gratis y sin compromiso."
    )

    val pagerState = rememberPagerState(pageCount = { animations.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 10.dp)
            .background(BackgroundColor),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.wrapContentSize()
        ) { currentPage ->
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .wrapContentSize()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Image(
                    painter = painterResource(id = animations[currentPage]),
                    contentDescription = "Onboarding Image",
                    modifier = Modifier.aspectRatio(9 / 6f)
                )
                Spacer(Modifier.height(15.dp))

                Text(
                    text = title[currentPage],
                    textAlign = TextAlign.Center,
                    lineHeight = 45.sp,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description[currentPage],
                    modifier = Modifier.padding(top = 15.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 20.sp
                )
            }

        }

        Spacer(modifier = Modifier.weight(1f))
        PageIndicator(
            pageCount = animations.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.padding(16.dp)
        )
        ButtonSection(
            pagerState = pagerState,
            onFinish = onFinish,
            size = animations.size
        )
    }
}

@Composable
fun ButtonSection(pagerState: PagerState, onFinish: () -> Unit, size: Int) {
    val scope = rememberCoroutineScope()
    Row(modifier = Modifier.padding(16.dp)) {
        if (pagerState.currentPage != size - 1) {
            ButtonComponent.ButtonTransparent("Saltar", width = 95, event = {
                scope.launch {
                    val skip = pagerState.pageCount - 1
                    pagerState.animateScrollToPage(skip)
                }
            })
            Spacer(modifier = Modifier.width(10.dp))
            ButtonComponent.Button(
                "Siguiente",
                event = {
                    scope.launch {
                        val next = pagerState.currentPage + 1
                        if (next >= 0) {
                            pagerState.animateScrollToPage(next)
                        }
                    }
                },
                sizeText = 16, radius = 26,
            )
        } else {
            ButtonComponent.Button("Empezar", event = { onFinish() }, sizeText = 16, radius = 26,width = 210)
        }
    }
}

@Composable
fun createdCardOption(isSelect: Boolean) {
    val width = animateDpAsState(targetValue = if (isSelect) 50.dp else 20.dp)
    val backgroundColor = if (isSelect) AccentColor else Color.White
    Box(
        modifier = Modifier
            .width(width.value)
            .height(20.dp)
            .padding(5.dp)
            .shadow(2.dp, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
    ) {
    }
}

@Composable
fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(pageCount) { index ->
            createdCardOption(isSelect = index == currentPage)
            if (index < pageCount - 1) {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}