
package com.example.marioneduapp.screen

import android.content.Context
import android.net.Uri

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.navigation.NavHostController

import com.example.marioneduapp.data.model.Puzzle
import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.ui.components.AdventureBackground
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

import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

import java.util.Locale

@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    currentContext: Context,
    navController: NavHostController,
    username: String,
    onRoundActiveChanged: (Boolean) -> Unit,
    initialLevel: Int = 0
) {
    val landscape = isLandscape()

    // Koin provides the gameplay ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = koinViewModel(
        parameters = {
            parametersOf(username)
        }
    )

    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Start the difficulty selected on Home.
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

    LaunchedEffect(activeRound) {
        onRoundActiveChanged(activeRound)
    }

    DisposableEffect(Unit) {
        onDispose {
            onRoundActiveChanged(false)
        }
    }

    // Pause when Android Back is pressed.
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

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Keep the background artwork.
        AdventureBackground(
            level = uiState.selectedLevel,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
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

                // Avoid showing the level picker during loading.
                uiState.selectedLevel == null &&
                        initialLevel in 1..3 -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                // Fallback difficulty selection.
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
                            horizontalAlignment =
                                Alignment.CenterHorizontally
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

                // Question loading.
                uiState.isLoading -> {

                    Box(
                        modifier = Modifier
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

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                contentColor =
                                    MaterialTheme.colorScheme.onSurface
                            ) {
                                Text(
                                    text = "Preparing Level $levelName...",
                                    modifier = Modifier.padding(12.dp),
                                    style =
                                        MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                // Question generation error.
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
                            modifier = Modifier.widthIn(max = 440.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                contentColor =
                                    MaterialTheme.colorScheme.onSurface
                            ) {
                                Text(
                                    text = uiState.errorMessage
                                        ?: "No puzzles available.",
                                    modifier = Modifier.padding(14.dp),
                                    style =
                                        MaterialTheme.typography.bodyMedium
                                )
                            }

                            AdventureButton(
                                text = "Try Again",
                                onClick = puzzleViewModel::restartRound
                            )

                            AdventureButton(
                                text = "Choose Another Level",
                                secondary = true,
                                onClick = backToHome
                            )
                        }
                    }
                }

                // End-of-game results.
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
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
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
                                onChangeLevel = backToHome,
                                onScoreHistory = {
                                    navController.navigate("score")
                                }
                            )

                            // Display saving status on a readable surface.
                            when {
                                uiState.isSavingResult -> {
                                    ResultStatusMessage(
                                        message = "Saving your score..."
                                    )
                                }

                                uiState.resultSaved -> {
                                    ResultStatusMessage(
                                        message = "Score saved!"
                                    )
                                }

                                uiState.resultSaveError != null -> {
                                    ResultStatusMessage(
                                        message = uiState.resultSaveError
                                            ?: "Unable to save score.",
                                        isError = true
                                    )
                                }
                            }
                        }
                    }
                }

                // Active gameplay.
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

                            // Dim and block gameplay while paused.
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
                                        .verticalScroll(
                                            rememberScrollState()
                                        )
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
}

// Shows score-saving feedback.
@Composable
private fun ResultStatusMessage(
    message: String,
    isError: Boolean = false
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) {
            colors.errorContainer
        } else {
            colors.surface
        },
        contentColor = if (isError) {
            colors.onErrorContainer
        } else {
            colors.onSurface
        },
        tonalElevation = 2.dp
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 10.dp
            ),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

// Layout adapts to portrait and landscape.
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
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    key(
                        state.roundNumber,
                        state.questionNumber
                    ) {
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

            key(
                state.roundNumber,
                state.questionNumber
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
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

// Timer, question number, score and progress.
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

    val colors = MaterialTheme.colorScheme

    // Opaque panel improves contrast over the scenery.
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface.copy(alpha = 0.96f),
        contentColor = colors.onSurface,
        tonalElevation = 3.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (landscape) 12.dp else 14.dp,
                vertical = if (landscape) 6.dp else 10.dp
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "Q ${state.questionNumber}/${state.totalQuestions}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface
                    )

                    Text(
                        text = "Score ${state.score}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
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
                        color = colors.primary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    PauseButton(onPause)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Question ${state.questionNumber}/${state.totalQuestions}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface
                    )

                    Text(
                        text = "Score ${state.score}/${state.totalQuestions}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.primaryContainer
            )
        }
    }
}

// Pause button with a contrasting background.
@Composable
private fun PauseButton(
    onPause: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedButton(
        onClick = onPause,
        modifier = Modifier.heightIn(min = 40.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        ),
        border = BorderStroke(
            1.dp,
            colors.primary
        ),
        contentPadding =
            androidx.compose.foundation.layout.PaddingValues(
                horizontal = 10.dp,
                vertical = 4.dp
            )
    ) {
        Text(
            text = "Ⅱ Pause",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Renders the current puzzle type.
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

// Answer choices and submission controls.

@Composable
private fun GameAnswerPanel(
    state: ImagePuzzleUiState,
    viewModel: ImagePuzzleViewModel,
    compact: Boolean,
    fixedAction: Boolean = false,
    modifier: Modifier = Modifier
) {
    val puzzle = state.selectedPuzzle ?: return
    val colors = MaterialTheme.colorScheme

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
            if (compact) 6.dp else 10.dp
        )
    ) {

        // Readable heading over the game background.
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.surface.copy(alpha = 0.96f),
            contentColor = colors.onSurface,
            tonalElevation = 2.dp
        ) {
            Text(
                text = "Choose your answer",
                modifier = Modifier.padding(
                    horizontal = 18.dp,
                    vertical = 8.dp
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        if (fixedAction) {

            // Keep Submit visible in landscape.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surface.copy(alpha = 0.96f),
                        contentColor = colors.onSurface
                    ) {
                        Text(
                            text = state.feedback,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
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

            // Readable correct/incorrect feedback.
            if (state.feedback != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface.copy(alpha = 0.96f),
                    contentColor = colors.onSurface
                ) {
                    Text(
                        text = state.feedback,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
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
