package com.qianqian.counter.ui.screen.settlement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qianqian.counter.data.model.AppSettings
import com.qianqian.counter.data.repository.HistoryRepository
import com.qianqian.counter.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettlementUiState(
    val imagePath: String = "",
    val estimatedCount: Int = 0,
    val adjustedCount: Int = 0,
    val confidenceLabel: String = "",
    val unitPriceInput: String = "",
    val extraFeeInput: String = "0",
    val discountInput: String = "0",
    val storeName: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
) {
    val unitPrice: Double get() = unitPriceInput.toDoubleOrNull() ?: 0.0
    val extraFee: Double get() = extraFeeInput.toDoubleOrNull() ?: 0.0
    val discount: Double get() = discountInput.toDoubleOrNull() ?: 0.0
    val totalAmount: Double get() = (adjustedCount * unitPrice + extraFee - discount).coerceAtLeast(0.0)
}

class SettlementViewModel(
    savedStateHandle: SavedStateHandle,
    private val historyRepository: HistoryRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SettlementUiState(
            imagePath = savedStateHandle.get<String>("imagePath").orEmpty(),
            estimatedCount = savedStateHandle.get<String>("estimatedCount")?.toIntOrNull() ?: 0,
            adjustedCount = savedStateHandle.get<String>("adjustedCount")?.toIntOrNull() ?: 0,
            confidenceLabel = savedStateHandle.get<String>("confidenceLabel").orEmpty(),
        ),
    )
    val uiState: StateFlow<SettlementUiState> = _uiState.asStateFlow()

    init {
        val settings = settingsRepository.settings.value
        applySettings(settings)
    }

    fun updateUnitPrice(value: String) = _uiState.update { it.copy(unitPriceInput = value) }
    fun updateExtraFee(value: String) = _uiState.update { it.copy(extraFeeInput = value) }
    fun updateDiscount(value: String) = _uiState.update { it.copy(discountInput = value) }
    fun updateStoreName(value: String) = _uiState.update { it.copy(storeName = value) }

    fun saveBill() {
        val state = _uiState.value
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            historyRepository.saveBill(
                imagePath = state.imagePath,
                estimatedCount = state.estimatedCount,
                adjustedCount = state.adjustedCount,
                confidenceLabel = state.confidenceLabel,
                unitPrice = state.unitPrice,
                extraFee = state.extraFee,
                discount = state.discount,
                totalAmount = state.totalAmount,
                storeName = state.storeName,
            )
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    private fun applySettings(settings: AppSettings) {
        _uiState.update {
            it.copy(
                unitPriceInput = formatDecimal(settings.unitPrice),
                storeName = settings.storeName,
            )
        }
    }

    private fun formatDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}
