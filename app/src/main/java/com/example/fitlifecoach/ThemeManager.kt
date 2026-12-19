package com.example.fitlifecoach

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit


object ThemeManager {

    private const val PREFS_NAME =
        "FitLifePrefs"

    private const val KEY_DARK_MODE =
        "dark_mode"


    fun isDarkMode(
        context: Context
    ): Boolean {

        return context
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            .getBoolean(
                KEY_DARK_MODE,
                false
            )
    }


    fun applySavedTheme(
        context: Context
    ) {

        val mode =
            if (
                isDarkMode(
                    context
                )
            ) {

                AppCompatDelegate.MODE_NIGHT_YES

            } else {

                AppCompatDelegate.MODE_NIGHT_NO
            }


        if (
            AppCompatDelegate
                .getDefaultNightMode() != mode
        ) {

            AppCompatDelegate
                .setDefaultNightMode(
                    mode
                )
        }
    }


    fun setDarkMode(
        context: Context,
        enabled: Boolean
    ) {

        context
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
            .edit {

                putBoolean(
                    KEY_DARK_MODE,
                    enabled
                )
            }


        AppCompatDelegate
            .setDefaultNightMode(

                if (
                    enabled
                ) {

                    AppCompatDelegate.MODE_NIGHT_YES

                } else {

                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
    }
}