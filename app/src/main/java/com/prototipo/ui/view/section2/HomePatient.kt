package com.prototipo.view.section2

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.EaseInOutBounce
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush.Companion.horizontalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumh3r.components.drawer.model.CustomDrawerState
import com.bumh3r.components.drawer.model.opposite
import com.prototipo.R
import com.prototipo.ui.components.ButtonComponent.Companion.FontFamily
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.components.TextComponent
import com.prototipo.ui.components.shadow
import com.prototipo.data.model.Note
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.CustomDialog
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.AccentColorBase
import com.prototipo.ui.theme.AccentColorFocus
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextBase
import com.prototipo.viewModel.section2.HomeUserViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun HomePatient(
    hazeState: HazeState,
    drawerState: CustomDrawerState,
    onDrawerClick: (CustomDrawerState) -> Unit,
    homeUserViewModel: HomeUserViewModel = hiltViewModel(),
    onSelectNavigation: (index: Int) -> Unit,
) {
    val user = homeUserViewModel.user.collectAsState()
    val showDialog = remember { mutableStateOf(false) }
    val noteSelect = remember { mutableStateOf<Note?>(null) }
    val indexSelectModal = remember { mutableStateOf(0) }

    if (noteSelect.value != null)
        CustomDialog(
            showDialog = showDialog.value,
            onDismissRequest = {
                showDialog.value = false
                noteSelect.value = null
            }
        ) {
            when (indexSelectModal.value) {
                0 -> {
                    ModalNote(
                        onDismissRequest = {
                            showDialog.value = false
                            noteSelect.value = null
                        },
                        onCommentsClick = {
                            indexSelectModal.value = 1
                        },
                        note = noteSelect.value
                    )
                }

                else -> {
                    ModalComments(
                        onBackRequest = {
                            indexSelectModal.value = 0
                        },
                        onDismissRequest = {
                            showDialog.value = false
                            noteSelect.value = null
                            indexSelectModal.value = 0
                        },
                        note = noteSelect.value!!
                    )
                }
            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .haze(
                hazeState,
                backgroundColor = BackgroundColor,
                tint = BackgroundColor.copy(alpha = .2f),
                blurRadius = 16.dp,
            )
    ) {

        when (val data = user.value) {
            is UiState.Loading -> {
                LoadingComponent()
            }

            is UiState.Success -> {
                PullToRefreshCustomStyleSample(
                    isRefreshing = false,
                    onRefresh = {
                        homeUserViewModel.refreshConcurrentUser()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ContentHomeUser(
                        data,
                        onDrawerClick,
                        drawerState,
                        noteSelect,
                        showDialog,
                        onSelectNavigation
                    )
                }
            }

            is UiState.Error -> {
                // Error
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = data.message ?: "Error desconocido")
                }
            }
        }
    }
}

@Composable
fun ModalComments(
    onBackRequest: () -> Unit,
    onDismissRequest: () -> Unit,
    note: Note
) {
    Column(
        Modifier
            .background(MaterialTheme.colorScheme.background)
    ) {

        var graphicVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { graphicVisible = true }

        AnimatedVisibility(
            visible = graphicVisible,
            enter = expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                expandFrom = Alignment.CenterVertically,
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Comentarios",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.LightGray.copy(alpha = 0.85f))
                )

                if (note.comments.isEmpty()){
                    Text(
                        text = "No hay comentarios disponibles.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        note.comments.forEach { comment ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = comment.comment ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Publicado: ${comment.date}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(Color.LightGray.copy(alpha = 0.85f))
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onBackRequest() }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Volver",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF03A9F4)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDismissRequest() }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cerrar",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF332C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentHomeUser(
    data: UiState.Success<User>,
    onDrawerClick: (CustomDrawerState) -> Unit,
    drawerState: CustomDrawerState,
    noteSelect: MutableState<Note?>,
    showDialog: MutableState<Boolean>,
    onSelectNavigation: (index: Int) -> Unit,
    homeUserViewModel: HomeUserViewModel = hiltViewModel(),
) {
    val listState = homeUserViewModel.listNotes.collectAsState()
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // First Row
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                Icon(
                    modifier = Modifier
                        .width(90.dp)
                        .padding(8.dp)
                        .clip(CircleShape),
                    painter = painterResource(id = R.drawable.user),
                    contentDescription = "Profile",
                    tint = Color.Unspecified,
                )
                Spacer(modifier = Modifier.padding(8.dp))
                Column {
                    Text(
                        "Hola,", style = TextStyle(
                            fontSize = 15.sp
                        )
                    )
                    Text(
                        "${data.data.firstname} ${data.data.lastname}",
                        style = TextStyle(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = { onDrawerClick(drawerState.opposite()) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_menu),
                    contentDescription = "Menu Icon"
                )
            }
        }

        // Items
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row {
                Text(
                    "Notas recientemente", style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Start,
                        color = ColorText
                    ),
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    modifier = Modifier
                        .width(100.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    onClick = { onSelectNavigation(1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = ColorText
                    )
                ) {
                    Text(
                        text = "Ver todos",
                        modifier = Modifier
                            .fillMaxWidth(),
                        style = TextStyle(
                            fontFamily = FontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )
                }

            }

            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (val value = listState.value) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LoadingComponent()
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (value.data.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No hay notas disponibles.", color = Color.Gray)
                                }
                            }
                        } else {
                            items(value.data.size) { index ->
                                if (index == 0) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                CardNote(
                                    modifier = Modifier
                                        .width(130.dp)
                                        .height(150.dp),
                                    title = value.data[index].title,
                                    content = value.data[index].content,
                                    seen = value.data[index].seen
                                ) {
                                    noteSelect.value = value.data[index]
                                    showDialog.value = true
                                }
                                if (index == value.data.size - 1) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = value.message ?: "Error desconocido", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }

        // First Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFD5D5D5), RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    TextComponent("¿Sabías que...?", 19, ColorText, FontWeight.Bold)
                    TextComponent(
                        "Dedicar unos minutos al día a la respiración consciente puede reducir el estrés y mejorar tu bienestar.",
                        11,
                        Color.Gray,
                        FontWeight.Light
                    )
                }
                Icon(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .padding(8.dp)
                        .clip(CircleShape),
                    painter = painterResource(id = R.drawable.ic_health_care),
                    contentDescription = "Profile",
                    tint = Color.Unspecified,
                )
            }
        }

        // Card with shadow and radius
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    Color(0xFF13C985).copy(alpha = 0.5f),
                    borderRadius = 32.dp,
                    offsetX = 0.dp,
                    offsetY = 0.dp,
                    spread = 1.dp,
                    blurRadius = 10.dp
                )
                .clip(RoundedCornerShape(32.dp))
                .background(
                    brush = horizontalGradient(
                        colors = listOf(Color(0xFF13C985), Color(0xE913C985))
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = horizontalGradient(
                            colors = listOf(AccentColor, AccentColorBase)
                        ),
                        alpha = 0.3f
                    )
                    .blur(50.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                TextComponent("Consejo del día", 22, Color.White, FontWeight.Bold)
                TextComponent(
                    "Recuerda tomar unos minutos para respirar profundamente y relajarte. El autocuidado es fundamental para tu bienestar.",
                    15,
                    Color.White,
                    FontWeight.ExtraLight
                )
                Button(
                    onClick = { onSelectNavigation(2) },
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Ver más")
                }
            }
        }

        Spacer(modifier = Modifier.height(55.dp))
    }
}

@Composable
fun ModalNote(
    onDismissRequest: () -> Unit,
    onCommentsClick: () -> Unit = {},
    note: Note? = null,
) {
    Column(
        Modifier
            .background(MaterialTheme.colorScheme.background)
    ) {

        var graphicVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { graphicVisible = true }

        AnimatedVisibility(
            visible = graphicVisible,
            enter = expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                expandFrom = Alignment.CenterVertically,
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                note!!.title?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.LightGray.copy(alpha = 0.85f))
                )

                note.content?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mostrar fecha de creación y visto
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // timestamp to date

                    Text(
                        text = "Creado:\n${note.dateRegister ?: "Sin fecha"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = if (note.seen) "Visto" else "No visto",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (note.seen) Color(0xFF4CAF50) else Color.Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDismissRequest() }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cerrar",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF332C)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCommentsClick() }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Comentarios",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xfffbdf4e)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun CardNote(
    modifier: Modifier = Modifier,
    title: String? = "Title",
    content: String? = "Content",
    seen: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(Modifier.fillMaxSize()) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        // Create transition with pressed state
        val transition = updateTransition(
            targetState = isPressed,
            label = "button_press_transition"
        )

        fun <T> buttonPressAnimation() = tween<T>(
            durationMillis = 60,
            easing = EaseInOutBounce
        )

        val shadowAlpha by transition.animateFloat(
            label = "shadow_alpha",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) 0f else 1f
        }
        val innerShadowAlpha by transition.animateFloat(
            label = "shadow_alpha",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) 1f else 0f
        }


        val blueDropShadowColor = if (seen) Color(0xFFD1EDEA) else Color(0xFFFAA62E)
        val darkBlueDropShadowColor = if (seen) Color(0xFF13C985) else Color(0xFFFAAE52)
        val greyInnerShadowColor1 = if (seen) Color(0xFF9EBCB5) else Color(0xFFF6C879)
        val greyInnerShadowColor2 = if (seen) Color(0xFFD1EDEA) else Color(0xFFF8F8CF)

        val blueDropShadow by transition.animateColor(
            label = "shadow_color",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) Color.Transparent else blueDropShadowColor
        }

        val darkBlueDropShadow by transition.animateColor(
            label = "shadow_color",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) Color.Transparent else darkBlueDropShadowColor
        }

        val innerShadowColor1 by transition.animateColor(
            label = "shadow_color",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) greyInnerShadowColor1
            else greyInnerShadowColor2
        }

        val innerShadowColor2 by transition.animateColor(
            label = "shadow_color",
            transitionSpec = { buttonPressAnimation() }
        ) { pressed ->
            if (pressed) AccentColorFocus
            else (if (seen) AccentColorBase else greyInnerShadowColor2)
        }

        Box(
            Modifier
                .clickable(
                    interactionSource = interactionSource, indication = null
                ) {
                    onClick()
                }
                .then(modifier)
                .align(Alignment.Center)
                .dropShadow(
                    shape = RoundedCornerShape(28.dp),
                    shadow = Shadow(
                        radius = 10.dp,
                        spread = 0.dp,
                        color = blueDropShadow,
                        offset = DpOffset(x = 0.dp, -(2).dp),
                        alpha = shadowAlpha
                    )
                )
                .dropShadow(
                    shape = RoundedCornerShape(28.dp),
                    shadow = Shadow(
                        radius = 10.dp,
                        spread = 0.dp,
                        color = darkBlueDropShadow,
                        offset = DpOffset(x = 2.dp, 6.dp),
                        alpha = shadowAlpha
                    )
                )

                .background(
                    color = Color(0xFFFFFFFF),
                    shape = RoundedCornerShape(28.dp)
                )
                .innerShadow(
                    shape = RoundedCornerShape(28.dp),
                    shadow = Shadow(
                        radius = 8.dp,
                        spread = 4.dp,
                        color = innerShadowColor2,
                        offset = DpOffset(x = 4.dp, 0.dp)
                    )
                )
                .innerShadow(
                    shape = RoundedCornerShape(28.dp),
                    shadow = Shadow(
                        radius = 20.dp,
                        spread = 4.dp,
                        color = innerShadowColor1,
                        offset = DpOffset(x = 4.dp, 0.dp),
                        alpha = innerShadowAlpha
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp, vertical = 12.dp)
            ) {
                title?.let {
                    Text(
                        it,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .align(Alignment.Start)
                    )
                }
                content?.let {
                    Text(
                        it,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        color = ColorTextBase,
                        lineHeight = 12.sp,
                        maxLines = 7,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Start)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullToRefreshCustomStyleSample(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            Indicator(
                modifier = Modifier.align(Alignment.TopCenter),
                isRefreshing = isRefreshing,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                state = state
            )
        },
    ) {
        content()
    }
}