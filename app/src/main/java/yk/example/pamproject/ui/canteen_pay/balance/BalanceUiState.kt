package yk.example.pamproject.ui.canteen_pay.balance

import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction

data class BalanceUiState(
    val balance: Balance? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val amount: Long get() = balance?.amount ?: 0L
    val transactions: List<BalanceTransaction> get() = balance?.transactions.orEmpty()
}
