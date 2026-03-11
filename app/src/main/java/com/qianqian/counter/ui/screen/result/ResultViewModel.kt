package com.qianqian.counter.ui.screen.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qianqian.counter.domain.repository.RecognitionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResultUiState(
    val imagePath: String = "",
    val estimatedCount: Int = 0,
    val adjustedCount: Int = 0,
    val confidenceLabel: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

class ResultViewModel(
    savedStateHandle: SavedStateHandle,
    private val recognitionRepository: RecognitionRepository,
) : ViewModel() {
    private val imagePath: String = savedStateHandle.get<String>("imagePath").orEmpty()

    private val _uiState = MutableStateFlow(ResultUiState(imagePath = imagePath))
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    init {
        recognize()
    }

    fun adjust(delta: Int) {
        _uiState.update { state ->
            val adjusted = (state.adjustedCount + delta).coerceAtLeast(0)
            state.copy(adjustedCount = adjusted)
        }
    }

    fun setAdjustedCount(input: String) {
        input.toIntOrNull()?.let { parsed ->
            _uiState.update { it.copy(adjustedCount = parsed.coerceAtLeast(0)) }
        }
    }

    private fun recognize() {
        viewModelScope.launch {
            runCatching {
                recognitionRepository.recognize(imagePath)
            }.onSuccess { result ->
                _uiState.update {
                    it.copy(
                        estimatedCount = result.estimatedCount,
                        adjustedCount = result.estimatedCount,
                        confidenceLabel = result.confidenceLabel,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "识别失败，请检查网络、API 配置或重新拍照。",
                    )
                }
            }
        }
    }
}
