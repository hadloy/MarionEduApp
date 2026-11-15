package com.example.marioneduapp.screen

import android.content.Context

// Jetpack Compose layouts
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

// Material 3 components
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar

// Compose state and UI utilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Lifecycle and Navigation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

// Room database
import androidx.room.Room
import com.example.marioneduapp.database.AppDatabase

// Puzzle models and API
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient

// Repositories
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

// Reusable UI components
import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.GameResultsContent
import com.example.marioneduapp.ui.components.LevelSelectionContent
import com.example.marioneduapp.ui.components.isLandscape

// Individual puzzle components
import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

// Gameplay ViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

/**
 * Main gameplay screen for Maths Adventure.
 *
 * Responsibilities:
 * 1. Create the repositories and gameplay ViewModel.
 * 2. Observe the current game state.
 * 3. Display level selection, gameplay or results.
 * 4. Adapt the layout to portrait and landscape.
 * 5. Display feedback about saving results to Room.
 *
 * IMPORTANT:
 * GameScreen does NOT calculate scores or directly save
 * results. Those operations belong to the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {

    // Detect whether the device is currently in landscape.
    val landscape = isLandscape()

    /**
     * Create the ViewModel factory.
     *
     * remember prevents recreating these dependencies during
     * normal Compose recomposition.
     *
     * The factory receives two repositories:
     * - PuzzleSessionRepository: loads the maths questions.
     * - GameResultRepository: saves completed games in Room.
     */
    val factory = remember(currentContext, username) {

        // Repository that generates a 10-question session.
        val sessionRepository = PuzzleSessionRepository(
            imageRepository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = MathsRepository(
                RetrofitClient.apiService
            )
        )

        /**
         * Open our existing Room database.
         *
         * We must use the same database name as TestDBScreen
         * so both screens access the same saved results.
         */
        val database = Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()

        // Give the Room DAO to our results repository.
        val resultRepository = GameResultRepository(
            dao = database.appDao()
        )

        // Supply everything needed by the game ViewModel.
        ImagePuzzleViewModelFactory(
            repository = sessionRepository,
            gameResultRepository = resultRepository,
            username = username
        )
    }

    /**
     * Obtain our gameplay ViewModel.
     *
     * The ViewModel manages:
     * - Current question and difficulty
     * - Shared answer input
     * - Score and timer
     * - Game completion
     * - Saving the completed result to Room
     */
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    /**
     * Observe StateFlow using lifecycle-aware collection.
     *
     * Whenever the ViewModel changes uiState,
     * Compose automatically updates the visible screen.
     */
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Convert elapsed seconds into minutes and seconds.
    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.elapsedSeconds / 60,
        uiState.elapsedSeconds % 60
    )

    // Convert the numeric difficulty into its display name.
    val levelName = when (uiState.selectedLevel) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> ""
    }

    /**
     * Scaffold provides the basic structure of the screen.
     *
     * We hide the top app bar in landscape to save space.
     */
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {

            if (!landscape) {

                TopAppBar(
                    title = {
                        Text("Maths Adventure")
                    }
                )
            }
        }
    ) { innerPadding ->

        /**
         * Display different content depending on game state.
         *
         * Only one of these sections is visible at a time.
         */
        when {

            // =================================================
            // 1. LEVEL SELECTION
            // =================================================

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
                            .verticalScroll(
                                rememberScrollState()
                            ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        /**
                         * Reusable level selection component.
                         *
                         * When the player selects Easy, Medium
                         * or Hard, startLevel() begins a session.
                         */
                        LevelSelectionContent(
                            username = username,
                            landscape = landscape,
                            onLevelSelected =
                                puzzleViewModel::startLevel
                        )
                    }
                }
            }

            // =================================================
            // 2. LOADING QUESTIONS
            // =================================================

            uiState.isLoading -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        CircularProgressIndicator()

                        Text(
                            text = "Preparing Level $levelName..."
                        )
                    }
                }
            }

            // =================================================
            // 3. ERROR OR EMPTY QUESTION SESSION
            // =================================================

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
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        // Show the error reported by the ViewModel.
                        Text(
                            text = uiState.errorMessage
                                ?: "No puzzles available."
                        )

                        // Try loading the level again.
                        AdventureButton(
                            text = "Try Again",
                            onClick =
                                puzzleViewModel::restartRound
                        )

                        // Return to difficulty selection.
                        AdventureButton(
                            text = "Choose Another Level",
                            secondary = true,
                            onClick =
                                puzzleViewModel::changeLevel
                        )
                    }
                }
            }

            // =================================================
            // 4. GAME RESULTS AND ROOM SAVE STATUS
            // =================================================

            uiState.isComplete -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {

                    /**
                     * The results and save-status message
                     * belong to the SAME Column.
                     *
                     * This fixes the previous bug where the
                     * save status was positioned outside
                     * the Box and was not visible.
                     */
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(
                                max = if (landscape) {
                                    780.dp
                                } else {
                                    500.dp
                                }
                            )
                            .verticalScroll(
                                rememberScrollState()
                            ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        /**
                         * Display the completed game:
                         * - Username and level
                         * - Final score
                         * - Duration
                         * - Play Again
                         * - Choose Another Level
                         * - Score History
                         */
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

                        /**
                         * ROOM SAVE STATUS
                         *
                         * This block must appear AFTER
                         * GameResultsContent inside the Column.
                         *
                         * It automatically updates when the
                         * ViewModel reports that Room finished
                         * saving the result.
                         */
                        when {

                            // The database insert is in progress.
                            uiState.isSavingResult -> {

                                Text(
                                    text = "Saving your score...",
                                    style = MaterialTheme.typography
                                        .bodyMedium,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant
                                )
                            }

                            // The database insert succeeded.
                            uiState.resultSaved -> {

                                Text(
                                    text = "Score saved!",
                                    style = MaterialTheme.typography
                                        .bodyMedium,
                                    color = MaterialTheme.colorScheme
                                        .primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Something prevented saving.
                            uiState.resultSaveError != null -> {

                                Text(
                                    text = uiState.resultSaveError
                                        ?: "Unable to save score.",
                                    style = MaterialTheme.typography
                                        .bodyMedium,
                                    color = MaterialTheme.colorScheme
                                        .error
                                )
                            }
                        }
                    }
                }
            }

            // =================================================
            // 5. ACTIVE GAMEPLAY
            // =================================================

            else -> {

                if (landscape) {

                    // -----------------------------------------
                    // LANDSCAPE GAMEPLAY
                    // -----------------------------------------

                    /**
                     * Landscape is divided into two sections:
                     *
                     * Left: 20% of available width for status.
                     * Right: 80% for the current puzzle.
                     */
                    Row(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        // LEFT: PLAYER AND GAME STATUS
                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .fillMaxHeight(),
                            contentAlignment =
                                Alignment.CenterStart
                        ) {

                            GameStatus(
                                state = uiState,
                                username = username,
                                levelName = levelName,
                                formattedTime = formattedTime,
                                compact = true
                            )
                        }

                        // RIGHT: CURRENT PUZZLE
                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(0.80f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {

                            // Available height for landscape puzzles.
                            val availableHeight = maxHeight

                            /**
                             * key resets layout-specific state
                             * when a new question starts.
                             *
                             * Typed answers do NOT depend on
                             * this key because they are stored
                             * in the ViewModel.
                             */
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
                                        .heightIn(
                                            min = availableHeight
                                        ),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.Center
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 620.dp),
                                        contentAlignment =
                                            Alignment.Center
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

                    // -----------------------------------------
                    // PORTRAIT GAMEPLAY
                    // -----------------------------------------

                    /**
                     * Portrait places status at the top
                     * and centres the question in the
                     * remaining screen space.
                     */
                    Column(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            ),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        // PLAYER NAME, SCORE, TIMER AND PROGRESS
                        GameStatus(
                            state = uiState,
                            username = username,
                            levelName = levelName,
                            formattedTime = formattedTime,
                            compact = false
                        )

                        HorizontalDivider()

                        // CENTRED PUZZLE AREA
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

                                /**
                                 * The puzzle is centred when
                                 * sufficient space is available.
                                 *
                                 * The scroll modifier provides
                                 * a fallback if the keyboard or
                                 * a small device reduces height.
                                 */
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(
                                            rememberScrollState()
                                        )
                                        .heightIn(
                                            min = availableHeight
                                        ),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.Center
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

// =====================================================
// GAME STATUS COMPONENT
// =====================================================

/**
 * Displays information about the current game session.
 *
 * This component is shared between portrait and landscape.
 *
 * compact = true:
 *  - Smaller text and spacing.
 *  - Score and timer displayed vertically.
 *
 * compact = false:
 *  - More spacious portrait layout.
 *  - Score and timer displayed on the same row.
 */
@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    compact: Boolean
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 7.dp else 6.dp
        )
    ) {

        // Show the nickname entered on the Landing screen.
        Text(
            text = "Player: $username",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )

        // Current difficulty level.
        Text(
            text = "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        // Question position within the current session.
        Text(
            text = "Question ${state.questionNumber} " +
                    "of ${state.totalQuestions}",
            style = MaterialTheme.typography.bodySmall
        )

        /**
         * Progress bar.
         *
         * Convert the question position into a value
         * between 0 and 1.
         *
         * Example: question 5 of 10 = 0.5.
         */
        LinearProgressIndicator(
            progress = {
                if (state.totalQuestions == 0) {
                    0f
                } else {
                    state.questionNumber.toFloat() /
                            state.totalQuestions
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (compact) {

            // Landscape: display score and time separately.
            Text(
                text = "Score: ${state.score}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Time: $formattedTime",
                style = MaterialTheme.typography.bodySmall
            )

        } else {

            // Portrait: show score and time on one line.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Score: ${state.score}"
                )

                Text(
                    text = "Time: $formattedTime"
                )
            }
        }
    }
}

// =====================================================
// CURRENT QUESTION COMPONENT
// =====================================================

/**
 * Displays the current puzzle.
 *
 * All three puzzle types use the SAME answer state:
 *
 * state.answerText
 *
 * Changes are handled by:
 *
 * viewModel.updateAnswer()
 *
 * This is why the typed value survives rotation
 * between portrait and landscape.
 */
@Composable
private fun GameQuestion(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean
) {

    // No question to display when a round is complete.
    val puzzle = state.selectedPuzzle ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 12.dp
        )
    ) {

        /**
         * Display the appropriate puzzle component.
         *
         * PuzzleType is an enum with three possible values.
         */
        when (puzzle.type) {

            // -----------------------------------------
            // IMAGE PUZZLE
            // -----------------------------------------

            PuzzleType.IMAGE -> {

                puzzle.imageName?.let { imagePath ->

                    ImagePuzzleCard(
                        imagePath = imagePath,

                        // Read the answer from the ViewModel.
                        answerText = state.answerText,

                        // Send typed changes back to the ViewModel.
                        onAnswerChange = viewModel::updateAnswer,

                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,

                        // Submit the answer stored in the ViewModel.
                        onAnswerSubmitted =
                            viewModel::submitCurrentAnswer
                    )
                }
            }

            // -----------------------------------------
            // NUMBER PYRAMID
            // -----------------------------------------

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

            // -----------------------------------------
            // ARITHMETIC CALCULATION
            // -----------------------------------------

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

        /**
         * Display Next Question only after the player
         * has submitted their answer.
         *
         * On the final question, change the label to
         * "See Results".
         *
         * The ViewModel decides whether to display
         * another puzzle or finish and save the game.
         */
        if (state.answerSubmitted) {

            AdventureButton(
                text = if (
                    state.questionNumber ==
                    state.totalQuestions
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
