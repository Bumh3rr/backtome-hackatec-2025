package com.prototipo.view.section2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.AccentColorBase
import com.prototipo.viewModel.AuthViewModel
import com.prototipo.viewModel.MainUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAccountPatient(
    authViewModel: AuthViewModel = hiltViewModel(),
    mainUserViewModel: MainUserViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.userState.collectAsState()
    val psychologistState by mainUserViewModel.selectedPsychologist.collectAsState()

    LaunchedEffect(Unit) {
        mainUserViewModel.getPsychologist()
    }

    PullToRefreshCustomStyleSample(
        isRefreshing = false,
        onRefresh = {
            authViewModel.getCurrentUser()
            mainUserViewModel.getPsychologist()
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {

            when (val data = currentUser) {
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
                    // Profile Section
                    UserProfileSection(
                        user = data.data,
                        psychologist = if (psychologistState is UiState.Success) (psychologistState as UiState.Success).data else null
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Information Fields
                    UserInformationFields(
                        user = data.data,
                        psychologist = if (psychologistState is UiState.Success) (psychologistState as UiState.Success).data else null
                    )

                }
            }
        }
    }
}


@Composable
fun UserProfileSection(user: User, psychologist: User?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Profile Image
        Icon(
            painter = painterResource(id = com.prototipo.R.drawable.perfile_user),
            contentDescription = "Profile",
            modifier = Modifier
                .size(130.dp)
                .padding(4.dp)
                .clip(CircleShape),
            tint = Color.Unspecified
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Name
        Text(
            text = "${user.firstname} ${user.lastname}",
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Assigned Psychologist
        if (psychologist != null) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AccentColorBase.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = "Psicólogo: ${psychologist.firstname} ${psychologist.lastname}",
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = AccentColor,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun UserInformationFields(user: User, psychologist: User?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        UserInfoField(
            label = "Nombre*",
            value = user.firstname,
            placeholder = "Ingrese su nombre"
        )

        UserInfoField(
            label = "Apellidos",
            value = user.lastname,
            placeholder = "Apellidos"
        )

        UserInfoField(
            label = "Fecha de Nacimiento*",
            value = user.dateBirthdate,
            placeholder = "DD/MM/AAAA",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Calendar",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        )

        UserInfoField(
            label = "Número Telefónico*",
            value = user.phone,
            placeholder = "+52"
        )

        UserInfoField(
            label = "Correo Electrónico*",
            value = user.email,
            placeholder = ""
        )

        UserInfoField(
            label = "Fecha de Registro",
            value = user.dateRegister,
            placeholder = "Fecha de registro"
        )

        UserInfoField(
            label = "Psicólogo Asignado",
            value = if (psychologist != null) "${psychologist.firstname} ${psychologist.lastname}" else "",
            placeholder = "Sin asignar"
        )
    }
}

@Composable
fun UserInfoField(
    label: String,
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leadingIcon?.let {
                    it()
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Text(
                    text = value.ifEmpty { placeholder },
                    fontSize = 16.sp,
                    color = if (value.isNotEmpty()) Color.Black else Color.Gray,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun UpdateButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentColor
        )
    ) {
        Text(
            text = "Actualizar",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Preview(showBackground = true)
@Composable
fun InformacionUsuarioPreview() {

}