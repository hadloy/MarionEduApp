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

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.database.AppDatabase

import com.example.marioneduapp.screen.GameScreen
import com.example.marioneduapp.screen.LandingScreen
import com.example.marioneduapp.screen.ScoreScreen
import com.example.marioneduapp.screen.SettingScreen

import com.example.marioneduapp.ui.theme.MarionEduAppTheme

import com.example.marioneduapp.viewModel.AppViewModel
import com.example.marioneduapp.viewModel.AppViewModelFactory

/**
 * Main entry point for Maths Adventure.
 *
 * Responsibilities:
 * - Load saved settings
 * - Apply the selected appearance
 * - Pass the settings to our navigation screens
 *
 * Game logic remains in its own ViewModels.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw behind Android's system bars.
        enableEdgeToEdge()

        // Use the application context for preferences.
        val currentContext = applicationContext

        setContent {

            /**
             * Create AppPreferences once for this composition.
             *
             * The class reads and writes Android SharedPreferences.
             * It stores settings independently of our Room database.
             */
            val appPreferences = remember {
                AppPreferences(currentContext)
            }

            /**
             * Load the saved settings on application startup.
             *
             * Compose observes these mutableStateOf values.
             * Whenever a value changes, the relevant UI updates.
             */
            var themeMode by remember {
                mutableStateOf(appPreferences.themeMode)
            }

            var musicEnabled by remember {
                mutableStateOf(appPreferences.musicEnabled)
            }

            var soundEffectsEnabled by remember {
                mutableStateOf(appPreferences.soundEffectsEnabled)
            }

            /**
             * Apply either the selected theme or the device theme.
             *
             * SYSTEM uses the current Android appearance.
             */
            val systemDark = isSystemInDarkTheme()

            val darkTheme = when (themeMode) {
                AppPreferences.THEME_LIGHT -> false
                AppPreferences.THEME_DARK -> true
                else -> systemDark
            }

            /**
             * The theme wraps the entire navigation system.
             *
             * Therefore, changing the appearance in Settings
             * updates Landing, Game, Results and other screens.
             */
            MarionEduAppTheme(
                darkTheme = darkTheme
            ) {

                AppNav(
                    currentContext = currentContext,

                    themeMode = themeMode,

                    onThemeModeChange = { newMode ->

                        // Update Compose immediately.
                        themeMode = newMode

                        // Save the selected theme on the device.
                        appPreferences.themeMode = newMode
                    },

                    musicEnabled = musicEnabled,

                    onMusicEnabledChange = { enabled ->

                        // Update the switch immediately.
                        musicEnabled = enabled

                        // Store the preference for future launches.
                        appPreferences.musicEnabled = enabled
                    },

                    soundEffectsEnabled = soundEffectsEnabled,

                    onSoundEffectsEnabledChange = { enabled ->

                        // Update the switch immediately.
                        soundEffectsEnabled = enabled

                        // Store the preference for future launches.
                        appPreferences.soundEffectsEnabled = enabled
                    }
                )
            }
        }
    }
}

/**
 * Navigation controller for Maths Adventure.
 *
 * We pass the three preferences only to Settings.
 * Other screens keep their existing interfaces.
 */
@Composable
fun AppNav(
    currentContext: Context,

    themeMode: String,
    onThemeModeChange: (String) -> Unit,

    musicEnabled: Boolean,
    onMusicEnabledChange: (Boolean) -> Unit,

    soundEffectsEnabled: Boolean,
    onSoundEffectsEnabledChange: (Boolean) -> Unit,

    modifier: Modifier = Modifier
) {

    // One navigation controller manages the screen history.
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "landing",
        modifier = modifier
    ) {

        // LANDING SCREEN
        // Collects the nickname and starts the game.
        composable("landing") {
            LandingScreen(
                navController = navController
            )
        }

        // SETTINGS SCREEN
        // Receives the current values and change callbacks.
        composable("setting") {

            SettingScreen(
                navController = navController,

                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,

                musicEnabled = musicEnabled,
                onMusicEnabledChange = onMusicEnabledChange,

                soundEffectsEnabled = soundEffectsEnabled,
                onSoundEffectsEnabledChange =
                    onSoundEffectsEnabledChange
            )
        }

        // GAME SCREEN
        // The nickname is passed through the navigation route.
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

        // SCORE HISTORY
        // We'll connect completed sessions to Room later.
        composable("score") {
            ScoreScreen(
                navController = navController
            )
        }

        // TEMPORARY DATABASE TEST
        // Keep this route until Room score saving is integrated.
        composable("testDB") {
            TestDBScreen(
                currentContext = currentContext
            )
        }
    }
}

/**
 * Temporary Room testing screen.
 *
 * Allows us to confirm the existing database still works.
 * This is separate from the new appearance/audio settings.
 */
@Composable
fun TestDBScreen(
    currentContext: Context,
    modifier: Modifier = Modifier
) {

    // Open the existing Room database once per context.
    val db = remember(currentContext) {

        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Supply the DAO to our existing AppViewModel.
    val factory = remember(db) {
        AppViewModelFactory(
            db.appDao()
        )
    }

    val appViewModel: AppViewModel = viewModel(
        factory = factory
    )

    // Observe database rows with lifecycle awareness.
    val users by appViewModel.users
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    // Temporary username input for manual database testing.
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

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Row {

            Button(
                onClick = {
                    appViewModel.addUser(name)
                    name = ""
                }
            ) {
                Text("Add User")
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Button(
                onClick = {
                    appViewModel.clearUsers()
                }
            ) {
                Text("Clear")
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Show each record retrieved from Room.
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
