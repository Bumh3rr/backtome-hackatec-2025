package com.prototipo.view.section2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.viewModel.AuthViewModel
import com.prototipo.viewModel.MainUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPsychologistFromPatient(
    mainUserViewModel: MainUserViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val psychologistState by mainUserViewModel.selectedPsychologist.collectAsState()
    val patientCurrentUser by authViewModel.userState.collectAsState()

    LaunchedEffect(Unit) {
        mainUserViewModel.getPsychologist()
    }

    PullToRefreshCustomStyleSample(
        isRefreshing = false,
        onRefresh = { mainUserViewModel.getPsychologist() },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp)
                .padding(24.dp)
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) {

            when (val data = psychologistState) {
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

                    Spacer(modifier = Modifier.height(32.dp))

                    when (val data = patientCurrentUser) {
                        is UiState.Success -> {
                            // Mostrar la fecha que esta asociado al psicologo
                            InfoField(
                                label = "Fecha que te asociaste con el psicólogo",
                                value = data.data.patientData?.date_register.orEmpty(),
                                placeholder = "Fecha no especificada"
                            )
                        }

                        else -> {}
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
            label = "Especialidad*",
            value = psychologist.psychologistData?.profession ?: "Especialidad no especificada",
            placeholder = "Especialidad"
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
