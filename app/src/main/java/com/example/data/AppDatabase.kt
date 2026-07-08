package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [LessonProgress::class, QuizScore::class, ForumPost::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun quizScoreDao(): QuizScoreDao
    abstract fun forumPostDao(): ForumPostDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_edtech_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialForumPosts(database.forumPostDao())
                }
            }
        }
    }
}

suspend fun populateInitialForumPosts(forumPostDao: ForumPostDao) {
    val initialPosts = listOf(
        // ENT 101
        ForumPost(
            courseId = "ent101",
            authorName = "Prof. Helen Aluko",
            authorRole = "Instructor",
            content = "Welcome to ENT 101, everyone! Please use this forum to share any everyday campus challenges you think could be solved with an entrepreneurial solution. Bootstrapping begins here!",
            likes = 12,
            avatarColor = 0xFF3F51B5.toInt() // Indigo
        ),
        ForumPost(
            courseId = "ent101",
            authorName = "Tunde Bakare",
            authorRole = "Student",
            content = "Hi Prof! I noticed the laundry queue at the male hostel takes hours every weekend. Do you think a mobile laundry booking app for students would be a viable model?",
            likes = 5,
            avatarColor = 0xFFFF9800.toInt() // Orange
        ),
        ForumPost(
            courseId = "ent101",
            authorName = "AI Study Companion",
            authorRole = "AI Mentor",
            content = "Tunde, laundry scheduling is a classic campus pain-point! To validate this, I suggest doing quick interviews. Ask 15 students: 'How do you currently handle laundry delays?' rather than 'Would you pay for an app?' This gets you cold, hard facts!",
            likes = 15,
            avatarColor = 0xFF4CAF50.toInt() // Green
        ),

        // ENT 201
        ForumPost(
            courseId = "ent201",
            authorName = "Dr. Marcus Vance",
            authorRole = "Instructor",
            content = "Hello students. For ENT 201, remember that your Lean Canvas is a living document. Do not spend hours writing pages of predictions. Get outside and run dynamic problem interviews!",
            likes = 8,
            avatarColor = 0xFFE91E63.toInt() // Pink
        ),
        ForumPost(
            courseId = "ent201",
            authorName = "Chidi Okafor",
            authorRole = "Student",
            content = "For our prototype, we made a simple WhatsApp group to match student tutors with freshmen who need math prep. We have 25 active students! Is this enough for an MVP?",
            likes = 7,
            avatarColor = 0xFF9C27B0.toInt() // Purple
        ),

        // ENT 301
        ForumPost(
            courseId = "ent301",
            authorName = "Esther Nwachukwu, CFA",
            authorRole = "Instructor",
            content = "To all venture groups: When pitching your financial models next week, I will be scrutinizing your CAC (Customer Acquisition Cost). Show me how you leverage viral campus channels to keep CAC near zero.",
            likes = 14,
            avatarColor = 0xFF673AB7.toInt() // Deep purple
        ),

        // ENT 401
        ForumPost(
            courseId = "ent401",
            authorName = "Engr. David Kojo",
            authorRole = "Instructor",
            content = "Congratulations on reaching the 400-level. This semester we focus on real legal frameworks and team scaling. Protect your intellectual property early!",
            likes = 11,
            avatarColor = 0xFF009688.toInt() // Teal
        )
    )

    initialPosts.forEach { forumPostDao.insertPost(it) }
}
