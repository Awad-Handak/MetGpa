package com.example.metgpa

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CourseRepository(private val courseDao: CourseDao) {

    fun coursesFor(email: String): Flow<List<Course>> =
        courseDao.coursesForUser(email.trim().lowercase()).map { list ->
            list.map { it.toCourse() }
        }

    suspend fun addCourse(email: String, course: Course) {
        courseDao.insert(
            CourseEntity(
                userEmail = email.trim().lowercase(),
                code = course.code,
                name = course.name,
                creditHours = course.creditHours,
                termId = course.termId,
                score = course.score
            )
        )
    }

    suspend fun updateCourse(email: String, course: Course) {
        courseDao.updateCourse(
            id = course.id,
            email = email.trim().lowercase(),
            code = course.code,
            name = course.name,
            creditHours = course.creditHours,
            termId = course.termId,
            score = course.score
        )
    }

    suspend fun deleteCourse(email: String, course: Course) {
        courseDao.deleteCourse(id = course.id, email = email.trim().lowercase())
    }
}