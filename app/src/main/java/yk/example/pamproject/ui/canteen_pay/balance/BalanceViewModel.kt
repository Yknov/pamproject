package yk.example.pamproject.ui.canteen_pay.balance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.ui.util.userMessage

class BalanceViewModel(
    private val balanceRepository: BalanceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BalanceUiState())
    val uiState: StateFlow<BalanceUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            balanceRepository.getBalance()
                .onSuccess { balance ->
                    _uiState.update {
                        it.copy(
                            balance = balance,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat saldo CanteenPay."),
                        )
                    }
                }
        }
    }
}
