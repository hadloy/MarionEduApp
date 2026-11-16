package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

// Compose layout components.
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

// Material 3 components.
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar

// Compose state and styling.
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Lifecycle, navigation and Room.
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

// Existing database, models and API.
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient

// Repositories.
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

// Shared UI components.
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.GameResultsContent
import com.example.marioneduapp.ui.components.LevelSelectionContent
import com.example.marioneduapp.ui.components.isLandscape

// Puzzle cards.
import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

// Gameplay state and ViewModel.
import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

/**
 * Main gameplay screen.
 *
 * The game ViewModel manages questions, answers, timer,
 * score and Room saving.
 *
 * GameScreen displays the state and provides navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()

    // Prepare the repositories for game questions and results.
    val factory = remember(currentContext, username) {
        val sessionRepository = PuzzleSessionRepository(
            imageRepository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = MathsRepository(
                RetrofitClient.apiService
            )
        )

        // Use the same database as Score History and Settings.
        val database = Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()

        val resultRepository = GameResultRepository(
            dao = database.appDao()
        )

        ImagePuzzleViewModelFactory(
            repository = sessionRepository,
            gameResultRepository = resultRepository,
            username = username
        )
    }

    // Obtain the existing game ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Format the running timer as minutes and seconds.
    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.elapsedSeconds / 60,
        uiState.elapsedSeconds % 60
    )

    val levelName = when (uiState.selectedLevel) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> ""
    }

    /**
     * Return from Level Selection to the Home dashboard.
     *
     * popBackStack works when Home opened the game.
     * The username-aware fallback handles other entry paths.
     *
     * We only show this action before a round starts.
     */
    val backToHome: () -> Unit = {
        if (!navController.popBackStack()) {
            navController.navigate(
                "home/${Uri.encode(username)}"
            ) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            if (!landscape) {
                TopAppBar(
                    title = {
                        Text(
                            text = if (uiState.selectedLevel == null) {
                                "Choose Your Adventure"
                            } else {
                                "Maths Adventure"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    },

                    // Back arrow only appears on Level Selection.
                    navigationIcon = {
                        if (uiState.selectedLevel == null) {
                            TextButton(onClick = backToHome) {
                                Text(
                                    text = "←",
                                    fontSize = 28.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        when {

            // ============================================
            // LEVEL SELECTION
            // ============================================
            uiState.selectedLevel == null -> {

                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {

                    // Landscape has no app bar, so show
                    // its own fixed back arrow at the top.
                    if (landscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = backToHome) {
                                Text(
                                    text = "←",
                                    fontSize = 28.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = "Choose Your Adventure",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    // Level selection stays centred in the
                    // remaining space and can scroll if needed.
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LevelSelectionContent(
                                username = username,
                                landscape = landscape,
                                onLevelSelected = puzzleViewModel::startLevel
                            )
                        }
                    }
                }
            }

            // ============================================
            // LOADING QUESTIONS
            // ============================================
            uiState.isLoading -> {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()

                        Text(
                            text = "Preparing Level $levelName...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // ============================================
            // ERROR OR EMPTY SESSION
            // ============================================
            uiState.errorMessage != null ||
                    (
                            uiState.totalQuestions == 0 &&
                                    !uiState.isComplete
                            ) -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage
                                ?: "No puzzles available.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        AdventureButton(
                            text = "Try Again",
                            onClick = puzzleViewModel::restartRound
                        )

                        AdventureButton(
                            text = "Choose Another Level",
                            secondary = true,
                            onClick = puzzleViewModel::changeLevel
                        )
                    }
                }
            }

            // ============================================
            // GAME RESULTS
            // ============================================
            uiState.isComplete -> {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(
                                max = if (landscape) 780.dp else 500.dp
                            )
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // Displays the final score and actions.
                        GameResultsContent(
                            username = username,
                            levelName = levelName,
                            score = uiState.score,
                            totalQuestions = uiState.totalQuestions,
                            formattedTime = formattedTime,
                            landscape = landscape,
                            onPlayAgain = puzzleViewModel::restartRound,
                            onChangeLevel = puzzleViewModel::changeLevel,
                            onScoreHistory = {
                                navController.navigate("score")
                            }
                        )

                        // Keep Room confirmation directly under
                        // the results, as in the working version.
                        when {
                            uiState.isSavingResult -> {
                                Text(
                                    text = "Saving your score...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            uiState.resultSaved -> {
                                Text(
                                    text = "Score saved!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            uiState.resultSaveError != null -> {
                                Text(
                                    text = uiState.resultSaveError
                                        ?: "Unable to save score.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // ============================================
            // ACTIVE GAMEPLAY
            // ============================================
            else -> {
                if (landscape) {

                    // LANDSCAPE:
                    // Status on the left, puzzle on the right.
                    Row(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .weight(0.24f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            GameStatus(
                                state = uiState,
                                username = username,
                                levelName = levelName,
                                formattedTime = formattedTime,
                                compact = true
                            )
                        }

                        // Separate the scrollable puzzle from
                        // the fixed Next Question button.
                        Column(
                            modifier = Modifier
                                .weight(0.76f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                val availableHeight = maxHeight

                                key(
                                    uiState.roundNumber,
                                    uiState.questionNumber
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(
                                                rememberScrollState()
                                            )
                                            .heightIn(min = availableHeight),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .widthIn(max = 650.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            GameQuestion(
                                                state = uiState,
                                                viewModel = puzzleViewModel,
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }

                            // Keep this button above the bottom bar.
                            if (uiState.answerSubmitted) {
                                AdventureButton(
                                    text = if (
                                        uiState.questionNumber ==
                                        uiState.totalQuestions
                                    ) {
                                        "See Results"
                                    } else {
                                        "Next Question"
                                    },
                                    compact = true,
                                    onClick = puzzleViewModel::nextPuzzle
                                )
                            }
                        }
                    }

                } else {

                    // PORTRAIT:
                    // Status at top, puzzle in remaining space.
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GameStatus(
                            state = uiState,
                            username = username,
                            levelName = levelName,
                            formattedTime = formattedTime,
                            compact = false
                        )

                        HorizontalDivider()

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            val availableHeight = maxHeight

                            key(
                                uiState.roundNumber,
                                uiState.questionNumber
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(
                                            rememberScrollState()
                                        )
                                        .heightIn(min = availableHeight),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    GameQuestion(
                                        state = uiState,
                                        viewModel = puzzleViewModel,
                                        compact = false
                                    )
                                }
                            }
                        }

                        // Sticky action: never part of puzzle scroll.
                        if (uiState.answerSubmitted) {
                            AdventureButton(
                                text = if (
                                    uiState.questionNumber ==
                                    uiState.totalQuestions
                                ) {
                                    "See Results"
                                } else {
                                    "Next Question"
                                },
                                onClick = puzzleViewModel::nextPuzzle
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays the current player, difficulty,
 * question progress, score and timer.
 */
@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    compact: Boolean
) {
    val progress = if (state.totalQuestions > 0) {
        state.questionNumber.toFloat() / state.totalQuestions
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 5.dp else 8.dp
        )
    ) {
        Text(
            text = "Player: $username",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Question ${state.questionNumber} of ${state.totalQuestions}",
            style = MaterialTheme.typography.bodyMedium
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        if (compact) {
            Text(
                text = "Score: ${state.score} / ${state.totalQuestions}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Time: $formattedTime",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Score: ${state.score} / ${state.totalQuestions}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Time: $formattedTime",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Displays the active puzzle.
 *
 * answerText remains owned by the ViewModel,
 * which preserves it across normal rotation.
 *
 * Next Question is intentionally handled outside
 * this component so it stays visible.
 */
@Composable
private fun GameQuestion(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean
) {
    val puzzle = state.selectedPuzzle ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (puzzle.type) {

            PuzzleType.IMAGE -> {
                puzzle.imageName?.let { path ->
                    ImagePuzzleCard(
                        imagePath = path,
                        answerText = state.answerText,
                        onAnswerChange = viewModel::updateAnswer,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitCurrentAnswer
                    )
                }
            }

            PuzzleType.PYRAMID -> {
                puzzle.pyramid?.let { pyramid ->
                    NumberPyramidCard(
                        pyramid = pyramid,
                        answerText = state.answerText,
                        onAnswerChange = viewModel::updateAnswer,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitCurrentAnswer
                    )
                }
            }

            PuzzleType.CALCULATION -> {
                puzzle.calculation?.let { question ->
                    CalculationPuzzleCard(
                        question = question,
                        answerText = state.answerText,
                        onAnswerChange = viewModel::updateAnswer,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitCurrentAnswer
                    )
                }
            }
        }
    }
}
