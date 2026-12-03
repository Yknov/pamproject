package yk.example.pamproject.ui.canteen_pay.top_up

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.ui.util.userMessage

class TopUpViewModel(
    private val balanceRepository: BalanceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopUpUiState())
    val uiState: StateFlow<TopUpUiState> = _uiState.asStateFlow()

    fun onAmountChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(MAX_AMOUNT_DIGITS)
        _uiState.update {
            it.copy(
                amount = digits,
                errorMessage = null,
                isSuccess = false,
            )
        }
    }

    fun onQuickAmountClick(amount: Long) {
        onAmountChange(amount.toString())
    }

    fun onMethodChange(method: String) {
        _uiState.update { it.copy(selectedMethod = method) }
    }

    fun onSubmitClick() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val amount = state.amount.toLongOrNull()
        if (amount == null || amount <= 0L) {
            _uiState.update { it.copy(errorMessage = "Masukkan nominal top up.") }
            return
        }
        if (amount < MIN_TOP_UP) {
            _uiState.update { it.copy(errorMessage = "Minimal top up Rp10.000.") }
            return
        }
        if (amount > MAX_TOP_UP) {
            _uiState.update { it.copy(errorMessage = "Maksimal top up Rp1.000.000.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            balanceRepository.topUp(amount = amount)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSuccess = true,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = userMessage(error, "Gagal memproses top up."),
                        )
                    }
                }
        }
    }

    fun consumeSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private companion object {
        const val MIN_TOP_UP = 10_000L
        const val MAX_TOP_UP = 1_000_000L
        const val MAX_AMOUNT_DIGITS = 7
    }
}
