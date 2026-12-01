package yk.example.pamproject.data.canteen_pay

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.domain.common.UserFacingException

/**
 * Implementasi [BalanceRepository] memakai tabel `wallets` dan
 * `balance_transactions` di Supabase.
 *
 * Akses dibatasi RLS: user hanya bisa membaca wallet dan transaksi miliknya.
 * Filter `user_id` di sini tetap dipakai sebagai lapisan pertahanan tambahan.
 */
class SupabaseBalanceRepository(
    private val client: SupabaseClient,
) : BalanceRepository {

    override suspend fun getBalance(): Result<Balance> = runCatching {
        client.auth.awaitInitialization()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")

        val wallet = client.from(WALLETS_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<WalletDto>()
            .firstOrNull()

        val transactions = client.from(TRANSACTIONS_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<BalanceTransactionDto>()
            .sortedByDescending { it.createdAt.orEmpty() }
            .take(MAX_TRANSACTIONS)
            .map { it.toDomain() }

        Balance(
            amount = wallet?.balance ?: 0L,
            transactions = transactions,
        )
    }

    private companion object {
        const val WALLETS_TABLE = "wallets"
        const val TRANSACTIONS_TABLE = "balance_transactions"
        const val MAX_TRANSACTIONS = 50
    }
}

@Serializable
private data class WalletDto(
    @SerialName("user_id")
    val userId: String,
    val balance: Long = 0L,
)

@Serializable
private data class BalanceTransactionDto(
    val id: String,
    val amount: Long,
    val type: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("order_id")
    val orderId: String? = null,
) {
    fun toDomain(): BalanceTransaction {
        val normalizedType = type.orEmpty().trim().lowercase().replace('-', '_')
        val resolvedType = when {
            normalizedType in TOP_UP_TYPES -> BalanceTransactionType.TOP_UP
            normalizedType in PAYMENT_TYPES -> BalanceTransactionType.PAYMENT
            amount >= 0 -> BalanceTransactionType.TOP_UP
            else -> BalanceTransactionType.PAYMENT
        }
        return BalanceTransaction(
            id = id,
            amount = amount,
            type = resolvedType,
            createdAt = createdAt.orEmpty(),
            orderId = orderId,
        )
    }
}

private val TOP_UP_TYPES = setOf("top_up", "topup", "deposit", "credit", "refund")
private val PAYMENT_TYPES = setOf("payment", "purchase", "debit", "order", "spend")
