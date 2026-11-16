package com.example.marioneduapp.screen

import android.content.Context

// Compose layouts.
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

// Material 3.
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

// Lifecycle, navigation and database.
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

// Existing models, API and database.
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient

// Repositories.
import com.example.marioneduapp.data.repository.GameResultRepository
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

// Reusable components.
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
 * Main Maths Adventure game screen.
 *
 * The existing ViewModel manages:
 * - Level selection
 * - Questions
 * - Shared answer input
 * - Score and timer
 * - Result saving to Room
 *
 * This screen focuses on displaying those values.
 *
 * New layout improvement:
 * Next Question remains visible outside the
 * scrollable puzzle content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {

    // Detect portrait or landscape orientation.
    val landscape = isLandscape()

    /**
     * Create dependencies for the game ViewModel.
     *
     * remember avoids recreating these objects
     * during ordinary recomposition.
     */
    val factory = remember(currentContext, username) {

        // Loads images, generates pyramids and API questions.
        val sessionRepository = PuzzleSessionRepository(
            imageRepository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = MathsRepository(
                RetrofitClient.apiService
            )
        )

        // Open the existing Room database.
        val database = Room.databaseBuilder(
            currentContext.applicationContext,
            AppDatabase::class.java,
            "app_db"
        ).build()

        // Saves completed games to the same database.
        val resultRepository = GameResultRepository(
            dao = database.appDao()
        )

        ImagePuzzleViewModelFactory(
            repository = sessionRepository,
            gameResultRepository = resultRepository,
            username = username
        )
    }

    // Get the game ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    // Observe the current game state.
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Convert elapsed seconds to mm:ss.
    val formattedTime = String.format(
        Locale.US,
        "%02d:%02d",
        uiState.elapsedSeconds / 60,
        uiState.elapsedSeconds % 60
    )

    // Difficulty display name.
    val levelName = when (uiState.selectedLevel) {
        1 -> "Easy"
        2 -> "Medium"
        3 -> "Hard"
        else -> ""
    }

    /**
     * Scaffold provides the portrait app bar.
     *
     * AppNav owns the bottom navigation bar.
     * GameScreen therefore does not add another one.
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
            // LOADING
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
            // RESULTS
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
                            .widthIn(
                                max = if (landscape) 780.dp else 500.dp
                            )
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // Final score, time and result actions.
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

                        // Display status of the Room insertion.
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

            // ==========================================
            // ACTIVE GAME
            // ==========================================

            else -> {

                if (landscape) {

                    // ----------------------------------
                    // LANDSCAPE GAMEPLAY
                    // ----------------------------------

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

                        /**
                         * LEFT: player information.
                         *
                         * 24% of the width is reserved
                         * for the status panel.
                         */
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

                        /**
                         * RIGHT: question and navigation.
                         *
                         * A Column allows us to reserve space
                         * for Next Question at the bottom.
                         */
                        Column(
                            modifier = Modifier
                                .weight(0.76f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            // Scroll ONLY the puzzle, not Next Question.
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {

                                val availableHeight = maxHeight

                                // Reset scroll when the question changes.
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
                                        horizontalAlignment =
                                            Alignment.CenterHorizontally,
                                        verticalArrangement =
                                            Arrangement.Center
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

                            /**
                             * STICKY NEXT QUESTION
                             *
                             * This button is outside the
                             * scrollable puzzle area.
                             *
                             * It remains visible when feedback
                             * appears or an image is tall.
                             */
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

                    // ----------------------------------
                    // PORTRAIT GAMEPLAY
                    // ----------------------------------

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

                        // Player information stays at the top.
                        GameStatus(
                            state = uiState,
                            username = username,
                            levelName = levelName,
                            formattedTime = formattedTime,
                            compact = false
                        )

                        HorizontalDivider()

                        /**
                         * Scrollable puzzle content.
                         *
                         * The image and Submit button can
                         * move if the keyboard needs space.
                         *
                         * Next Question remains outside
                         * this scrolling section.
                         */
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

                        /**
                         * PORTRAIT NEXT QUESTION
                         *
                         * Place the button below the scrollable
                         * puzzle and above the bottom navigation.
                         */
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

// ==============================================
// GAME STATUS
// ==============================================

/**
 * Displays the player's session information.
 *
 * Compact layout is used in landscape.
 * The full layout is used in portrait.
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

        // Player nickname.
        Text(
            text = "Player: $username",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Current difficulty.
        Text(
            text = "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Progress through the ten questions.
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

// ==============================================
// CURRENT PUZZLE
// ==============================================

/**
 * Displays the appropriate puzzle card.
 *
 * Next Question is no longer rendered here.
 * GameScreen places it outside the scrollable area.
 *
 * Every card still receives the same ViewModel
 * answerText, preserving answers during rotation.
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

            // IMAGE PUZZLE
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

            // NUMBER PYRAMID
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

            // ARITHMETIC CALCULATION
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
