package com.example.metgpa

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletedTermDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markCompleted(entity: CompletedTermEntity)

    @Query("SELECT termId FROM completed_terms WHERE userEmail = :email")
    fun completedTerms(email: String): Flow<List<String>>
}