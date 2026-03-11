package com.qianqian.counter

import android.app.Application
import com.qianqian.counter.data.local.AppDatabase
import com.qianqian.counter.data.repository.FakeRecognitionRepository
import com.qianqian.counter.data.repository.HistoryRepository
import com.qianqian.counter.data.repository.OpenAiCompatibleRecognitionRepository
import com.qianqian.counter.data.repository.SettingsRepository
import com.qianqian.counter.domain.repository.RecognitionRepository

class QianQianApplication : Application() {
    val database by lazy { AppDatabase.create(this) }
    val historyRepository by lazy { HistoryRepository(database.historyDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val recognitionRepository: RecognitionRepository by lazy {
        if (BuildConfig.RECOGNITION_API_BASE_URL.isNotBlank() && BuildConfig.RECOGNITION_API_KEY.isNotBlank()) {
            OpenAiCompatibleRecognitionRepository(
                baseUrl = BuildConfig.RECOGNITION_API_BASE_URL,
                apiKey = BuildConfig.RECOGNITION_API_KEY,
                model = BuildConfig.RECOGNITION_MODEL,
            )
        } else {
            FakeRecognitionRepository()
        }
    }
}
