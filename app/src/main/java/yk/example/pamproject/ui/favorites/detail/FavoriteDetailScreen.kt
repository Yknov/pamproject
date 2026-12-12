package yk.example.pamproject.ui.favorites.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.StatusLabel
import yk.example.pamproject.ui.favorites.components.FavoriteCategoryBanner

/**
 * Detail screen for a favorite menu featuring a Quick Re-order action and favorite removal action.
 */
@Composable
fun FavoriteDetailScreen(
    uiState: FavoriteDetailUiState,
    onBack: () -> Unit,
    onQuickReorder: () -> Unit,
    onRemoveFavorite: () -> Unit,
    onRetry: () -> Unit,
) {
    val favorite = uiState.favorite

    CanteenScaffold(title = "Detail favorit", onBack = onBack) { padding ->
        if (favorite == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when {
                    uiState.isLoading -> {
                        LoadingIndicator("Memuat rincian favorit...")
                    }

                    uiState.errorMessage != null -> {
                        InfoPanel("Gagal memuat data", uiState.errorMessage)
                        Spacer(Modifier.weight(1f))
                        PrimaryAction("Coba lagi", onRetry)
                    }

                    else -> {
                        EmptyState(
                            title = "Menu tidak ditemukan",
                            message = "Menu ini sudah dihapus dari daftar favorit Anda.",
                        )
                        Spacer(Modifier.weight(1f))
                        PrimaryAction("Kembali", onBack)
                    }
                }
            }
            return@CanteenScaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FavoriteCategoryBanner(
                category = favorite.category,
                isDrink = favorite.category.equals("Minuman", ignoreCase = true),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
            )

            PageIntro(
                title = favorite.menuName.replaceFirstChar { it.uppercase() },
                description = "${favorite.standName} · ${favorite.category}",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = favorite.price,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusLabel(favorite.category)
            }

            Text(
                text = favorite.description.ifBlank {
                    "Menu favorit dari ${favorite.standName}. Gunakan Quick Re-order untuk memesan kembali."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (uiState.errorMessage != null) {
                InfoPanel("Terjadi kendala", uiState.errorMessage)
            }

            PrimaryAction(
                label = "Quick Re-order",
                onClick = onQuickReorder,
            )

            if (uiState.reorderMessage != null) {
                InfoPanel(
                    title = "Quick Re-order siap",
                    message = uiState.reorderMessage,
                )
            }

            OutlinedButton(
                onClick = onRemoveFavorite,
                enabled = !uiState.isRemoving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    text = if (uiState.isRemoving) "Menghapus..." else "Hapus dari daftar favorit",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
