package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE courseId = :courseId")
    fun getProgressForCourse(courseId: String): Flow<List<LessonProgress>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    fun getProgressForLesson(lessonId: String): Flow<LessonProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: LessonProgress)
}

@Dao
interface QuizScoreDao {
    @Query("SELECT * FROM quiz_scores")
    fun getAllScores(): Flow<List<QuizScore>>

    @Query("SELECT * FROM quiz_scores WHERE courseId = :courseId LIMIT 1")
    fun getScoreForCourse(courseId: String): Flow<QuizScore?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveScore(score: QuizScore)
}

@Dao
interface ForumPostDao {
    @Query("SELECT * FROM forum_posts WHERE courseId = :courseId ORDER BY timestamp DESC")
    fun getPostsForCourse(courseId: String): Flow<List<ForumPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: ForumPost)

    @Query("UPDATE forum_posts SET likes = likes + 1 WHERE id = :id")
    suspend fun likePost(id: Int)

    @Query("DELETE FROM forum_posts WHERE id = :id")
    suspend fun deletePost(id: Int)
}
