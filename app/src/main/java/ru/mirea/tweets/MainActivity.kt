package ru.mirea.tweets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import ru.mirea.tweets.auth.TokenManager
import ru.mirea.tweets.navigation.NavGraph
import ru.mirea.tweets.navigation.Screen
import ru.mirea.tweets.ui.theme.TweetsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Проверяем, есть ли сохраненный токен
        val tokenManager = TokenManager(this)
        val startDestination = if (tokenManager.isLoggedIn()) {
            Screen.Feed.route
        } else {
            Screen.Login.route
        }

        setContent {
            val app = application as TweetsApplication
            var isDarkTheme by remember { mutableStateOf(app.darkTheme) }

            TweetsTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        startDestination = startDestination,
                        onThemeChange = { darkTheme ->
                            app.switchTheme(darkTheme)
                            isDarkTheme = darkTheme
                        }
                    )
                }
            }
        }
    }
}