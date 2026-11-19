
package com.example.marioneduapp.ui.components

import android.media.MediaPlayer
import android.util.Log

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import androidx.compose.ui.platform.LocalContext

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

import com.example.marioneduapp.R
import com.example.marioneduapp.data.preferences.AppPreferences

private const val EFFECT_TAG = "MathsAdventureAudio"

@Composable
fun GameAudioEffect(
    isPlaying: Boolean,
    isPaused: Boolean,
    roundNumber: Int,
    questionNumber: Int,
    answerSubmitted: Boolean,
    answerCorrect: Boolean
) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current

    // Read the saved sound-effects preference.
    val preferences = remember(context) {
        AppPreferences(context)
    }

    var effectsEnabled by remember {
        mutableStateOf(preferences.soundEffectsEnabled)
    }

    // Refresh preference state when the game is displayed.
    LaunchedEffect(Unit) {
        effectsEnabled = preferences.soundEffectsEnabled
    }

    // Track whether Android is displaying the app.
    var inForeground by remember(lifecycleOwner) {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    inForeground = true
                    effectsEnabled = preferences.soundEffectsEnabled
                }

                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    inForeground = false
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Keep track of active sound players.
    val soundPlayers = remember {
        mutableListOf<MediaPlayer>()
    }

    // Prevent repeated feedback for one submitted answer.
    var lastPlayedAnswer by rememberSaveable {
        mutableStateOf("")
    }

    val answerKey = "$roundNumber:$questionNumber"

    // Play feedback only after an actual answer submission.
    LaunchedEffect(
        answerSubmitted,
        answerKey,
        answerCorrect,
        effectsEnabled,
        inForeground
    ) {
        if (
            isPlaying &&
            !isPaused &&
            answerSubmitted &&
            lastPlayedAnswer != answerKey
        ) {
            lastPlayedAnswer = answerKey

            if (effectsEnabled && inForeground) {
                val resource = if (answerCorrect) {
                    R.raw.correct_answer
                } else {
                    R.raw.incorrect_answer
                }

                try {
                    val player = MediaPlayer.create(
                        context,
                        resource
                    )

                    player?.apply {
                        setVolume(0.75f, 0.75f)

                        setOnCompletionListener { completed ->
                            soundPlayers.remove(completed)
                            completed.release()
                        }

                        setOnErrorListener { failed, _, _ ->
                            soundPlayers.remove(failed)
                            failed.release()
                            true
                        }

                        soundPlayers.add(this)
                        start()
                    }
                } catch (exception: Exception) {
                    Log.e(
                        EFFECT_TAG,
                        "Unable to play answer sound",
                        exception
                    )
                }
            }
        }
    }

    // Release unfinished effects when gameplay closes.
    DisposableEffect(Unit) {
        onDispose {
            soundPlayers.toList().forEach { player ->
                player.runCatching {
                    release()
                }
            }

            soundPlayers.clear()
        }
    }
}
