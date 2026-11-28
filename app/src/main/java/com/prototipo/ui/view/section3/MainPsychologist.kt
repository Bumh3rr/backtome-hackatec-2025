package com.prototipo.view.section3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prototipo.R
import com.prototipo.ui.components.BottomNavigationBar
import com.prototipo.ui.components.RioBottomNavItemData
import com.prototipo.ui.components.instancesButtons
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.view.section3.NotesPsychologist
import com.prototipo.ui.view.section3.PatientPsychologist
import dev.chrisbanes.haze.HazeState

@Composable
fun MainPsychologist() {
    val itemsmIcon = LinkedHashMap<String, Int>()
    itemsmIcon.put("Principal", R.drawable.home)
    itemsmIcon.put("Notas", R.drawable.ic_notes)
    itemsmIcon.put("Pacientes", R.drawable.ic_people)
    itemsmIcon.put("Perfil", R.drawable.ic_perfile)

    var selectedIndex = rememberSaveable { mutableIntStateOf(0) }
    val buttons = instancesButtons(itemsmIcon, selectedIndex)
    val hazeState = remember { HazeState() }

    MainContent(
        modifier = Modifier
            .background(color = BackgroundColor),
        hazeState = hazeState,
        buttonsNavigationBar = buttons,
        selectedIndex = selectedIndex
    )
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    buttonsNavigationBar: List<RioBottomNavItemData>,
    selectedIndex: MutableIntState,
    hazeState: HazeState
) {
    Scaffold(
        modifier = modifier,
        bottomBar = { BottomNavigationBar(buttonsNavigationBar, hazeState) },
        containerColor = BackgroundColor
    ) { paddingValues ->
        showFormSelect(
            paddingValues,
            selectedIndex,
            hazeState
        )
    }
}

@Composable
fun showFormSelect(
    values: PaddingValues,
    selectedIndex: MutableIntState,
    hazeState: HazeState
) {
    when (selectedIndex.value) {
        0 -> HomePsychologist(hazeState){ index -> selectedIndex.intValue = index }
        1 -> NotesPsychologist(hazeState)
        2 -> PatientPsychologist(hazeState)
        3 -> FormPerfilePsic(hazeState)
    }
}

