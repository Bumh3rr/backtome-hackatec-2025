package com.prototipo.ui.components.view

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.data.model.User
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextBase

@Composable
fun CardPatient(
    modifier: Modifier = Modifier,
    patient: User,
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

        val blueDropShadowColor = Color(0x5C007AFF)
        val darkBlueDropShadowColor = Color(0x66007AFF)
        val greyInnerShadowColor1 = Color(0x1A007AFF)
        val greyInnerShadowColor2 = Color(0x1A007AFF)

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
            if (pressed) Color(0x4D007AFF)
            else Color(0x1A007AFF)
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
                    "${patient.firstname} ${patient.lastname}",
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
                    patient.email,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextBase,
                    lineHeight = 12.sp,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Start)
                )
                Text(
                    patient.phone ?: "Teléfono no proporcionado",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextBase,
                    lineHeight = 12.sp,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Start)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    patient.patientData?.date_register ?: "Fecha de registro desconocida",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Normal,
                    color = ColorTextBase,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun ModalPatient(
    onDismissRequest: () -> Unit,
    patient: User,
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
                    text = "Paciente: ${patient.firstname}",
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
                    text = "Nombre: ${patient.firstname}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = "Apellidos: ${patient.lastname}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = "Email: ${patient.email}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = "Teléfono: ${patient.phone ?: "No proporcionado"}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Text(
                    text = "Fecha de registro:\n${patient.patientData?.date_register ?: "Desconocida"}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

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
                }
            }
        }
    }
}