package com.qianqian.counter.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qianqian.counter.data.model.RecognitionHistory
import com.qianqian.counter.data.repository.HistoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val items: List<RecognitionHistory> = emptyList(),
)

class HistoryViewModel(
    private val historyRepository: HistoryRepository,
) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> = historyRepository.observeHistory()
        .map { HistoryUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    fun delete(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteRecord(id)
        }
    }
}
