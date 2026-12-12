package yk.example.pamproject.data.canteen_pay

import java.time.OffsetDateTime
import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransactionType
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.domain.common.UserFacingException

/**
 * Implementasi [BalanceRepository] berbasis data dummy.
 *
 * Saldo disimpan di memori selama proses aplikasi berjalan, sehingga alur
 * top-up bisa dicoba tanpa Supabase. Data akan kembali ke nilai awal setelah
 * aplikasi ditutup.
 */
class DummyBalanceRepository : BalanceRepository {

    private var balance: Balance = DummyBalanceData.balance

    override suspend fun getBalance(): Result<Balance> = Result.success(balance)

    override suspend fun getTransaction(id: String): Result<BalanceTransaction?> =
        Result.success(balance.transactions.firstOrNull { it.id == id })

    override suspend fun topUp(amount: Long): Result<Unit> = runCatching {
        if (amount <= 0L) {
            throw UserFacingException("Nominal top up harus lebih dari 0.")
        }

        val transaction = BalanceTransaction(
            id = "TRX-${System.currentTimeMillis()}",
            amount = amount,
            type = BalanceTransactionType.TOP_UP,
            createdAt = OffsetDateTime.now().toString(),
        )

        balance = balance.copy(
            amount = balance.amount + amount,
            transactions = listOf(transaction) + balance.transactions,
        )
    }
}
