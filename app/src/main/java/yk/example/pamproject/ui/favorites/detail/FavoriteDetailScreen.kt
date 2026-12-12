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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.catalog.components.MenuImage
import yk.example.pamproject.ui.components.ActionRow
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.StatusLabel

/**
 * Detail screen for a favorite menu featuring Quick Re-order via [OrderRepository] and removal
 * from favorites.
 */
@Composable
fun FavoriteDetailScreen(
    uiState: FavoriteDetailUiState,
    onBack: () -> Unit,
    onQuantityChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onQuickReorder: () -> Unit,
    onRemoveFavorite: () -> Unit,
    onOpenCatalogDetail: (String) -> Unit,
    onRetry: () -> Unit,
) {
    val menu = uiState.menu

    CanteenScaffold(title = "Detail favorit", onBack = onBack) { padding ->
        if (menu == null) {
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
            MenuImage(
                imageUri = menu.imageUri,
                category = menu.category,
                showLabel = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp)),
            )

            PageIntro(
                title = menu.name.replaceFirstChar { it.uppercase() },
                description = "${menu.stand} · ${menu.category}",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = menu.price,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusLabel(menu.category)
            }

            Text(
                text = menu.description.ifBlank {
                    "Menu favorit dari ${menu.stand}. Gunakan Quick Re-order untuk memesan kembali."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            ActionRow(
                title = "Lihat detail & ulasan menu",
                subtitle = "Buka halaman katalog untuk ${menu.name}",
                onClick = { onOpenCatalogDetail(menu.name) },
            )

            Text(
                text = "Quick Re-order",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Jumlah", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onQuantityChange(uiState.quantity - 1) },
                        enabled = uiState.quantity > 1 && !uiState.isOrdering,
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Kurangi jumlah")
                    }
                    Text(
                        text = uiState.quantity.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(
                        onClick = { onQuantityChange(uiState.quantity + 1) },
                        enabled = uiState.quantity < 99 && !uiState.isOrdering,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah jumlah")
                    }
                }
            }

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Catatan (opsional)") },
                minLines = 2,
                enabled = !uiState.isOrdering,
            )

            if (uiState.errorMessage != null) {
                InfoPanel("Terjadi kendala", uiState.errorMessage)
            }

            if (uiState.reorderMessage != null) {
                InfoPanel(
                    title = "Quick Re-order berhasil",
                    message = uiState.reorderMessage,
                )
            }

            PrimaryAction(
                label = if (uiState.isOrdering) "Memproses pesanan..." else "Quick Re-order",
                onClick = onQuickReorder,
                enabled = !uiState.isOrdering && menu.id.isNotBlank(),
            )

            OutlinedButton(
                onClick = onRemoveFavorite,
                enabled = !uiState.isRemoving && !uiState.isOrdering,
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
