
package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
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
import com.example.marioneduapp.ui.components.GameAudioEffect
import com.example.marioneduapp.ui.components.GamePauseOverlay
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

@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    onRoundActiveChanged: (Boolean) -> Unit,
    initialLevel: Int = 0,
    modifier: Modifier = Modifier
) {
    val landscape = isLandscape()

    // Create the game and database repositories.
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

    // Start a Home-selected difficulty automatically.
    LaunchedEffect(puzzleViewModel, initialLevel) {
        if (
            initialLevel in 1..3 &&
            puzzleViewModel.uiState.value.selectedLevel == null
        ) {
            puzzleViewModel.startLevel(initialLevel)
        }
    }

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

    val activeRound =
        uiState.selectedLevel != null &&
                !uiState.isComplete &&
                uiState.errorMessage == null

    // Hide the bottom bar while a round is active.
    LaunchedEffect(activeRound) {
        onRoundActiveChanged(activeRound)
    }

    DisposableEffect(Unit) {
        onDispose {
            onRoundActiveChanged(false)
        }
    }

    // Android Back opens Pause during a round.
    BackHandler(enabled = activeRound) {
        if (!uiState.isPaused) {
            puzzleViewModel.pauseGame()
        }
    }

    val backToHome: () -> Unit = {
        val homeRoute = "home/${Uri.encode(username)}"

        if (!navController.popBackStack(homeRoute, false)) {
            navController.navigate(homeRoute) {
                launchSingleTop = true
            }
        }
    }

    // Music follows gameplay and feedback follows answer submission.
    GameAudioEffect(
        isPlaying = activeRound &&
                !uiState.isLoading &&
                uiState.selectedPuzzle != null,
        isPaused = uiState.isPaused,
        roundNumber = uiState.roundNumber,
        questionNumber = uiState.questionNumber,
        answerSubmitted = uiState.answerSubmitted,
        answerCorrect =
            uiState.selectedOption != null &&
                    uiState.selectedOption ==
                    uiState.selectedPuzzle?.correctAnswer
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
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
            // Show loading instead of the level picker for direct starts.
            uiState.selectedLevel == null && initialLevel in 1..3 -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            // Select Easy, Medium or Hard.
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

            // Display loading feedback.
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

            // Handle question loading errors.
            uiState.errorMessage != null ||
                    (uiState.totalQuestions == 0 &&
                            !uiState.isComplete) -> {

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

            // Display the completed round.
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

            // Show active questions underneath the Pause overlay.
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    ActiveGameContent(
                        state = uiState,
                        username = username,
                        levelName = levelName,
                        formattedTime = formattedTime,
                        landscape = landscape,
                        viewModel = puzzleViewModel,
                        onPause = puzzleViewModel::pauseGame,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (uiState.isPaused) {
                                    Modifier.blur(8.dp)
                                } else {
                                    Modifier
                                }
                            )
                    )

                    if (uiState.isPaused) {

                        // Block touches on the paused puzzle.
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Color.Black.copy(alpha = 0.65f)
                                )
                                .clickable(
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    },
                                    indication = null,
                                    onClick = {}
                                )
                        )

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.Center
                            ) {
                                GamePauseOverlay(
                                    formattedTime = formattedTime,
                                    onResume =
                                        puzzleViewModel::resumeGame,
                                    onRestart =
                                        puzzleViewModel::restartRound,
                                    onExit = {
                                        puzzleViewModel.exitGame()
                                        backToHome()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveGameContent(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    landscape: Boolean,
    viewModel: ImagePuzzleViewModel,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (landscape) {

        // Landscape keeps the question left and answers right.
        Column(
            modifier = modifier.padding(
                horizontal = 16.dp,
                vertical = 4.dp
            ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                landscape = true,
                onPause = onPause
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    key(state.roundNumber, state.questionNumber) {
                        GameQuestionVisual(
                            puzzle = state.selectedPuzzle,
                            compact = true
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    GameAnswerPanel(
                        state = state,
                        viewModel = viewModel,
                        compact = true,
                        fixedAction = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

    } else {

        // Portrait reserves the bottom for multiple-choice controls.
        Column(
            modifier = modifier.padding(
                horizontal = 14.dp,
                vertical = 6.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameStatus(
                state = state,
                username = username,
                levelName = levelName,
                formattedTime = formattedTime,
                landscape = false,
                onPause = onPause
            )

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

            GameAnswerPanel(
                state = state,
                viewModel = viewModel,
                compact = true
            )
        }
    }
}

@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    username: String,
    levelName: String,
    formattedTime: String,
    landscape: Boolean,
    onPause: () -> Unit
) {
    val progress = if (state.totalQuestions > 0) {
        state.questionNumber.toFloat() / state.totalQuestions
    } else {
        0f
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (landscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = "Q ${state.questionNumber}/${state.totalQuestions}",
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

                PauseButton(onPause)
            }

        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Level $levelName",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                PauseButton(onPause)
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

@Composable
private fun PauseButton(
    onPause: () -> Unit
) {
    OutlinedButton(
        onClick = onPause,
        modifier = Modifier.heightIn(min = 40.dp),
        contentPadding =
            androidx.compose.foundation.layout.PaddingValues(
                horizontal = 10.dp,
                vertical = 4.dp
            )
    ) {
        Text(
            text = "Ⅱ Pause",
            style = MaterialTheme.typography.labelMedium
        )
    }
}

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

@Composable
private fun GameAnswerPanel(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean,
    fixedAction: Boolean = false,
    modifier: Modifier = Modifier
) {
    val puzzle = state.selectedPuzzle ?: return

    val actionText = when {
        !state.answerSubmitted -> "Submit Answer"
        state.questionNumber == state.totalQuestions -> "See Results"
        else -> "Next Question"
    }

    val onAction: () -> Unit = {
        if (state.answerSubmitted) {
            viewModel.nextPuzzle()
        } else {
            viewModel.submitSelectedOption()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 4.dp else 10.dp
        )
    ) {
        Text(
            text = "Choose your answer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        if (fixedAction) {

            // Keep the action button outside the scrollable choices.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {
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
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }

        AdventureButton(
            text = actionText,
            compact = compact,
            enabled = state.answerSubmitted ||
                    state.selectedOption != null,
            onClick = onAction
        )
    }
}
