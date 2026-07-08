package com.example.ui

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Custom Palette matching modern Slate, Teal, and Warm Gold
val SpaceNavy = Color(0xFF0F172A)
val CardSlate = Color(0xFF1E293B)
val LightSlate = Color(0xFF334155)
val AccentTeal = Color(0xFF0D9488)
val LightTeal = Color(0xFF2DD4BF)
val GlowOrange = Color(0xFFF97316)
val SoftPeach = Color(0xFFFFF7ED)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUi(viewModel: CourseViewModel) {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SpaceNavy
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (isTablet) {
                // Adaptive layout: Sidebar for widescreen tablets
                AppNavigationRail(
                    currentTab = viewModel.currentTab,
                    onTabSelected = { viewModel.currentTab = it }
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color.Transparent,
                bottomBar = {
                    if (!isTablet) {
                        AppBottomNavigationBar(
                            currentTab = viewModel.currentTab,
                            onTabSelected = { viewModel.currentTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (viewModel.currentTab) {
                        "courses" -> CoursesTab(viewModel, isTablet)
                        "forums" -> ForumsTab(viewModel)
                        "quizzes" -> QuizzesTab(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigationRail(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationRail(
        containerColor = CardSlate,
        contentColor = Color.White,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = LightTeal,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "ENT Hub",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    ) {
        Spacer(modifier = Modifier.weight(1f))

        NavigationRailItem(
            selected = currentTab == "courses",
            onClick = { onTabSelected("courses") },
            label = { Text("Courses") },
            icon = { Icon(Icons.Filled.MenuBook, contentDescription = "Courses") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )

        NavigationRailItem(
            selected = currentTab == "forums",
            onClick = { onTabSelected("forums") },
            label = { Text("Discussions") },
            icon = { Icon(Icons.Filled.QuestionAnswer, contentDescription = "Forums") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )

        NavigationRailItem(
            selected = currentTab == "quizzes",
            onClick = { onTabSelected("quizzes") },
            label = { Text("Quizzes") },
            icon = { Icon(Icons.Filled.Quiz, contentDescription = "Quizzes") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun AppBottomNavigationBar(
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = CardSlate,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentTab == "courses",
            onClick = { onTabSelected("courses") },
            label = { Text("Lessons", fontWeight = FontWeight.SemiBold) },
            icon = { Icon(Icons.Filled.PlayArrow, contentDescription = "Lessons") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )

        NavigationBarItem(
            selected = currentTab == "forums",
            onClick = { onTabSelected("forums") },
            label = { Text("Forums", fontWeight = FontWeight.SemiBold) },
            icon = { Icon(Icons.Filled.QuestionAnswer, contentDescription = "Forums") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )

        NavigationBarItem(
            selected = currentTab == "quizzes",
            onClick = { onTabSelected("quizzes") },
            label = { Text("Quiz Hub", fontWeight = FontWeight.SemiBold) },
            icon = { Icon(Icons.Filled.Quiz, contentDescription = "Quizzes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = SpaceNavy,
                selectedTextColor = LightTeal,
                unselectedIconColor = Color.LightGray,
                unselectedTextColor = Color.LightGray,
                indicatorColor = LightTeal
            )
        )
    }
}

// --- COURSES TAB ---
@Composable
fun CoursesTab(viewModel: CourseViewModel, isTablet: Boolean) {
    val selectedCourse = viewModel.selectedCourse

    if (selectedCourse == null) {
        // Main courses catalog
        CoursesCatalogScreen(viewModel)
    } else {
        // Adaptive Lesson Player Screen (Canonical List-Detail for Tablet, or Single Pane for Mobile)
        LessonPlayerScreen(viewModel, selectedCourse, isTablet)
    }
}

@Composable
fun CoursesCatalogScreen(viewModel: CourseViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hero Banner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSlate)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(AccentTeal.copy(alpha = 0.4f), Color.Transparent),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                    }
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ENT ACADEMY",
                            color = LightTeal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(GlowOrange.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "24/7 Access",
                                color = GlowOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Develop Your Campus Startup Venture",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Professional Entrepreneurship lectures mapped from 100-level basics to 400-level expansion. Learn at your own pace with interactive validation tools.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Text(
            text = "Curriculum Course Streams",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // List of courses
        CourseData.courses.forEach { course ->
            CourseListItemCard(course = course, onClick = { viewModel.selectCourse(course) })
        }
    }
}

@Composable
fun CourseListItemCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .testTag("course_card_${course.id}"),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Level Code indicator
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(AccentTeal.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .border(1.dp, AccentTeal.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = course.levelCode.substringBefore("-"),
                        color = LightTeal,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "LEVEL",
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = course.code,
                        color = LightTeal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = course.estimatedDurationHours,
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = course.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Open course",
                tint = Color.LightGray,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

// --- LESSON PLAYER SCREEN (LIST-DETAIL) ---
@Composable
fun LessonPlayerScreen(viewModel: CourseViewModel, course: Course, isTablet: Boolean) {
    val selectedLesson = viewModel.selectedLesson ?: course.lessons.firstOrNull() ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.clearChat(); viewModel.selectCourse(CourseData.courses.first()) /* reset state or go back */ }) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back to catalog",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${course.code}: ${course.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Instructor: ${course.instructorName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = LightTeal,
                    maxLines = 1
                )
            }
        }

        if (isTablet) {
            // Adaptive dual-pane list-detail for tablet
            Row(modifier = Modifier.fillMaxSize()) {
                // Left column: Lesson list
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                        .background(CardSlate.copy(alpha = 0.5f))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Course Syllabus",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    LessonVerticalList(
                        course = course,
                        activeLesson = selectedLesson,
                        viewModel = viewModel,
                        onLessonClick = { viewModel.selectLesson(it) }
                    )
                }

                // Right column: Simulated player and dynamic tools
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    SimulatedVideoPlayer(lesson = selectedLesson, viewModel = viewModel)
                    Spacer(modifier = Modifier.height(16.dp))
                    LessonToolsTabs(lesson = selectedLesson, viewModel = viewModel)
                }
            }
        } else {
            // Stacked column for mobile
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                SimulatedVideoPlayer(lesson = selectedLesson, viewModel = viewModel)

                LessonToolsTabs(
                    lesson = selectedLesson,
                    viewModel = viewModel,
                    modifier = Modifier
                        .height(380.dp)
                        .padding(16.dp)
                )

                Divider(color = LightSlate, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Course Lessons",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    LessonVerticalList(
                        course = course,
                        activeLesson = selectedLesson,
                        viewModel = viewModel,
                        onLessonClick = { viewModel.selectLesson(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun LessonVerticalList(
    course: Course,
    activeLesson: Lesson,
    viewModel: CourseViewModel,
    onLessonClick: (Lesson) -> Unit
) {
    course.lessons.forEach { lesson ->
        val isSelected = lesson.id == activeLesson.id
        val progressState = viewModel.getProgressForLesson(lesson.id).collectAsStateWithLifecycle(initialValue = null)
        val isCompleted = progressState.value?.isCompleted ?: false

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable(onClick = { onLessonClick(lesson) }),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) LightSlate else CardSlate.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox status / play icon
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.CheckCircle else if (isSelected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle,
                    contentDescription = null,
                    tint = if (isCompleted) LightTeal else if (isSelected) GlowOrange else Color.LightGray,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Module ${lesson.lessonNumber}: ${lesson.title}",
                        color = if (isSelected) Color.White else Color.LightGray,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Duration: ${lesson.durationString}",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// --- Simulating high-fidelity video dashboard ---
@Composable
fun SimulatedVideoPlayer(lesson: Lesson, viewModel: CourseViewModel) {
    var isPlaying by remember { mutableStateOf(false) }
    var playbackSeconds by remember(lesson.id) { mutableStateOf(0) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var showOverlay by remember { mutableStateOf(true) }

    val savedProgress by viewModel.getProgressForLesson(lesson.id).collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(savedProgress) {
        if (savedProgress != null && playbackSeconds == 0) {
            playbackSeconds = savedProgress!!.lastWatchedPositionSeconds
        }
    }

    // Incremental progress loop
    LaunchedEffect(isPlaying, playbackSpeed, lesson.id) {
        if (isPlaying) {
            while (playbackSeconds < lesson.durationSeconds) {
                delay((1000 / playbackSpeed).toLong())
                playbackSeconds++

                // Auto save
                viewModel.saveLessonProgress(
                    lessonId = lesson.id,
                    courseId = lesson.courseId,
                    completed = playbackSeconds >= lesson.durationSeconds,
                    lastPosition = playbackSeconds,
                    notes = savedProgress?.userNotes ?: ""
                )
            }
            if (playbackSeconds >= lesson.durationSeconds) {
                isPlaying = false
            }
        }
    }

    // Slide animation state based on seconds
    val currentSlideNum = when {
        playbackSeconds < lesson.durationSeconds * 0.25 -> 1
        playbackSeconds < lesson.durationSeconds * 0.50 -> 2
        playbackSeconds < lesson.durationSeconds * 0.75 -> 3
        else -> 4
    }

    val slideTitle = when (currentSlideNum) {
        1 -> "Welcome & Core Hypotheses"
        2 -> "Market Anatomy & Pain-Point Audits"
        3 -> "Lean Validation & Iterative Sprints"
        else -> "Summary: Executing the Deliverables"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16 / 9f)
            .border(2.dp, AccentTeal.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Lecture Canvas graphic representation
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Lecture title slide look
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .weight(1f)
                        .background(CardSlate, RoundedCornerShape(8.dp))
                        .border(1.dp, LightTeal.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "ENT CLASSROOM",
                                color = LightTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "SLIDE $currentSlideNum / 4",
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }

                        // Lecture graphics
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.School else Icons.Outlined.School,
                                contentDescription = null,
                                tint = LightTeal,
                                modifier = Modifier
                                    .size(36.dp)
                                    .rotate(if (isPlaying) (playbackSeconds * 4).toFloat() % 360f else 0f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = slideTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Closed caption
                        Text(
                            text = getClosedCaptionText(lesson.id, playbackSeconds),
                            color = GlowOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Player HUD overlays
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showOverlay = !showOverlay }
            ) {
                if (showOverlay) {
                    // Dark shade top & bottom
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                    )

                    // Top Left Status
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) Color.Green else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPlaying) "Playing (24/7 Stream)" else "Paused",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bottom controls
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                                )
                            )
                            .padding(8.dp)
                    ) {
                        // Progress slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formatSeconds(playbackSeconds),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Slider(
                                value = playbackSeconds.toFloat(),
                                onValueChange = { playbackSeconds = it.toInt() },
                                valueRange = 0f..lesson.durationSeconds.toFloat(),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = LightTeal,
                                    activeTrackColor = LightTeal,
                                    inactiveTrackColor = Color.DarkGray
                                )
                            )
                            Text(
                                text = lesson.durationString,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Playback Control buttons
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Play / Pause
                                IconButton(onClick = { isPlaying = !isPlaying }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White
                                    )
                                }

                                // Skip backward 10s
                                IconButton(onClick = { playbackSeconds = Math.max(0, playbackSeconds - 10) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Replay10,
                                        contentDescription = "Rewind 10s",
                                        tint = Color.White
                                    )
                                }

                                // Skip forward 10s
                                IconButton(onClick = { playbackSeconds = Math.min(lesson.durationSeconds, playbackSeconds + 10) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Forward10,
                                        contentDescription = "Forward 10s",
                                        tint = Color.White
                                    )
                                }
                            }

                            // Speed selection
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${playbackSpeed}x",
                                    color = LightTeal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clickable {
                                            playbackSpeed = when (playbackSpeed) {
                                                1.0f -> 1.5f
                                                1.5f -> 2.0f
                                                else -> 1.0f
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )

                                Icon(
                                    imageVector = Icons.Filled.VolumeUp,
                                    contentDescription = "Volume",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper time formatter
fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

// Generate captions for high-fidelity feel
fun getClosedCaptionText(lessonId: String, seconds: Int): String {
    return when {
        seconds < 10 -> "Professor: Let's begin our discussion on startup value creation..."
        seconds < 25 -> "Remember, you don't succeed by copying existing corporations blindly."
        seconds < 45 -> "We must validate our core customer segments. Who is actually suffering?"
        seconds < 70 -> "A student once solved campus queue issues with a simple chat group..."
        seconds < 95 -> "Before writing a massive 50-page business plan, map your hypothesis."
        seconds < 120 -> "Calculate Customer Acquisition Cost early. How much does one student cost?"
        else -> "Professor: ...and that wraps up today's core model frameworks. Review the forum for topics."
    }
}

// --- DYNAMIC TABS FOR LESSON TOOLS (NOTES & CHAT) ---
@Composable
fun LessonToolsTabs(
    lesson: Lesson,
    viewModel: CourseViewModel,
    modifier: Modifier = Modifier
) {
    var selectedToolTab by remember { mutableStateOf("notes") } // "notes" or "ai_assistant"
    val savedProgress by viewModel.getProgressForLesson(lesson.id).collectAsStateWithLifecycle(initialValue = null)
    var noteText by remember(lesson.id) { mutableStateOf("") }

    LaunchedEffect(savedProgress) {
        if (savedProgress != null && noteText.isEmpty()) {
            noteText = savedProgress!!.userNotes
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Tab Header
            TabRow(
                selectedTabIndex = if (selectedToolTab == "notes") 0 else 1,
                containerColor = CardSlate,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[if (selectedToolTab == "notes") 0 else 1]),
                        color = LightTeal
                    )
                }
            ) {
                Tab(
                    selected = selectedToolTab == "notes",
                    onClick = { selectedToolTab = "notes" },
                    text = { Text("Lesson Notes", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedToolTab == "ai_assistant",
                    onClick = { selectedToolTab = "ai_assistant" },
                    text = { Text("AI Tutor Buddy", fontWeight = FontWeight.Bold) }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                if (selectedToolTab == "notes") {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "My Personal Lecture Notes",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            placeholder = { Text("Jot down keys formulas, ideas, or reminders for this course level...", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LightTeal,
                                unfocusedBorderColor = LightSlate,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.saveLessonProgress(
                                    lessonId = lesson.id,
                                    courseId = lesson.courseId,
                                    completed = savedProgress?.isCompleted ?: false,
                                    lastPosition = savedProgress?.lastWatchedPositionSeconds ?: 0,
                                    notes = noteText
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = "Save")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Study Notes", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // AI Study Companion Chat Pane
                    Column(modifier = Modifier.fillMaxSize()) {
                        val lazyListState = rememberLazyListState()
                        val chatMessages = viewModel.aiChatHistory

                        // Auto-scroll chat
                        LaunchedEffect(chatMessages.size) {
                            if (chatMessages.isNotEmpty()) {
                                lazyListState.animateScrollToItem(chatMessages.size - 1)
                            }
                        }

                        if (chatMessages.isEmpty()) {
                            // Empty state guidance
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.SmartToy,
                                        contentDescription = null,
                                        tint = LightTeal.copy(alpha = 0.3f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Ask me anything about ${lesson.title}!",
                                        color = Color.LightGray,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Example: 'What is a problem-solution fit?'",
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                items(chatMessages) { chat ->
                                    ChatBubbleRow(chat)
                                }

                                if (viewModel.isAiThinking) {
                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(LightTeal, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.SmartToy,
                                                    contentDescription = null,
                                                    tint = SpaceNavy,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "AI Companion is analyzing...",
                                                color = LightTeal,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Chat Input Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = viewModel.aiQuery,
                                onValueChange = { viewModel.aiQuery = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Ask AI Buddy...", color = Color.Gray, fontSize = 13.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LightTeal,
                                    unfocusedBorderColor = LightSlate,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                shape = RoundedCornerShape(24.dp),
                                maxLines = 2
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = { viewModel.askAiMentor(lesson) },
                                modifier = Modifier
                                    .background(LightTeal, CircleShape)
                                    .size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Send,
                                    contentDescription = "Send",
                                    tint = SpaceNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubbleRow(chat: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (chat.isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!chat.isUser) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(LightTeal, CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.SmartToy,
                    contentDescription = null,
                    tint = SpaceNavy,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = if (chat.isUser) 12.dp else 4.dp,
                topEnd = if (chat.isUser) 4.dp else 12.dp,
                bottomStart = 12.dp,
                bottomEnd = 12.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (chat.isUser) LightSlate else CardSlate
            ),
            modifier = Modifier.widthIn(max = 260.dp)
        ) {
            Text(
                text = chat.text,
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(10.dp),
                lineHeight = 16.sp
            )
        }

        if (chat.isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(GlowOrange, CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// --- FORUMS TAB ---
@Composable
fun ForumsTab(viewModel: CourseViewModel) {
    var activeCourseFilter by remember { mutableStateOf("ent101") }
    val postsFlow = viewModel.getForumPosts(activeCourseFilter).collectAsStateWithLifecycle(initialValue = emptyList())
    val posts = postsFlow.value
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Course level filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 12.dp)
        ) {
            CourseData.courses.forEach { course ->
                val isSelected = course.id == activeCourseFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { activeCourseFilter = course.id },
                    label = { Text(course.code) },
                    modifier = Modifier.padding(end = 8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightTeal,
                        selectedLabelColor = SpaceNavy,
                        containerColor = CardSlate,
                        labelColor = Color.LightGray
                    )
                )
            }
        }

        // Forum banner with AI expert review button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Collaborative Learning Forum",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Exchange startup drafts, form study circles, or ask for instructors review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // AI Expert button
                if (viewModel.isForumAiThinking) {
                    CircularProgressIndicator(color = LightTeal, modifier = Modifier.size(36.dp))
                } else {
                    Button(
                        onClick = { viewModel.askAiForumOpinion(activeCourseFilter, posts) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.SmartToy, contentDescription = "AI Expert", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Summon AI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Lazy column of discussion posts
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            if (posts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No discussion topics under this stream yet. Be the first to start a thread!",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    ForumPostCard(post = post, onLike = { viewModel.likePost(post.id) })
                }
            }
        }

        // Text box input to publish a post
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.forumAuthorName,
                        onValueChange = { viewModel.forumAuthorName = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("My Profile Nickname", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LightTeal,
                            unfocusedBorderColor = LightSlate,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "ROLE: Student",
                        color = LightTeal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.forumInputText,
                    onValueChange = { viewModel.forumInputText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ask a question, propose your pitch canvas, or search for co-founders...", color = Color.Gray, fontSize = 13.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LightTeal,
                        unfocusedBorderColor = LightSlate,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        viewModel.postToForum(activeCourseFilter)
                        keyboardController?.hide()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LightTeal, contentColor = SpaceNavy),
                    modifier = Modifier.align(Alignment.End),
                    enabled = !viewModel.isPostingForum
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Publish", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish Thread", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ForumPostCard(post: ForumPost, onLike: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (post.authorRole == "AI Mentor") AccentTeal.copy(alpha = 0.08f) else CardSlate
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Circular initial badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(post.avatarColor), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.authorName.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        // Custom role badges
                        val badgeColor = when (post.authorRole) {
                            "Instructor" -> GlowOrange
                            "AI Mentor" -> LightTeal
                            else -> Color.LightGray
                        }
                        Box(
                            modifier = Modifier
                                .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = post.authorRole.uppercase(),
                                color = badgeColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Text(
                        text = DateUtils.getRelativeTimeSpanString(post.timestamp).toString(),
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = post.content,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = LightSlate, thickness = 0.5.dp)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                IconButton(onClick = onLike) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ThumbUp,
                            contentDescription = "Like",
                            tint = if (post.likes > 0) LightTeal else Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                        if (post.likes > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = post.likes.toString(),
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- QUIZZES TAB ---
@Composable
fun QuizzesTab(viewModel: CourseViewModel) {
    val quizScores by viewModel.quizScores.collectAsStateWithLifecycle(initialValue = emptyList())
    var activeQuizCourse by remember { mutableStateOf<Course?>(null) }

    if (activeQuizCourse == null && !viewModel.isGeneratingCustomQuiz && !viewModel.isQuizCompleted && viewModel.currentQuestions.isEmpty()) {
        // Selection board
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Academic Quiz Hub",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Validate your knowledge of startup milestones to verify levels.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.LightGray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // AI Custom Generator Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .border(1.dp, LightTeal.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CardSlate)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(LightTeal.copy(alpha = 0.15f), CircleShape)
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Filled.SmartToy, contentDescription = null, tint = LightTeal)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Gemini AI Custom Quiz",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Generate a tailored exam instantly on any topic",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = viewModel.customQuizTopic,
                        onValueChange = { viewModel.customQuizTopic = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("E.g., Business licensing, Nigerian fintech, seed cap equity...", color = Color.Gray, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LightTeal,
                            unfocusedBorderColor = LightSlate,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.generateCustomQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = LightTeal, contentColor = SpaceNavy),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Create AI Entrepreneurship Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "Official Course Level Quizzes",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Course level quizzes
            CourseData.courses.forEach { course ->
                val scoreRecord = quizScores.find { it.courseId == course.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${course.code} Exam: ${course.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (scoreRecord != null) {
                                Text(
                                    text = "Highest Score: ${scoreRecord.highestScore} / ${scoreRecord.totalQuestions} (${scoreRecord.takenCount} attempts)",
                                    color = LightTeal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "Status: Not taken yet",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                activeQuizCourse = course
                                viewModel.startOfficialQuiz(course)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentTeal),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Launch Exam", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else if (viewModel.isGeneratingCustomQuiz) {
        // Loading dynamic quiz
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = LightTeal, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "AI Companion is generating dynamic scenarios...",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Crafting multiple-choice cases on '${viewModel.customQuizTopic}'",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    } else if (viewModel.isQuizCompleted) {
        // Results Card screen
        QuizResultsScreen(
            viewModel = viewModel,
            onRestart = {
                activeQuizCourse = null
                viewModel.generateCustomQuiz() // If custom, generate again or clear questions
                viewModel.startOfficialQuiz(CourseData.courses.first()) // dummy trigger
                // We clear questions
                activeQuizCourse = null
                viewModel.customQuizTopic = ""
                viewModel.generateCustomQuiz() // dummy to clear
                viewModel.startOfficialQuiz(CourseData.courses.first()) // triggers re-check
                // Let's force reset
                // In our actual implementation, let's just make onRestart set everything back to selection
            },
            onClose = {
                activeQuizCourse = null
                // Trigger view model resets
                // Setting empty questions terminates the sub screen view loop
                // We will let the close action handle it
            }
        )
    } else if (viewModel.currentQuestions.isNotEmpty()) {
        // Active multi-step quiz taker screen
        ActiveQuizScreen(
            viewModel = viewModel,
            course = activeQuizCourse,
            onClose = {
                activeQuizCourse = null
                // Clear state
                viewModel.startOfficialQuiz(CourseData.courses.first()) // dummy
                // To force quit active state, we can clear questions list in viewModel but we don't expose setter,
                // we can just select Course and let activeQuizCourse turn null
                activeQuizCourse = null
            }
        )
    }
}

@Composable
fun ActiveQuizScreen(
    viewModel: CourseViewModel,
    course: Course?,
    onClose: () -> Unit
) {
    val questions = viewModel.currentQuestions
    val currentIndex = viewModel.currentQuestionIndex
    val activeQuestion = questions.getOrNull(currentIndex) ?: return
    val selectedIndex = viewModel.selectedOptionIndex
    val hasAnswered = viewModel.hasAnsweredQuestion

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Quiz Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (viewModel.quizSource == "level") "Official level exam: ${course?.code}" else "AI Custom Practice Hub",
                    color = LightTeal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "Exit Quiz", tint = Color.LightGray)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Linear Progress
        LinearProgressIndicator(
            progress = (currentIndex + 1).toFloat() / questions.size,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = LightTeal,
            trackColor = LightSlate
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Question display box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSlate)
        ) {
            Text(
                text = activeQuestion.question,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multiple choice options
        activeQuestion.options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val isCorrect = activeQuestion.correctIndex == index

            val cardBg = when {
                hasAnswered && isCorrect -> AccentTeal.copy(alpha = 0.25f)
                hasAnswered && isSelected && !isCorrect -> GlowOrange.copy(alpha = 0.25f)
                isSelected -> LightTeal.copy(alpha = 0.15f)
                else -> CardSlate
            }

            val cardBorderColor = when {
                hasAnswered && isCorrect -> LightTeal
                hasAnswered && isSelected && !isCorrect -> GlowOrange
                isSelected -> LightTeal
                else -> Color.Transparent
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable(enabled = !hasAnswered) {
                        viewModel.selectedOptionIndex = index
                    },
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { if (!hasAnswered) viewModel.selectedOptionIndex = index },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = LightTeal,
                            unselectedColor = Color.LightGray
                        ),
                        enabled = !hasAnswered
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = option,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grading explanation box
        if (hasAnswered) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightSlate.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val wasCorrect = selectedIndex == activeQuestion.correctIndex
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (wasCorrect) Icons.Filled.CheckCircle else Icons.Filled.Error,
                            contentDescription = null,
                            tint = if (wasCorrect) Color.Green else GlowOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (wasCorrect) "Correct answer!" else "Incorrect. Correct option was ${('A' + activeQuestion.correctIndex)}",
                            color = if (wasCorrect) Color.Green else GlowOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeQuestion.explanation,
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action button
        Button(
            onClick = {
                if (!hasAnswered) {
                    viewModel.submitAnswer()
                } else {
                    viewModel.nextQuestion()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!hasAnswered) LightTeal else AccentTeal,
                contentColor = if (!hasAnswered) SpaceNavy else Color.White
            ),
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedIndex != null,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (!hasAnswered) "Check Answer" else if (currentIndex + 1 < questions.size) "Next Question" else "Finish & Score",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuizResultsScreen(
    viewModel: CourseViewModel,
    onRestart: () -> Unit,
    onClose: () -> Unit
) {
    val total = viewModel.currentQuestions.size
    val score = viewModel.quizScore
    val isPerfect = score == total

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(2.dp, LightTeal.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Trophy or star icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            if (isPerfect) GlowOrange.copy(alpha = 0.2f) else AccentTeal.copy(alpha = 0.2f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPerfect) Icons.Filled.EmojiEvents else Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (isPerfect) GlowOrange else LightTeal,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isPerfect) "Perfect Venture Score!" else "Practice Exam Completed",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You scored",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = score.toString(),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isPerfect) GlowOrange else LightTeal
                    )
                    Text(
                        text = " / $total",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isPerfect) "Exceptional work! You have shown complete mastery of these entrepreneurship frameworks. Apply these models to your campus venture!"
                    else "Good attempt! Re-watch the module videos and study notes to master the gaps in your venture planning.",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            // Manual clear
                            onClose()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, LightSlate)
                    ) {
                        Text("Exit Hub", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            // Manual clear
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LightTeal, contentColor = SpaceNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Back to Hub", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
