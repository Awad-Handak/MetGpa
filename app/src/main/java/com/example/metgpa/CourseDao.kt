package com.example.metgpa

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Insert
    suspend fun insert(course: CourseEntity)

    @Query("SELECT * FROM courses WHERE userEmail = :email ORDER BY termId, code")
    fun coursesForUser(email: String): Flow<List<CourseEntity>>

    @Query("""
        UPDATE courses
        SET code = :code, name = :name, creditHours = :creditHours, termId = :termId, score = :score
        WHERE id = :id AND userEmail = :email
    """)
    suspend fun updateCourse(
        id: Int,
        email: String,
        code: String,
        name: String,
        creditHours: Int,
        termId: String,
        score: Int?
    )

    @Query("DELETE FROM courses WHERE id = :id AND userEmail = :email")
    suspend fun deleteCourse(id: Int, email: String)
}