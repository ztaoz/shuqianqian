package com.qianqian.counter.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM recognition_history ORDER BY capturedAt DESC")
    fun observeAll(): Flow<List<RecognitionHistoryEntity>>

    @Insert
    suspend fun insert(record: RecognitionHistoryEntity)

    @Query("DELETE FROM recognition_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}
