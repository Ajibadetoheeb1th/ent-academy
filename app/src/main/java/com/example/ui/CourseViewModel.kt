package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.api.GeminiClient

class CourseViewModel(private val repository: CourseRepository) : ViewModel() {

    // Selected state
    var selectedCourse by mutableStateOf<Course?>(null)
        private set

    var selectedLesson by mutableStateOf<Lesson?>(null)
        private set

    // Tabs / Screen state
    var currentTab by mutableStateOf("courses") // "courses", "forums", "quizzes"

    fun selectCourse(course: Course) {
        selectedCourse = course
        // Auto-select first lesson when course is selected
        selectedLesson = course.lessons.firstOrNull()
    }

    fun selectLesson(lesson: Lesson) {
        selectedLesson = lesson
    }

    // Load progress dynamically
    fun getProgressForCourse(courseId: String): Flow<List<LessonProgress>> =
        repository.getProgressForCourse(courseId)

    fun getProgressForLesson(lessonId: String): Flow<LessonProgress?> =
        repository.getProgressForLesson(lessonId)

    fun saveLessonProgress(lessonId: String, courseId: String, completed: Boolean, lastPosition: Int, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val progress = LessonProgress(
                lessonId = lessonId,
                courseId = courseId,
                isCompleted = completed,
                lastWatchedPositionSeconds = lastPosition,
                userNotes = notes,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveLessonProgress(progress)
        }
    }

    // Discussion Forums
    fun getForumPosts(courseId: String): Flow<List<ForumPost>> =
        repository.getPostsForCourse(courseId)

    var forumInputText by mutableStateOf("")
    var forumAuthorName by mutableStateOf("Student Pro")
    var isPostingForum by mutableStateOf(false)

    fun postToForum(courseId: String) {
        val content = forumInputText.trim()
        if (content.isEmpty()) return
        val author = forumAuthorName.trim().ifEmpty { "Anonymous Student" }

        viewModelScope.launch(Dispatchers.IO) {
            isPostingForum = true
            val post = ForumPost(
                courseId = courseId,
                authorName = author,
                authorRole = "Student",
                content = content,
                likes = 0,
                avatarColor = selectRandomColor(author)
            )
            repository.insertForumPost(post)
            forumInputText = ""
            isPostingForum = false
        }
    }

    fun likePost(postId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.likeForumPost(postId)
        }
    }

    private fun selectRandomColor(name: String): Int {
        val colors = listOf(
            0xFFF44336.toInt(), // Red
            0xFF9C27B0.toInt(), // Purple
            0xFF3F51B5.toInt(), // Indigo
            0xFF2196F3.toInt(), // Blue
            0xFF009688.toInt(), // Teal
            0xFF4CAF50.toInt(), // Green
            0xFFFF9800.toInt()  // Orange
        )
        val index = Math.abs(name.hashCode()) % colors.size
        return colors[index]
    }

    // AI Study Companion / Mentor inside Lesson Screen
    var aiQuery by mutableStateOf("")
    var isAiThinking by mutableStateOf(false)
    val aiChatHistory = mutableStateListOf<ChatMessage>()

    fun askAiMentor(lesson: Lesson) {
        val query = aiQuery.trim()
        if (query.isEmpty()) return
        aiChatHistory.add(ChatMessage(query, isUser = true))
        aiQuery = ""
        isAiThinking = true

        viewModelScope.launch {
            val prompt = """
                The student is currently watching Lesson ${lesson.lessonNumber}: "${lesson.title}" in Course "${CourseData.getCourseById(lesson.courseId)?.code}: ${CourseData.getCourseById(lesson.courseId)?.title}".
                The topic covered is: ${lesson.topicCovered}.
                The student's question is: "$query".
                Provide a helpful, crisp, highly educational response in 3-4 concise paragraphs. Focus on real-world student-friendly startup advice and campus context.
            """.trimIndent()

            val responseText = callGemini(prompt)
            aiChatHistory.add(ChatMessage(responseText, isUser = false))
            isAiThinking = false
        }
    }

    fun clearChat() {
        aiChatHistory.clear()
    }

    // AI Mentor in Discussion Forum (summarizer or expert response)
    var isForumAiThinking by mutableStateOf(false)

    fun askAiForumOpinion(courseId: String, posts: List<ForumPost>) {
        if (posts.isEmpty()) return
        isForumAiThinking = true

        viewModelScope.launch {
            val formattedThread = posts.take(5).joinToString("\n") {
                "- [${it.authorRole}] ${it.authorName}: ${it.content}"
            }
            val prompt = """
                You are the AI Study Companion, an expert advisor in Entrepreneurship.
                Below is a short thread of campus student discussion from our course forum:
                $formattedThread
                
                Please write an expert, highly encouraging, and insightful contribution to this thread.
                Address the students' questions or discussions. Give them practical, battle-tested startup tips.
                Keep your message under 120 words. Speak directly as the 'AI Study Companion'.
            """.trimIndent()

            val responseText = callGemini(prompt)

            withContext(Dispatchers.IO) {
                val aiPost = ForumPost(
                    courseId = courseId,
                    authorName = "AI Study Companion",
                    authorRole = "AI Mentor",
                    content = responseText,
                    likes = 0,
                    avatarColor = 0xFF4CAF50.toInt() // Vibrant Green for AI
                )
                repository.insertForumPost(aiPost)
            }
            isForumAiThinking = false
        }
    }

    // QUIZ STATE
    var quizSource by mutableStateOf("level") // "level" (official course exam), "ai" (gemini dynamic quiz)
    var customQuizTopic by mutableStateOf("")
    var isGeneratingCustomQuiz by mutableStateOf(false)
    var quizErrorMsg by mutableStateOf<String?>(null)

    // Current quiz questions
    var currentQuestions by mutableStateOf<List<QuizQuestion>>(emptyList())
        private set
    var currentQuestionIndex by mutableStateOf(0)
    var selectedOptionIndex by mutableStateOf<Int?>(null)
    var quizScore by mutableStateOf(0)
    var isQuizCompleted by mutableStateOf(false)
    var hasAnsweredQuestion by mutableStateOf(false)

    // Quiz records from room
    val quizScores: StateFlow<List<QuizScore>> = repository.getAllScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startOfficialQuiz(course: Course) {
        quizSource = "level"
        currentQuestions = getOfficialQuizQuestions(course.id)
        resetQuizState()
    }

    fun generateCustomQuiz() {
        val topic = customQuizTopic.trim()
        if (topic.isEmpty()) return
        isGeneratingCustomQuiz = true
        quizSource = "ai"
        quizErrorMsg = null

        viewModelScope.launch {
            val prompt = """
                You are a master of Entrepreneurship education. Generate a 5-question multiple choice quiz on the user's requested topic: "$topic".
                Each question must have exactly 4 options.
                Return ONLY a JSON array of objects conforming to the schema below.
                DO NOT write any chat, explanations, or enclosing code blocks except the JSON array itself.
                
                [
                  {
                    "question": "The question text, related to the topic",
                    "options": ["Option 1", "Option 2", "Option 3", "Option 4"],
                    "correctIndex": 0,
                    "explanation": "Brief context on why the option at correctIndex is correct."
                  }
                ]
            """.trimIndent()

            val rawResponse = callGemini(prompt, isJson = true)
            val cleaned = cleanJson(rawResponse)

            try {
                val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                val listType = Types.newParameterizedType(List::class.java, QuizQuestion::class.java)
                val adapter = moshi.adapter<List<QuizQuestion>>(listType)
                val parsedQuestions = adapter.fromJson(cleaned)

                if (!parsedQuestions.isNullOrEmpty()) {
                    currentQuestions = parsedQuestions
                    resetQuizState()
                } else {
                    quizErrorMsg = "Failed to parse generated questions. Please try again."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                quizErrorMsg = "Gemini returned inconsistent data format. Retry with a more specific topic!"
            } finally {
                isGeneratingCustomQuiz = false
            }
        }
    }

    private fun resetQuizState() {
        currentQuestionIndex = 0
        selectedOptionIndex = null
        quizScore = 0
        isQuizCompleted = false
        hasAnsweredQuestion = false
    }

    fun submitAnswer() {
        val selected = selectedOptionIndex ?: return
        hasAnsweredQuestion = true
        val correct = currentQuestions[currentQuestionIndex].correctIndex
        if (selected == correct) {
            quizScore++
        }
    }

    fun nextQuestion() {
        if (currentQuestionIndex + 1 < currentQuestions.size) {
            currentQuestionIndex++
            selectedOptionIndex = null
            hasAnsweredQuestion = false
        } else {
            isQuizCompleted = true
            // If official quiz, save score to DB
            if (quizSource == "level" && selectedCourse != null) {
                val courseId = selectedCourse!!.id
                viewModelScope.launch(Dispatchers.IO) {
                    val existing = repository.getScoreForCourse(courseId).first()
                    val newHigh = if (existing != null) {
                        Math.max(existing.highestScore, quizScore)
                    } else {
                        quizScore
                    }
                    val record = QuizScore(
                        courseId = courseId,
                        highestScore = newHigh,
                        totalQuestions = currentQuestions.size,
                        takenCount = (existing?.takenCount ?: 0) + 1,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.saveQuizScore(record)
                }
            }
        }
    }

    private fun cleanJson(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substringAfter("```json")
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substringAfter("```")
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substringBeforeLast("```")
        }
        return cleaned.trim()
    }

    private suspend fun callGemini(prompt: String, isJson: Boolean = false): String = withContext(Dispatchers.IO) {
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isBlank()) {
            return@withContext getOfflineMockResponse(prompt, isJson)
        }

        val config = if (isJson) {
            com.example.api.GenerationConfig(responseMimeType = "application/json", temperature = 0.4f)
        } else {
            com.example.api.GenerationConfig(temperature = 0.7f)
        }

        val request = com.example.api.GenerateContentRequest(
            contents = listOf(
                com.example.api.Content(
                    parts = listOf(com.example.api.Part(text = prompt))
                )
            ),
            generationConfig = config
        )

        try {
            val response = GeminiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I had trouble generating a response. Please verify your connection or key and try again."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error contacting Gemini API: ${e.message}. Falling back to smart simulation."
        }
    }

    private fun getOfflineMockResponse(prompt: String, isJson: Boolean): String {
        if (isJson) {
            // Mock dynamic quiz response
            return """
                [
                  {
                    "question": "What is the primary objective of bootstrapping a new campus startup?",
                    "options": [
                      "Securing high-interest commercial bank loans early",
                      "Launching with minimal expenses, self-funding, and using initial customer revenues to grow",
                      "Hiring a full team of senior software engineers on Day 1",
                      "Applying for government grants before defining a product"
                    ],
                    "correctIndex": 1,
                    "explanation": "Bootstrapping centers on minimizing costs, self-funding, and utilizing cash flow from initial sales to fuel sustainable growth."
                  },
                  {
                    "question": "In customer discovery, why is 'The Mom Test' framework highly recommended?",
                    "options": [
                      "It teaches you how to design colorful brochures for parents",
                      "It teaches you to ask about concrete past behavior rather than hypothetical future promises",
                      "It helps you calculate the cost of equity dilution",
                      "It forces parents to buy your campus prototype"
                    ],
                    "correctIndex": 1,
                    "explanation": "The Mom Test teaches you to ask specific, past behavioral questions so that people cannot simply lie or give polite, useless compliments."
                  },
                  {
                    "question": "Which of these is considered a 'Unit Economic' metric for student ventures?",
                    "options": [
                      "The visual layout of the logo",
                      "The Customer Acquisition Cost (CAC) vs Customer Lifetime Value (LTV)",
                      "The size of the university campus",
                      "The number of likes on a discussion forum post"
                    ],
                    "correctIndex": 1,
                    "explanation": "Unit economics analyzes the direct revenues and costs associated with a single customer unit, primarily LTV and CAC."
                  },
                  {
                    "question": "What is the major advantage of completing a 1-page Lean Canvas over a traditional business plan?",
                    "options": [
                      "It guarantees automated venture capital funding",
                      "It is extremely rapid to update as you discover and test customer assumptions",
                      "It is legally recognized as a corporate patent",
                      "It requires three separate professors to grade"
                    ],
                    "correctIndex": 1,
                    "explanation": "Lean Canvas is highly visual, rapid to update, and encourages continuous experimentation and pivot without getting bogged down in unproven 50-page reports."
                  },
                  {
                    "question": "When scaling a venture, operational leverage means:",
                    "options": [
                      "Revenue increases significantly faster than operating expenses",
                      "Operating expenses grow faster than your client base",
                      "Hiring more student supervisors to do physical distribution",
                      "Shutting down customer support lines to save money"
                    ],
                    "correctIndex": 0,
                    "explanation": "Operational leverage occurs when a business can increase its sales volume without needing a proportional increase in fixed or variable operating costs."
                  }
                ]
            """.trimIndent()
        } else {
            // Mock Tutor response
            return """
                To solve real student problems on campus, look closely at daily discomforts: laundry queues, textbook sharing, campus lunch delivery, or tutorial assistance. 
                
                The key to entrepreneurship is validating your ideas with real potential buyers before spending money. Ask open-ended questions like: "What is the hardest part about getting food on campus during rush hours?" instead of asking "Would you buy my delivery app?". 
                
                By focusing on actual behavior, you avoid false validation and build services that solve genuine needs. Let me know if you want to explore lean canvas validation or budgeting for your startup concept!
            """.trimIndent()
        }
    }

    private fun getOfficialQuizQuestions(courseId: String): List<QuizQuestion> {
        return when (courseId) {
            "ent101" -> listOf(
                QuizQuestion(
                    question = "What is the fundamental starting point of the entrepreneurial mindset?",
                    options = listOf(
                        "A. Writing a 50-page business plan document",
                        "B. Raising $100,000 from campus venture capitals",
                        "C. Identifying an unmet need or painful problem in the community",
                        "D. Registering a company name and trademark with the government"
                    ),
                    correctIndex = 2,
                    explanation = "Entrepreneurship starts with noticing and defining a genuine pain point or unmet need. Solutions are only valuable if they solve a real problem."
                ),
                QuizQuestion(
                    question = "What does 'bootstrapping' mean for a student founder?",
                    options = listOf(
                        "A. Hiring highly paid professional managers from day one",
                        "B. Launching using personal savings, minimal resources, and organic sales revenue",
                        "C. Exclusively looking for bank loans and corporate equity funding",
                        "D. Merging your campus venture with a major tech corporation"
                    ),
                    correctIndex = 1,
                    explanation = "Bootstrapping is starting and growing a business using existing personal resources and operating revenues rather than outside investment."
                ),
                QuizQuestion(
                    question = "What is social entrepreneurship primarily focused on?",
                    options = listOf(
                        "A. Maximizing shareholder returns with no regard for ethics",
                        "B. Building a massive social media following to go viral on campus",
                        "C. Solving societal, environmental, or community problems in a financially sustainable way",
                        "D. Hosting charity campus concerts and distributing free goods without any revenue model"
                    ),
                    correctIndex = 2,
                    explanation = "Social entrepreneurship combines the mission of a social venture with the financial discipline and market-driven approach of a business."
                )
            )
            "ent201" -> listOf(
                QuizQuestion(
                    question = "What document does the 1-page Lean Canvas model seek to replace?",
                    options = listOf(
                        "A. The corporate bank statement",
                        "B. The 50-page traditional business plan report",
                        "C. The intellectual property certificate",
                        "D. The employee stock option agreement"
                    ),
                    correctIndex = 1,
                    explanation = "The Lean Canvas replaces traditional long-form business plans with a visual, rapid-to-update 1-page blueprint that matches fast-changing startups."
                ),
                QuizQuestion(
                    question = "What is the core purpose of Customer Discovery?",
                    options = listOf(
                        "A. Pitching your product aggressively to get early student sales",
                        "B. Getting students to sign up for spam newsletters",
                        "C. Testing core business hypotheses through open, unbiased interviews with potential buyers",
                        "D. Registering your startup idea to win campus innovation prizes"
                    ),
                    correctIndex = 2,
                    explanation = "Customer discovery is about learning about your customers' problems, behavior, and environment before you build a full solution."
                ),
                QuizQuestion(
                    question = "A 'Minimum Viable Product' (MVP) should be designed to:",
                    options = listOf(
                        "A. Look visually perfect and handle scale for millions of users",
                        "B. Include every single feature your competitors have",
                        "C. Maximize learning about customer demand with the minimum effort and expense",
                        "D. Secure a patent and legal protection before launch"
                    ),
                    correctIndex = 2,
                    explanation = "An MVP is built with the minimum set of features necessary to gather validated learning about customer willingness to buy and use."
                )
            )
            "ent301" -> listOf(
                QuizQuestion(
                    question = "If you spend $200 on campus flyering and recruit 40 paying customers, what is your CAC?",
                    options = listOf(
                        "A. $200.00",
                        "B. $5.00",
                        "C. $40.00",
                        "D. $10.00"
                    ),
                    correctIndex = 1,
                    explanation = "Customer Acquisition Cost (CAC) is calculated by dividing total acquisition marketing costs ($200) by the number of customers acquired (40) = $5."
                ),
                QuizQuestion(
                    question = "What does 'LTV' stand for in startup finance?",
                    options = listOf(
                        "A. Long Term Valuation of the firm",
                        "B. Lean Target Verification system",
                        "C. Lifetime Value of a single customer",
                        "D. Limited Tenure Venture equity"
                    ),
                    correctIndex = 2,
                    explanation = "LTV (Lifetime Value) represents the total amount of money a customer is expected to spend on your product or service during their lifecycle."
                ),
                QuizQuestion(
                    question = "What is 'equity dilution' in startup fundraising?",
                    options = listOf(
                        "A. Lowering the retail price of your service to increase sales",
                        "B. The reduction in founders' ownership percentage as new equity investors join the cap table",
                        "C. Splitting student co-founding teams when disputes arise",
                        "D. Paying cash dividends to campus administrative authorities"
                    ),
                    correctIndex = 1,
                    explanation = "When new investors buy newly issued shares, the percentage of the company owned by the original founders decreases, which is called dilution."
                )
            )
            "ent401" -> listOf(
                QuizQuestion(
                    question = "What are ESOPs (Employee Stock Option Pools) primarily used for in startup team building?",
                    options = listOf(
                        "A. Measuring website traffic and server response latency",
                        "B. Compensating and incentivizing early, key hires with options to buy company stock",
                        "C. Registering standard campus patent disclosures",
                        "D. Auditing quarterly bookkeeping entries"
                    ),
                    correctIndex = 1,
                    explanation = "ESOPs let startups attract high-level talent by offering equity stake (stock options) instead of high market-rate cash salaries."
                ),
                QuizQuestion(
                    question = "An exit strategy (such as an Acquisition or IPO) allows founders to:",
                    options = listOf(
                        "A. Abandon the business due to student bankruptcy",
                        "B. Liquidate their ownership stake in exchange for cash or shares of a larger acquiring corporation",
                        "C. Avoid campus administrative review and academic penalties",
                        "D. Archive and shut down the course discussion boards"
                    ),
                    correctIndex = 1,
                    explanation = "An exit strategy is how founders and early investors monetize their equity, realizing gains after years of bootstrapping."
                ),
                QuizQuestion(
                    question = "What is the main differentiator between 'Scaling' and 'Growing'?",
                    options = listOf(
                        "A. Scaling requires renting a larger physical corporate office",
                        "B. Scaling is increasing revenue exponentially while costs grow linearly or remain flat",
                        "C. Scaling is done exclusively on social media channels like Twitter",
                        "D. Scaling requires hiring an entirely new instructor team"
                    ),
                    correctIndex = 1,
                    explanation = "Scaling is growing revenues at a much faster rate than your operating costs. Simple growth usually means costs and revenues increase at a similar pace."
                )
            )
            else -> emptyList()
        }
    }
}

// Data structures for chat and quizzes
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

// ViewModel Provider Factory
class CourseViewModelFactory(private val repository: CourseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CourseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CourseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
