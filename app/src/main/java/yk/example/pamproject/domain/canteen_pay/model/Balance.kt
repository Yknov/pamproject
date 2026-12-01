package yk.example.pamproject.domain.canteen_pay.model

/**
 * Saldo dompet CanteenPay beserta riwayat mutasinya.
 */
data class Balance(
    val amount: Long,
    val transactions: List<BalanceTransaction> = emptyList(),
)

/**
 * Satu mutasi saldo.
 *
 * [amount] bernilai positif untuk top up dan negatif untuk pembayaran.
 * [createdAt] disimpan dalam format ISO-8601 dari database; format tampilan
 * dilakukan di lapisan UI.
 */
data class BalanceTransaction(
    val id: String,
    val amount: Long,
    val type: BalanceTransactionType,
    val createdAt: String = "",
    val orderId: String? = null,
)

enum class BalanceTransactionType {
    TOP_UP,
    PAYMENT,
}
