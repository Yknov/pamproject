package yk.example.pamproject.ui.canteen_pay.detail

import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction

data class MutationDetailUiState(
    val transaction: BalanceTransaction? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
