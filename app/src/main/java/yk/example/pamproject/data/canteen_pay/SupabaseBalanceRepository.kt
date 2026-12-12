package yk.example.pamproject.data.canteen_pay

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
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

    override suspend fun getTransaction(id: String): Result<BalanceTransaction?> = runCatching {
        client.auth.awaitInitialization()
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")

        client.from(TRANSACTIONS_TABLE)
            .select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            .decodeList<BalanceTransactionDto>()
            .firstOrNull()
            ?.toDomain()
    }

    override suspend fun topUp(amount: Long): Result<Unit> = runCatching {
        client.auth.awaitInitialization()
        if (client.auth.currentUserOrNull() == null) {
            throw UserFacingException("Sesi login tidak ditemukan. Silakan login ulang.")
        }
        if (amount <= 0L) {
            throw UserFacingException("Nominal top up harus lebih dari 0.")
        }

        client.postgrest.rpc(
            TOP_UP_RPC,
            TopUpParams(amount = amount.toInt()),
        )
        Unit
    }.recoverCatching { error ->
        throw error.asTopUpError()
    }

    private companion object {
        const val WALLETS_TABLE = "wallets"
        const val TRANSACTIONS_TABLE = "balance_transactions"
        const val TOP_UP_RPC = "top_up_balance"
        const val MAX_TRANSACTIONS = 50
    }
}

@Serializable
private data class TopUpParams(
    @SerialName("p_amount")
    val amount: Int,
)

private fun Throwable.asTopUpError(): Throwable {
    val message = message.orEmpty()
    val isMissingRpc = message.contains("top_up_balance", ignoreCase = true) &&
        (
            message.contains("could not find", ignoreCase = true) ||
                message.contains("does not exist", ignoreCase = true) ||
                message.contains("schema cache", ignoreCase = true)
            )
    return if (isMissingRpc) {
        UserFacingException(
            "Top up belum aktif di server. Minta admin menjalankan SQL RPC top_up_balance.",
        )
    } else {
        this
    }
}

@Serializable
private data class WalletDto(
    @SerialName("user_id")
    val userId: String,
    val balance: Long = 0L,
)

@Serializable
internal data class BalanceTransactionDto(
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
        // Database menyimpan amount > 0 untuk semua tipe. Arah mutasi
        // ditentukan oleh type, lalu dinormalkan menjadi nominal bertanda
        // agar UI tidak perlu tahu detail penyimpanan database.
        val signedAmount = when (resolvedType) {
            BalanceTransactionType.TOP_UP -> kotlin.math.abs(amount)
            BalanceTransactionType.PAYMENT -> -kotlin.math.abs(amount)
        }
        return BalanceTransaction(
            id = id,
            amount = signedAmount,
            type = resolvedType,
            createdAt = createdAt.orEmpty(),
            orderId = orderId,
        )
    }
}

private val TOP_UP_TYPES = setOf("top_up", "topup", "deposit", "credit", "refund")
private val PAYMENT_TYPES = setOf("payment", "purchase", "debit", "order", "spend")
