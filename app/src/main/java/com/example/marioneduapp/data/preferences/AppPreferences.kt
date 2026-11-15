package com.example.marioneduapp.data.preferences

import android.content.Context

/**
 * Stores simple Maths Adventure settings on the device.
 *
 * SharedPreferences is used for:
 * - Appearance preferences
 * - Background music preference
 * - Sound effects preference
 *
 * Game scores will be stored separately using Room.
 */
class AppPreferences(context: Context) {

    // Open private local preference storage.
    private val preferences =
        context.applicationContext.getSharedPreferences(
            "maths_adventure_preferences",
            Context.MODE_PRIVATE
        )

    companion object {

        // Keys identify each saved preference.
        private const val KEY_THEME = "theme_mode"
        private const val KEY_MUSIC = "music_enabled"
        private const val KEY_SOUND_EFFECTS = "sound_effects_enabled"

        // Supported appearance selections.
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"
        const val THEME_SYSTEM = "SYSTEM"
    }

    /**
     * Saves and retrieves the selected appearance.
     * New installations follow the device theme.
     */
    var themeMode: String
        get() = when (
            val saved = preferences.getString(
                KEY_THEME,
                THEME_SYSTEM
            )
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

            preferences.edit()
                .putString(KEY_THEME, safeMode)
                .apply()
        }

    /**
     * Background music is OFF by default.
     *
     * Later, this preference will control the
     * background music player during gameplay.
     */
    var musicEnabled: Boolean
        get() = preferences.getBoolean(
            KEY_MUSIC,
            false
        )

        set(value) {
            preferences.edit()
                .putBoolean(KEY_MUSIC, value)
                .apply()
        }

    /**
     * Sound effects are ON by default.
     *
     * Later, the game will use this value when
     * playing correct and incorrect answer sounds.
     */
    var soundEffectsEnabled: Boolean
        get() = preferences.getBoolean(
            KEY_SOUND_EFFECTS,
            true
        )

        set(value) {
            preferences.edit()
                .putBoolean(KEY_SOUND_EFFECTS, value)
                .apply()
        }
}
