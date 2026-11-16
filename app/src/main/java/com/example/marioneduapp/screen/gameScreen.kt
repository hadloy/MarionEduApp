package com.example.marioneduapp.screen

import android.content.Context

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

// Material 3 UI elements.
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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

// Database, models and API.
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient

// Repositories.
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

// Reusable interface components.
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.GameResultsContent
import com.example.marioneduapp.ui.components.LevelSelectionContent
import com.example.marioneduapp.ui.components.isLandscape

// Puzzle components.
import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

// Game ViewModel and state.
import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

/**
 * Main Maths Adventure gameplay screen.
 *
 * It displays:
 * - Level selection
 * - Loading and error messages
 * - Active puzzles
 * - Results and Room save confirmation
 *
 * Gameplay calculations and database saving
 * remain the responsibility of the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {

    // Detect the current screen orientation.
    val landscape = isLandscape()

    /**
     * Prepare the repositories and ViewModel factory.
     *
     * remember avoids rebuilding these dependencies
     * during normal Compose recomposition.
     */
    val factory = remember(currentContext, username) {

        // Generates each ten-question game session.
        val sessionRepository = PuzzleSessionRepository(
            imageRepository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = MathsRepository(
                RetrofitClient.apiService
            )
        )

        // Connect to the existing Room database.
        // The name must match the other database screens.
        val database = Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()

        // Repository used to save completed sessions.
        val resultRepository = GameResultRepository(
            dao = database.appDao()
        )

        // Provide both repositories and the player name.
        ImagePuzzleViewModelFactory(
            repository = sessionRepository,
            gameResultRepository = resultRepository,
            username = username
        )
    }

    // Obtain the existing gameplay ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    // Observe the latest game state.
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Convert elapsed seconds into minutes and seconds.
    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.elapsedSeconds / 60,
        uiState.elapsedSeconds % 60
    )

    // Translate the numeric level into its name.
    val levelName = when (uiState.selectedLevel) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> ""
    }

    /**
     * Scaffold provides the main screen structure.
     *
     * In landscape, the top bar is hidden so the game
     * has more vertical space.
     */
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!landscape) {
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

            // ==========================================
            // LEVEL SELECTION
            // ==========================================

            uiState.selectedLevel == null -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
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

            // ==========================================
            // LOADING QUESTIONS
            // ==========================================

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

            // ==========================================
            // ERROR OR EMPTY SESSION
            // ==========================================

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

            // ==========================================
            // COMPLETED ROUND
            // ==========================================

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
                            .fillMaxWidth()
                            .widthIn(
                                max = if (landscape) 780.dp
                                else 500.dp
                            )
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // Display the score, time and results actions.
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

                        /**
                         * Display the Room saving status.
                         *
                         * This remains inside the same Column
                         * as GameResultsContent so it is visible
                         * below the results buttons.
                         */
                        when {

                            uiState.isSavingResult -> {

                                Text(
                                    text = "Saving your score...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant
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

            // ==========================================
            // ACTIVE GAMEPLAY
            // ==========================================

            else -> {

                if (landscape) {

                    /**
                     * LANDSCAPE LAYOUT
                     *
                     * Previously, the status panel used 20%
                     * of the width, making the text very small.
                     *
                     * Now:
                     * - 28% for the status panel.
                     * - 72% for the puzzle.
                     *
                     * The puzzle area retains scrolling
                     * for narrow or short screens.
                     */
                    Row(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // LEFT: readable player and game status.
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

                        // RIGHT: current puzzle.
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(0.76f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {

                            val availableHeight = maxHeight

                            // Reset question-specific scroll state
                            // when the round or question changes.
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
                                            .widthIn(max = 620.dp),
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
                    }

                } else {

                    /**
                     * PORTRAIT LAYOUT
                     *
                     * The status panel stays at the top.
                     * The question uses the remaining height.
                     */
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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

                        // Centre the puzzle in the remaining area.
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
                    }
                }
            }
        }
    }
}

// ==================================================
// GAME STATUS
// ==================================================

/**
 * Displays the current player's information.
 *
 * This is the main change in Step 18D.
 *
 * We use readable Material Theme text styles:
 * - Player: bodyMedium (16sp)
 * - Level: titleMedium (19sp)
 * - Question: bodyMedium (16sp)
 * - Score and time: bodyMedium or bodyLarge
 *
 * Layout is compact in landscape but remains readable.
 */
@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    compact: Boolean
) {

    // Fraction of the session reached.
    val progress = if (state.totalQuestions > 0) {
        state.questionNumber.toFloat() / state.totalQuestions
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 10.dp
        )
    ) {

        // Identify which player is currently playing.
        Text(
            text = "Player: $username",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )

        // Show the current difficulty.
        Text(
            text = "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Current question number.
        Text(
            text = "Question ${state.questionNumber} of ${state.totalQuestions}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Progress bar showing advancement through the round.
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        if (compact) {

            /**
             * LANDSCAPE
             *
             * Stack the score and time to avoid squeezing
             * them horizontally inside the status panel.
             */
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

            /**
             * PORTRAIT
             *
             * Show score and timer on the same row,
             * using the larger bodyLarge text style.
             */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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

// ==================================================
// CURRENT PUZZLE
// ==================================================

/**
 * Displays the current puzzle using the appropriate card.
 *
 * All three cards receive answerText from the ViewModel.
 * This prevents portrait and landscape from keeping
 * different answers.
 */
@Composable
private fun GameQuestion(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean
) {

    // Stop if there is no current question.
    val puzzle = state.selectedPuzzle ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 12.dp
        )
    ) {

        // Display the correct puzzle type.
        when (puzzle.type) {

            PuzzleType.IMAGE -> {

                puzzle.imageName?.let { imagePath ->

                    ImagePuzzleCard(
                        imagePath = imagePath,
                        answerText = state.answerText,
                        onAnswerChange = viewModel::updateAnswer,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted = viewModel::submitCurrentAnswer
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
                        onAnswerSubmitted = viewModel::submitCurrentAnswer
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
                        onAnswerSubmitted = viewModel::submitCurrentAnswer
                    )
                }
            }
        }

        /**
         * Only allow advancing after the answer is submitted.
         *
         * On the final question, the ViewModel completes
         * the session and saves the result to Room.
         */
        if (state.answerSubmitted) {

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
