package com.prototipo.view.section3

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.view.section2.PullToRefreshCustomStyleSample
import com.prototipo.viewModel.MainPsychologistViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlin.text.ifEmpty

@Composable
fun FormPerfilePsic(
    hazeState: HazeState,
    viewModel: MainPsychologistViewModel = hiltViewModel()
) {
    val concurrentUserState by viewModel.concurrentUser.collectAsState()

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

        PullToRefreshCustomStyleSample(
            isRefreshing = false,
            onRefresh = { viewModel.refreshConcurrentUser() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                when (val data = concurrentUserState) {
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Error: ${data.message}",
                                color = Color.Red,
                                fontSize = 16.sp
                            )
                        }
                    }

                    is UiState.Loading -> {
                        LoadingComponent()
                    }

                    is UiState.Success -> {
                        ProfileSection(psychologist = data.data)

                        Spacer(modifier = Modifier.height(32.dp))

                        // Information Fields
                        InformationFields(psychologist = data.data)

                        Spacer(modifier = Modifier.height(25.dp))

                        Card(
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .size(width = 200.dp, height = 50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .clickable{ viewModel.logout() },
                            shape = RoundedCornerShape(25.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Red),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFD93939),
                                                Color(0xFFEE5F5D),
                                            )
                                        )
                                    )
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(com.prototipo.R.drawable.ic_logout),
                                    contentDescription = "Cerrar Sesión",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.padding(4.dp))
                                Text(
                                    text = "Cerrar Sesión",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(65.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileSection(psychologist: User) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Profile Image
        Box(
            modifier = Modifier
                .size(135.dp)
                .padding(0.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(com.prototipo.R.drawable.perfile),
                contentDescription = "Profile",
                modifier = Modifier
                    .size(120.dp),
                tint = Color.Unspecified
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name
        Text(
            text = "${psychologist.firstname} ${psychologist.lastname}",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Specialty
        psychologist.psychologistData?.profession?.ifEmpty { "Especialidad no especificada" }?.let {
            Text(
                text = it,
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun InformationFields(psychologist: User) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InfoField(
            label = "Nombre*",
            value = psychologist.firstname,
            placeholder = "Ingrese el nombre"
        )

        InfoField(
            label = "Apellidos",
            value = psychologist.lastname,
            placeholder = "Apellidos"
        )

        InfoField(
            label = "Correo Electrónico*",
            value = psychologist.email,
            placeholder = "ejemplo@correo.com"
        )

        InfoField(
            label = "Número Telefónico*",
            value = psychologist.phone.ifEmpty { "Número no especificado" },
            placeholder = "+52"
        )

        InfoField(
            label = "Fecha de Nacimiento*",
            value = psychologist.dateBirthdate,
            placeholder = "dd/mm/aaaa"
        )

        InfoField(
            label = "Especialidad*",
            value = psychologist.psychologistData?.profession ?: "Especialidad no especificada",
            placeholder = "Especialidad"
        )

        // Licensia
        InfoField(
            label = "Número de Licensia*",
            value = psychologist.psychologistData?.license ?: "Licensia no especificada",
            placeholder = "Número de Licensia"
        )

        // Años de experiencia
        InfoField(
            label = "Años de Experiencia*",
            value = psychologist.psychologistData?.experience?.toString() ?: "0",
            placeholder = "Años de Experiencia"
        )

        InfoField(
            label = "Biografía",
            value = psychologist.psychologistData?.bio ?: "Biografía no especificada",
            placeholder = "Biografía"
        )

        InfoField(
            label = "Fecha de Registro*",
            value = psychologist.dateRegister,
            placeholder = "dd/mm/aaaa"
        )

    }
}

@Composable
fun InfoField(
    label: String,
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFCECECE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Text(
                text = value.ifEmpty { placeholder },
                fontSize = 16.sp,
                color = if (value.isNotEmpty()) Color.Black else Color.Gray,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}