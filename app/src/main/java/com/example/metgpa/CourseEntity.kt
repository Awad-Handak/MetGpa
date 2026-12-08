package com.example.metgpa

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "courses",
    indices = [Index("userEmail")]
)
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val code: String,
    val name: String,
    val creditHours: Int,
    val termId: String,
    val score: Int?
) {
    fun toCourse(): Course = Course(
        code = code,
        name = name,
        creditHours = creditHours,
        termId = termId,
        score = score,
        id = id
    )
}