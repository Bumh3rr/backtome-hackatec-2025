package com.prototipo.ui.view.section2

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
import com.prototipo.data.model.Note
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
import com.prototipo.view.section2.CardNote
import com.prototipo.view.section2.ModalComments
import com.prototipo.view.section2.ModalNote
import com.prototipo.view.section2.PullToRefreshCustomStyleSample
import com.prototipo.viewModel.MainPsychologistViewModel
import com.prototipo.viewModel.section2.HomeUserViewModel
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

@Composable
fun NotesPatient(
    hazeState: HazeState,
    viewModel: HomeUserViewModel = hiltViewModel(),
) {
    val concurrentUserState by viewModel.user.collectAsState()
    val showDialog = remember { mutableStateOf(false) }
    val noteSelect = remember { mutableStateOf<Note?>(null) }
    val indexSelectModal = remember { mutableStateOf(0) }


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

        when (val data = concurrentUserState) {
            is UiState.Loading -> {
                LoadingComponent()
            }

            is UiState.Success -> {
                PullToRefreshCustomStyleSample(
                    isRefreshing = false,
                    onRefresh = {
                        viewModel.refreshNotes()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    ContentNotesPatient(
                        onClickNote = { noteUser ->
                            noteSelect.value = noteUser
                            showDialog.value = true
                        },
                        onRefreshNotes = {
                            viewModel.refreshNotes()
                        }
                    )
                }
            }

            is UiState.Error -> {
                PullToRefreshCustomStyleSample(
                    isRefreshing = false,
                    onRefresh = {
                        viewModel.refreshConcurrentUser()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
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
}

@Composable
fun ContentNotesPatient(
    onClickNote: (Note) -> Unit,
    onRefreshNotes: () -> Unit,
    viewModel: HomeUserViewModel = hiltViewModel(),
) {
    val listNoteState by viewModel.listNotes.collectAsState()
    Column(
        modifier = Modifier
            .padding(16.dp)
            .padding(bottom = 55.dp),
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mostrar la información del usuario
        Text(
            "Notas",
            style = TextStyle(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = ColorText
            ),
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "Revisa tus notas",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = ColorText.copy(alpha = 0.7f)
            ),
        )

        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            columns = GridCells.Fixed(2),
        ) {
            when (val list = listNoteState) {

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
                            CardNote(
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(180.dp)
                                    .padding(bottom = 8.dp),
                                title = list.data[index].title,
                                content = list.data[index].content,
                                seen = list.data[index].seen
                            ) {
                                onClickNote(list.data[index])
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
