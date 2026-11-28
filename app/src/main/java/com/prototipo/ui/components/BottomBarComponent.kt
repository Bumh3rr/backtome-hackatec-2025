package com.prototipo.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prototipo.ui.theme.AccentColor
import com.prototipo.ui.theme.AccentColorFocus
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import kotlin.collections.mapIndexed

@Composable
fun BottomNavigationBar(
    buttons: List<RioBottomNavItemData>,
    hazeState: HazeState
) {
    RioBottomNavigation(
        buttons = buttons,
        fabSize = 70.dp,
        barHeight = 95.dp,
        selectedItemColor = AccentColorFocus,
        fabBackgroundColor = AccentColor,
        hazeState = hazeState
    )
}

@Composable
fun instancesButtons(
    items: LinkedHashMap<String, Int>,
    selectedIndex: MutableIntState
): List<RioBottomNavItemData> {
    return items.entries.mapIndexed { index, entry ->
        RioBottomNavItemData(
            imageVector = ImageVector.vectorResource(id = entry.value),
            selected = index == selectedIndex.intValue,
            onClick = { selectedIndex.intValue = index },
            label = entry.key
        )
    }
}

@Composable
fun RioBottomNavigation(
    barHeight: Dp = 70.dp,
    hazeState: HazeState,
    fabSize: Dp = 58.dp,
    fabIconSize: Dp = 32.dp,
    cardTopCornerSize: Dp = 26.dp,
    buttons: List<RioBottomNavItemData>,
    selectedItemColor: Color = Color(0xFF7980FF),
    unselectedItemColor: Color = Color(0xFF464D61).copy(alpha = 0.7f),
    fabBackgroundColor: Color = Color(0xFFFF2121),
    itemPadding: Dp = 8.dp, // Customizable item padding
    iconSize: Dp = 25.dp, // Customizable icon size
) {
    var shape = RoundedCornerShape(
        topStart = cardTopCornerSize,
        topEnd = cardTopCornerSize
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight)
            .hazeChild(state = hazeState, shape = shape)
            .border(
                width = Dp.Hairline,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = .8f),
                        Color.White.copy(alpha = .2f),
                    ),
                ),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            if (buttons.size == 4 || buttons.size == 3) {
                buttons.mapIndexed { index, rioBottomNavItemData ->
                    RioBottomNavItem(
                        rioBottomNavItemData,
                        selectedItemColor = selectedItemColor,
                        unselectedItemColor = unselectedItemColor,
                        itemPadding = itemPadding,
                        iconSize = iconSize
                    )
                }
                return
            }
            RioBottomNavItem(
                buttons[0],
                selectedItemColor = selectedItemColor,
                unselectedItemColor = unselectedItemColor,
                itemPadding = itemPadding,
                iconSize = iconSize
            )

            LargeFloatingActionButton(
                modifier = Modifier
                    .size(fabSize),
                onClick = { buttons[1].onClick() },
                containerColor = fabBackgroundColor
            ) {
                Icon(
                    imageVector = buttons[1].imageVector!!,
                    contentDescription = "Icon",
                    tint = Color.White,
                    modifier = Modifier.size(fabIconSize)
                )
            }

            RioBottomNavItem(
                buttons[2],
                selectedItemColor = selectedItemColor,
                unselectedItemColor = unselectedItemColor,
                itemPadding = itemPadding,
                iconSize = iconSize
            )

            RioBottomNavItem(
                buttons[3],
                selectedItemColor = selectedItemColor,
                unselectedItemColor = unselectedItemColor,
                itemPadding = itemPadding,
                iconSize = iconSize
            )
        }

    }
}

@Composable
fun RioBottomNavItem(
    itemData: RioBottomNavItemData,
    selectedItemColor: Color,
    unselectedItemColor: Color,
    itemPadding: Dp = 8.dp,
    iconSize: Dp = 25.dp
) {
    Button(
        modifier = Modifier
            .padding(horizontal = itemPadding)
            .clip(RoundedCornerShape(4.dp)),
        onClick = { itemData.onClick() },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = if (itemData.selected) selectedItemColor else unselectedItemColor
        )
    ) {
        Icon(
            imageVector = itemData.imageVector!!,
            contentDescription = null,
            tint = if (itemData.selected) selectedItemColor else unselectedItemColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

data class RioBottomNavItemData(
    val imageVector: ImageVector? = null, // For Material Icons
    val drawableResId: Int? = null, // For Drawable Resources
    val selected: Boolean = false,
    val onClick: () -> Unit,
    val label: String
)

