package yk.example.pamproject.data.canteen_pay

import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository

/**
 * Implementasi [BalanceRepository] berbasis data dummy.
 * Dipakai saat Supabase belum dikonfigurasi.
 */
class DummyBalanceRepository : BalanceRepository {
    override suspend fun getBalance(): Result<Balance> = Result.success(DummyBalanceData.balance)
}
