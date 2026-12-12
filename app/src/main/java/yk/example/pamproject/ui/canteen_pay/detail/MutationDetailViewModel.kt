package yk.example.pamproject.ui.canteen_pay.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.ui.util.userMessage

class MutationDetailViewModel(
    private val balanceRepository: BalanceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MutationDetailUiState())
    val uiState: StateFlow<MutationDetailUiState> = _uiState.asStateFlow()

    fun load(transactionId: String) {
        if (transactionId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Transaksi tidak ditemukan.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            balanceRepository.getTransaction(transactionId)
                .onSuccess { transaction ->
                    _uiState.update {
                        it.copy(
                            transaction = transaction,
                            isLoading = false,
                            errorMessage = if (transaction == null) {
                                "Transaksi tidak ditemukan."
                            } else {
                                null
                            },
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = userMessage(error, "Gagal memuat rincian mutasi."),
                        )
                    }
                }
        }
    }
}
