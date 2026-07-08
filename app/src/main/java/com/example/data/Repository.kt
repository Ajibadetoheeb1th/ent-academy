package com.example.data

import kotlinx.coroutines.flow.Flow

class CourseRepository(
    private val lessonProgressDao: LessonProgressDao,
    private val quizScoreDao: QuizScoreDao,
    private val forumPostDao: ForumPostDao
) {
    fun getProgressForCourse(courseId: String): Flow<List<LessonProgress>> =
        lessonProgressDao.getProgressForCourse(courseId)

    fun getProgressForLesson(lessonId: String): Flow<LessonProgress?> =
        lessonProgressDao.getProgressForLesson(lessonId)

    suspend fun saveLessonProgress(progress: LessonProgress) {
        lessonProgressDao.saveProgress(progress)
    }

    fun getAllScores(): Flow<List<QuizScore>> =
        quizScoreDao.getAllScores()

    fun getScoreForCourse(courseId: String): Flow<QuizScore?> =
        quizScoreDao.getScoreForCourse(courseId)

    suspend fun saveQuizScore(score: QuizScore) {
        quizScoreDao.saveScore(score)
    }

    fun getPostsForCourse(courseId: String): Flow<List<ForumPost>> =
        forumPostDao.getPostsForCourse(courseId)

    suspend fun insertForumPost(post: ForumPost) {
        forumPostDao.insertPost(post)
    }

    suspend fun likeForumPost(id: Int) {
        forumPostDao.likePost(id)
    }

    suspend fun deleteForumPost(id: Int) {
        forumPostDao.deletePost(id)
    }
}
