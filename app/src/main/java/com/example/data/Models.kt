package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgress(
    @PrimaryKey val lessonId: String,
    val courseId: String,
    val isCompleted: Boolean = false,
    val lastWatchedPositionSeconds: Int = 0,
    val userNotes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey val courseId: String,
    val highestScore: Int,
    val totalQuestions: Int,
    val takenCount: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "forum_posts")
data class ForumPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String, // "ent101", "ent201", "ent301", "ent401"
    val authorName: String,
    val authorRole: String, // "Student", "Instructor", "AI Mentor"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val avatarColor: Int = 0xFF4CAF50.toInt() // Hex color representation for display
)

// UI & Data modeling structures
data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val durationString: String,
    val durationSeconds: Int,
    val videoUrl: String, // Public placeholder or simulation content
    val topicCovered: String,
    val lessonNumber: Int
)

data class Course(
    val id: String,
    val levelCode: String, // "100-Level", "200-Level", etc.
    val code: String,      // "ENT 101"
    val title: String,
    val subtitle: String,
    val description: String,
    val estimatedDurationHours: String,
    val instructorName: String,
    val instructorTitle: String,
    val lessons: List<Lesson>
)

object CourseData {
    val courses = listOf(
        Course(
            id = "ent101",
            levelCode = "100-Level",
            code = "ENT 101",
            title = "Entrepreneurial Mindset",
            subtitle = "Foundations of Value Creation",
            description = "Explore the basic psychological and operational foundations of entrepreneurship. Learn how to cultivate passion, deal with ambiguity, identify everyday student problems, and see value where others see obstacles. Includes famous case studies of student-led startups.",
            estimatedDurationHours = "6 hrs",
            instructorName = "Prof. Helen Aluko",
            instructorTitle = "Director of Campus Innovation Hub",
            lessons = listOf(
                Lesson(
                    id = "ent101_l1",
                    courseId = "ent101",
                    title = "The Mindset: Problem vs. Opportunity",
                    description = "Understand the fundamental shift from complaining about local campus issues to designing business solutions for them.",
                    durationString = "12:45",
                    durationSeconds = 765,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-curious-girl-looking-at-tablet-in-class-40995-large.mp4",
                    topicCovered = "Opportunity recognition, psychological grit, campus pain-points.",
                    lessonNumber = 1
                ),
                Lesson(
                    id = "ent101_l2",
                    courseId = "ent101",
                    title = "Anatomy of Student Startups",
                    description = "A deep dive into historical and modern campus business success stories, from dorm-room projects to unicorn companies.",
                    durationString = "15:30",
                    durationSeconds = 930,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-hands-of-a-man-working-on-a-laptop-42173-large.mp4",
                    topicCovered = "Dorm-room businesses, resource bootstrapping, scaling past campus.",
                    lessonNumber = 2
                ),
                Lesson(
                    id = "ent101_l3",
                    courseId = "ent101",
                    title = "Ethics, Sustainability & Social Value",
                    description = "How to build businesses that not only make a profit but actively improve the community, campus environment, and student welfare.",
                    durationString = "18:20",
                    durationSeconds = 1100,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-group-of-students-studying-together-in-library-41002-large.mp4",
                    topicCovered = "Triple-bottom-line accounting, social ventures, campus ethics.",
                    lessonNumber = 3
                )
            )
        ),
        Course(
            id = "ent201",
            levelCode = "200-Level",
            code = "ENT 201",
            title = "Ideation & Lean Validation",
            subtitle = "The Canvas and Customer Discovery",
            description = "Learn how to turn an idea into a testable hypothesis. Understand the complete structure of the 9-segment Lean Canvas and master customer discovery techniques, interviews, and build rapid, low-fidelity MVPs (Minimum Viable Products).",
            estimatedDurationHours = "8 hrs",
            instructorName = "Dr. Marcus Vance",
            instructorTitle = "Senior Lecturer in Venture Strategy",
            lessons = listOf(
                Lesson(
                    id = "ent201_l1",
                    courseId = "ent201",
                    title = "Deconstructing the Lean Canvas",
                    description = "A fast-paced guide to completing all 9 blocks of the Lean Canvas, replacing traditional 50-page business plans.",
                    durationString = "14:10",
                    durationSeconds = 850,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-smiling-student-writing-in-notebook-in-library-41005-large.mp4",
                    topicCovered = "Lean Canvas, Problem block, Customer segments, Unique Value Proposition.",
                    lessonNumber = 1
                ),
                Lesson(
                    id = "ent201_l2",
                    courseId = "ent201",
                    title = "Customer Discovery & The Mom Test",
                    description = "Learn how to talk to potential campus customers without leading them, gathering cold, hard, unbiased feedback on your ideas.",
                    durationString = "17:45",
                    durationSeconds = 1065,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-students-discussing-work-in-a-university-library-41003-large.mp4",
                    topicCovered = "Interviews, validating pain, behavioral vs. hypothetical data.",
                    lessonNumber = 2
                ),
                Lesson(
                    id = "ent201_l3",
                    courseId = "ent201",
                    title = "Rapid Prototyping & MVPs",
                    description = "How to build a functional landing page, concierge service, or wireframe to validate demand with zero budget.",
                    durationString = "21:15",
                    durationSeconds = 1275,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-designer-working-on-her-computer-42178-large.mp4",
                    topicCovered = "Smoke tests, landing pages, wizard-of-oz models, iteration loops.",
                    lessonNumber = 3
                )
            )
        ),
        Course(
            id = "ent301",
            levelCode = "300-Level",
            code = "ENT 301",
            title = "Venture Finance & Models",
            subtitle = "Unit Economics and Fundraising",
            description = "Unpack the math behind startups. Understand bootstrapping, Angel Investing, Venture Capital, equity ownership, cap tables, convertible notes, and calculating Unit Economics (CAC, LTV, contribution margins).",
            estimatedDurationHours = "10 hrs",
            instructorName = "Esther Nwachukwu, CFA",
            instructorTitle = "Partner at Apex Campus Capital",
            lessons = listOf(
                Lesson(
                    id = "ent301_l1",
                    courseId = "ent301",
                    title = "Bootstrapping vs. Venture Capital",
                    description = "Compare funding pathways. Learn when to retain 100% control of your campus startup and when to pitch for external equity investment.",
                    durationString = "16:50",
                    durationSeconds = 1010,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-analyzing-graphs-and-charts-on-a-digital-tablet-42172-large.mp4",
                    topicCovered = "Self-funding, pre-seed capital, angel syndicates, venture alignment.",
                    lessonNumber = 1
                ),
                Lesson(
                    id = "ent301_l2",
                    courseId = "ent301",
                    title = "Startup Economics: LTV & CAC",
                    description = "Master the critical ratios of venture success. Calculate Customer Acquisition Cost and Customer Lifetime Value with student budgets.",
                    durationString = "19:30",
                    durationSeconds = 1170,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-girl-showing-financial-results-on-a-digital-tablet-42171-large.mp4",
                    topicCovered = "Unit economics, churn rate, payback periods, pricing models.",
                    lessonNumber = 2
                ),
                Lesson(
                    id = "ent301_l3",
                    courseId = "ent301",
                    title = "Anatomy of a Winning Pitch Deck",
                    description = "Structure your 10-slide startup deck to capture attention in the first 3 minutes. Pitching secrets from a seasoned venture capitalist.",
                    durationString = "22:40",
                    durationSeconds = 1360,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-office-worker-explaining-charts-on-whiteboard-42186-large.mp4",
                    topicCovered = "Pitch deck elements, presentation skills, handling tough Q&A.",
                    lessonNumber = 3
                )
            )
        ),
        Course(
            id = "ent401",
            levelCode = "400-Level",
            code = "ENT 401",
            title = "Scaling & Startup Operations",
            subtitle = "Leadership, IP and Global Growth",
            description = "Prepares students to take their ventures from campus pilots to regional or global organizations. Covers growth hacking, recruiting top-tier talent, corporate governance, intellectual property rights, and scaling mechanics.",
            estimatedDurationHours = "12 hrs",
            instructorName = "Engr. David Kojo",
            instructorTitle = "Founder of TechVanguard and Incubator Advisor",
            lessons = listOf(
                Lesson(
                    id = "ent401_l1",
                    courseId = "ent401",
                    title = "The Mechanics of Rapid Scaling",
                    description = "Transition from manual operations to automated growth loops. Scaling server architecture, customer support, and sales pipelines.",
                    durationString = "18:15",
                    durationSeconds = 1095,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-team-discussing-work-in-a-modern-workspace-42181-large.mp4",
                    topicCovered = "Operational leverage, scale bottlenecks, marketing automation.",
                    lessonNumber = 1
                ),
                Lesson(
                    id = "ent401_l2",
                    courseId = "ent401",
                    title = "Recruiting & Team Leadership",
                    description = "How to attract skilled developers, marketers, and operators when you have limited capital. Stock options, equity compensation, and culture.",
                    durationString = "15:50",
                    durationSeconds = 950,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-happy-businesswoman-explaining-graphs-on-tablet-42170-large.mp4",
                    topicCovered = "Stock option pools (ESOP), co-founder agreements, motivational leadership.",
                    lessonNumber = 2
                ),
                Lesson(
                    id = "ent401_l3",
                    courseId = "ent401",
                    title = "Intellectual Property & Exit Strategy",
                    description = "Protect your startup with patents, copyrights, and trademarks. Learn about mergers, acquisitions, and initial public offerings (IPOs).",
                    durationString = "20:05",
                    durationSeconds = 1205,
                    videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-businessman-signing-a-document-42183-large.mp4",
                    topicCovered = "IP filings, non-disclosures (NDAs), acquisition frameworks.",
                    lessonNumber = 3
                )
            )
        )
    )

    fun getCourseById(id: String): Course? = courses.find { it.id == id }
    fun getLessonById(courseId: String, lessonId: String): Lesson? =
        getCourseById(courseId)?.lessons?.find { it.id == lessonId }
}
