package com.prototipo.view.section2

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bumh3r.components.drawer.CustomDrawer
import com.bumh3r.components.drawer.model.CustomDrawerState
import com.bumh3r.components.drawer.model.NavigationItem
import com.bumh3r.components.drawer.model.isOpened
import com.prototipo.R
import com.prototipo.ui.components.BottomNavigationBar
import com.prototipo.ui.components.RioBottomNavItemData
import com.prototipo.ui.components.TopBarComponent
import com.prototipo.ui.components.instancesButtons
import com.prototipo.data.model.UiState
import com.prototipo.ui.components.LoadingComponent
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.AccentColorBase
import com.prototipo.ui.theme.BackgroundColor
import com.prototipo.ui.view.section2.NotesPatient
import com.prototipo.utils.coloredShadow
import com.prototipo.viewModel.MainUserViewModel
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

@Composable
fun MainPatient(
    mainUserViewModel: MainUserViewModel = hiltViewModel(),
    logout: () -> Unit
) {
    val isSelect by mainUserViewModel.isRegisterPsicologo.collectAsState()
    val toastMessage by mainUserViewModel.toastMessage.collectAsState()
    val selectAddNote = remember { mutableStateOf(false) }
    val context = LocalContext.current

    toastMessage?.let { message ->
        LaunchedEffect(message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            mainUserViewModel.showToast(null) // Limpiar el evento
        }
    }

    when (val data = isSelect) {
        is UiState.Loading -> {
            LoadingComponent()
            return
        }

        is UiState.Success -> {
            if (!data.data) {
                FormRegisterPsicologo()
                return
            }
        }

        else -> {}
    }

    val itemsmIcon = LinkedHashMap<String, Int>()
    itemsmIcon.put("Principal", R.drawable.home)
    itemsmIcon.put("Notas", R.drawable.ic_notes)
    itemsmIcon.put("Noticias", R.drawable.ic_news)

    var selectedIndex = rememberSaveable { mutableIntStateOf(0) }
    val buttons = instancesButtons(itemsmIcon, selectedIndex)
    val hazeState = remember { HazeState() }
    var drawerState by remember { mutableStateOf(CustomDrawerState.Closed) }
    var selectedNavigationItem by remember { mutableStateOf(NavigationItem.Main_User) }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current.density

    val screenWidth = remember {
        derivedStateOf { (configuration.screenWidthDp * density).roundToInt() }
    }
    val offsetValue by remember { derivedStateOf { (screenWidth.value / 4.5).dp } }
    val animatedOffset by animateDpAsState(
        targetValue = if (drawerState.isOpened()) offsetValue else 0.dp,
        label = "Animated Offset"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (drawerState.isOpened()) 0.9f else 1f,
        label = "Animated Scale"
    )

    BackHandler(enabled = drawerState.isOpened()) {
        drawerState = CustomDrawerState.Closed
    }

    if (selectAddNote.value) {
        AddNotePatient { selectAddNote.value = false }
        return
    }

    Box(
        modifier = Modifier
            .background(AccentColorBase)
            .background(AccentColorBase.copy(alpha = 0.05f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .fillMaxSize()
    ) {
        CustomDrawer(
            selectedNavigationItem = selectedNavigationItem,
            onNavigationItemClick = {
                selectedNavigationItem = it
                drawerState = CustomDrawerState.Closed
            },
            onCloseClick = { drawerState = CustomDrawerState.Closed }
        )

        val radius = animateDpAsState(targetValue = if (drawerState.isOpened()) 26.dp else 0.dp)

        MainContent(
            modifier = Modifier
                .offset(x = animatedOffset)
                .scale(scale = animatedScale)
                .coloredShadow(
                    color = Color.Black,
                    alpha = 0.1f,
                    shadowRadius = 50.dp
                )
                .background(
                    color = BackgroundColor,
                    shape = RoundedCornerShape(radius.value)
                )
                .clip(RoundedCornerShape(radius.value))
                .border(
                    width = 1.dp,
                    brush = verticalGradient(
                        colors = listOf(
                            Color(0xFFC4C3C3).copy(alpha = 0.4f),
                            Color(0xFFC4C3C3).copy(alpha = 0.8f)
                        ),
                    ),
                    shape = RoundedCornerShape(radius.value)
                ),
            drawerState = drawerState,
            onDrawerClick = { drawerState = it },
            hazeState = hazeState,
            selectedNavigationItem = selectedNavigationItem,
            buttonsNavigationBar = buttons,
            selectedIndex = selectedIndex,
            onSelectAddNote = { selectAddNote.value = true },
            logout = logout
        )

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    drawerState: CustomDrawerState,
    onDrawerClick: (CustomDrawerState) -> Unit,
    buttonsNavigationBar: List<RioBottomNavItemData>,
    selectedIndex: MutableIntState,
    hazeState: HazeState,
    selectedNavigationItem: NavigationItem,
    onSelectAddNote: () -> Unit,
    logout: () -> Unit
) {
    Scaffold(
        modifier = modifier
            .clickable(enabled = drawerState == CustomDrawerState.Opened) {
                onDrawerClick(CustomDrawerState.Closed)
            }
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BackgroundColor,
                        BackgroundColor.copy(alpha = 0.8f),
                        Color(0xFFf1ede3)
                    ),
                    center = Offset(0.5f, 0.5f)
                )
            ),
        bottomBar = {
            when (selectedNavigationItem) {
                NavigationItem.Main_User -> {
                    BottomNavigationBar(buttonsNavigationBar, hazeState)
                }
                else -> {}
            }
        },
        floatingActionButton = {
            when (selectedNavigationItem) {
                NavigationItem.Main_User -> {
                    LargeFloatingActionButton(
                        modifier = Modifier
                            .size(70.dp),
                        onClick = { onSelectAddNote() },
                        containerColor = AccentColor
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = R.drawable.ic_add_note),
                            contentDescription = "Icon",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                else -> {}
            }
        },
        topBar = {
            when (selectedNavigationItem) {
                NavigationItem.Infomation_Psicologo_User -> TopBarComponent(
                    "Información del Psicologo",
                    onDrawerClick,
                    drawerState
                )

                NavigationItem.MyAccount_User -> TopBarComponent(
                    "Mi Cuenta",
                    onDrawerClick,
                    drawerState
                )

                else -> {}
            }
        },
        containerColor = BackgroundColor
    ) { paddingValues ->
        ShowFormSelect(
            paddingValues,
            selectedIndex,
            hazeState,
            selectedNavigationItem,
            drawerState,
            onDrawerClick,
            logout
        )
    }
}

@Composable
fun ShowFormSelect(
    values: PaddingValues,
    selectedIndex: MutableIntState,
    hazeState: HazeState,
    selectedNavigationItem: NavigationItem,
    drawerState: CustomDrawerState,
    onDrawerClick: (CustomDrawerState) -> Unit,
    logout: () -> Unit = {}
) {

    when (selectedNavigationItem) {
        NavigationItem.Main_User -> {
            when (selectedIndex.value) {
                0 -> HomePatient(hazeState, drawerState, onDrawerClick){ selectedIndex.intValue = it }
                1 -> NotesPatient(hazeState)
                2 -> FormExtrasUser(hazeState)
            }
        }

        NavigationItem.Infomation_Psicologo_User -> {
            InfoPsychologistFromPatient()
        }

        NavigationItem.MyAccount_User -> {
            MyAccountPatient()
        }

        NavigationItem.Close_Sesion -> logout()
    }

}
