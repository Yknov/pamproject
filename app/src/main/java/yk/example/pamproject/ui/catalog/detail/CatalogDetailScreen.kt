package yk.example.pamproject.ui.catalog.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import yk.example.pamproject.ui.catalog.components.FoodImagePlaceholder
import yk.example.pamproject.ui.catalog.components.rememberBitmapFromUri
import yk.example.pamproject.ui.components.ActionRow
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.StatusLabel

@Composable
fun CatalogDetailScreen(
    uiState: CatalogDetailUiState,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onReviews: (String, String) -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val menu = uiState.menu
    CanteenScaffold(title = "Detail menu", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (menu == null) {
                when {
                    uiState.isLoading -> {
                        LoadingIndicator("Memuat menu...")
                    }

                    uiState.errorMessage != null -> {
                        InfoPanel("Gagal memuat menu", uiState.errorMessage)
                    }

                    else -> {
                        EmptyState(
                            title = "Menu tidak ditemukan",
                            message = "Menu yang dipilih tidak tersedia di katalog.",
                        )
                    }
                }
                return@Column
            }
            val heroBitmap = rememberBitmapFromUri(menu.imageUri)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                color = if (menu.category == "Minuman") {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = RoundedCornerShape(18.dp),
            ) {
                if (heroBitmap != null) {
                    Image(
                        bitmap = heroBitmap,
                        contentDescription = "Foto ${menu.name}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    FoodImagePlaceholder(
                        category = menu.category,
                        modifier = Modifier.fillMaxSize(),
                        showLabel = false,
                    )
                }
            }
            PageIntro(menu.name.replaceFirstChar { it.uppercase() }, "${menu.stand} · ${menu.category}")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    menu.price,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                StatusLabel(menu.category)
            }
            Text(
                menu.description.ifBlank {
                    "Menu pilihan kantin kampus. Informasi bahan dan deskripsi dapat dilengkapi oleh pengelola stand."
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text("Rating & ulasan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (uiState.reviews.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        "${String.format(Locale.US, "%.1f", uiState.averageRating)} · ${uiState.reviews.size} ulasan contoh",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Text(uiState.reviews.first().comment, style = MaterialTheme.typography.bodyMedium)
            } else {
                Text(
                    "Belum ada ulasan untuk menu ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ActionRow(
                "Lihat semua ulasan",
                "Ulasan untuk ${menu.name}",
                onClick = { onReviews(menu.id, menu.name) },
            )
            if (uiState.errorMessage != null) {
                InfoPanel("Gagal memuat data", uiState.errorMessage)
            }
            Spacer(Modifier.weight(1f))
            if (isAdmin) {
                PrimaryAction("Edit menu", onEdit)
                OutlinedButton(
                    onClick = onDelete,
                    enabled = !uiState.isDeleting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(if (uiState.isDeleting) "Menghapus..." else "Hapus menu")
                }
            } else {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    enabled = !uiState.isTogglingFavorite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Icon(
                        imageVector = if (uiState.isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Filled.FavoriteBorder
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (uiState.isFavorite) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = when {
                            uiState.isTogglingFavorite -> "Memperbarui favorit..."
                            uiState.isFavorite -> "Tersimpan di Favorit · Hapus"
                            else -> "Simpan ke Menu Favorit"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                PrimaryAction(
                    "Lihat & tulis ulasan",
                    { onReviews(menu.id, menu.name) },
                )
            }
        }
    }
}
