package com.prototipo.view.section3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.R
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.UiState
import com.prototipo.data.model.User
import com.prototipo.ui.components.ButtonComponent.Companion.FontFamily
import com.prototipo.ui.components.CustomDialog
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.components.TextComponent
import com.prototipo.ui.components.view.CardNoteUser
import com.prototipo.ui.components.view.CardPatient
import com.prototipo.ui.components.view.ModalNoteUserAddComent
import com.prototipo.ui.components.view.ModalNoteUser
import com.prototipo.ui.components.view.ModalPatient
import com.prototipo.ui.components.view.ModalPredictionView
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextBase
import com.prototipo.view.section2.PullToRefreshCustomStyleSample
import com.prototipo.viewModel.MainPsychologistViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun HomePsychologist(
    hazeState: HazeState,
    viewModel: MainPsychologistViewModel = hiltViewModel(),
    onSelect: (Int) -> Unit
) {
    val concurrentUserState by viewModel.concurrentUser.collectAsState()
    val listPatientState by viewModel.listPatient.collectAsState()
    val listNoteUserState by viewModel.listNoteUser.collectAsState()
    val predictionState by viewModel.prediction.collectAsState()
    val addCommentState by viewModel.addComment.collectAsState()

    val showDialogPatient = remember { mutableStateOf(false) }
    val patientSelect = remember { mutableStateOf<User?>(null) }
    val showDialogNoteUser = remember { mutableStateOf(false) }
    val noteUserSelect = remember { mutableStateOf<NoteUser?>(null) }
    val index = remember { mutableStateOf(-1) }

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
        if (noteUserSelect.value != null)
            CustomDialog(
                showDialog = showDialogNoteUser.value,
                onDismissRequest = {
                    viewModel.setSeenNote(
                        noteUserSelect.value!!.note?.uid,
                        noteUserSelect.value!!.note?.seen
                    )
                    showDialogNoteUser.value = false
                    noteUserSelect.value = null
                    index.value = -1
                }
            ) {
                when (index.value) {
                    0 -> {
                        ModalNoteUserAddComent(
                            onBack = {
                                index.value = -1
                            },
                            noteUser = noteUserSelect.value!!,
                            addCommentState = addCommentState,
                            onSendComment = { comment, onSuccess ->
                                viewModel.addCommentNote(
                                    uid = noteUserSelect.value!!.note?.uid ?: "",
                                    comment = comment,
                                    onSuccess = onSuccess
                                )
                            }
                        )
                    }

                    1 -> {
                        ModalPredictionView(
                            predictionState = predictionState,
                            onBack = {
                                index.value = -1
                            }
                        )
                    }

                    else -> {
                        ModalNoteUser(
                            onClose = {
                                viewModel.setSeenNote(
                                    noteUserSelect.value!!.note?.uid,
                                    noteUserSelect.value!!.note?.seen
                                )
                                showDialogNoteUser.value = false
                                noteUserSelect.value = null
                            },
                            noteUser = noteUserSelect.value!!,
                            onClickSelect = { selectIndex ->
                                if (selectIndex == 1) {
                                    viewModel.loadPrediction(
                                        noteUserSelect.value!!.note?.content ?: ""
                                    )
                                }
                                index.value = selectIndex
                            }
                        )
                    }
                }
            }

        if (patientSelect.value != null)
            CustomDialog(
                showDialog = showDialogPatient.value,
                onDismissRequest = {
                    showDialogPatient.value = false
                    patientSelect.value = null
                }
            ) {
                ModalPatient(
                    onDismissRequest = {
                        showDialogPatient.value = false
                        patientSelect.value = null
                    },
                    patient = patientSelect.value!!
                )
            }

        when (val data = concurrentUserState) {
            is UiState.Loading -> {
                LoadingComponent()
            }

            is UiState.Success -> {
                PullToRefreshCustomStyleSample(
                    isRefreshing = false,
                    onRefresh = {
                        viewModel.refreshConcurrentUser()
                        viewModel.refreshPatients()
                        viewModel.refreshNoteUser()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ContentHomePsychologist(
                        listPatientState = listPatientState,
                        listNoteUserState = listNoteUserState,
                        concurrentUser = data.data,
                        onSelect = onSelect,
                        onClickPatient = { user ->
                            patientSelect.value = user
                            showDialogPatient.value = true
                        },
                        onClickNoteUser = { noteUser ->
                            noteUserSelect.value = noteUser
                            showDialogNoteUser.value = true
                        },
                        refreshPatients = { viewModel.refreshPatients() },
                        refreshNotesUser = { viewModel.refreshNoteUser() }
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
fun ContentHomePsychologist(
    listPatientState: UiState<List<User>>,
    listNoteUserState: UiState<List<NoteUser>>,
    concurrentUser: User,
    onSelect: (selectIndex: Int) -> Unit,
    onClickPatient: (user: User) -> Unit,
    onClickNoteUser: (noteUser: NoteUser) -> Unit = {},
    refreshPatients: () -> Unit,
    refreshNotesUser: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .background(Color.White, shape = RoundedCornerShape(26.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE0E0E0).copy(alpha = 0.2f),
                            Color(0xFFE0E0E0).copy(alpha = 0.85f),
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        "Hola,", style = TextStyle(
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        "${concurrentUser.firstname} ${concurrentUser.lastname}",
                        style = TextStyle(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "Bienvenido a BackToMe", style = TextStyle(
                            fontSize = 11.sp,
                            color = ColorTextBase
                        )
                    )
                }
                Icon(
                    modifier = Modifier
                        .size(90.dp)
                        .padding(10.dp)
                        .clip(CircleShape),
                    painter = painterResource(id = R.drawable.user_2),
                    contentDescription = "Profile",
                    tint = Color.Unspecified,
                )
            }
        }

        // Sección de Pacientes agregados recientemente
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            // Label de "Pacientes agregados recientemente" y botón "Ver todos"
            Row {
                Text(
                    "Pacientes agregados recientemente", style = TextStyle(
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
                    onClick = { onSelect(2) },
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

            // Lista de Cards de Pacientes agregados recientemente
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (val list = listPatientState) {

                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Cargando pacientes...",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (list.data.isEmpty()) {
                            item {
                                Text(
                                    "No hay pacientes agregados recientemente.",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        } else {
                            items(list.data.size) { index ->
                                if (index == 0) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                CardPatient(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(150.dp),
                                    patient = list.data[index]
                                ) {
                                    onClickPatient(list.data[index])
                                }
                                if (index == list.data.size - 1) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Error al cargar pacientes.",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                                IconButton(onClick = refreshPatients) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh",
                                        tint = ColorText
                                    )
                                }
                            }
                        }
                    }

                }
            }
        }

        // Sección de Perfil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.55f),RoundedCornerShape(32.dp))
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
                    TextComponent("Perfil", 19, ColorText, FontWeight.Bold)
                    TextComponent(
                        "Administra tu información personal y profesional",
                        11,
                        Color.Gray,
                        FontWeight.Light
                    )
                    // Boton para ir a la sección de perfil
                    Button(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        onClick = { onSelect(3) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD5D4D4),
                            contentColor = ColorText
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Ir a perfil",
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
                Icon(
                    modifier = Modifier
                        .weight(0.6f)
                        .size(80.dp),
                    imageVector = Icons.Default.Person,
                    tint = Color(0xFF464D61).copy(alpha = 0.7f),
                    contentDescription = "Profile"
                )
            }
        }

        // Sección de Notas enviadas recientemente
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            // Label de "Notas enviadas recientemente" y botón "Ver todas"
            Row {
                Text(
                    "Notas enviadas recientemente", style = TextStyle(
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
                    onClick = { onSelect(1) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = ColorText
                    )
                ) {
                    Text(
                        text = "Ver todas",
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

            // Lista de Cards de Notas enviadas recientemente
            LazyHorizontalGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                rows = GridCells.Fixed(2),
            ) {
                when (val list = listNoteUserState) {

                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Cargando notas...",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (list.data.isEmpty()) {
                            item {
                                Text(
                                    "No hay notas enviadas recientemente.",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        } else {
                            items(list.data.size) { index ->
                                CardNoteUser(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(150.dp),
                                    noteUser = list.data[index]
                                ) {
                                    onClickNoteUser(list.data[index])
                                }
                            }
                        }
                    }

                    is UiState.Error -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Error al cargar las notas.",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        color = ColorText
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                                IconButton(onClick = refreshNotesUser) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh",
                                        tint = ColorText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(65.dp))

    }
}
