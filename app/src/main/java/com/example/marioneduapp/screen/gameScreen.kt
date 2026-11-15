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
    val landscape = isLandscape()

    // Preserve saveable answer state between orientations.
    val puzzleStateHolder = rememberSaveableStateHolder()

    // Create the repositories and ViewModel factory.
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

    Scaffold(
        topBar = {
            // Save vertical space in landscape.
            if (!landscape) {
                TopAppBar(
                    title = { Text("Maths Adventure") }
                )
            }
        }
    ) { innerPadding ->

        when {

            // LEVEL SELECTION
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
                            "Welcome, $username!",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            "Choose Your Adventure",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        if (landscape) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LevelButton(
                                    1,
                                    "Easy",
                                    Modifier.weight(1f)
                                ) {
                                    puzzleViewModel.startLevel(1)
                                }

                                LevelButton(
                                    2,
                                    "Medium",
                                    Modifier.weight(1f)
                                ) {
                                    puzzleViewModel.startLevel(2)
                                }

                                LevelButton(
                                    3,
                                    "Hard",
                                    Modifier.weight(1f)
                                ) {
                                    puzzleViewModel.startLevel(3)
                                }
                            }
                        } else {
                            LevelButton(1, "Easy") {
                                puzzleViewModel.startLevel(1)
                            }

                            LevelButton(2, "Medium") {
                                puzzleViewModel.startLevel(2)
                            }

                            LevelButton(3, "Hard") {
                                puzzleViewModel.startLevel(3)
                            }
                        }
                    }
                }
            }

            // LOADING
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
                        Text("Preparing Level $levelName...")
                    }
                }
            }

            // ERROR OR EMPTY SESSION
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            uiState.errorMessage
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

            // RESULTS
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Well done, $username!",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            "Level $levelName Complete!",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "${uiState.score} / ${uiState.totalQuestions}",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("Time: $formattedTime")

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

            // ACTIVE GAMEPLAY
            else -> {
                if (landscape) {

                    // 20% status panel and 80% puzzle area.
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

                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            GameStatus(
                                uiState,
                                levelName,
                                formattedTime,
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

                            // Each question gets a fresh scroll position.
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
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 620.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        puzzleStateHolder.SaveableStateProvider(
                                            key = "question_${uiState.roundNumber}_${uiState.questionNumber}"
                                        ) {
                                            GameQuestion(
                                                uiState,
                                                puzzleViewModel,
                                                compact = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {

                    // Portrait layout.
                    key(
                        uiState.roundNumber,
                        uiState.questionNumber
                    ) {
                        Column(
                            modifier = modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .verticalScroll(
                                    rememberScrollState()
                                )
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameStatus(
                                uiState,
                                levelName,
                                formattedTime,
                                compact = false
                            )

                            HorizontalDivider()

                            puzzleStateHolder.SaveableStateProvider(
                                key = "question_${uiState.roundNumber}_${uiState.questionNumber}"
                            ) {
                                GameQuestion(
                                    uiState,
                                    puzzleViewModel,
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

// LEVEL SELECTION BUTTON

@Composable
private fun LevelButton(
    level: Int,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    AdventureButton(
        text = "Level $level - $title",
        onClick = onClick,
        modifier = modifier
    )
}

// GAME INFORMATION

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
            "Level ${state.selectedLevel} - $levelName",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Question ${state.questionNumber} of ${state.totalQuestions}",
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
                "Score: ${state.score}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                "Time: $formattedTime",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Score: ${state.score}")
                Text("Time: $formattedTime")
            }
        }
    }
}

// CURRENT QUESTION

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
                        onAnswerSubmitted = viewModel::submitAnswer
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
                        onAnswerSubmitted = viewModel::submitAnswer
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
                        onAnswerSubmitted = viewModel::submitAnswer
                    )
                }
            }
        }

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
