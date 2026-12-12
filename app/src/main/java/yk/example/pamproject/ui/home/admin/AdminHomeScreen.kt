package yk.example.pamproject.ui.home.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import yk.example.pamproject.domain.orders.model.OrderSummary
import yk.example.pamproject.navigation.AppDestination
import yk.example.pamproject.ui.components.ActionRow
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.SectionHeading

@Composable
fun AdminHomeScreen(
    uiState: AdminHomeUiState,
    navItems: List<CanteenNavItem>,
    onNavigate: (AppDestination) -> Unit,
    onUpdateOrderStatus: (orderId: String, status: String) -> Unit = { _, _ -> },
) {
    CanteenScaffold(
        title = "Dashboard",
        navItems = navItems,
        selectedDestination = AppDestination.AdminHome,
        onNavigate = onNavigate,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                PageIntro(
                    title = "Halo, ${uiState.displayName.ifBlank { "Pengguna" }}",
                    description = "Ringkasan katalog menu dan ulasan kantin kampus.",
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AdminSummaryCard(
                        value = "${uiState.menuCount} Menu",
                        label = "Terdaftar di katalog",
                        modifier = Modifier.weight(1f),
                    )
                    AdminSummaryCard(
                        value = "${uiState.reviewCount} Ulasan",
                        label = "Masukan pengguna",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                AdminSummaryCard(
                    value = "${uiState.orderCount} Pesanan",
                    label = "Pesanan yang masuk",
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            when {
                uiState.isLoading -> {
                    item { LoadingIndicator("Memuat ringkasan...") }
                }

                uiState.errorMessage != null -> {
                    item { InfoPanel("Gagal memuat data", uiState.errorMessage) }
                }

                uiState.menus.isEmpty() && uiState.reviews.isEmpty() -> {
                    item {
                        EmptyState(
                            title = "Belum ada data",
                            message = "Menu dan ulasan akan muncul setelah ditambahkan pengelola.",
                        )
                    }
                }
            }

            item {
                PrimaryAction("Kelola katalog menu", { onNavigate(AppDestination.Catalog) })
            }

            item {
                SectionHeading("Kelola kantin")
            }

            item {
                ActionRow(
                    title = "Menu makanan & minuman",
                    subtitle = "Tambah, perbarui, dan atur informasi katalog menu",
                    onClick = { onNavigate(AppDestination.Catalog) },
                )
            }

            item {
                ActionRow(
                    title = "Ulasan & rating menu",
                    subtitle = "Pantau penilaian dan komentar dari pengguna",
                    onClick = { onNavigate(AppDestination.Reviews) },
                )
            }

            item {
                ActionRow(
                    title = "Profil admin",
                    subtitle = "Kelola informasi akun pengelola",
                    onClick = { onNavigate(AppDestination.Profile) },
                )
            }

            item {
                SectionHeading("Pesanan masuk")
            }

            if (!uiState.isLoading && uiState.errorMessage == null && uiState.orders.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada pesanan",
                        message = "Pesanan dari pengguna akan muncul di sini.",
                    )
                }
            } else {
                items(uiState.orders, key = { it.id }) { order ->
                    OrderCard(
                        order = order,
                        isUpdating = uiState.updatingOrderId == order.id,
                        onUpdateStatus = { status -> onUpdateOrderStatus(order.id, status) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminSummaryCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OrderCard(
    order: OrderSummary,
    isUpdating: Boolean,
    onUpdateStatus: (String) -> Unit,
) {
    val normalizedStatus = order.status.trim().lowercase()
    val canUpdateStatus = normalizedStatus !in setOf("completed", "cancelled")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = order.standName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = orderStatusLabel(normalizedStatus),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = order.itemSummary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Total: ${formatRupiah(order.totalAmount)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            val meta = listOf(order.paymentMethod, order.createdAt)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (order.notes.isNotBlank()) {
                Text(
                    text = "Catatan: ${order.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (canUpdateStatus) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onUpdateStatus("cancelled") },
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isUpdating) "Memproses..." else "Batalkan")
                    }
                    Button(
                        onClick = { onUpdateStatus("completed") },
                        enabled = !isUpdating,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isUpdating) "Memproses..." else "Sukses")
                    }
                }
            }
        }
    }
}

private fun orderStatusLabel(status: String): String = when (status) {
    "pending" -> "Pending"
    "confirmed" -> "Dikonfirmasi"
    "preparing" -> "Disiapkan"
    "ready" -> "Siap"
    "completed" -> "Sukses"
    "cancelled" -> "Dibatalkan"
    else -> status.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("id-ID")) else it.toString() }
}

private fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
}
