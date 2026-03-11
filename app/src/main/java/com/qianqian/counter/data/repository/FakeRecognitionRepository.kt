package com.qianqian.counter.data.repository

import com.qianqian.counter.data.model.RecognitionResult
import com.qianqian.counter.domain.repository.RecognitionRepository
import kotlinx.coroutines.delay
import kotlin.random.Random

class FakeRecognitionRepository : RecognitionRepository {
    override suspend fun recognize(imagePath: String): RecognitionResult {
        delay(1200)
        val count = Random.nextInt(50, 121)
        val confidence = when {
            count < 70 -> "置信度中等"
            count < 100 -> "置信度较高"
            else -> "置信度中等偏高"
        }
        return RecognitionResult(
            estimatedCount = count,
            confidenceLabel = confidence,
        )
    }
}
