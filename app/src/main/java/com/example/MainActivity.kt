package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.RoutineRepository
import com.example.ui.RoutineScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.RoutineViewModel
import com.example.ui.viewmodel.RoutineViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database & Repository
        val database = AppDatabase.getDatabase(this)
        val repository = RoutineRepository(database.routineDao())
        
        // Define ViewModel utilizing Simple Constructor Injection via Factory
        val viewModel: RoutineViewModel by viewModels {
            RoutineViewModelFactory(repository)
        }
        
        enableEdgeToEdge()
        
        setContent {
            val systemTheme = isSystemInDarkTheme()
            var darkThemeEnabled by remember { mutableStateOf(systemTheme) }
            
            MyApplicationTheme(darkTheme = darkThemeEnabled) {
                RoutineScreen(
                    viewModel = viewModel,
                    isDarkTheme = darkThemeEnabled,
                    onToggleTheme = { darkThemeEnabled = !darkThemeEnabled },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
