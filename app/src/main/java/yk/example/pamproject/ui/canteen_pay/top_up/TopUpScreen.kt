package yk.example.pamproject.ui.canteen_pay.top_up

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.canteen_pay.components.formatRupiah
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.theme.PamprojectTheme

@Composable
fun TopUpScreen(
    uiState: TopUpUiState,
    onAmountChange: (String) -> Unit,
    onQuickAmountClick: (Long) -> Unit,
    onMethodChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CanteenScaffold(
        title = "Top Up Saldo",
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
                    title = "Isi saldo CanteenPay",
                    description = "Pilih nominal lalu konfirmasi top up.",
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.amount,
                    onValueChange = onAmountChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nominal top up") },
                    prefix = { Text("Rp ") },
                    placeholder = { Text("Contoh: 50000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            item {
                Text(
                    text = "Nominal cepat",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.quickAmounts.forEach { amount ->
                        FilterChip(
                            selected = uiState.amount == amount.toString(),
                            onClick = { onQuickAmountClick(amount) },
                            label = { Text(formatRupiah(amount)) },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Metode pembayaran",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.methods.forEach { method ->
                        FilterChip(
                            selected = uiState.selectedMethod == method,
                            onClick = { onMethodChange(method) },
                            label = { Text(method) },
                            shape = RoundedCornerShape(50),
                        )
                    }
                }
            }

            item {
                InfoPanel(
                    title = "Top up CanteenPay",
                    message = "Saldo akan bertambah setelah top up berhasil diproses.",
                )
            }

            if (uiState.errorMessage != null) {
                item {
                    InfoPanel(
                        title = "Top up gagal",
                        message = uiState.errorMessage,
                    )
                }
            }

            item {
                PrimaryAction(
                    label = if (uiState.isSubmitting) "Memproses..." else "Top Up Sekarang",
                    onClick = onSubmitClick,
                    enabled = !uiState.isSubmitting,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TopUpScreenPreview() {
    PamprojectTheme {
        TopUpScreen(
            uiState = TopUpUiState(amount = "50000"),
            onAmountChange = {},
            onQuickAmountClick = {},
            onMethodChange = {},
            onSubmitClick = {},
            onBack = {},
        )
    }
}
