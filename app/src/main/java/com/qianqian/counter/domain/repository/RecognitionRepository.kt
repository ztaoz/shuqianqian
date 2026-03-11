package com.qianqian.counter.domain.repository

import com.qianqian.counter.data.model.RecognitionResult

interface RecognitionRepository {
    suspend fun recognize(imagePath: String): RecognitionResult
}
