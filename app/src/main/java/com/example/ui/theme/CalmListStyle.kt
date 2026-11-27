package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CalmListAccentOption(
    val key: String,
    val label: String,
    val lightContainer: Color,
    val darkContainer: Color
) {
    @Composable
    fun containerColor(): Color =
        if (CalmTaskTheme.colors.isDark) darkContainer else lightContainer
}

data class CalmListIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Curated CalmTask list icons and pastel accents that stay harmonious in both Light and Dark themes.
 */
object CalmListStyle {
    val accentOptions: List<CalmListAccentOption> = listOf(
        CalmListAccentOption(
            key = "lavender",
            label = "Lavender",
            lightContainer = CalmPalette.ListLavenderLight,
            darkContainer = CalmPalette.ListLavenderDark
        ),
        CalmListAccentOption(
            key = "sky",
            label = "Sky",
            lightContainer = CalmPalette.ListSkyLight,
            darkContainer = CalmPalette.ListSkyDark
        ),
        CalmListAccentOption(
            key = "mint",
            label = "Mint",
            lightContainer = CalmPalette.ListMintLight,
            darkContainer = CalmPalette.ListMintDark
        ),
        CalmListAccentOption(
            key = "blush",
            label = "Blush",
            lightContainer = CalmPalette.ListBlushLight,
            darkContainer = CalmPalette.ListBlushDark
        ),
        CalmListAccentOption(
            key = "peach",
            label = "Peach",
            lightContainer = CalmPalette.ListPeachLight,
            darkContainer = CalmPalette.ListPeachDark
        ),
        CalmListAccentOption(
            key = "sage",
            label = "Sage",
            lightContainer = CalmPalette.ListSageLight,
            darkContainer = CalmPalette.ListSageDark
        )
    )

    val iconOptions: List<CalmListIconOption> = listOf(
        CalmListIconOption("person", "Personal", Icons.Rounded.Person),
        CalmListIconOption("work", "Work", Icons.Rounded.Work),
        CalmListIconOption("favorite", "Health", Icons.Rounded.Favorite),
        CalmListIconOption("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        CalmListIconOption("folder", "Folder", Icons.Rounded.Folder),
        CalmListIconOption("home", "Home", Icons.Rounded.Home),
        CalmListIconOption("star", "Star", Icons.Rounded.Star),
        CalmListIconOption("book", "Reading", Icons.Rounded.MenuBook)
    )

    fun resolveIcon(iconKey: String): ImageVector =
        iconOptions.firstOrNull { it.key == iconKey }?.icon ?: Icons.Rounded.Folder

    @Composable
    fun resolveAccentContainer(accentKey: String): Color {
        val option = accentOptions.firstOrNull { it.key == accentKey } ?: accentOptions.first()
        return option.containerColor()
    }
}
