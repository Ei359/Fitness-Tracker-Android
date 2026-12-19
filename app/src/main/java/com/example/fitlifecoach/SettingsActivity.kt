package com.example.fitlifecoach

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Locale


class SettingsActivity :
    BaseActivity() {


    // =====================================================
    // TOOLBAR
    // =====================================================

    private lateinit var toolbar:
            MaterialToolbar


    // =====================================================
    // FITNESS GOAL
    // =====================================================

    private lateinit var activeCalorieGoalInput:
            EditText

    private lateinit var activeCalorieGoalValueText:
            TextView

    private lateinit var saveCalorieGoalButton:
            MaterialButton

    private lateinit var resetCalorieGoalButton:
            MaterialButton


    // =====================================================
    // DAILY STEP GOAL
    // =====================================================

    private lateinit var dailyStepGoalInput:
            EditText

    private lateinit var dailyStepGoalValueText:
            TextView

    private lateinit var saveStepGoalButton:
            MaterialButton

    private lateinit var resetStepGoalButton:
            MaterialButton


    // =====================================================
    // NOTIFICATIONS
    // =====================================================

    private lateinit var workoutNotificationSwitch:
            SwitchMaterial

    private lateinit var waterNotificationSwitch:
            SwitchMaterial


    // =====================================================
    // APPEARANCE
    // =====================================================

    private lateinit var darkModeSwitch:
            SwitchMaterial


    // =====================================================
    // PRIVACY / SECURITY / ABOUT
    // =====================================================

    private lateinit var changePasswordCard:
            MaterialCardView

    private lateinit var privacyPolicyCard:
            MaterialCardView

    private lateinit var appPermissionsCard:
            MaterialCardView

    private lateinit var aboutCard:
            MaterialCardView

    private lateinit var resetSettingsButton:
            MaterialButton


    // =====================================================
    // PREFERENCES
    // =====================================================

    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =====================================================
    // ON CREATE
    // =====================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_settings
        )


        bindViews()

        loadSettings()

        setupListeners()
    }


    // =====================================================
    // BIND VIEWS
    // =====================================================

    private fun bindViews() {


        toolbar =
            findViewById(
                R.id.settingsToolbar
            )


        activeCalorieGoalInput =
            findViewById(
                R.id.activeCalorieGoalInput
            )


        activeCalorieGoalValueText =
            findViewById(
                R.id.activeCalorieGoalValueText
            )


        saveCalorieGoalButton =
            findViewById(
                R.id.saveCalorieGoalButton
            )


        resetCalorieGoalButton =
            findViewById(
                R.id.resetCalorieGoalButton
            )


        dailyStepGoalInput =
            findViewById(
                R.id.dailyStepGoalInput
            )


        dailyStepGoalValueText =
            findViewById(
                R.id.dailyStepGoalValueText
            )


        saveStepGoalButton =
            findViewById(
                R.id.saveStepGoalButton
            )


        resetStepGoalButton =
            findViewById(
                R.id.resetStepGoalButton
            )


        workoutNotificationSwitch =
            findViewById(
                R.id.workoutNotificationSwitch
            )


        waterNotificationSwitch =
            findViewById(
                R.id.waterNotificationSwitch
            )


        darkModeSwitch =
            findViewById(
                R.id.darkModeSwitch
            )


        changePasswordCard =
            findViewById(
                R.id.changePasswordCard
            )


        privacyPolicyCard =
            findViewById(
                R.id.privacyPolicyCard
            )


        appPermissionsCard =
            findViewById(
                R.id.appPermissionsCard
            )


        aboutCard =
            findViewById(
                R.id.aboutCard
            )


        resetSettingsButton =
            findViewById(
                R.id.resetSettingsButton
            )
    }


    // =====================================================
    // LOAD SETTINGS
    // =====================================================

    private fun loadSettings() {


        val calorieGoal =
            preferences.getInt(
                KEY_ACTIVE_CALORIE_GOAL,
                DEFAULT_ACTIVE_CALORIE_GOAL
            )


        activeCalorieGoalInput
            .setText(
                calorieGoal.toString()
            )


        updateCalorieGoalText(
            calorieGoal
        )


        val stepGoal =
            preferences.getInt(
                KEY_DAILY_STEP_GOAL,
                DEFAULT_DAILY_STEP_GOAL
            )


        dailyStepGoalInput
            .setText(
                stepGoal.toString()
            )


        updateStepGoalText(
            stepGoal
        )


        workoutNotificationSwitch.isChecked =
            preferences.getBoolean(
                KEY_WORKOUT_NOTIFICATIONS,
                true
            )


        waterNotificationSwitch.isChecked =
            preferences.getBoolean(
                KEY_WATER_NOTIFICATIONS,
                true
            )


        darkModeSwitch.isChecked =
            ThemeManager.isDarkMode(
                this
            )
    }


    // =====================================================
    // LISTENERS
    // =====================================================

    private fun setupListeners() {


        // -------------------------------------------------
        // BACK
        // -------------------------------------------------

        toolbar
            .setNavigationOnClickListener {

                finish()
            }


        // -------------------------------------------------
        // SAVE CALORIE GOAL
        // -------------------------------------------------

        saveCalorieGoalButton
            .setOnClickListener {

                saveCalorieGoal()
            }


        // -------------------------------------------------
        // RESET CALORIE GOAL
        // -------------------------------------------------

        resetCalorieGoalButton
            .setOnClickListener {

                resetCalorieGoal()
            }


        // -------------------------------------------------
        // SAVE DAILY STEP GOAL
        // -------------------------------------------------

        saveStepGoalButton
            .setOnClickListener {

                saveStepGoal()
            }


        // -------------------------------------------------
        // RESET DAILY STEP GOAL
        // -------------------------------------------------

        resetStepGoalButton
            .setOnClickListener {

                resetStepGoal()
            }


        // -------------------------------------------------
        // WORKOUT NOTIFICATIONS
        // -------------------------------------------------

        workoutNotificationSwitch
            .setOnCheckedChangeListener {
                    _: CompoundButton,
                    checked: Boolean ->


                preferences.edit {

                    putBoolean(
                        KEY_WORKOUT_NOTIFICATIONS,
                        checked
                    )
                }


                Toast.makeText(
                    this,

                    if (
                        checked
                    ) {

                        "Workout notifications enabled"

                    } else {

                        "Workout notifications disabled"
                    },

                    Toast.LENGTH_SHORT
                )
                    .show()
            }


        // -------------------------------------------------
        // WATER REMINDERS
        // -------------------------------------------------

        waterNotificationSwitch
            .setOnCheckedChangeListener {
                    _: CompoundButton,
                    checked: Boolean ->


                preferences.edit {

                    putBoolean(
                        KEY_WATER_NOTIFICATIONS,
                        checked
                    )
                }


                Toast.makeText(
                    this,

                    if (
                        checked
                    ) {

                        "Water reminders enabled"

                    } else {

                        "Water reminders disabled"
                    },

                    Toast.LENGTH_SHORT
                )
                    .show()
            }


        // -------------------------------------------------
        // DARK MODE
        // -------------------------------------------------

        darkModeSwitch
            .setOnCheckedChangeListener {
                    _: CompoundButton,
                    checked: Boolean ->


                ThemeManager.setDarkMode(
                    this,
                    checked
                )
            }


        // -------------------------------------------------
        // CHANGE PASSWORD
        // -------------------------------------------------

        changePasswordCard
            .setOnClickListener {

                startActivity(
                    Intent(
                        this,
                        ChangePasswordActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // PRIVACY POLICY
        // -------------------------------------------------

        privacyPolicyCard
            .setOnClickListener {

                startActivity(
                    Intent(
                        this,
                        PrivacyPolicyActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // APP PERMISSIONS
        // -------------------------------------------------

        appPermissionsCard
            .setOnClickListener {

                openAppPermissions()
            }


        // -------------------------------------------------
        // ABOUT
        // -------------------------------------------------

        aboutCard
            .setOnClickListener {

                startActivity(
                    Intent(
                        this,
                        AboutActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // RESET SETTINGS
        // -------------------------------------------------

        resetSettingsButton
            .setOnClickListener {

                showResetSettingsDialog()
            }
    }


    // =====================================================
    // SAVE CALORIE GOAL
    // =====================================================

    private fun saveCalorieGoal() {


        activeCalorieGoalInput.error =
            null


        val goal =
            activeCalorieGoalInput
                .text
                .toString()
                .trim()
                .toIntOrNull()


        if (
            goal == null
        ) {

            activeCalorieGoalInput.error =
                "Enter a valid calorie goal"


            activeCalorieGoalInput
                .requestFocus()


            return
        }


        if (
            goal <
            MIN_ACTIVE_CALORIE_GOAL ||
            goal >
            MAX_ACTIVE_CALORIE_GOAL
        ) {

            activeCalorieGoalInput.error =
                "Use $MIN_ACTIVE_CALORIE_GOAL–$MAX_ACTIVE_CALORIE_GOAL kcal"


            activeCalorieGoalInput
                .requestFocus()


            return
        }


        preferences.edit {

            putInt(
                KEY_ACTIVE_CALORIE_GOAL,
                goal
            )
        }


        updateCalorieGoalText(
            goal
        )


        activeCalorieGoalInput
            .clearFocus()


        Toast.makeText(
            this,
            "Daily active goal saved",
            Toast.LENGTH_SHORT
        )
            .show()
    }


    // =====================================================
    // RESET CALORIE GOAL
    // =====================================================

    private fun resetCalorieGoal() {


        preferences.edit {

            putInt(
                KEY_ACTIVE_CALORIE_GOAL,
                DEFAULT_ACTIVE_CALORIE_GOAL
            )
        }


        activeCalorieGoalInput
            .setText(
                DEFAULT_ACTIVE_CALORIE_GOAL.toString()
            )


        updateCalorieGoalText(
            DEFAULT_ACTIVE_CALORIE_GOAL
        )


        Toast.makeText(
            this,
            "Calorie goal reset to 500 kcal",
            Toast.LENGTH_SHORT
        )
            .show()
    }


    // =====================================================
    // CALORIE GOAL TEXT
    // =====================================================

    private fun updateCalorieGoalText(
        goal: Int
    ) {


        activeCalorieGoalValueText.text =
            String.format(
                Locale.getDefault(),
                "Current goal: %,d kcal / day",
                goal
            )
    }


    // =====================================================
    // SAVE DAILY STEP GOAL
    // =====================================================

    private fun saveStepGoal() {


        dailyStepGoalInput.error =
            null


        val goal =
            dailyStepGoalInput
                .text
                .toString()
                .trim()
                .toIntOrNull()


        if (
            goal == null
        ) {

            dailyStepGoalInput.error =
                "Enter a valid step goal"


            dailyStepGoalInput
                .requestFocus()


            return
        }


        if (
            goal <
            MIN_DAILY_STEP_GOAL ||
            goal >
            MAX_DAILY_STEP_GOAL
        ) {

            dailyStepGoalInput.error =
                "Use $MIN_DAILY_STEP_GOAL–$MAX_DAILY_STEP_GOAL steps"


            dailyStepGoalInput
                .requestFocus()


            return
        }


        preferences.edit {

            putInt(
                KEY_DAILY_STEP_GOAL,
                goal
            )
        }


        updateStepGoalText(
            goal
        )


        dailyStepGoalInput
            .clearFocus()


        Toast.makeText(
            this,
            "Daily step goal saved",
            Toast.LENGTH_SHORT
        )
            .show()
    }


    // =====================================================
    // RESET DAILY STEP GOAL
    // =====================================================

    private fun resetStepGoal() {


        preferences.edit {

            putInt(
                KEY_DAILY_STEP_GOAL,
                DEFAULT_DAILY_STEP_GOAL
            )
        }


        dailyStepGoalInput
            .setText(
                DEFAULT_DAILY_STEP_GOAL.toString()
            )


        updateStepGoalText(
            DEFAULT_DAILY_STEP_GOAL
        )


        Toast.makeText(
            this,
            "Step goal reset to 8,000 steps",
            Toast.LENGTH_SHORT
        )
            .show()
    }


    // =====================================================
    // STEP GOAL TEXT
    // =====================================================

    private fun updateStepGoalText(
        goal: Int
    ) {


        dailyStepGoalValueText.text =
            String.format(
                Locale.getDefault(),
                "Current goal: %,d steps / day",
                goal
            )
    }


    // =====================================================
    // OPEN APP PERMISSIONS
    // =====================================================

    private fun openAppPermissions() {


        val intent =
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            )


        intent.data =
            Uri.parse(
                "package:$packageName"
            )


        startActivity(
            intent
        )
    }


    // =====================================================
    // RESET APP SETTINGS
    // =====================================================

    private fun showResetSettingsDialog() {


        AlertDialog
            .Builder(
                this
            )
            .setTitle(
                "Reset settings?"
            )
            .setMessage(
                "This will reset your calorie goal, step goal, notification preferences and appearance settings. Your workout and meal history will not be deleted."
            )
            .setPositiveButton(
                "Reset"
            ) {
                    _,
                    _ ->


                preferences.edit {

                    putInt(
                        KEY_ACTIVE_CALORIE_GOAL,
                        DEFAULT_ACTIVE_CALORIE_GOAL
                    )


                    putInt(
                        KEY_DAILY_STEP_GOAL,
                        DEFAULT_DAILY_STEP_GOAL
                    )


                    putBoolean(
                        KEY_WORKOUT_NOTIFICATIONS,
                        true
                    )


                    putBoolean(
                        KEY_WATER_NOTIFICATIONS,
                        true
                    )
                }


                ThemeManager.setDarkMode(
                    this,
                    false
                )
            }
            .setNegativeButton(
                "Cancel",
                null
            )
            .show()
    }


    // =====================================================
    // CONSTANTS
    // =====================================================

    companion object {


        private const val PREFS_NAME =
            "FitLifePrefs"


        private const val KEY_ACTIVE_CALORIE_GOAL =
            "active_calorie_goal"


        // Shared with ProgressActivity.
        private const val KEY_DAILY_STEP_GOAL =
            "daily_step_goal"


        private const val KEY_WORKOUT_NOTIFICATIONS =
            "workout_notifications"


        private const val KEY_WATER_NOTIFICATIONS =
            "water_notifications"


        private const val DEFAULT_ACTIVE_CALORIE_GOAL =
            500


        private const val MIN_ACTIVE_CALORIE_GOAL =
            100


        private const val MAX_ACTIVE_CALORIE_GOAL =
            3000


        private const val DEFAULT_DAILY_STEP_GOAL =
            8000


        private const val MIN_DAILY_STEP_GOAL =
            1000


        private const val MAX_DAILY_STEP_GOAL =
            50000
    }
}