package yk.example.pamproject.domain.canteen_pay.repository

import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction

interface BalanceRepository {
    suspend fun getBalance(): Result<Balance>

    suspend fun getTransaction(id: String): Result<BalanceTransaction?>

    suspend fun topUp(amount: Long): Result<Unit>
}
