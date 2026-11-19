
package com.example.marioneduapp.ui.components

import android.content.Context
import android.content.SharedPreferences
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

private const val AUDIO_TAG = "MathsAdventureAudio"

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

    val preferences = remember(context) {
        AppPreferences(context)
    }

    var musicEnabled by remember {
        mutableStateOf(preferences.musicEnabled)
    }

    var effectsEnabled by remember {
        mutableStateOf(preferences.soundEffectsEnabled)
    }

    var appInForeground by remember {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        )
    }

    // Read changes whenever Settings saves an audio preference.
    DisposableEffect(context) {
        val sharedPreferences = context.getSharedPreferences(
            "maths_adventure_preferences",
            Context.MODE_PRIVATE
        )

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                musicEnabled = preferences.musicEnabled
                effectsEnabled = preferences.soundEffectsEnabled
            }

        sharedPreferences.registerOnSharedPreferenceChangeListener(
            listener
        )

        musicEnabled = preferences.musicEnabled
        effectsEnabled = preferences.soundEffectsEnabled

        onDispose {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(
                listener
            )
        }
    }

    // Create the looping background music player once.
    val musicPlayer = remember(context) {
        MediaPlayer.create(
            context,
            R.raw.adventure_music
        )?.apply {
            isLooping = true

            // Use full playback volume while diagnosing the issue.
            setVolume(1f, 1f)

            Log.d(AUDIO_TAG, "Music player created")
        }
    }

    // Monitor whether the application is visible.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    appInForeground = true
                }

                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    appInForeground = false
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Start or pause music based on the actual game state.
    LaunchedEffect(
        musicPlayer,
        musicEnabled,
        isPlaying,
        isPaused,
        appInForeground
    ) {
        val shouldPlayMusic =
            musicEnabled &&
                    isPlaying &&
                    !isPaused &&
                    appInForeground

        Log.d(
            AUDIO_TAG,
            "Music enabled=$musicEnabled, " +
                    "gameActive=$isPlaying, " +
                    "paused=$isPaused, " +
                    "foreground=$appInForeground, " +
                    "shouldPlay=$shouldPlayMusic"
        )

        if (musicPlayer == null) {
            Log.e(AUDIO_TAG, "Music player could not be created")
        } else {
            try {
                if (shouldPlayMusic) {
                    if (!musicPlayer.isPlaying) {
                        musicPlayer.start()
                        Log.d(AUDIO_TAG, "Background music started")
                    }
                } else {
                    if (musicPlayer.isPlaying) {
                        musicPlayer.pause()
                        Log.d(AUDIO_TAG, "Background music paused")
                    }
                }
            } catch (exception: Exception) {
                Log.e(
                    AUDIO_TAG,
                    "Music playback failed",
                    exception
                )
            }
        }
    }

    // Track completed answers to avoid repeated effects.
    var lastPlayedAnswer by rememberSaveable {
        mutableStateOf("")
    }

    val answerKey = "$roundNumber:$questionNumber"

    // Play one correct or incorrect sound per submission.
    LaunchedEffect(
        answerSubmitted,
        answerKey,
        answerCorrect,
        effectsEnabled,
        appInForeground
    ) {
        if (
            answerSubmitted &&
            lastPlayedAnswer != answerKey
        ) {
            lastPlayedAnswer = answerKey

            if (effectsEnabled && appInForeground) {
                val soundResource = if (answerCorrect) {
                    R.raw.correct_answer
                } else {
                    R.raw.incorrect_answer
                }

                try {
                    val sound = MediaPlayer.create(
                        context,
                        soundResource
                    )

                    sound?.apply {
                        setVolume(0.75f, 0.75f)

                        setOnCompletionListener {
                            it.release()
                        }

                        start()
                    }
                } catch (exception: Exception) {
                    Log.e(
                        AUDIO_TAG,
                        "Sound effect failed",
                        exception
                    )
                }
            }
        }
    }

    // Release the music player when GameScreen is removed.
    DisposableEffect(musicPlayer) {
        onDispose {
            musicPlayer?.runCatching {
                release()
            }

            Log.d(AUDIO_TAG, "Music player released")
        }
    }
}
