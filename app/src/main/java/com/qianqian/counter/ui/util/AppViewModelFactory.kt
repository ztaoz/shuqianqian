package com.qianqian.counter.ui.util

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.qianqian.counter.QianQianApplication
import com.qianqian.counter.ui.screen.history.HistoryViewModel
import com.qianqian.counter.ui.screen.result.ResultViewModel
import com.qianqian.counter.ui.screen.settings.SettingsViewModel
import com.qianqian.counter.ui.screen.settlement.SettlementViewModel

class AppViewModelFactory(
    private val application: QianQianApplication,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(ResultViewModel::class.java) -> {
                ResultViewModel(
                    savedStateHandle = extras.createSavedStateHandle(),
                    recognitionRepository = application.recognitionRepository,
                ) as T
            }

            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                HistoryViewModel(
                    historyRepository = application.historyRepository,
                ) as T
            }

            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(
                    settingsRepository = application.settingsRepository,
                ) as T
            }

            modelClass.isAssignableFrom(SettlementViewModel::class.java) -> {
                SettlementViewModel(
                    savedStateHandle = extras.createSavedStateHandle(),
                    historyRepository = application.historyRepository,
                    settingsRepository = application.settingsRepository,
                ) as T
            }

            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
