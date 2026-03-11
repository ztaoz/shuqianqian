package com.qianqian.counter.data.repository

import com.qianqian.counter.data.local.HistoryDao
import com.qianqian.counter.data.local.RecognitionHistoryEntity
import com.qianqian.counter.data.model.RecognitionHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(
    private val historyDao: HistoryDao,
) {
    fun observeHistory(): Flow<List<RecognitionHistory>> =
        historyDao.observeAll().map { entities ->
            entities.map { entity ->
                RecognitionHistory(
                    id = entity.id,
                    imagePath = entity.imagePath,
                    estimatedCount = entity.estimatedCount,
                    adjustedCount = entity.adjustedCount,
                    manualModified = entity.manualModified,
                    confidenceLabel = entity.confidenceLabel,
                    unitPrice = entity.unitPrice,
                    extraFee = entity.extraFee,
                    discount = entity.discount,
                    totalAmount = entity.totalAmount,
                    storeName = entity.storeName,
                    capturedAt = entity.capturedAt,
                )
            }
        }

    suspend fun saveBill(
        imagePath: String,
        estimatedCount: Int,
        adjustedCount: Int,
        confidenceLabel: String,
        unitPrice: Double,
        extraFee: Double,
        discount: Double,
        totalAmount: Double,
        storeName: String,
    ) {
        historyDao.insert(
            RecognitionHistoryEntity(
                imagePath = imagePath,
                estimatedCount = estimatedCount,
                adjustedCount = adjustedCount,
                manualModified = estimatedCount != adjustedCount,
                confidenceLabel = confidenceLabel,
                unitPrice = unitPrice,
                extraFee = extraFee,
                discount = discount,
                totalAmount = totalAmount,
                storeName = storeName,
                capturedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteRecord(id: Long) {
        historyDao.deleteById(id)
    }
}
