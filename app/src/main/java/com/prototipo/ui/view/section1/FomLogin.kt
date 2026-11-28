package com.prototipo.view.section1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.R
import com.prototipo.ui.components.ButtonComponent
import com.prototipo.ui.components.ButtonComponent.Companion.FontFamily
import com.prototipo.ui.components.NoteMarkTextField
import com.prototipo.ui.components.TextComponent
import com.prototipo.ui.components.clearFocusOnTap
import com.prototipo.data.model.AuthState
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorTextBase
import com.prototipo.viewModel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel,onRegister: () -> Unit) {
    var email by remember { mutableStateOf("manu4op@gmail.com") }
    var password by remember { mutableStateOf("123456") }
    val authState by viewModel.authState.collectAsState()

    var shape = RoundedCornerShape(
        topStart = 26.dp,
        topEnd = 26.dp
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AccentColor),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_backtome),
            contentDescription = "Login Image",
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.CenterHorizontally)
                .padding(top = 20.dp),
            contentScale = ContentScale.FillBounds
        )
        Box(
            modifier = Modifier
                .background(BackgroundColor, shape = shape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE0E0E0).copy(alpha = 0.2f),
                            Color(0xFFE0E0E0).copy(alpha = 0.85f),
                        )
                    ),
                    shape = shape
                ).clearFocusOnTap()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top)
            ) {
                TextComponent(stringResource(R.string.login_name), size = 33, fontWeight = FontWeight.Bold)

                TextComponent(stringResource(R.string.login_description),
                    size = 11, fontWeight = FontWeight.Light, color = ColorTextBase )

                Spacer(modifier = Modifier.height(8.dp))

                NoteMarkTextField(
                    text = email,
                    onValueChange = { email = it },
                    label = "Correo Electronico",
                    hint = "Email",
                    isInputSecret = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp)
                )

                NoteMarkTextField(
                    text = password,
                    onValueChange = { password = it },
                    label = "Contraseña",
                    hint = "Password",
                    isInputSecret = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp)
                )

                Spacer(modifier = Modifier.padding(5.dp))

                when (authState) {
                    is AuthState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = AccentColor
                        )
                    }
                    is AuthState.Error -> {
                        Text(
                            text = (authState as AuthState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                        ButtonComponent.Button(
                            stringResource(id = R.string.login),
                            event = { viewModel.signIn(email,password) },
                            width = 280,
                            sizeText = 16,
                            radius = 26,
                        )
                    }
                    else -> {
                        ButtonComponent.Button(
                            stringResource(id = R.string.login),
                            event = { viewModel.signIn(email,password) },
                            width = 280,
                            sizeText = 16,
                            radius = 26,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextComponent(
                        stringResource(id = R.string.not_have_account),
                        size = 12,
                        fontWeight = FontWeight.Light
                    )

                    TextButton(
                        onClick = { onRegister() },
                        contentPadding = PaddingValues(5.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color.Transparent
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.created_account),
                            style = TextStyle(
                                fontFamily = FontFamily,
                                fontSize = 12.sp,
                                color = AccentColor,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )
                    }

                }

                Spacer(modifier = Modifier.weight(1f))
                TextComponent(
                    stringResource(id = R.string.luminyx),
                    size = 12,
                    fontWeight = FontWeight.Light,
                    color = ColorTextBase
                )
            }
        }
    }
}
