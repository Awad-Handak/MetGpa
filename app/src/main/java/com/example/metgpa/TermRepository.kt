package com.example.metgpa

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TermRepository(private val dao: CompletedTermDao) {

    fun completedTermsFor(email: String): Flow<Set<String>> =
        dao.completedTerms(email.trim().lowercase()).map { it.toSet() }

    suspend fun completeTerm(email: String, term: String) {
        dao.markCompleted(CompletedTermEntity(email.trim().lowercase(), term))
    }
}