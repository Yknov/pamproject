package yk.example.pamproject.ui.canteen_pay.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import yk.example.pamproject.data.canteen_pay.DummyBalanceData
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType
import yk.example.pamproject.ui.canteen_pay.components.formatSignedRupiah
import yk.example.pamproject.ui.canteen_pay.components.formatTransactionDate
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.theme.PamprojectTheme

@Composable
fun MutationDetailScreen(
    uiState: MutationDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CanteenScaffold(
        title = "Rincian Mutasi",
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PageIntro(
                    title = "Detail transaksi",
                    description = "Rincian mutasi masuk atau keluar dari saldo CanteenPay.",
                )
            }

            when {
                uiState.isLoading -> item { LoadingIndicator("Memuat rincian...") }
                uiState.errorMessage != null -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoPanel("Gagal memuat rincian", uiState.errorMessage)
                        PrimaryAction("Coba lagi", onRetry)
                    }
                }

                uiState.transaction == null -> item {
                    EmptyState(
                        title = "Transaksi tidak ditemukan",
                        message = "Transaksi mungkin sudah tidak tersedia.",
                    )
                }

                else -> {
                    item { TransactionSummary(transaction = uiState.transaction) }
                    item { TransactionDetails(transaction = uiState.transaction) }
                }
            }
        }
    }
}

@Composable
private fun TransactionSummary(
    transaction: BalanceTransaction,
    modifier: Modifier = Modifier,
) {
    val isIncome = transaction.amount >= 0
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = if (isIncome) "Saldo Masuk" else "Saldo Keluar",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatSignedRupiah(transaction.amount),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            Text(
                text = transaction.typeLabel(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TransactionDetails(
    transaction: BalanceTransaction,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DetailRow("Jenis mutasi", transaction.typeLabel())
            DetailRow("Waktu", formatTransactionDate(transaction.createdAt))
            if (!transaction.orderId.isNullOrBlank()) {
                DetailRow("ID pesanan", transaction.orderId.take(8))
            }
            DetailRow("ID transaksi", transaction.id)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun BalanceTransaction.typeLabel(): String = when (type) {
    BalanceTransactionType.TOP_UP -> "Top Up Saldo"
    BalanceTransactionType.PAYMENT -> "Pembayaran Pesanan"
}

@Preview(showBackground = true)
@Composable
private fun MutationDetailScreenPreview() {
    PamprojectTheme {
        MutationDetailScreen(
            uiState = MutationDetailUiState(
                transaction = DummyBalanceData.balance.transactions.first(),
            ),
            onBack = {},
            onRetry = {},
        )
    }
}
