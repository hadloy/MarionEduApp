
package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
 * Main Maths Adventure gameplay screen.
 *
 * MILESTONE 2 CHANGES:
 *
 * 1. Notify AppNav when a game round is active.
 * 2. Remove the tall portrait gameplay app bar.
 * 3. Use a compact status header.
 * 4. Keep portrait answer controls outside puzzle scroll.
 * 5. Improve landscape padding and spacing.
 *
 * UNCHANGED:
 *
 * - Three difficulty levels
 * - Three types of puzzle
 * - Four multiple-choice answers
 * - Scoring and timer
 * - Room result saving
 * - Existing level-selection navigation
 */
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    onRoundActiveChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {

    val landscape = isLandscape()

    /**
     * Create the existing repository dependencies.
     *
     * This is the same setup used in the working
     * version of GameScreen.
     */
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

    // ViewModel survives normal rotation.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    /**
     * Decide whether this is an active game session.
     *
     * Hide the bottom bar while questions are loading
     * or the player is answering them.
     *
     * Display the bar again on Level Selection,
     * loading error, and final Results.
     */
    val activeRound =
        uiState.selectedLevel != null &&
                !uiState.isComplete &&
                uiState.errorMessage == null

    /**
     * Tell AppNav whether to display bottom navigation.
     *
     * LaunchedEffect runs after composition, avoiding
     * updates to parent state during composition.
     */
    LaunchedEffect(activeRound) {
        onRoundActiveChanged(activeRound)
    }

    /**
     * Reset the navigation visibility state when
     * this GameScreen leaves composition.
     *
     * Without this cleanup, a later visit to Play
     * could inherit an outdated hidden-bar flag.
     */
    DisposableEffect(Unit) {
        onDispose {
            onRoundActiveChanged(false)
        }
    }

    // Format time as mm:ss.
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
     * Back from Level Selection to Home.
     *
     * The upcoming Pause milestone will provide
     * a dedicated exit path from unfinished games.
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

        /**
         * Only Level Selection has a full top bar.
         *
         * Active gameplay uses the compact GameStatus
         * component instead, providing more space.
         */
        topBar = {

            if (uiState.selectedLevel == null) {

                AdventureTopBar(
                    title = "Choose Your Adventure",
                    onBack = backToHome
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
            // FINAL RESULTS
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
                            .widthIn(max = 780.dp)
                            .fillMaxWidth()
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

                        // Existing Room save status.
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
            // ACTIVE MULTIPLE-CHOICE GAME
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

// ===================================================
// RESPONSIVE GAME LAYOUT
// ===================================================

/**
 * Displays active gameplay in both orientations.
 *
 * PORTRAIT:
 * - Compact status at the top.
 * - Scrollable puzzle in the middle.
 * - Answer choices and action fixed below the puzzle.
 *
 * LANDSCAPE:
 * - Compact status at the top.
 * - Question to the left, answers to the right.
 * - Both areas use controlled independent scrolling.
 *
 * All answer choices still use one ViewModel state.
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

        // ============================================
        // LANDSCAPE
        // ============================================

        Column(
            modifier = modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                landscape = true
            )

            /**
             * A centred two-column composition.
             *
             * The left panel gets slightly more width
             * to accommodate image and pyramid puzzles.
             */
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // LEFT: visual question.
                key(state.roundNumber, state.questionNumber) {

                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        GameQuestionVisual(
                            puzzle = state.selectedPuzzle,
                            compact = true
                        )
                    }
                }

                // RIGHT: all answer interaction.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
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

    } else {

        // ============================================
        // PORTRAIT
        // ============================================

        Column(
            modifier = modifier.padding(
                horizontal = 14.dp,
                vertical = 6.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Compact player status uses little height.
            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                landscape = false
            )

            /**
             * QUESTION AREA
             *
             * This receives the remaining available
             * vertical height after reserving room for
             * the answer choices and action button.
             *
             * For small screens, only the question area
             * scrolls. The answer panel stays visible.
             */
            key(state.roundNumber, state.questionNumber) {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    GameQuestionVisual(
                        puzzle = state.selectedPuzzle,
                        compact = true
                    )
                }
            }

            /**
             * ANSWER AREA
             *
             * All four options and the action button
             * are kept outside the puzzle scroll.
             *
             * Compact tiles provide additional room.
             */
            GameAnswerPanel(
                state = state,
                viewModel = viewModel,
                compact = true
            )
        }
    }
}

// ===================================================
// COMPACT GAME STATUS
// ===================================================

/**
 * Shows level, player, question, score and timer.
 *
 * Portrait uses two concise rows.
 * Landscape uses one row plus the progress bar.
 */
@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    landscape: Boolean
) {

    val progress = if (state.totalQuestions > 0) {
        state.questionNumber.toFloat() / state.totalQuestions
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        if (landscape) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "$levelName · $username",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Question ${state.questionNumber}/${state.totalQuestions}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Score ${state.score}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Level $levelName",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Question ${state.questionNumber}/${state.totalQuestions}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Score ${state.score}/${state.totalQuestions}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ===================================================
// QUESTION VISUAL
// ===================================================

/**
 * Displays IMAGE, PYRAMID or CALCULATION questions.
 *
 * The puzzle cards remain visual-only.
 * No answer controls appear here.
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

// ===================================================
// SHARED ANSWER PANEL
// ===================================================

/**
 * All three puzzle types use the same answer panel.
 *
 * The ViewModel stores the selected answer.
 * Rotation does not reset the selection.
 *
 * Submit and Next Question occupy the same place.
 * Feedback appears above that action.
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
        verticalArrangement = Arrangement.spacedBy(6.dp)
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

        // Feedback is never part of the puzzle visual.
        if (state.feedback != null) {

            Text(
                text = state.feedback,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        // One action location for the entire game.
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
