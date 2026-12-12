package yk.example.pamproject.ui.catalog.detail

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import yk.example.pamproject.ui.catalog.components.MenuImage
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
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOrderQuantityChange: (Int) -> Unit,
    onOrderNotesChange: (String) -> Unit,
    onPlaceOrder: () -> Unit,
) {
    val menu = uiState.menu
    CanteenScaffold(title = "Detail menu", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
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
            MenuImage(
                imageUri = menu.imageUri,
                category = menu.category,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                showLabel = false,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    PageIntro(
                        menu.name.replaceFirstChar { it.uppercase() },
                        "${menu.stand} · ${menu.category}",
                    )
                }
                if (!isAdmin) {
                    IconButton(
                        onClick = onToggleFavorite,
                        enabled = !uiState.isFavoriteBusy && menu.id.isNotBlank(),
                    ) {
                        Icon(
                            imageVector = if (uiState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (uiState.isFavorite) "Hapus dari favorit" else "Simpan ke favorit",
                            tint = if (uiState.isFavorite) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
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
                        "${String.format(Locale.US, "%.1f", uiState.averageRating)} · ${uiState.reviews.size} ulasan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.reviews.take(3).forEach { review ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        review.author,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        "★ ${review.stars}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                                Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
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
            if (uiState.orderMessage != null) {
                InfoPanel("Pesanan", uiState.orderMessage)
            }
            Spacer(Modifier.height(8.dp))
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
                Text("Pesan menu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Jumlah", style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onOrderQuantityChange(uiState.orderQuantity - 1) },
                            enabled = uiState.orderQuantity > 1 && !uiState.isPlacingOrder,
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Kurangi jumlah")
                        }
                        Text(
                            uiState.orderQuantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        IconButton(
                            onClick = { onOrderQuantityChange(uiState.orderQuantity + 1) },
                            enabled = uiState.orderQuantity < 99 && !uiState.isPlacingOrder,
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Tambah jumlah")
                        }
                    }
                }
                OutlinedTextField(
                    value = uiState.orderNotes,
                    onValueChange = onOrderNotesChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan (opsional)") },
                    minLines = 2,
                )
                PrimaryAction(
                    if (uiState.isPlacingOrder) "Memproses..." else "Pesan sekarang",
                    onPlaceOrder,
                    enabled = !uiState.isPlacingOrder && menu.id.isNotBlank(),
                )
            }
        }
    }
}
