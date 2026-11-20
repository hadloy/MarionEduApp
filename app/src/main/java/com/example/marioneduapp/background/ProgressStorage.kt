package com.example.marioneduapp.background

import android.content.Context
import com.example.marioneduapp.database.User
import org.json.JSONObject
import java.util.Locale

// Stores only optional, per-player learning summaries on this device.
object ProgressStorage {
    private const val FILE = "maths_learning_progress"
    private const val OPTED_IN = "opted_in_players"
    private const val SUMMARY_PREFIX = "summary_"
    private const val WEEK = 7L * 24 * 60 * 60 * 1000

    fun playerKey(name: String): String = name.trim().lowercase(Locale.ROOT)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun optedInPlayers(context: Context): Set<String> =
        prefs(context).getStringSet(OPTED_IN, emptySet())?.toSet().orEmpty()

    fun isEnabled(context: Context, player: String): Boolean =
        playerKey(player) in optedInPlayers(context)

    @Synchronized
    fun setEnabled(context: Context, player: String, enabled: Boolean) {
        val key = playerKey(player)
        if (key.isBlank()) return
        val existing = optedInPlayers(context).toMutableSet()
        if (enabled) existing.add(key) else existing.remove(key)
        val edit = prefs(context).edit().putStringSet(OPTED_IN, existing)
        if (!enabled) edit.remove(SUMMARY_PREFIX + key)
        edit.commit()
    }

    @Synchronized
    fun clearSummaries(context: Context) {
        val edit = prefs(context).edit()
        optedInPlayers(context).forEach { edit.remove(SUMMARY_PREFIX + it) }
        edit.commit()
    }

    fun readSummary(context: Context, player: String): JSONObject? {
        if (!isEnabled(context, player)) return null
        val json = prefs(context).getString(SUMMARY_PREFIX + playerKey(player), null)
            ?: return null
        return runCatching { JSONObject(json) }.getOrNull()
    }

    @Synchronized
    fun writeSummary(context: Context, player: String, results: List<User>, now: Long) {
        val key = playerKey(player)
        if (!isEnabled(context, key)) return
        val records = results.filter { playerKey(it.username) == key }
        val week = records.filter { it.date in (now - WEEK)..now }
        val json = JSONObject()
            .put("updatedAt", now)
            .put("totalRounds", records.size)
            .put("weeklyRounds", week.size)

        // Do not compare scores from different difficulties.
        for (level in 1..3) {
            val levelRecords = week.filter { it.level == level.toString() }
            json.put("level${level}Rounds", levelRecords.size)
            json.put(
                "level${level}Average",
                if (levelRecords.isEmpty()) JSONObject.NULL
                else levelRecords.map { it.score }.average()
            )
        }

        // Recheck consent immediately before writing the summary.
        if (isEnabled(context, key)) {
            prefs(context).edit().putString(SUMMARY_PREFIX + key, json.toString()).apply()
        }
    }
}
