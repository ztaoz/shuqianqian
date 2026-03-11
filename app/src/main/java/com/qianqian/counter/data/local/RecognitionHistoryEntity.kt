package com.qianqian.counter.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recognition_history")
data class RecognitionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imagePath: String,
    val estimatedCount: Int,
    val adjustedCount: Int,
    val manualModified: Boolean,
    val confidenceLabel: String,
    val unitPrice: Double,
    val extraFee: Double,
    val discount: Double,
    val totalAmount: Double,
    val storeName: String,
    val capturedAt: Long,
)
