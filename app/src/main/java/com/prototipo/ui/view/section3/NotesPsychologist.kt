package com.prototipo.ui.view.section3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.data.model.NoteUser
import com.prototipo.data.model.UiState
import com.prototipo.ui.components.CustomDialog
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.components.view.CardNoteUser
import com.prototipo.ui.components.view.ModalNoteUser
import com.prototipo.ui.components.view.ModalNoteUserAddComent
import com.prototipo.ui.components.view.ModalPredictionView
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText
import com.prototipo.view.section2.PullToRefreshCustomStyleSample
import com.prototipo.viewModel.MainPsychologistViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun NotesPsychologist(
    hazeState: HazeState,
    viewModel: MainPsychologistViewModel = hiltViewModel(),
) {
    val concurrentUserState by viewModel.concurrentUser.collectAsState()
    val listNoteUserState by viewModel.listNoteUser.collectAsState()
    val predictionState by viewModel.prediction.collectAsState()
    val addCommentState by viewModel.addComment.collectAsState()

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

        when (val data = concurrentUserState) {
            is UiState.Loading -> {
                LoadingComponent()
            }

            is UiState.Success -> {
                PullToRefreshCustomStyleSample(
                    isRefreshing = false,
                    onRefresh = {
                        viewModel.refreshConcurrentUser()
                        viewModel.refreshNoteUser()

                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ContentNotesPsychologist(
                        listNoteUserState = listNoteUserState,
                        onClickNoteUser = { noteUser ->
                            noteUserSelect.value = noteUser
                            showDialogNoteUser.value = true
                        },
                        onRefreshNotes = {
                            viewModel.refreshNoteUser()
                        }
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
fun ContentNotesPsychologist(
    listNoteUserState: UiState<List<NoteUser>>,
    onClickNoteUser: (NoteUser) -> Unit,
    onRefreshNotes: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .padding(bottom = 55.dp),
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mostrar la información del usuario
        Text(
            "Notas de tus pacientes",
            style = TextStyle(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ColorText
            ),
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "Revisa y gestiona las notas enviadas por tus pacientes",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = ColorText.copy(alpha = 0.7f)
            ),
        )

        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            columns = GridCells.Fixed(2),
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
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        items(list.data.size) { index ->
                            CardNoteUser(
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(180.dp)
                                    .padding(bottom = 8.dp),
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
                            IconButton(onClick = onRefreshNotes) {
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
}

