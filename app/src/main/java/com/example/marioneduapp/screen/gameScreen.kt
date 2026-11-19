package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavHostController
import androidx.room.Room

import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient

import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.AdventureTopBar
import com.example.marioneduapp.ui.components.AnswerChoices
import com.example.marioneduapp.ui.components.GameResultsContent
import com.example.marioneduapp.ui.components.LevelSelectionContent
import com.example.marioneduapp.ui.components.isLandscape

import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

/**
 * Main Maths Adventure screen.
 *
 * Navigation:
 * - Level Selection shows AdventureTopBar with Back.
 * - Active gameplay keeps its existing layout.
 * - The bottom navigation is managed by MainActivity.
 *
 * Gameplay:
 * - All three puzzle types use AnswerChoices.
 * - Selection, timer and score stay in the ViewModel.
 * - Completed results are saved through Room.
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

    // Create the existing repositories and ViewModel factory.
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

    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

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
     * Return to the personalised Home screen.
     *
     * popBackStack works when Home opened Level Selection.
     * The fallback handles cases with no previous destination.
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
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {

            if (uiState.selectedLevel == null) {

                // NEW: identical Back button in both orientations.
                AdventureTopBar(
                    title = "Choose Your Adventure",
                    onBack = backToHome
                )

            } else if (!landscape) {

                // Temporary gameplay header.
                // This will be redesigned when we add Pause.
                TopAppBar(
                    title = {
                        Text(
                            text = "Maths Adventure",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->

        when {

            // ========================================
            // LEVEL SELECTION
            // ========================================

            uiState.selectedLevel == null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {

                    // No duplicate landscape Back button.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        LevelSelectionContent(
                            username = username,
                            landscape = landscape,
                            onLevelSelected =
                                puzzleViewModel::startLevel
                        )
                    }
                }
            }

            // ========================================
            // LOADING
            // ========================================

            uiState.isLoading -> {

                Box(
                    modifier = Modifier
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

            // ========================================
            // ERROR
            // ========================================

            uiState.errorMessage != null ||
                    (
                            uiState.totalQuestions == 0 &&
                                    !uiState.isComplete
                            ) -> {

                Box(
                    modifier = Modifier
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

            // ========================================
            // RESULTS
            // ========================================

            uiState.isComplete -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 780.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        GameResultsContent(
                            username = username,
                            levelName = levelName,
                            score = uiState.score,
                            totalQuestions = uiState.totalQuestions,
                            formattedTime = formattedTime,
                            landscape = landscape,
                            onPlayAgain =
                                puzzleViewModel::restartRound,
                            onChangeLevel =
                                puzzleViewModel::changeLevel,
                            onScoreHistory = {
                                navController.navigate("score")
                            }
                        )

                        // Existing Room saving feedback.
                        when {

                            uiState.isSavingResult -> {
                                Text("Saving your score...")
                            }

                            uiState.resultSaved -> {
                                Text(
                                    text = "Score saved!",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            uiState.resultSaveError != null -> {
                                Text(
                                    text = uiState.resultSaveError
                                        ?: "Unable to save score.",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // ========================================
            // ACTIVE GAMEPLAY
            // ========================================

            else -> {

                ActiveGameContent(
                    state = uiState,
                    username = username,
                    levelName = levelName,
                    formattedTime = formattedTime,
                    landscape = landscape,
                    viewModel = puzzleViewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Responsive multiple-choice gameplay.
 *
 * Portrait:
 * - Status at the top.
 * - Question above answers.
 *
 * Landscape:
 * - Compact status at the top.
 * - Question left, answer panel right.
 */
@Composable
private fun ActiveGameContent(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    landscape: Boolean,
    viewModel: ImagePuzzleViewModel,
    modifier: Modifier = Modifier
) {

    if (landscape) {

        Column(
            modifier = modifier.padding(
                horizontal = 16.dp,
                vertical = 4.dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                compact = true
            )

            key(state.roundNumber, state.questionNumber) {

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {

                        GameQuestionVisual(
                            puzzle = state.selectedPuzzle,
                            compact = true
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {

                        GameAnswerPanel(
                            state = state,
                            viewModel = viewModel,
                            compact = true
                        )
                    }
                }
            }
        }

    } else {

        Column(
            modifier = modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                compact = false
            )

            key(state.roundNumber, state.questionNumber) {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    GameQuestionVisual(
                        puzzle = state.selectedPuzzle,
                        compact = false
                    )

                    GameAnswerPanel(
                        state = state,
                        viewModel = viewModel,
                        compact = false
                    )
                }
            }
        }
    }
}

/**
 * Game progress, score and elapsed time.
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
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        if (compact) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Level $levelName · $username",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Q ${state.questionNumber}/${state.totalQuestions}  " +
                            "Score ${state.score}  $formattedTime",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        } else {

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Score: ${state.score}/${state.totalQuestions}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Time: $formattedTime",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Displays the current question without answer controls.
 */
@Composable
private fun GameQuestionVisual(
    puzzle: Puzzle?,
    compact: Boolean
) {

    if (puzzle == null) return

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {

        when (puzzle.type) {

            PuzzleType.IMAGE -> {
                puzzle.imageName?.let { path ->
                    ImagePuzzleCard(
                        imagePath = path,
                        compact = compact
                    )
                }
            }

            PuzzleType.PYRAMID -> {
                puzzle.pyramid?.let { pyramid ->
                    NumberPyramidCard(
                        pyramid = pyramid,
                        compact = compact
                    )
                }
            }

            PuzzleType.CALCULATION -> {
                puzzle.calculation?.let { question ->
                    CalculationPuzzleCard(
                        question = question,
                        compact = compact
                    )
                }
            }
        }
    }
}

/**
 * Shared multiple-choice interaction area.
 *
 * The selected option is stored in ImagePuzzleViewModel.
 * Submission and scoring remain unchanged.
 */
@Composable
private fun GameAnswerPanel(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean
) {

    val puzzle = state.selectedPuzzle ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 6.dp else 12.dp
        )
    ) {

        Text(
            text = "Choose your answer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        AnswerChoices(
            options = puzzle.options,
            selectedOption = state.selectedOption,
            onOptionSelected = viewModel::selectOption,
            answerSubmitted = state.answerSubmitted,
            correctAnswer = puzzle.correctAnswer,
            compact = compact
        )

        if (state.feedback != null) {
            Text(
                text = state.feedback,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        // The same area displays Submit or Next Question.
        if (!state.answerSubmitted) {

            AdventureButton(
                text = "Submit Answer",
                compact = compact,
                enabled = state.selectedOption != null,
                onClick = viewModel::submitSelectedOption
            )

        } else {

            AdventureButton(
                text = if (
                    state.questionNumber == state.totalQuestions
                ) {
                    "See Results"
                } else {
                    "Next Question"
                },
                compact = compact,
                onClick = viewModel::nextPuzzle
            )
        }
    }
}
