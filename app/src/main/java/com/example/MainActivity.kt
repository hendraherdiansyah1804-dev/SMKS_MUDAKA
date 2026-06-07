package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.SchoolFinanceApp
import com.example.viewmodel.SchoolFinanceViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: SchoolFinanceViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SchoolFinanceApp(viewModel)
    }
  }
}
