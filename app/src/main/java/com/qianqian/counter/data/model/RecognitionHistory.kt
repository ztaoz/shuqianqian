package com.qianqian.counter.data.model

data class RecognitionHistory(
    val id: Long,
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
