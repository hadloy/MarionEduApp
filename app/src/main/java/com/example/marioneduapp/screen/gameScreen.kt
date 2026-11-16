package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

// Compose layouts.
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

// Material 3 components.
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Lifecycle, navigation and Room.
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.room.Room

// Database, models and network client.
import com.example.marioneduapp.database.AppDatabase
import com.example.marioneduapp.data.model.Puzzle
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
import com.example.marioneduapp.ui.components.AnswerChoices
import com.example.marioneduapp.ui.components.GameResultsContent
import com.example.marioneduapp.ui.components.LevelSelectionContent
import com.example.marioneduapp.ui.components.isLandscape

// Puzzle display components.
import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

// Game ViewModel.
import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

/**
 * Main Maths Adventure game screen.
 *
 * The screen now uses multiple-choice answers.
 *
 * Question display and answer controls are separated:
 * - GameQuestionVisual displays the current puzzle.
 * - GameAnswerPanel displays four options and one action.
 *
 * The ViewModel continues to control:
 * - Correct answers and scoring
 * - Answer selection across rotation
 * - Timer and question progression
 * - Saving completed games to Room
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

    /**
     * Prepare the repositories and gameplay ViewModel.
     *
     * We keep the same Room database name used
     * by Score History and Settings.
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

    // Obtain and observe the existing ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Convert elapsed seconds to mm:ss.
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
     * Back navigation from Level Selection.
     *
     * This remains available before starting a round.
     * Active-game exit handling will be improved
     * when we implement the Pause feature.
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

        // Show the top app bar in portrait.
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

                    // Back arrow is for Level Selection only.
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

            // ==========================================
            // LEVEL SELECTION
            // ==========================================

            uiState.selectedLevel == null -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {

                    // Landscape has no top app bar.
                    if (landscape) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            TextButton(onClick = backToHome) {
                                Text(
                                    text = "←",
                                    fontSize = 28.sp
                                )
                            }

                            Text(
                                text = "Choose Your Adventure",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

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

            // ==========================================
            // LOADING QUESTIONS
            // ==========================================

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

            // ==========================================
            // LOADING ERROR
            // ==========================================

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

            // ==========================================
            // FINISHED GAME
            // ==========================================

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

                        // Existing final results component.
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

                        // Existing Room save confirmation.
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
            // ACTIVE MULTIPLE-CHOICE GAME
            // ==========================================

            else -> {

                /**
                 * The puzzle and answer choices are now
                 * handled through a shared layout.
                 *
                 * No puzzle card contains its own Submit
                 * or Next Question button anymore.
                 */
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

// =====================================================
// ACTIVE GAME LAYOUT
// =====================================================

/**
 * Arranges the puzzle, answers and game status.
 *
 * PORTRAIT:
 * - Game status at the top.
 * - Puzzle above answer choices.
 *
 * LANDSCAPE:
 * - Compact status across the top.
 * - Puzzle on the left.
 * - Answer choices and action on the right.
 *
 * Scrolling remains a fallback for smaller devices.
 * We will improve available height further in Stage 5
 * when the bottom navigation is hidden during gameplay.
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

        // LANDSCAPE GAMEPLAY
        Column(
            modifier = modifier.padding(
                horizontal = 16.dp,
                vertical = 4.dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            // A horizontal status takes less width than
            // the previous left-side information panel.
            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                compact = true
            )

            // Keep visual and answer panels together.
            key(state.roundNumber, state.questionNumber) {

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // LEFT: the maths question only.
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

                    // RIGHT: four choices and a single action.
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

        // PORTRAIT GAMEPLAY
        Column(
            modifier = modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Player information stays visible above the game.
            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                compact = false
            )

            // Puzzle and choices can scroll together if
            // a small phone has insufficient vertical space.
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

// =====================================================
// GAME STATUS
// =====================================================

/**
 * Displays player information, progress and time.
 *
 * In landscape, use a compact horizontal arrangement
 * to maximise the width available for the question.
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

// =====================================================
// QUESTION DISPLAY
// =====================================================

/**
 * Shows the current mathematical question.
 *
 * This function intentionally contains no answer
 * input, validation or navigation button.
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

// =====================================================
// MULTIPLE-CHOICE ANSWER PANEL
// =====================================================

/**
 * One common answer interface for every puzzle type.
 *
 * Selection is stored in the ViewModel.
 * It survives normal rotation.
 *
 * The action button stays in one location:
 * - Before submission: Submit Answer.
 * - After submission: Next Question / See Results.
 *
 * Feedback is displayed here instead of floating
 * beside an individual puzzle.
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

        /**
         * Display the four options created in Stage 2.
         *
         * AnswerChoices handles the visual selection,
         * while the ViewModel stores the selected value.
         */
        AnswerChoices(
            options = puzzle.options,
            selectedOption = state.selectedOption,
            onOptionSelected = viewModel::selectOption,
            answerSubmitted = state.answerSubmitted,
            correctAnswer = puzzle.correctAnswer,
            compact = compact
        )

        /**
         * Show feedback after the player submits.
         *
         * The correct answer is also highlighted
         * inside the four-choice grid.
         */
        if (state.feedback != null) {

            Text(
                text = state.feedback,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }

        /**
         * Exactly one action button is visible.
         *
         * Before submission: validate selected answer.
         * After submission: advance to the next question.
         */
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
