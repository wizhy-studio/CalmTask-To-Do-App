package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * The 5 primary CalmTask navigation destinations.
 */
enum class CalmTopDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
) {
    TODAY(
        route = CalmTaskRoutes.TODAY,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Today,
        unselectedIcon = Icons.Outlined.Today,
        testTagName = "nav_item_today"
    ),
    UPCOMING(
        route = CalmTaskRoutes.UPCOMING,
        labelRes = R.string.nav_upcoming,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTagName = "nav_item_upcoming"
    ),
    LISTS(
        route = CalmTaskRoutes.LISTS,
        labelRes = R.string.nav_lists,
        selectedIcon = Icons.Rounded.Folder,
        unselectedIcon = Icons.Outlined.Folder,
        testTagName = "nav_item_lists"
    ),
    COMPLETED(
        route = CalmTaskRoutes.COMPLETED,
        labelRes = R.string.nav_completed,
        selectedIcon = Icons.Rounded.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        testTagName = "nav_item_completed"
    ),
    SETTINGS(
        route = CalmTaskRoutes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTagName = "nav_item_settings"
    )
}

/**
 * Mobile bottom navigation bar explicitly respecting [WindowInsets.navigationBars].
 */
@Composable
fun CalmBottomNavBar(
    currentRoute: String?,
    onSelectDestination: (CalmTopDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors

    Surface(
        modifier = modifier.testTag("calm_bottom_nav_bar"),
        color = colors.surface,
        tonalElevation = CalmElevation.none
    ) {
        androidx.compose.foundation.layout.Column {
            HorizontalDivider(thickness = CalmBorder.thin, color = colors.divider)
            NavigationBar(
                containerColor = colors.surface,
                contentColor = colors.textPrimary,
                tonalElevation = CalmElevation.none,
                windowInsets = WindowInsets.navigationBars
            ) {
                CalmTopDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    val label = stringResource(destination.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectDestination(destination) },
                        modifier = Modifier.testTag(destination.testTagName),
                        icon = {
                            Icon(
                                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                contentDescription = label,
                                modifier = Modifier.size(CalmIconSize.md)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.onAccent,
                            selectedTextColor = colors.textPrimary,
                            indicatorColor = colors.accent.copy(alpha = if (colors.isDark) 1f else 0.55f),
                            unselectedIconColor = if (colors.isDark) colors.textMuted else colors.textMutedDecorative,
                            unselectedTextColor = colors.textSecondary
                        )
                    )
                }
            }
        }
    }
}

/**
 * Adaptive side navigation rail shown on Medium and Expanded viewports (>= 600.dp).
 */
@Composable
fun CalmNavigationRail(
    currentRoute: String?,
    onSelectDestination: (CalmTopDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors

    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .testTag("calm_navigation_rail")
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = colors.surface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(CalmSpacing.md))
            CalmTopDestination.entries.forEach { destination ->
                val selected = currentRoute == destination.route
                val label = stringResource(destination.labelRes)
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectDestination(destination) },
                    modifier = Modifier
                        .padding(vertical = CalmSpacing.xxs)
                        .testTag("rail_${destination.testTagName}"),
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = label,
                            modifier = Modifier.size(CalmIconSize.md)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.onAccent,
                        selectedTextColor = colors.textPrimary,
                        indicatorColor = colors.accent.copy(alpha = if (colors.isDark) 1f else 0.55f),
                        unselectedIconColor = if (colors.isDark) colors.textMuted else colors.textMutedDecorative,
                        unselectedTextColor = colors.textSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.height(CalmSpacing.md))
        }
    }
}
