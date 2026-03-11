package com.qianqian.counter.ui.screen.settings

import androidx.lifecycle.ViewModel
import com.qianqian.counter.data.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val settings: StateFlow<com.qianqian.counter.data.model.AppSettings> = settingsRepository.settings

    fun save(unitPrice: Double, storeName: String) {
        settingsRepository.save(unitPrice = unitPrice, storeName = storeName)
    }
}
