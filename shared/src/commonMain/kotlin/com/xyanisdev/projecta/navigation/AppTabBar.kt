package com.xyanisdev.projecta.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.xyanisdev.projecta.ui.component.AppIcons
import com.xyanisdev.projecta.ui.theme.AppTheme

enum class AppTab(val route: NavKey, val label: String, val icon: ImageVector) {
    Pantry(PantryRoute, "재료", AppIcons.Kitchen),
    Recipes(RecipesRoute, "가능한 레시피", AppIcons.RestaurantMenu),
    Bookmarks(BookmarksRoute, "북마크", AppIcons.Bookmark),
}

@Composable
fun AppTabBar(selected: AppTab, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    NavigationBar(
        // docs/DESIGN.md의 Global Nav 그림자를 위쪽으로 뒤집었다.
        modifier = modifier
            .dropShadow(
                RectangleShape,
                Shadow(radius = 3.dp, color = Color.Black.copy(alpha = 0.1f), offset = DpOffset(0.dp, (-1).dp)),
            )
            .dropShadow(
                RectangleShape,
                Shadow(radius = 2.dp, color = Color.Black.copy(alpha = 0.06f), offset = DpOffset(0.dp, (-2).dp)),
            )
            .dropShadow(RectangleShape, Shadow(radius = 2.dp, color = Color.Black.copy(alpha = 0.07f))),
        containerColor = colors.surface,
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
    ) {
        AppTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                // 라벨이 같은 내용을 읽어주므로 아이콘 설명은 비운다.
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, style = AppTheme.typography.caption, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onHighlight,
                    selectedTextColor = colors.primary,
                    indicatorColor = colors.highlight,
                    unselectedIconColor = colors.secondaryText,
                    unselectedTextColor = colors.secondaryText,
                ),
            )
        }
    }
}
