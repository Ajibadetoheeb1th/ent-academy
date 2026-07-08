package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.CourseRepository
import com.example.ui.AppUi
import com.example.ui.CourseViewModel
import com.example.ui.CourseViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
    val repository = CourseRepository(
        database.lessonProgressDao(),
        database.quizScoreDao(),
        database.forumPostDao()
    )

    setContent {
      MyApplicationTheme {
        val viewModel: CourseViewModel = viewModel(factory = CourseViewModelFactory(repository))
        AppUi(viewModel = viewModel)
      }
    }
  }
}
