package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.EstateRepository
import com.example.ui.EstateProApp
import com.example.ui.theme.EstateProTheme
import com.example.ui.viewmodel.EstateViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val repository = EstateRepository.create(applicationContext)
    setContent {
      EstateProTheme {
        val estateViewModel: EstateViewModel = viewModel(
          factory = EstateViewModel.Factory(repository)
        )
        EstateProApp(viewModel = estateViewModel)
      }
    }
  }
}
