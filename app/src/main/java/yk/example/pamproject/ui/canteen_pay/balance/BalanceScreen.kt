package yk.example.pamproject.ui.canteen_pay.balance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import yk.example.pamproject.data.canteen_pay.DummyBalanceData
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType
import yk.example.pamproject.navigation.AppDestination
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.SectionHeading
import yk.example.pamproject.ui.theme.PamprojectTheme

@Composable
fun BalanceScreen(
    uiState: BalanceUiState,
    navItems: List<CanteenNavItem>,
    selectedDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onTopUpClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CanteenScaffold(
        title = "CanteenPay",
        navItems = navItems,
        selectedDestination = selectedDestination,
        onNavigate = onNavigate,
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PageIntro(
                    title = "CanteenPay",
                    description = "Saldo dan riwayat transaksi kantinmu.",
                )
            }

            if (uiState.isLoading && uiState.balance == null) {
                item { LoadingIndicator("Memuat saldo...") }
            } else if (uiState.errorMessage != null && uiState.balance == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoPanel("Gagal memuat saldo", uiState.errorMessage)
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Coba lagi")
                        }
                    }
                }
            } else {
                item {
                    BalanceCard(
                        amount = uiState.amount,
                        onTopUpClick = onTopUpClick,
                    )
                }

                if (uiState.errorMessage != null) {
                    item { InfoPanel("Gagal memperbarui saldo", uiState.errorMessage) }
                }

                item { SectionHeading("Riwayat transaksi") }

                if (uiState.transactions.isEmpty()) {
                    item {
                        EmptyState(
                            title = "Belum ada transaksi",
                            message = "Top up dan pembayaran yang kamu lakukan akan muncul di sini.",
                        )
                    }
                } else {
                    items(items = uiState.transactions, key = { it.id }) { transaction ->
                        BalanceTransactionItem(transaction = transaction)
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(
    amount: Long,
    onTopUpClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Saldo CanteenPay",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatRupiah(amount),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onTopUpClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text("Top Up")
            }
        }
    }
}

@Composable
private fun BalanceTransactionItem(
    transaction: BalanceTransaction,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formatTransactionDate(transaction.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatSignedRupiah(transaction.amount),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (transaction.amount >= 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
    }
}

private fun BalanceTransaction.title(): String = when {
    type == BalanceTransactionType.TOP_UP -> "Top Up Saldo"
    !orderId.isNullOrBlank() -> "Pembayaran Pesanan #${orderId.take(8)}"
    else -> "Pembayaran"
}

private val rupiahFormatter: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

private fun formatRupiah(amount: Long): String = "Rp${rupiahFormatter.format(amount)}"

private fun formatSignedRupiah(amount: Long): String {
    val sign = if (amount >= 0) "+" else "-"
    return "$sign" + "Rp${rupiahFormatter.format(kotlin.math.abs(amount))}"
}

private fun formatTransactionDate(raw: String): String {
    if (raw.isBlank()) return "-"
    return runCatching {
        OffsetDateTime.parse(raw)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(dateFormatter)
    }.recoverCatching {
        LocalDateTime.parse(raw).format(dateFormatter)
    }.getOrElse { raw }
}

@Preview(showBackground = true)
@Composable
private fun BalanceScreenPreview() {
    PamprojectTheme {
        BalanceScreen(
            uiState = BalanceUiState(balance = DummyBalanceData.balance),
            navItems = emptyList(),
            selectedDestination = AppDestination.Balance,
            onNavigate = {},
            onTopUpClick = {},
            onRetry = {},
        )
    }
}
