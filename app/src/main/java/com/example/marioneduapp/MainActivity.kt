package com.example.marioneduapp

import android.content.Context
import android.net.Uri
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import androidx.room.Room

import com.example.marioneduapp.data.preferences.AppPreferences
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.screen.GameScreen
import com.example.marioneduapp.screen.HomeScreen
import com.example.marioneduapp.screen.LandingScreen
import com.example.marioneduapp.screen.LearningProgressScreen
import com.example.marioneduapp.screen.ScoreScreen
import com.example.marioneduapp.screen.SettingScreen
import com.example.marioneduapp.ui.components.AppBottomBar
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.ui.theme.MarionEduAppTheme
import com.example.marioneduapp.viewModel.AppViewModel
import com.example.marioneduapp.viewModel.AppViewModelFactory

/**
 * Main entry point for Maths Adventure.
 *
 * Responsibilities:
 * - Load and save preferences.
 * - Apply the current theme.
 * - Display the application navigation system.
 *
 * Game logic and Room score saving remain in
 * their existing ViewModels and repositories.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val currentContext = applicationContext

        setContent {

            // Read persistent appearance and audio settings.
            val preferences = remember {
                AppPreferences(currentContext)
            }

            var themeMode by remember {
                mutableStateOf(preferences.themeMode)
            }

            var musicEnabled by remember {
                mutableStateOf(preferences.musicEnabled)
            }

            var soundEffectsEnabled by remember {
                mutableStateOf(preferences.soundEffectsEnabled)
            }

            // Choose the correct colour scheme.
            val darkTheme = when (themeMode) {
                AppPreferences.THEME_LIGHT -> false
                AppPreferences.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }

            // Wrap every screen in the selected theme.
            MarionEduAppTheme(darkTheme = darkTheme) {

                AppNav(
                    currentContext = currentContext,

                    themeMode = themeMode,
                    onThemeModeChange = { newMode ->
                        themeMode = newMode
                        preferences.themeMode = newMode
                    },

                    musicEnabled = musicEnabled,
                    onMusicEnabledChange = { enabled ->
                        musicEnabled = enabled
                        preferences.musicEnabled = enabled
                    },

                    soundEffectsEnabled = soundEffectsEnabled,
                    onSoundEffectsEnabledChange = { enabled ->
                        soundEffectsEnabled = enabled
                        preferences.soundEffectsEnabled = enabled
                    }
                )
            }
        }
    }
}

/**
 * Application navigation.
 *
 * Navigation flow:
 *
 * Welcome -> Home -> Game
 *                  -> Scores
 *                  -> Settings
 *
 * The bottom navigation bar is shown after the
 * player has entered a nickname.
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

    // One controller owns the app's navigation history.
    val navController = rememberNavController()

    // True while the player is completing a question round.
// The bottom bar is hidden only on the active game screen.
    var isGameRoundActive by rememberSaveable {
        mutableStateOf(false)
    }

    // Preserve the current username during normal rotation.
    var activeUsername by rememberSaveable {
        mutableStateOf("")
    }

    // Observe the visible route for the selected tab.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    val landscape = isLandscape()

    // Create username-aware navigation destinations.
    val homeRoute = "home/${Uri.encode(activeUsername)}"
    val gameRoute = "game/${Uri.encode(activeUsername)}"

    /**
     * Navigate between the four main destinations: Home, Play, Scores and Settings.
     *
     * The username remains available through activeUsername in AppNav.
     *
     * launchSingleTop prevents opening a duplicate destination when tapping the same tab again.
     *
     */
    val navigateToTab: (String) -> Unit = { destination ->

        if (activeUsername.isNotBlank()) {

            navController.navigate(destination) {

                // Avoid opening another copy when
                // the destination is already on top.
                launchSingleTop = true
            }
        }
    }
    /**
     * Keep the bottom bar on the main app screens.
     *
     * The initial Welcome screen stays separate.
     * The temporary database test route stays separate too.
     */
    /**
     * Display bottom navigation on Home, Level Selection,
     * Score History and Settings.
     *
     * Hide it while an actual game round is running.
     *
     * This gives the puzzle and multiple-choice answers
     * additional vertical space.
     */
    val isOnGameRoute = currentRoute.startsWith("game/")

    val isMainDestination =
        currentRoute.startsWith("home/") ||
                isOnGameRoute ||
                currentRoute == "score" ||
                currentRoute == "setting"

    val showBottomBar =
        activeUsername.isNotBlank() &&
                isMainDestination &&
                !(isOnGameRoute && isGameRoundActive)

    val selectedDestination = when {
        currentRoute.startsWith("home/") -> "home"
        currentRoute.startsWith("game/") -> "game"
        currentRoute == "score" -> "score"
        currentRoute == "setting" -> "setting"
        else -> ""
    }

    /**
     * Outer Scaffold owns the shared bottom navigation.
     *
     * Each destination continues to manage its own
     * content, including gameplay and Settings.
     */
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {

            if (showBottomBar) {

                AppBottomBar(
                    selectedDestination = selectedDestination,
                    landscape = landscape,
                    onHome = {
                        navigateToTab(homeRoute)
                    },
                    onPlay = {
                        navigateToTab(gameRoute)
                    },
                    onScores = {
                        navigateToTab("score")
                    },
                    onSettings = {
                        navigateToTab("setting")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "landing",
            modifier = Modifier.padding(innerPadding)
        ) {

            // =====================================
            // WELCOME / USERNAME SCREEN
            // =====================================
            composable("landing") {

                LandingScreen(
                    onStartAdventure = { enteredName ->

                        // Store the validated player's name.
                        activeUsername = enteredName

                        // Open the personalised Home screen.
                        navController.navigate(
                            "home/${Uri.encode(enteredName)}"
                        ) {
                            launchSingleTop = true
                        }
                    },

                    onSettings = {
                        navController.navigate("setting")
                    }
                )
            }

            // =====================================
            // PERSONALISED HOME SCREEN
            // =====================================
            composable(
                route = "home/{username}",
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val username = entry.arguments
                    ?.getString("username")
                    .orEmpty()

                // Restore username after navigation-state
                // recreation where applicable.
                LaunchedEffect(username) {
                    if (username.isNotBlank()) {
                        activeUsername = username
                    }
                }

                HomeScreen(
                    navController = navController,
                    username = username
                )
            }

            // =====================================
            // EXISTING GAMEPLAY
            // =====================================
            composable(
                route = "game/{username}",
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val username = entry.arguments
                    ?.getString("username")
                    .orEmpty()

                LaunchedEffect(username) {
                    if (username.isNotBlank()) {
                        activeUsername = username
                    }
                }

                // Existing gameplay, question generation,
                // scoring and Room saving remain unchanged.
                GameScreen(
                    currentContext = currentContext,
                    navController = navController,
                    username = username,

                    // Receive information about whether a round is active.
                    onRoundActiveChanged = { isActive ->
                        isGameRoundActive = isActive
                    }
                )
            }

            // =====================================
            // SCORE HISTORY
            // =====================================
            composable("score") {

                ScoreScreen(
                    navController = navController
                )
            }

            // =====================================
            // APPEARANCE / AUDIO / RESET SETTINGS
            // =====================================
            composable("setting") {

                SettingScreen(
                    navController = navController,

                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,

                    musicEnabled = musicEnabled,
                    onMusicEnabledChange = onMusicEnabledChange,

                    soundEffectsEnabled = soundEffectsEnabled,
                    onSoundEffectsEnabledChange =
                        onSoundEffectsEnabledChange,
                    hasActivePlayer = activeUsername.isNotBlank(),
                    onOpenProgress = {
                        if (activeUsername.isNotBlank()) {
                            navController.navigate(
                                "progress/${Uri.encode(activeUsername)}"
                            ) { launchSingleTop = true }
                        }
                    }
                )
            }

            // =====================================
            // OPTIONAL LEARNING PROGRESS
            // =====================================
            composable(
                route = "progress/{username}",
                arguments = listOf(navArgument("username") {
                    type = NavType.StringType
                })
            ) { entry ->
                LearningProgressScreen(
                    navController = navController,
                    username = entry.arguments?.getString("username").orEmpty()
                )
            }

            // =====================================
            // TEMPORARY ROOM TEST SCREEN
            // =====================================
            composable("testDB") {

                TestDBScreen(
                    currentContext = currentContext
                )
            }
        }
    }
}

/**
 * Existing temporary Room test screen.
 *
 * We keep it available while final testing
 * and database verification are ongoing.
 */
@Composable
fun TestDBScreen(
    currentContext: Context,
    modifier: Modifier = Modifier
) {

    // Connect to the existing Room database.
    val database = remember(currentContext) {

        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    // Create the database-testing ViewModel.
    val factory = remember(database) {
        AppViewModelFactory(database.appDao())
    }

    val appViewModel: AppViewModel = viewModel(
        factory = factory
    )

    // Observe all saved records.
    val users by appViewModel.users
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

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
            onValueChange = { name = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row {

            Button(
                onClick = {
                    appViewModel.addUser(name)
                    name = ""
                }
            ) {
                Text("Add User")
            }

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = {
                    appViewModel.clearUsers()
                }
            ) {
                Text("Clear")
            }
        }

        Spacer(Modifier.height(16.dp))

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
