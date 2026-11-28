package com.prototipo.view.section2

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import com.prototipo.viewModel.MainUserViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.LoadingComponent

@Composable
fun FormRegisterPsicologo(mainUserViewModel: MainUserViewModel = hiltViewModel()) {
    val listState by mainUserViewModel.list_psicologos.collectAsState()
    val selectedPsychologistState by mainUserViewModel.isRegisterPsicologo.collectAsState()

    LaunchedEffect(Unit) {
        mainUserViewModel.getAllPsychologist()
    }

    when (val data = selectedPsychologistState) {
        is UiState.Error -> {
            PullToRefreshCustomStyleSample(
                isRefreshing = false,
                onRefresh = { mainUserViewModel.getAllPsychologist() },
                modifier = Modifier.fillMaxSize()
            ) {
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
            return
        }

        else -> {}
    }

    when (val list = listState) {
        is UiState.Loading -> {
            LoadingComponent()
        }

        is UiState.Success -> {
            PullToRefreshCustomStyleSample(
                isRefreshing = false,
                onRefresh = {
                    mainUserViewModel.getAllPsychologist()
                },
                modifier = Modifier.fillMaxSize()
            ) {
                if (!list.data.isEmpty()) {
                    SelectPsychologistView(
                        psychologists = list.data,
                        onSelect = { uid_psychologist ->
                            mainUserViewModel.selectPsychologist(uid_psychologist)
                        }
                    )
                }else{
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "No hay psicólogos disponibles en este momento.",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Button(onClick = {mainUserViewModel.getAllPsychologist()}) {
                                Text(text = "Refrescar")
                            }
                        }
                    }
                }
            }
        }

        is UiState.Error -> {
            PullToRefreshCustomStyleSample(
                isRefreshing = false,
                onRefresh = {
                    mainUserViewModel.getAllPsychologist()
                },
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Error: ${list.message}")
                }
            }
        }
    }
}

@Composable
fun SelectPsychologistView(
    psychologists: List<User>,
    onSelect: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.Transparent),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Elige a tu psicólogo de confianza",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Selecciona uno de los psicólogos disponibles para comenzar tu proceso de acompañamiento.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        items(psychologists) { user ->
            val data = user.psychologistData
            if (data != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "${user.firstname} ${user.lastname}",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Profesión: ${data.profession ?: "N/A"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Experiencia: ${data.experience} años",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        //Numero de pacientes
                        Text(
                            text = "Pacientes atendidos:" + if (data.patients.size > 0) " ${data.patients.size}" else " Ninguno",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Descripción: ${data.bio ?: "campo vacio"}",
                            style = TextStyle(
                                color = Color.DarkGray,
                                fontWeight = FontWeight.Normal
                            ),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onSelect(user.uid) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Seleccionar")
                        }
                    }
                }
            }
        }
    }
}
