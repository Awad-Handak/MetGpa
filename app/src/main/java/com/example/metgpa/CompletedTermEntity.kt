package com.example.metgpa

import androidx.room.Entity

@Entity(tableName = "completed_terms", primaryKeys = ["userEmail", "termId"])
data class CompletedTermEntity(
    val userEmail: String,
    val termId: String
)