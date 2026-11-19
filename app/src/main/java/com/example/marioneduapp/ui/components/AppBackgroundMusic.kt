
package com.example.marioneduapp.ui.components

import android.media.MediaPlayer
import android.util.Log

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.platform.LocalContext

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

import com.example.marioneduapp.R

private const val MUSIC_TAG = "MathsAdventureMusic"

@Composable
fun AppBackgroundMusic(
    enabled: Boolean
) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current

    // Track whether the app is visible to the player.
    var inForeground by remember(lifecycleOwner) {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        )
    }

    // Create one music player shared by all app screens.
    val musicPlayer = remember(context) {
        MediaPlayer.create(
            context,
            R.raw.adventure_music
        )?.apply {
            isLooping = true
            setVolume(0.8f, 0.8f)
        }
    }

    // Stop playback while the app is in the background.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    inForeground = true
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

    // React immediately when the Music switch changes.
    LaunchedEffect(enabled, inForeground, musicPlayer) {
        val shouldPlay = enabled && inForeground

        try {
            if (shouldPlay) {
                if (musicPlayer?.isPlaying == false) {
                    musicPlayer.start()
                }
            } else {
                if (musicPlayer?.isPlaying == true) {
                    musicPlayer.pause()
                }
            }
        } catch (exception: Exception) {
            Log.e(
                MUSIC_TAG,
                "Unable to update background music",
                exception
            )
        }
    }

    // Release the player when the activity is destroyed.
    DisposableEffect(musicPlayer) {
        onDispose {
            musicPlayer?.runCatching {
                release()
            }
        }
    }
}
