package com.prototipo.ui.components.view

import android.widget.Toast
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.UiState
import com.prototipo.ui.components.clearFocusOnTap
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.AccentColorBase
import com.prototipo.ui.theme.AccentColorFocus
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextBase

@Composable
fun ModalNoteUserAddComent(
    onBack: () -> Unit,
    noteUser: NoteUser,
    addCommentState: UiState<Unit>?,
    onSendComment: (comment:String, onSuccess:()->Unit) -> Unit
) {
    var comment by remember { mutableStateOf("") }
    var graphicVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    LaunchedEffect(Unit) { graphicVisible = true }

    Column(
        Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        AnimatedVisibility(
            visible = graphicVisible,
            enter = expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                expandFrom = Alignment.CenterVertically,
            )
        ) {
            when (addCommentState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Agregando comentario...",
                                color = AccentColorFocus,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            CircularProgressIndicator(
                                color = AccentColor
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Comentario agregado exitosamente :)",
                            color = AccentColorFocus,
                            modifier = Modifier.padding(bottom = 8.dp)
                                .align(Alignment.Center)
                        )
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = addCommentState.message ?: "Error desconocido",
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                null -> {
                    Column(modifier = Modifier.clearFocusOnTap()) {
                        Text(
                            text = "Agregar comentario a la nota de: ${noteUser.user?.firstname ?: "Nombre no definido"}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = noteUser.note?.title ?: "Título no definido",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Comentario",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )

                        androidx.compose.material3.OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            placeholder = { Text("Escribe tu comentario...") },
                            maxLines = 5
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.height(IntrinsicSize.Min)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onBack() }
                                    .weight(1f)
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Volver",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF332C)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (comment.isEmpty()){
                                            Toast.makeText(context,"El comentario no puede estar vacío",Toast.LENGTH_SHORT).show()
                                            return@clickable
                                        }
                                        onSendComment(comment){ comment = "" }
                                    }
                                    .weight(1f)
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Enviar",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}


@Composable
fun ModalNoteUser(
    onClose: () -> Unit,
    noteUser: NoteUser,
    onClickSelect: (Int) -> Unit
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

                Text(
                    text = "Nota de: ${noteUser.user?.firstname ?: "Nombre no definido"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .background(Color.LightGray.copy(alpha = 0.85f))
                )

                Text(
                    text = noteUser.note?.title ?: "Título no definido",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = noteUser.note?.content ?: "Contenido no definido",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Mostrar fecha de creación
                Text(
                    text = "Creado:\n${noteUser.note?.dateRegister ?: "Sin fecha"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Row(
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onClose()
                                onClickSelect(-1)
                            }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Cerrar",
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                textAlign = TextAlign.Center
                            ),
                            color = Color(0xFFFF332C)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClickSelect(0) }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Comentar",
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                textAlign = TextAlign.Center
                            ),
                            color = Color(0xFFF8DB1A)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClickSelect(1) }
                            .weight(1f)
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Examinar",
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                textAlign = TextAlign.Center
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun CardNoteUser(
    modifier: Modifier = Modifier,
    noteUser: NoteUser,
    onClick: () -> Unit = {}
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(5.dp)
    ) {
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

        val seen = noteUser.note?.seen ?: false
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

                Text(
                    text = noteUser.user?.firstname ?: "Nombre no definido",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraLight,
                    color = ColorText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .align(Alignment.Start)
                )

                Text(
                    text = noteUser.note?.title ?: "Título no definido",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .align(Alignment.Start)
                )
                Text(
                    text = noteUser.note?.content ?: "",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextBase,
                    lineHeight = 12.sp,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Start)
                )
            }
        }
    }
}