package com.antigravity.setgame.data

import android.content.Context
import android.content.SharedPreferences
import com.antigravity.setgame.model.BestStats
import com.antigravity.setgame.model.GameMode
import com.antigravity.setgame.model.ThemePreference
import com.antigravity.setgame.model.UserSettings

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): UserSettings {
        val modeName = prefs.getString(KEY_GAME_MODE, GameMode.CLASSIC.name)
        val themeName = prefs.getString(KEY_THEME_PREF, ThemePreference.SYSTEM.name)
        return UserSettings(
            gameMode = GameMode.entries.firstOrNull { it.name == modeName } ?: GameMode.CLASSIC,
            themePreference = ThemePreference.entries.firstOrNull { it.name == themeName }
                ?: ThemePreference.SYSTEM,
            colorblindPalette = prefs.getBoolean(KEY_COLORBLIND, false),
            autoDealWhenNoSet = prefs.getBoolean(KEY_AUTO_DEAL, true),
            showSetCount = prefs.getBoolean(KEY_SHOW_SET_COUNT, false)
        )
    }

    fun saveSettings(settings: UserSettings) {
        prefs.edit()
            .putString(KEY_GAME_MODE, settings.gameMode.name)
            .putString(KEY_THEME_PREF, settings.themePreference.name)
            .putBoolean(KEY_COLORBLIND, settings.colorblindPalette)
            .putBoolean(KEY_AUTO_DEAL, settings.autoDealWhenNoSet)
            .putBoolean(KEY_SHOW_SET_COUNT, settings.showSetCount)
            .apply()
    }

    fun loadStats(): BestStats {
        val classicBest = prefs.getInt(KEY_BEST_CLASSIC, NO_VALUE).takeIf { it != NO_VALUE }
        val quickBest = prefs.getInt(KEY_BEST_QUICK, NO_VALUE).takeIf { it != NO_VALUE }
        return BestStats(
            classicBestSeconds = classicBest,
            quickBestSeconds = quickBest,
            totalGamesCompleted = prefs.getInt(KEY_TOTAL_GAMES, 0),
            totalSetsFound = prefs.getInt(KEY_TOTAL_SETS, 0)
        )
    }

    fun incrementTotalSetsFound() {
        val updated = prefs.getInt(KEY_TOTAL_SETS, 0) + 1
        prefs.edit().putInt(KEY_TOTAL_SETS, updated).apply()
    }

    fun recordGameCompleted(mode: GameMode, elapsedSeconds: Int): Pair<BestStats, Boolean> {
        val current = loadStats()
        var isNewBest = false
        val editor = prefs.edit()
            .putInt(KEY_TOTAL_GAMES, current.totalGamesCompleted + 1)

        when (mode) {
            GameMode.CLASSIC -> {
                if (current.classicBestSeconds == null || elapsedSeconds < current.classicBestSeconds) {
                    editor.putInt(KEY_BEST_CLASSIC, elapsedSeconds)
                    isNewBest = true
                }
            }
            GameMode.QUICK -> {
                if (current.quickBestSeconds == null || elapsedSeconds < current.quickBestSeconds) {
                    editor.putInt(KEY_BEST_QUICK, elapsedSeconds)
                    isNewBest = true
                }
            }
            GameMode.ENDLESS -> Unit
        }
        editor.apply()
        return loadStats() to isNewBest
    }

    fun resetStats(): BestStats {
        prefs.edit()
            .remove(KEY_BEST_CLASSIC)
            .remove(KEY_BEST_QUICK)
            .remove(KEY_TOTAL_GAMES)
            .remove(KEY_TOTAL_SETS)
            .apply()
        return BestStats()
    }

    companion object {
        private const val PREFS_NAME = "set_game_prefs"
        private const val KEY_GAME_MODE = "game_mode"
        private const val KEY_THEME_PREF = "theme_preference"
        private const val KEY_COLORBLIND = "colorblind_palette"
        private const val KEY_AUTO_DEAL = "auto_deal_when_no_set"
        private const val KEY_SHOW_SET_COUNT = "show_set_count"
        private const val KEY_BEST_CLASSIC = "best_time_classic"
        private const val KEY_BEST_QUICK = "best_time_quick"
        private const val KEY_TOTAL_GAMES = "total_games_completed"
        private const val KEY_TOTAL_SETS = "total_sets_found"
        private const val NO_VALUE = -1
    }
}
