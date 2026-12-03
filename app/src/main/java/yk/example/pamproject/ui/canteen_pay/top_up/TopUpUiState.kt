package yk.example.pamproject.ui.canteen_pay.top_up

data class TopUpUiState(
    val amount: String = "",
    val selectedMethod: String = "Transfer Bank",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
) {
    val methods: List<String> = listOf("Transfer Bank", "QRIS")
    val quickAmounts: List<Long> = listOf(25_000L, 50_000L, 100_000L)
}
