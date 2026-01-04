package com.example.vibesync

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity

object ThemeManager {

    enum class Theme { RED, GREEN, LIGHT }
    private const val PREFS_NAME = "VibeSyncPrefs"
    private const val THEME_KEY = "user_theme"

    fun applyTheme(activity: Activity) {
        val theme = getCurrentTheme(activity)
        val themeResId = when (theme) {
            Theme.RED -> R.style.Theme_VibeSync_Red
            Theme.GREEN -> R.style.Theme_VibeSync_Green
            Theme.LIGHT -> R.style.Theme_VibeSync_Light
        }
        activity.setTheme(themeResId)
    }

    fun setCurrentTheme(activity: Activity, theme: Theme) {
        val prefs = activity.getSharedPreferences(PREFS_NAME, AppCompatActivity.MODE_PRIVATE).edit()
        prefs.putString(THEME_KEY, theme.name)
        prefs.apply()

        // Restart the activity to apply the new theme
        activity.recreate()
    }

    private fun getCurrentTheme(context: Context): Theme {
        val prefs = context.getSharedPreferences(PREFS_NAME, AppCompatActivity.MODE_PRIVATE)
        val themeName = prefs.getString(THEME_KEY, Theme.RED.name)
        return Theme.valueOf(themeName ?: Theme.RED.name)
    }
}