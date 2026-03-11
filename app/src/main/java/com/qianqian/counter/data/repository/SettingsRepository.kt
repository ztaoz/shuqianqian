package com.qianqian.counter.data.repository

import android.content.Context
import androidx.core.content.edit
import com.qianqian.counter.data.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(
    context: Context,
) {
    private val sharedPreferences = context.getSharedPreferences("qianqian_settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun save(unitPrice: Double, storeName: String) {
        sharedPreferences.edit {
            putFloat(KEY_UNIT_PRICE, unitPrice.toFloat())
            putString(KEY_STORE_NAME, storeName)
        }
        _settings.value = AppSettings(unitPrice = unitPrice, storeName = storeName)
    }

    private fun readSettings(): AppSettings = AppSettings(
        unitPrice = sharedPreferences.getFloat(KEY_UNIT_PRICE, 0.8f).toDouble(),
        storeName = sharedPreferences.getString(KEY_STORE_NAME, "").orEmpty(),
    )

    private companion object {
        const val KEY_UNIT_PRICE = "unit_price"
        const val KEY_STORE_NAME = "store_name"
    }
}
