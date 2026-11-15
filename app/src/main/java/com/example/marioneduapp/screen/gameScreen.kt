
package com.example.marioneduapp.screen

import android.content.Context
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

import com.example.marioneduapp.data.model.PuzzleType
import com.example.marioneduapp.data.remote.RetrofitClient
import com.example.marioneduapp.data.repository.MathsRepository
import com.example.marioneduapp.data.repository.NumberPyramidGenerator
import com.example.marioneduapp.data.repository.PuzzleAssetRepository
import com.example.marioneduapp.data.repository.PuzzleSessionRepository

import com.example.marioneduapp.ui.components.AdventureButton
import com.example.marioneduapp.ui.components.isLandscape
import com.example.marioneduapp.ui.components.puzzle.CalculationPuzzleCard
import com.example.marioneduapp.ui.components.puzzle.ImagePuzzleCard
import com.example.marioneduapp.ui.components.puzzle.NumberPyramidCard

import com.example.marioneduapp.viewModel.ImagePuzzleUiState
import com.example.marioneduapp.viewModel.ImagePuzzleViewModel
import com.example.marioneduapp.viewModel.ImagePuzzleViewModelFactory

import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    currentContext: Context,
    navController: NavHostController,
    username: String,
    modifier: Modifier = Modifier
) {

    // Detect the current device orientation.
    val landscape = isLandscape()

    // Preserve saved answer inputs across layout changes.
    val puzzleStateHolder = rememberSaveableStateHolder()

    // Build the same repositories used by our working game.
    val factory = remember(currentContext) {

        val sessionRepository = PuzzleSessionRepository(
            imageRepository = PuzzleAssetRepository(
                currentContext.applicationContext
            ),
            pyramidGenerator = NumberPyramidGenerator(),
            mathsRepository = MathsRepository(
                RetrofitClient.apiService
            )
        )

        ImagePuzzleViewModelFactory(
            repository = sessionRepository
        )
    }

    // Obtain the game session ViewModel.
    val puzzleViewModel: ImagePuzzleViewModel = viewModel(
        factory = factory
    )

    // Observe all game information from one StateFlow.
    val uiState by puzzleViewModel.uiState
        .collectAsStateWithLifecycle()

    // Format elapsed time as mm:ss.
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {

            // Save vertical space in landscape.
            if (!landscape) {
                TopAppBar(
                    title = {
                        Text("Maths Adventure")
                    }
                )
            }
        }
    ) { innerPadding ->

        when {

            // ---------------------------------------------
            // LEVEL SELECTION
            // ---------------------------------------------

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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Welcome, $username!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Choose Your Adventure",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        if (landscape) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                LevelButton(
                                    level = 1,
                                    title = "Easy",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        puzzleViewModel.startLevel(1)
                                    }
                                )

                                LevelButton(
                                    level = 2,
                                    title = "Medium",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        puzzleViewModel.startLevel(2)
                                    }
                                )

                                LevelButton(
                                    level = 3,
                                    title = "Hard",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        puzzleViewModel.startLevel(3)
                                    }
                                )
                            }

                        } else {

                            LevelButton(
                                level = 1,
                                title = "Easy",
                                onClick = {
                                    puzzleViewModel.startLevel(1)
                                }
                            )

                            LevelButton(
                                level = 2,
                                title = "Medium",
                                onClick = {
                                    puzzleViewModel.startLevel(2)
                                }
                            )

                            LevelButton(
                                level = 3,
                                title = "Hard",
                                onClick = {
                                    puzzleViewModel.startLevel(3)
                                }
                            )
                        }
                    }
                }
            }

            // ---------------------------------------------
            // LOADING
            // ---------------------------------------------

            uiState.isLoading -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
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

            // ---------------------------------------------
            // ERROR OR EMPTY SESSION
            // ---------------------------------------------

            uiState.errorMessage != null ||
                    uiState.totalQuestions == 0 -> {

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = uiState.errorMessage
                                ?: "No puzzles available."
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

            // ---------------------------------------------
            // RESULTS
            // ---------------------------------------------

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
                            .widthIn(max = 500.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Well done, $username!",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Level $levelName Complete!",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "${uiState.score} / " +
                                    "${uiState.totalQuestions}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Time: $formattedTime"
                        )

                        AdventureButton(
                            text = "Play Again",
                            compact = landscape,
                            onClick = puzzleViewModel::restartRound
                        )

                        AdventureButton(
                            text = "Choose Another Level",
                            secondary = true,
                            compact = landscape,
                            onClick = puzzleViewModel::changeLevel
                        )

                        AdventureButton(
                            text = "Score History",
                            secondary = true,
                            compact = landscape,
                            onClick = {
                                navController.navigate("score")
                            }
                        )
                    }
                }
            }

            // ---------------------------------------------
            // ACTIVE GAMEPLAY
            // ---------------------------------------------

            else -> {

                if (landscape) {

                    // LANDSCAPE: 20% status, 80% puzzle.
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

                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            GameStatus(
                                state = uiState,
                                levelName = levelName,
                                formattedTime = formattedTime,
                                compact = true
                            )
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(0.80f)
                                .fillMaxHeight(),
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
                                        .heightIn(
                                            max = availableHeight
                                        )
                                        .verticalScroll(
                                            rememberScrollState()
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
                                        contentAlignment = Alignment.Center
                                    ) {

                                        puzzleStateHolder.SaveableStateProvider(
                                            key = "question_" +
                                                    "${uiState.roundNumber}_" +
                                                    "${uiState.questionNumber}"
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
                    }

                } else {

                    // PORTRAIT: compact header and centred puzzle.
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

                        GameStatus(
                            state = uiState,
                            levelName = levelName,
                            formattedTime = formattedTime,
                            compact = false
                        )

                        HorizontalDivider()

                        // The puzzle receives the remaining height.
                        // It is centred, with scrolling if necessary.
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
                                        .heightIn(
                                            max = availableHeight
                                        )
                                        .verticalScroll(
                                            rememberScrollState()
                                        ),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.Center
                                ) {

                                    puzzleStateHolder.SaveableStateProvider(
                                        key = "question_" +
                                                "${uiState.roundNumber}_" +
                                                "${uiState.questionNumber}"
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
}

// -------------------------------------------------
// LEVEL SELECTION BUTTON
// -------------------------------------------------

@Composable
private fun LevelButton(
    level: Int,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    AdventureButton(
        text = "Level $level - $title",
        modifier = modifier,
        onClick = onClick
    )
}

// -------------------------------------------------
// GAME STATUS
// -------------------------------------------------

@Composable
private fun GameStatus(
    state: ImagePuzzleUiState,
    levelName: String,
    formattedTime: String,
    compact: Boolean
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 6.dp
        )
    ) {

        Text(
            text = "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Question ${state.questionNumber} " +
                    "of ${state.totalQuestions}",
            style = MaterialTheme.typography.bodySmall
        )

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

            Text(
                text = "Score: ${state.score}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Time: $formattedTime",
                style = MaterialTheme.typography.bodySmall
            )

        } else {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text("Score: ${state.score}")

                Text("Time: $formattedTime")
            }
        }
    }
}

// -------------------------------------------------
// CURRENT PUZZLE
// -------------------------------------------------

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
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 8.dp else 12.dp
        )
    ) {

        when (puzzle.type) {

            PuzzleType.IMAGE -> {

                puzzle.imageName?.let { path ->

                    ImagePuzzleCard(
                        imagePath = path,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitAnswer
                    )
                }
            }

            PuzzleType.PYRAMID -> {

                puzzle.pyramid?.let { pyramid ->

                    NumberPyramidCard(
                        pyramid = pyramid,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitAnswer
                    )
                }
            }

            PuzzleType.CALCULATION -> {

                puzzle.calculation?.let { question ->

                    CalculationPuzzleCard(
                        question = question,
                        feedback = state.feedback,
                        answerSubmitted = state.answerSubmitted,
                        compact = compact,
                        onAnswerSubmitted =
                            viewModel::submitAnswer
                    )
                }
            }
        }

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
