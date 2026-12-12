package yk.example.pamproject.ui.favorites.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import yk.example.pamproject.navigation.AppDestination
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.SectionHeading
import yk.example.pamproject.ui.favorites.components.FavoriteGridCard

/**
 * Screen presenting saved favorite menus in a 2-column [LazyVerticalGrid] with category filters
 * and remove actions.
 */
@Composable
fun FavoriteScreen(
    uiState: FavoriteListUiState,
    navItems: List<CanteenNavItem>,
    selectedDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenFavorite: (String) -> Unit,
    onRemoveFavorite: (String, String) -> Unit,
    onRetry: () -> Unit,
) {
    val filteredFavorites = uiState.filteredFavorites

    CanteenScaffold(
        title = "Menu favorit",
        navItems = navItems,
        selectedDestination = selectedDestination,
        onNavigate = onNavigate,
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PageIntro(
                    title = "Favorit saya",
                    description = "Simpan menu andalan kantin untuk pemesanan cepat kembali.",
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.categories.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category) },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
            }

            uiState.statusMessage?.let { message ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    InfoPanel(
                        title = "Pembaruan favorit",
                        message = message,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeading(title = "Menu tersimpan (${filteredFavorites.size})")
            }

            when {
                uiState.isLoading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadingIndicator("Memuat menu favorit...")
                    }
                }

                uiState.errorMessage != null -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        InfoPanel(
                            title = "Gagal memuat favorit",
                            message = uiState.errorMessage,
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        PrimaryAction("Coba lagi", onRetry)
                    }
                }

                filteredFavorites.isEmpty() -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyState(
                            title = "Belum ada menu favorit",
                            message = "Simpan menu favorit Anda dari halaman detail katalog.",
                        )
                    }
                }

                else -> {
                    items(
                        items = filteredFavorites,
                        key = { it.menuId },
                    ) { favorite ->
                        FavoriteGridCard(
                            item = favorite,
                            isRemoving = uiState.removingMenuId == favorite.menuId,
                            onClick = { onOpenFavorite(favorite.menuId) },
                            onRemove = { onRemoveFavorite(favorite.menuId, favorite.menuName) },
                        )
                    }
                }
            }
        }
    }
}
