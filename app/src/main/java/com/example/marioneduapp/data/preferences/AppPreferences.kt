package com.example.marioneduapp.data.preferences

import android.content.Context
import androidx.core.content.edit

// Stores theme and audio settings locally.
class AppPreferences(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "maths_adventure_preferences",
            Context.MODE_PRIVATE
        )

    companion object {
        // Preference keys.
        private const val KEY_THEME = "theme_mode"
        private const val KEY_MUSIC = "music_enabled"
        private const val KEY_SOUND_EFFECTS = "sound_effects_enabled"

        // Theme options.
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"
        const val THEME_SYSTEM = "SYSTEM"
    }

    // Saves and retrieves the theme.
    var themeMode: String
        get() = when (
            preferences.getString(KEY_THEME, THEME_SYSTEM)
        ) {
            THEME_LIGHT -> THEME_LIGHT
            THEME_DARK -> THEME_DARK
            else -> THEME_SYSTEM
        }

        set(value) {
            val safeMode = when (value) {
                THEME_LIGHT -> THEME_LIGHT
                THEME_DARK -> THEME_DARK
                else -> THEME_SYSTEM
            }

            preferences.edit {
                putString(KEY_THEME, safeMode)
            }
        }

    // Music is off by default.
    var musicEnabled: Boolean
        get() = preferences.getBoolean(KEY_MUSIC, false)

        set(value) {
            preferences.edit {
                putBoolean(KEY_MUSIC, value)
            }
        }

    // Sound effects are on by default.
    var soundEffectsEnabled: Boolean
        get() = preferences.getBoolean(KEY_SOUND_EFFECTS, true)

        set(value) {
            preferences.edit {
                putBoolean(KEY_SOUND_EFFECTS, value)
            }
        }
}