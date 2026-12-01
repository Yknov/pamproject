package yk.example.pamproject.domain.canteen_pay.repository

import yk.example.pamproject.domain.canteen_pay.model.Balance

interface BalanceRepository {
    suspend fun getBalance(): Result<Balance>
}
