package com.example.marioneduapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.screen.GameScreen
import com.example.marioneduapp.screen.LandingScreen
import com.example.marioneduapp.screen.ScoreScreen
import com.example.marioneduapp.screen.SettingScreen
import com.example.marioneduapp.ui.theme.MarionEduAppTheme
import com.example.marioneduapp.viewModel.AppViewModel
import com.example.marioneduapp.viewModel.AppViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allow the application to draw edge-to-edge.
        enableEdgeToEdge()

        val currentContext = applicationContext

        setContent {

            // Store the selected theme in Compose state.
            // rememberSaveable preserves this during normal rotation.
            var themeMode by rememberSaveable {
                mutableStateOf("SYSTEM")
            }

            // Detect the device's current appearance.
            val systemDarkTheme = isSystemInDarkTheme()

            // Decide whether Maths Adventure should use dark mode.
            val darkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> systemDarkTheme
            }

            // Apply the selected theme to all screens.
            MarionEduAppTheme(
                darkTheme = darkTheme
            ) {

                AppNav(
                    currentContext = currentContext,
                    themeMode = themeMode,
                    onThemeModeChange = { selectedMode ->
                        themeMode = selectedMode
                    }
                )
            }
        }
    }
}

// Controls navigation between the app's screens.
@Composable
fun AppNav(
    currentContext: Context,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    // Keep one navigation controller for the entire application.
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "landing",
        modifier = modifier
    ) {

        // Welcome screen and username validation.
        composable("landing") {
            LandingScreen(navController)
        }

        // Settings receives and updates the global theme selection.
        composable("setting") {
            SettingScreen(
                navController = navController,
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )
        }

        // The game receives the username from Landing.
        composable(
            route = "game/{username}",
            arguments = listOf(
                navArgument("username") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val username = backStackEntry.arguments
                ?.getString("username")
                .orEmpty()

            GameScreen(
                currentContext = currentContext,
                navController = navController,
                username = username
            )
        }

        // Existing score history screen.
        composable("score") {
            ScoreScreen(navController)
        }

        // Temporary database testing screen.
        composable("testDB") {
            TestDBScreen(currentContext)
        }
    }
}

// Existing Room database testing screen.
// We'll replace this testing workflow with proper score saving later.
@Composable
fun TestDBScreen(
    currentContext: Context,
    modifier: Modifier = Modifier
) {

    // Open the existing Room database.
    val db = remember(currentContext) {
        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Create our existing Room ViewModel.
    val factory = remember(db) {
        AppViewModelFactory(db.appDao())
    }

    val appViewModel: AppViewModel = viewModel(
        factory = factory
    )

    // Observe database entries.
    val users by appViewModel.users
        .collectAsStateWithLifecycle(initialValue = emptyList())

    // Input used by the temporary database test.
    var name by remember {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            label = {
                Text("Username")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {

            Button(
                onClick = {
                    appViewModel.addUser(name)
                    name = ""
                }
            ) {
                Text("Add User")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    appViewModel.clearUsers()
                }
            ) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {

            items(users) { user ->

                Text(
                    text = "ID: ${user.id}, " +
                            "${user.username}, " +
                            "score=${user.score}, " +
                            "level=${user.level}"
                )
            }
        }
    }
}
