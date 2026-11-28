package com.prototipo.view.section2

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.prototipo.R
import com.prototipo.ui.components.ButtonComponent
import com.prototipo.ui.components.shadow
import com.prototipo.data.model.Note
import com.prototipo.data.model.UiState
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.theme.ColorText
import com.prototipo.ui.theme.ColorTextBase
import com.prototipo.viewModel.MainUserViewModel
import com.prototipo.viewModel.section2.AddNotePatientViewModel

@Composable
fun AddNotePatient(
    viewModel: AddNotePatientViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    var titleNoteState by rememberSaveable { mutableStateOf("") }
    var contentNoteState by rememberSaveable { mutableStateOf("") }
    val isNoteAdded by viewModel.isNoteAdded.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val shape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFefefef), shape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = .8f),
                            Color.White.copy(alpha = .2f),
                        ),
                    ),
                    shape
                )
                .shadow(
                    BackgroundColor.copy(alpha = 0.5f),
                    borderRadius = 16.dp,
                    offsetX = 1.dp,
                    offsetY = 1.dp,
                    spread = 1.dp,
                    blurRadius = 16.dp
                )
        ) {
            when (val data = isNoteAdded) {
                is UiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = data.message ?: "Error desconocido",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Red
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        IconButton(onClick = { onBack() }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Cerrar",
                                tint = Color.Black
                            )
                        }
                    }
                }

                is UiState.Loading<*> -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LoadingComponent()
                    }
                }

                is UiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "¡Nota agregada con éxito!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        IconButton(onClick = { onBack() }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Cerrar",
                                tint = Color.Black
                            )
                        }
                    }
                }

                null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        TransparentNotesTextField(
                            value = titleNoteState,
                            onValueChange = { titleNoteState = it },
                            placeholder = "Título",
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 1,
                            maxLines = 1,
                            textStyle = TextStyle(
                                fontSize = 25.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = androidx.compose.ui.text.input.ImeAction.Done)

                        )

                        Spacer(modifier = Modifier.padding(8.dp))

                        TransparentNotesTextField(
                            value = contentNoteState,
                            onValueChange = { contentNoteState = it },
                            placeholder = "Agregar nota...",
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            maxLines = 10
                        )

                        Spacer(modifier = Modifier.padding(12.dp))

                        ButtonComponent.Button(
                            "Guardar",
                            sizeText = 16,
                            width = 150,
                            radius = 26,
                            event = {

                                if (titleNoteState.isEmpty()) {
                                    Toast.makeText(
                                        context,
                                        "El título no puede estar vacío",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }

                                if (contentNoteState.isEmpty()) {
                                    Toast.makeText(
                                        context,
                                        "La nota no puede estar vacía",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                val note = Note(
                                    title = titleNoteState,
                                    content = contentNoteState
                                )
                                viewModel.addNote(note)
                            },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        IconButton(onClick = { onBack() }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Cerrar",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun TransparentNotesTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Agregar nota...",
    maxLines: Int = 5,
    minLines: Int = 1,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val approxLineHeightDp = 20.dp
    val minHeight = (minLines * approxLineHeightDp.value).dp

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .heightIn(min = minHeight),
        textStyle = textStyle.copy(
            color = ColorText
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        enabled = enabled,
        readOnly = readOnly,
        maxLines = maxLines,
        cursorBrush = SolidColor(Color.Black),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = textStyle.copy(
                            color = ColorTextBase
                        )
                    )
                }
                innerTextField()
            }
        }
    )
}