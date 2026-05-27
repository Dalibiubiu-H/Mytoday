package com.example.myto_do

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myto_do.data.AppPreferences
import com.example.myto_do.data.TodoRepository
import com.example.myto_do.ui.screens.CalendarScreen
import com.example.myto_do.ui.screens.ViewAnalysisScreen
import com.example.myto_do.ui.screens.WidgetScreen
import com.example.myto_do.ui.theme.MyTodoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = AppPreferences(applicationContext)
        val repository = TodoRepository(prefs)

        setContent {
            MyTodoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(repository, prefs)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(repository: TodoRepository, prefs: AppPreferences) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "calendar") {
        composable("calendar") {
            CalendarScreen(
                repository = repository,
                onNavigateToWidgets = { navController.navigate("widgets") },
                onNavigateToAnalysis = { navController.navigate("analysis") }
            )
        }
        composable("widgets") {
            WidgetScreen(
                onBack = { navController.popBackStack() },
                prefs = prefs,
                repository = repository
            )
        }
        composable("analysis") {
            ViewAnalysisScreen(
                onBack = { navController.popBackStack() },
                repository = repository
            )
        }
    }
}
