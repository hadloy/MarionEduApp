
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
import com.example.marioneduapp.ui.components.AppBackgroundMusic
import com.example.marioneduapp.ui.components.AppBottomBar
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.ui.theme.MarionEduAppTheme
import com.example.marioneduapp.viewModel.AppViewModel
import com.example.marioneduapp.viewModel.AppViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val currentContext = applicationContext

        setContent {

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

            val darkTheme = when (themeMode) {
                AppPreferences.THEME_LIGHT -> false
                AppPreferences.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }

            MarionEduAppTheme(darkTheme = darkTheme) {

                AppBackgroundMusic(
                    enabled = musicEnabled
                )

                AppNav(
                    currentContext = currentContext,
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.themeMode = mode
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
    val navController = rememberNavController()

    var activeUsername by rememberSaveable {
        mutableStateOf("")
    }

    var isGameRoundActive by rememberSaveable {
        mutableStateOf(false)
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()

    val landscape = isLandscape()
    val homeRoute = "home/${Uri.encode(activeUsername)}"

    val isHome = currentRoute.startsWith("home/")
    val isScores = currentRoute == "score"
    val isSettings = currentRoute == "setting"

    val showBottomBar =
        activeUsername.isNotBlank() &&
                (isHome || isScores || isSettings)

    val selectedDestination = when {
        isHome -> "home"
        isScores -> "score"
        isSettings -> "setting"
        else -> ""
    }

    // Keep Home in the stack when switching bottom tabs.
    val navigateToTab: (String) -> Unit = { destination ->

        val destinationIsCurrent = when {
            destination.startsWith("home/") -> isHome
            destination == "score" -> isScores
            destination == "setting" -> isSettings
            else -> false
        }

        if (
            activeUsername.isNotBlank() &&
            !destinationIsCurrent
        ) {
            navController.navigate(destination) {

                // Return to Home before opening another tab.
                popUpTo("home/{username}") {
                    inclusive = false
                    saveState = false
                }

                // Avoid adding another copy of the same tab.
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    // Start a new player session without deleting saved scores.
    val changePlayer: () -> Unit = {
        activeUsername = ""
        isGameRoundActive = false

        navController.navigate("landing") {
            popUpTo("landing") {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    selectedDestination = selectedDestination,
                    landscape = landscape,
                    onHome = {
                        navigateToTab(homeRoute)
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

            composable("landing") {
                LandingScreen(
                    onStartAdventure = { enteredName ->
                        activeUsername = enteredName.trim()
                        isGameRoundActive = false

                        navController.navigate(
                            "home/${Uri.encode(activeUsername)}"
                        ) {
                            launchSingleTop = true
                        }
                    },
                    onSettings = {
                        navController.navigate("setting") {
                            launchSingleTop = true
                        }
                    }
                )
            }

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

                LaunchedEffect(username) {
                    if (username.isNotBlank()) {
                        activeUsername = username
                    }
                }

                HomeScreen(
                    navController = navController,
                    username = username,
                    onChangePlayer = changePlayer
                )
            }

            composable(
                route = "game/{username}?level={level}",
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                    },
                    navArgument("level") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { entry ->

                val username = entry.arguments
                    ?.getString("username")
                    .orEmpty()

                val initialLevel = entry.arguments
                    ?.getInt("level") ?: 0

                LaunchedEffect(username) {
                    if (username.isNotBlank()) {
                        activeUsername = username
                    }
                }

                GameScreen(
                    currentContext = currentContext,
                    navController = navController,
                    username = username,
                    initialLevel = initialLevel,
                    onRoundActiveChanged = { active ->
                        isGameRoundActive = active
                    }
                )
            }

            composable("score") {
                ScoreScreen(
                    navController = navController
                )
            }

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
                            ) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(
                route = "progress/{username}",
                arguments = listOf(
                    navArgument("username") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val username = entry.arguments
                    ?.getString("username")
                    .orEmpty()

                LearningProgressScreen(
                    navController = navController,
                    username = username
                )
            }

            // Keep the existing database test screen.
            composable("testDB") {
                TestDBScreen(
                    currentContext = currentContext
                )
            }
        }
    }
}

@Composable
fun TestDBScreen(
    currentContext: Context,
    modifier: Modifier = Modifier
) {
    val database = remember(currentContext) {
        Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()
    }

    val factory = remember(database) {
        AppViewModelFactory(database.appDao())
    }

    val appViewModel: AppViewModel = viewModel(
        factory = factory
    )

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
            label = {
                Text("Username")
            },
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
