package com.example.fitlifecoach

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class ProgressActivity : BaseActivity(), SensorEventListener {

    // =========================
    // VIEWS
    // =========================

    private lateinit var stepsValueText: TextView
    private lateinit var stepsPercentText: TextView
    private lateinit var stepsDescriptionText: TextView
    private lateinit var stepsProgressBar: ProgressBar

    private lateinit var weeklyGoalChart: WeeklyGoalChartView
    private lateinit var weeklyGoalRangeText: TextView
    private lateinit var weeklyGoalSummaryText: TextView
    private lateinit var weeklyGoalDailyTargetText: TextView

    // Activity Statistics
    private lateinit var activityStatsStatusText: TextView
    private lateinit var runningStatsText: TextView
    private lateinit var cyclingStatsText: TextView
    private lateinit var weightliftingStatsText: TextView

    private lateinit var weightValueText: TextView
    private lateinit var weightSubText: TextView
    private lateinit var weightHistoryContainer: LinearLayout
    private lateinit var weightHistoryEmptyText: TextView

    private lateinit var goalsContainer: LinearLayout
    private lateinit var emptyGoalsText: TextView

    private lateinit var bottomNavigation: BottomNavigationView

    // =========================
    // STORAGE
    // =========================

    private lateinit var preferences: SharedPreferences

    // =========================
    // STEP SENSOR
    // =========================

    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private var sensorRegistered = false

    companion object {

        private const val PREFS_NAME = "FitLifePrefs"

        // Daily steps shown by Progress/Home.
        private const val KEY_DAILY_STEPS = "daily_steps"

        // Monday-Sunday step history used by the weekly chart.
        private const val KEY_WEEKLY_STEPS_HISTORY =
            "weekly_steps_history_json"

        // Real step-counter state.
        private const val KEY_STEP_SENSOR_DATE = "step_sensor_date"
        private const val KEY_STEP_BASELINE = "step_sensor_baseline"
        private const val KEY_STEP_LAST_RAW = "step_sensor_last_raw"
        private const val KEY_STEP_OFFSET = "step_sensor_offset"

        // Avoid sending an HTTP request for every step.
        private const val KEY_LAST_SYNCED_STEPS = "step_last_synced_steps"
        private const val KEY_LAST_STEP_SYNC_TIME = "step_last_sync_time"

        // Editable daily step goal used by the Daily Steps card.
        private const val KEY_DAILY_STEP_GOAL = "daily_step_goal"
        private const val DEFAULT_TARGET_STEPS = 8000
        private const val MIN_TARGET_STEPS = 1000
        private const val MAX_TARGET_STEPS = 50000

        // Weekly Goal now represents ALL activity as active calories.
        // This key is edited from SettingsActivity.
        private const val KEY_ACTIVE_CALORIE_GOAL = "active_calorie_goal"
        private const val DEFAULT_ACTIVE_CALORIE_GOAL = 500

        // Workout calories are cached by date so the chart still has
        // useful data when the phone is temporarily offline.
        private const val KEY_WEEKLY_WORKOUT_CALORIES_HISTORY =
            "weekly_workout_calories_json"

        // ActivitiesActivity stores today's total logged workout calories here.
        private const val PREF_TODAY_CALORIES_BURNED =
            "today_calories_burned"

        /*
         * Approximate movement calories for ordinary step activity.
         * Logged workouts use their own calories_burned values from MySQL.
         */
        private const val ESTIMATED_KCAL_PER_STEP = 0.04f

        // Weight.
        private const val KEY_WEIGHT_VALUE = "weight_value"
        private const val KEY_WEIGHT_DATE = "weight_date"
        private const val KEY_WEIGHT_TIMESTAMP = "weight_timestamp"
        private const val KEY_WEIGHT_HISTORY = "weight_history_json"
        private const val LEGACY_WEIGHT_KEY = "user_weight"
        private const val MAX_WEIGHT_HISTORY = 30

        // Goals.
        private const val KEY_GOALS = "goals_json"
        private const val LEGACY_GOAL_NAME = "goal_name"
        private const val LEGACY_GOAL_TARGET = "goal_target"

        // Weight history menu.
        private const val MENU_EDIT_WEIGHT = 1
        private const val MENU_REMOVE_WEIGHT = 2
    }

    data class WeightEntry(
        val weight: Float,
        val timestamp: Long
    )

    data class GoalItem(
        val title: String,
        val target: String
    )

    data class ActivityStats(
        var sessions: Int = 0,
        var durationMinutes: Int = 0,
        var calories: Int = 0,
        var distanceKm: Double = 0.0,
        var sets: Int = 0,
        var reps: Int = 0,
        var volumeKg: Double = 0.0
    )

    // Runtime permission for Android 10+.
    private val activityRecognitionPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                registerStepSensor()
            } else {
                stepsDescriptionText.text =
                    "Physical activity permission is required for automatic step tracking."
            }
        }

    // =========================
    // LIFECYCLE
    // =========================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_progress)

        preferences =
            getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
            )

        sensorManager =
            getSystemService(
                Context.SENSOR_SERVICE
            ) as SensorManager

        stepCounterSensor =
            sensorManager.getDefaultSensor(
                Sensor.TYPE_STEP_COUNTER
            )

        bindViews()
        migrateExistingWeightToHistory()
        setupActions()
        setupBottomNavigation()

        resetStepsForNewDayIfNeeded()
        loadAllData()
    }

    override fun onResume() {
        super.onResume()

        // If the date changed, start a fresh local counter for today.
        // Previous days are restored from step_history below.
        resetStepsForNewDayIfNeeded()

        // Show cached/local values immediately.
        loadAllData()

        // Restore Monday-Sunday values from MySQL.
        loadWeeklyActivityFromServer()

        // Continue real phone step tracking.
        startRealStepTracking()

        if (::bottomNavigation.isInitialized) {
            BottomNavManager.selectCurrentTab(
                bottomNavigation = bottomNavigation,
                currentItemId = R.id.navProgress
            )
        }
    }

    override fun onPause() {

        // Save today's latest total before leaving this page.
        syncStepsToServer(force = true)

        if (sensorRegistered) {
            sensorManager.unregisterListener(this)
            sensorRegistered = false
        }

        super.onPause()
    }

    // =========================
    // BIND VIEWS
    // =========================

    private fun bindViews() {

        stepsValueText = findViewById(R.id.stepsValueText)
        stepsPercentText = findViewById(R.id.stepsPercentText)
        stepsDescriptionText = findViewById(R.id.stepsDescriptionText)
        stepsProgressBar = findViewById(R.id.stepsProgressBar)

        weeklyGoalChart = findViewById(R.id.weeklyGoalChart)
        weeklyGoalRangeText = findViewById(R.id.weeklyGoalRangeText)
        weeklyGoalSummaryText = findViewById(R.id.weeklyGoalSummaryText)
        weeklyGoalDailyTargetText = findViewById(R.id.weeklyGoalDailyTargetText)

        activityStatsStatusText = findViewById(R.id.activityStatsStatusText)
        runningStatsText = findViewById(R.id.runningStatsText)
        cyclingStatsText = findViewById(R.id.cyclingStatsText)
        weightliftingStatsText = findViewById(R.id.weightliftingStatsText)

        weightValueText = findViewById(R.id.weightValueText)
        weightSubText = findViewById(R.id.weightSubText)
        weightHistoryContainer = findViewById(R.id.weightHistoryContainer)
        weightHistoryEmptyText = findViewById(R.id.weightHistoryEmptyText)

        goalsContainer = findViewById(R.id.goalsContainer)
        emptyGoalsText = findViewById(R.id.emptyGoalsText)

        bottomNavigation = findViewById(R.id.bottomNavigation)
    }

    // =========================
    // ACTIONS
    // =========================

    private fun setupActions() {

        // NO updateStepsAction.
        // NO manual steps dialog.
        // Steps are read automatically from the real phone sensor.

        val logWeightAction =
            findViewById<LinearLayout>(
                R.id.logWeightAction
            )

        val weightCard =
            findViewById<LinearLayout>(
                R.id.weightCard
            )

        val addGoalButton =
            findViewById<ImageView>(
                R.id.addGoalButton
            )

        logWeightAction.setOnClickListener {
            showWeightDialog()
        }

        weightCard.setOnClickListener {
            showWeightDialog()
        }

        addGoalButton.setOnClickListener {
            showGoalDialog()
        }
    }

    // =========================================================
    // REAL STEP TRACKING
    // =========================================================

    private fun startRealStepTracking() {

        if (stepCounterSensor == null) {
            stepsDescriptionText.text =
                "This phone does not have a hardware step-counter sensor."
            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            stepsDescriptionText.text =
                "Allow Physical activity permission to track real steps."

            activityRecognitionPermissionLauncher.launch(
                Manifest.permission.ACTIVITY_RECOGNITION
            )

            return
        }

        registerStepSensor()
    }

    private fun registerStepSensor() {

        if (sensorRegistered) {
            return
        }

        val sensor =
            stepCounterSensor
                ?: return

        sensorRegistered =
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_UI
            )

        if (sensorRegistered) {
            stepsDescriptionText.text =
                "Tracking today's steps automatically from your phone."
        } else {
            stepsDescriptionText.text =
                "Unable to start automatic step tracking."
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (
            event == null ||
            event.sensor.type != Sensor.TYPE_STEP_COUNTER ||
            event.values.isEmpty()
        ) {
            return
        }

        val rawSensorSteps =
            event.values[0]

        updateRealDailySteps(
            rawSensorSteps
        )
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // No action needed.
    }

    /**
     * TYPE_STEP_COUNTER is cumulative since the phone last restarted.
     *
     * We save a baseline for each date:
     *
     * today's steps = current sensor value - today's baseline
     *
     * The next calendar day gets a new baseline and starts from 0.
     */
    private fun updateRealDailySteps(
        rawSteps: Float
    ) {

        val today =
            todayKey()

        val savedDate =
            preferences.getString(
                KEY_STEP_SENSOR_DATE,
                null
            )

        // The app stayed open while the date changed.
        if (savedDate != today) {

            /*
             * Preserve the previous day's final total before
             * starting a new day.
             */
            if (!savedDate.isNullOrBlank()) {

                saveStepsForDate(
                    dateKey = savedDate,
                    steps = preferences.getInt(
                        KEY_DAILY_STEPS,
                        0
                    )
                )
            }

            preferences.edit {

                putString(
                    KEY_STEP_SENSOR_DATE,
                    today
                )

                putFloat(
                    KEY_STEP_BASELINE,
                    rawSteps
                )

                putFloat(
                    KEY_STEP_LAST_RAW,
                    rawSteps
                )

                putInt(
                    KEY_STEP_OFFSET,
                    0
                )

                putInt(
                    KEY_DAILY_STEPS,
                    0
                )

                putInt(
                    KEY_LAST_SYNCED_STEPS,
                    -1
                )

                putLong(
                    KEY_LAST_STEP_SYNC_TIME,
                    0L
                )
            }

            saveStepsForDate(
                dateKey = today,
                steps = 0
            )

            loadSteps()
            loadWeeklyGoal()

            stepsDescriptionText.text =
                "New day started. Today's steps begin at 0."

            return
        }

        var baseline =
            preferences.getFloat(
                KEY_STEP_BASELINE,
                -1f
            )

        val lastRaw =
            preferences.getFloat(
                KEY_STEP_LAST_RAW,
                -1f
            )

        var offset =
            preferences.getInt(
                KEY_STEP_OFFSET,
                0
            )

        // First sensor reading for this date.
        if (baseline < 0f) {

            /*
             * Progress may already have restored today's total
             * from MySQL. Keep that value instead of resetting
             * the day back to 0 when the sensor starts.
             */
            val restoredTodaySteps =
                preferences.getInt(
                    KEY_DAILY_STEPS,
                    0
                ).coerceAtLeast(0)

            preferences.edit {

                putFloat(
                    KEY_STEP_BASELINE,
                    rawSteps
                )

                putFloat(
                    KEY_STEP_LAST_RAW,
                    rawSteps
                )

                putInt(
                    KEY_STEP_OFFSET,
                    restoredTodaySteps
                )

                putInt(
                    KEY_DAILY_STEPS,
                    restoredTodaySteps
                )
            }

            saveStepsForDate(
                dateKey = today,
                steps = restoredTodaySteps
            )

            loadSteps()
            loadWeeklyGoal()

            stepsDescriptionText.text =
                "Tracking today's steps automatically from your phone."

            return
        }

        /*
         * If the phone restarted during the same day,
         * TYPE_STEP_COUNTER starts again from a smaller value.
         *
         * Preserve steps already counted today in offset.
         */
        if (
            lastRaw >= 0f &&
            rawSteps < lastRaw
        ) {

            offset =
                preferences.getInt(
                    KEY_DAILY_STEPS,
                    0
                )

            baseline =
                rawSteps

            preferences.edit {

                putFloat(
                    KEY_STEP_BASELINE,
                    baseline
                )

                putInt(
                    KEY_STEP_OFFSET,
                    offset
                )
            }
        }

        val stepsSinceBaseline =
            (
                    rawSteps -
                            baseline
                    )
                .toInt()
                .coerceAtLeast(0)

        val todaySteps =
            (
                    offset +
                            stepsSinceBaseline
                    )
                .coerceAtLeast(0)

        preferences.edit {

            putFloat(
                KEY_STEP_LAST_RAW,
                rawSteps
            )

            putInt(
                KEY_DAILY_STEPS,
                todaySteps
            )
        }

        saveStepsForDate(
            dateKey = today,
            steps = todaySteps
        )

        loadSteps()
        loadWeeklyGoal()

        stepsDescriptionText.text =
            "Tracking today's steps automatically from your phone."

        syncStepsToServer(
            force = false
        )
    }

    /**
     * Called whenever Progress opens/resumes.
     * Yesterday's number is NEVER carried into the new day.
     */
    private fun resetStepsForNewDayIfNeeded() {

        val today =
            todayKey()

        val savedDate =
            preferences.getString(
                KEY_STEP_SENSOR_DATE,
                null
            )

        if (savedDate == today) {
            return
        }

        /*
         * Save the previous day's final value before the
         * daily counter is reset.
         */
        if (!savedDate.isNullOrBlank()) {

            saveStepsForDate(
                dateKey = savedDate,
                steps = preferences.getInt(
                    KEY_DAILY_STEPS,
                    0
                )
            )
        }

        preferences.edit {

            putString(
                KEY_STEP_SENSOR_DATE,
                today
            )

            // New day begins at zero.
            putInt(
                KEY_DAILY_STEPS,
                0
            )

            // First sensor event of the new day will create
            // the new baseline.
            remove(
                KEY_STEP_BASELINE
            )

            remove(
                KEY_STEP_LAST_RAW
            )

            putInt(
                KEY_STEP_OFFSET,
                0
            )

            putInt(
                KEY_LAST_SYNCED_STEPS,
                -1
            )

            putLong(
                KEY_LAST_STEP_SYNC_TIME,
                0L
            )
        }
    }

    private fun todayKey(): String {

        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(
            Date()
        )
    }

    // =========================================================
    // DAILY STEP GOAL
    // =========================================================

    private fun getDailyStepGoal(): Int {

        return preferences.getInt(
            KEY_DAILY_STEP_GOAL,
            DEFAULT_TARGET_STEPS
        )
            .coerceIn(
                MIN_TARGET_STEPS,
                MAX_TARGET_STEPS
            )
    }


    private fun formatCompactStepGoal(
        goal: Int
    ): String {

        return if (
            goal >= 1000 &&
            goal % 1000 == 0
        ) {

            "${goal / 1000}K/day"

        } else {

            String.format(
                Locale.getDefault(),
                "%,d/day",
                goal
            )
        }
    }


    // =========================
    // STEP UI
    // =========================

    private fun loadSteps() {

        val currentSteps =
            preferences.getInt(
                KEY_DAILY_STEPS,
                0
            )

        val targetSteps =
            getDailyStepGoal()

        val percentage =
            (
                    currentSteps.toFloat() /
                            targetSteps.toFloat() *
                            100f
                    )
                .toInt()
                .coerceIn(
                    0,
                    100
                )

        stepsValueText.text =
            getString(
                R.string.steps_value_format,
                currentSteps,
                targetSteps
            )

        stepsPercentText.text =
            getString(
                R.string.steps_percent_format,
                percentage
            )

        stepsProgressBar.progress =
            percentage

        updateStepDescription()
    }

    private fun updateStepDescription() {

        if (stepCounterSensor == null) {
            stepsDescriptionText.text =
                "This phone does not have a hardware step-counter sensor."
            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            stepsDescriptionText.text =
                "Allow Physical activity permission to track real steps."

            return
        }

        stepsDescriptionText.text =
            "Tracking today's steps automatically from your phone."
    }


    // =========================================================
    // WEEKLY STEP HISTORY
    // =========================================================

    private fun saveStepsForDate(
        dateKey: String,
        steps: Int
    ) {

        if (dateKey.isBlank()) {
            return
        }

        val history =
            loadWeeklyStepsJson()

        history.put(
            dateKey,
            steps.coerceAtLeast(0)
        )

        /*
         * Keep only recent dates so SharedPreferences does
         * not grow forever.
         */
        val cutoffDate =
            LocalDate
                .now()
                .minusDays(21)

        val keysToDelete =
            mutableListOf<String>()

        val keys =
            history.keys()

        while (keys.hasNext()) {

            val key =
                keys.next()

            try {

                val date =
                    LocalDate.parse(key)

                if (date.isBefore(cutoffDate)) {
                    keysToDelete.add(key)
                }

            } catch (_: Exception) {

                keysToDelete.add(key)
            }
        }

        keysToDelete.forEach { key ->
            history.remove(key)
        }

        preferences.edit {

            putString(
                KEY_WEEKLY_STEPS_HISTORY,
                history.toString()
            )
        }
    }


    private fun loadWeeklyStepsJson():
            JSONObject {

        val raw =
            preferences.getString(
                KEY_WEEKLY_STEPS_HISTORY,
                "{}"
            ) ?: "{}"

        return try {

            JSONObject(raw)

        } catch (_: Exception) {

            JSONObject()
        }
    }


    private fun loadWeeklyGoal() {

        if (
            !::weeklyGoalChart.isInitialized ||
            !::preferences.isInitialized
        ) {
            return
        }

        val today =
            LocalDate.now()

        val monday =
            today.with(
                TemporalAdjusters.previousOrSame(
                    DayOfWeek.MONDAY
                )
            )

        // -------------------------------------------------
        // STEP DATA
        // -------------------------------------------------

        val todaySteps =
            preferences.getInt(
                KEY_DAILY_STEPS,
                0
            ).coerceAtLeast(0)

        /*
         * Always preserve today's newest step value in the
         * local date history.
         */
        saveStepsForDate(
            dateKey = today.toString(),
            steps = todaySteps
        )

        val stepHistory =
            loadWeeklyStepsJson()


        // -------------------------------------------------
        // WORKOUT / ACTIVITY DATA
        // -------------------------------------------------

        val workoutHistory =
            loadWeeklyWorkoutCaloriesJson()

        /*
         * Guided workouts and outdoor activities also keep
         * today's running calorie total in SharedPreferences.
         *
         * Use max() instead of adding it to the server value,
         * because both values can describe the same workouts.
         */
        val localTodayWorkoutCalories =
            preferences.getInt(
                PREF_TODAY_CALORIES_BURNED,
                0
            ).coerceAtLeast(0)

        val cachedTodayWorkoutCalories =
            workoutHistory.optInt(
                today.toString(),
                0
            ).coerceAtLeast(0)

        val todayWorkoutCalories =
            maxOf(
                localTodayWorkoutCalories,
                cachedTodayWorkoutCalories
            )

        workoutHistory.put(
            today.toString(),
            todayWorkoutCalories
        )

        saveWeeklyWorkoutCaloriesJson(
            workoutHistory
        )


        // -------------------------------------------------
        // BUILD MONDAY-SUNDAY ACTIVE CALORIE VALUES
        // -------------------------------------------------

        val values =
            mutableListOf<Int>()

        for (dayIndex in 0..6) {

            val date =
                monday.plusDays(
                    dayIndex.toLong()
                )

            val dateKey =
                date.toString()

            val steps =

                if (date == today) {

                    todaySteps

                } else {

                    stepHistory.optInt(
                        dateKey,
                        0
                    )
                        .coerceAtLeast(0)
                }

            val workoutCalories =

                if (date == today) {

                    todayWorkoutCalories

                } else {

                    workoutHistory.optInt(
                        dateKey,
                        0
                    )
                        .coerceAtLeast(0)
                }

            /*
             * Weekly Goal includes BOTH:
             *
             * 1. ordinary movement from phone steps
             * 2. calories from every logged workout/activity
             *    returned by get_history.php:
             *       - Full Body
             *       - Cardio
             *       - Core
             *       - Strength
             *       - Running / Walking / Cycling / Outdoor
             *
             * Step calories are estimated. Workout calories are
             * the calories_burned values saved with the workout.
             */
            val stepCalories =
                estimateCaloriesFromSteps(
                    steps
                )

            val totalActiveCalories =
                (
                        stepCalories +
                                workoutCalories
                        )
                    .coerceAtLeast(0)

            values.add(
                totalActiveCalories
            )
        }


        // -------------------------------------------------
        // DAILY / WEEKLY ACTIVE CALORIE GOAL
        // -------------------------------------------------

        val dailyActiveCalorieGoal =
            getDailyActiveCalorieGoal()

        weeklyGoalChart.setWeeklyValues(
            values = values,
            goal = dailyActiveCalorieGoal,
            currentDayIndex =
                today.dayOfWeek.value - 1
        )

        weeklyGoalDailyTargetText.text =
            String.format(
                Locale.getDefault(),
                "%,d kcal/day",
                dailyActiveCalorieGoal
            )


        // -------------------------------------------------
        // DATE RANGE
        // -------------------------------------------------

        val sunday =
            monday.plusDays(6)

        val dateFormatter =
            DateTimeFormatter.ofPattern(
                "MMM d",
                Locale.getDefault()
            )

        weeklyGoalRangeText.text =
            "${monday.format(dateFormatter)} – ${sunday.format(dateFormatter)}"


        // -------------------------------------------------
        // SUMMARY
        // -------------------------------------------------

        val totalActiveCalories =
            values.sum()

        val weeklyTarget =
            dailyActiveCalorieGoal * 7

        weeklyGoalSummaryText.text =
            String.format(
                Locale.getDefault(),
                "%,d / %,d kcal",
                totalActiveCalories,
                weeklyTarget
            )
    }


    // =========================================================
    // ACTIVE CALORIE GOAL
    // =========================================================

    private fun getDailyActiveCalorieGoal(): Int {

        return preferences.getInt(
            KEY_ACTIVE_CALORIE_GOAL,
            DEFAULT_ACTIVE_CALORIE_GOAL
        )
            .coerceIn(
                100,
                3000
            )
    }


    // =========================================================
    // STEP -> ACTIVITY CALORIE ESTIMATE
    // =========================================================

    private fun estimateCaloriesFromSteps(
        steps: Int
    ): Int {

        return (
                steps
                    .coerceAtLeast(0)
                    .toFloat() *
                        ESTIMATED_KCAL_PER_STEP
                )
            .roundToInt()
            .coerceAtLeast(0)
    }


    // =========================================================
    // WEEKLY WORKOUT CALORIE CACHE
    // =========================================================

    private fun loadWeeklyWorkoutCaloriesJson():
            JSONObject {

        val raw =
            preferences.getString(
                KEY_WEEKLY_WORKOUT_CALORIES_HISTORY,
                "{}"
            ) ?: "{}"

        return try {

            JSONObject(raw)

        } catch (_: Exception) {

            JSONObject()
        }
    }


    private fun saveWeeklyWorkoutCaloriesJson(
        history: JSONObject
    ) {

        val cutoffDate =
            LocalDate
                .now()
                .minusDays(21)

        val keysToDelete =
            mutableListOf<String>()

        val keys =
            history.keys()

        while (keys.hasNext()) {

            val key =
                keys.next()

            try {

                val date =
                    LocalDate.parse(
                        key
                    )

                if (
                    date.isBefore(
                        cutoffDate
                    )
                ) {

                    keysToDelete.add(
                        key
                    )
                }

            } catch (_: Exception) {

                keysToDelete.add(
                    key
                )
            }
        }

        keysToDelete.forEach { key ->

            history.remove(
                key
            )
        }

        preferences.edit {

            putString(
                KEY_WEEKLY_WORKOUT_CALORIES_HISTORY,
                history.toString()
            )
        }
    }


    // =========================================================
    // LOAD ALL WEEKLY ACTIVITY FROM MYSQL
    // =========================================================

    /**
     * get_history.php already returns:
     *
     * - workouts
     * - weights
     * - steps
     *
     * Weekly Goal uses workouts + steps.
     */
    private fun loadWeeklyActivityFromServer() {

        if (!::preferences.isInitialized) {
            return
        }

        val userId =
            preferences.getInt(
                "user_id",
                0
            )

        if (userId <= 0) {
            return
        }

        RetrofitClient
            .apiService
            .getAllHistory(
                userId
            )
            .enqueue(

                object :
                    Callback<HistoryResponse> {

                    override fun onResponse(
                        call: Call<HistoryResponse>,
                        response: Response<HistoryResponse>
                    ) {

                        val body =
                            response.body()

                        if (
                            !response.isSuccessful ||
                            body == null ||
                            !body.success
                        ) {
                            return
                        }

                        renderActivityStatistics(
                            body.workouts
                        )

                        mergeServerActivityIntoWeeklyHistory(
                            serverSteps =
                                body.steps,

                            serverWorkouts =
                                body.workouts
                        )
                    }


                    override fun onFailure(
                        call: Call<HistoryResponse>,
                        t: Throwable
                    ) {

                        /*
                         * Keep local/cache data if offline.
                         * No destructive reset.
                         */
                    }
                }
            )
    }


    // =========================================================
    // MERGE MYSQL STEPS + WORKOUTS
    // =========================================================

    private fun mergeServerActivityIntoWeeklyHistory(
        serverSteps: List<HistoryStepItem>,
        serverWorkouts: List<HistoryWorkoutItem>
    ) {

        if (!::preferences.isInitialized) {
            return
        }

        val today =
            LocalDate.now()

        val cutoffDate =
            today.minusDays(21)


        // =====================================================
        // 1. MERGE STEP HISTORY
        // =====================================================

        val stepHistory =
            loadWeeklyStepsJson()

        var restoredTodaySteps =
            preferences.getInt(
                KEY_DAILY_STEPS,
                0
            ).coerceAtLeast(0)

        serverSteps.forEach { item ->

            val date =
                try {

                    LocalDate.parse(
                        item.stepDate
                    )

                } catch (_: Exception) {

                    null
                }
                    ?: return@forEach

            if (
                date.isBefore(cutoffDate) ||
                date.isAfter(today)
            ) {

                return@forEach
            }

            val serverValue =
                item.steps
                    .coerceAtLeast(0)

            val localValue =
                stepHistory.optInt(
                    item.stepDate,
                    0
                )
                    .coerceAtLeast(0)

            val mergedValue =
                maxOf(
                    serverValue,
                    localValue
                )

            stepHistory.put(
                item.stepDate,
                mergedValue
            )

            if (date == today) {

                restoredTodaySteps =
                    maxOf(
                        restoredTodaySteps,
                        mergedValue
                    )
            }
        }


        // =====================================================
        // 2. BUILD WORKOUT CALORIES BY DATE
        // =====================================================

        val workoutCaloriesByDate =
            linkedMapOf<String, Int>()

        serverWorkouts.forEach { workout ->

            val workoutDate =
                parseWorkoutDate(
                    workout.completedAt
                )
                    ?: return@forEach

            if (
                workoutDate.isBefore(cutoffDate) ||
                workoutDate.isAfter(today)
            ) {

                return@forEach
            }

            val dateKey =
                workoutDate.toString()

            val previous =
                workoutCaloriesByDate[
                    dateKey
                ] ?: 0

            workoutCaloriesByDate[
                dateKey
            ] =
                previous +
                        workout.caloriesBurned
                            .coerceAtLeast(0)
        }


        // =====================================================
        // 3. REFRESH WORKOUT CACHE
        // =====================================================

        val workoutHistory =
            loadWeeklyWorkoutCaloriesJson()

        /*
         * The server is authoritative for completed past days.
         * Clear recent past entries first so deleted workouts do
         * not stay forever in the local cache.
         */
        val workoutKeys =
            workoutHistory.keys()

        val workoutKeysToRemove =
            mutableListOf<String>()

        while (workoutKeys.hasNext()) {

            val key =
                workoutKeys.next()

            try {

                val date =
                    LocalDate.parse(
                        key
                    )

                if (
                    !date.isBefore(cutoffDate) &&
                    date.isBefore(today)
                ) {

                    workoutKeysToRemove.add(
                        key
                    )
                }

            } catch (_: Exception) {

                workoutKeysToRemove.add(
                    key
                )
            }
        }

        workoutKeysToRemove.forEach { key ->

            workoutHistory.remove(
                key
            )
        }


        workoutCaloriesByDate.forEach {
                (dateKey, calories) ->

            val date =
                try {

                    LocalDate.parse(
                        dateKey
                    )

                } catch (_: Exception) {

                    null
                }
                    ?: return@forEach

            if (date == today) {

                /*
                 * The local total may contain a workout that was
                 * completed seconds ago and has not appeared in
                 * the server response yet.
                 */
                val localToday =
                    preferences.getInt(
                        PREF_TODAY_CALORIES_BURNED,
                        0
                    )
                        .coerceAtLeast(0)

                workoutHistory.put(
                    dateKey,
                    maxOf(
                        calories,
                        localToday
                    )
                )

            } else {

                workoutHistory.put(
                    dateKey,
                    calories
                )
            }
        }


        // =====================================================
        // 4. SAVE BOTH CACHES
        // =====================================================

        pruneStepHistoryJson(
            stepHistory
        )

        saveWeeklyWorkoutCaloriesJson(
            workoutHistory
        )


        val oldTodaySteps =
            preferences.getInt(
                KEY_DAILY_STEPS,
                0
            ).coerceAtLeast(0)

        preferences.edit {

            putString(
                KEY_WEEKLY_STEPS_HISTORY,
                stepHistory.toString()
            )

            /*
             * Restore today's database step total if needed,
             * without making the running sensor go backwards.
             */
            if (
                restoredTodaySteps >
                oldTodaySteps
            ) {

                putInt(
                    KEY_DAILY_STEPS,
                    restoredTodaySteps
                )

                val lastRaw =
                    preferences.getFloat(
                        KEY_STEP_LAST_RAW,
                        -1f
                    )

                putInt(
                    KEY_STEP_OFFSET,
                    restoredTodaySteps
                )

                if (lastRaw >= 0f) {

                    putFloat(
                        KEY_STEP_BASELINE,
                        lastRaw
                    )
                }
            }
        }


        // =====================================================
        // 5. REDRAW
        // =====================================================

        loadSteps()

        loadWeeklyGoal()
    }


    // =========================================================
    // PRUNE STEP CACHE
    // =========================================================

    private fun pruneStepHistoryJson(
        history: JSONObject
    ) {

        val cutoffDate =
            LocalDate
                .now()
                .minusDays(21)

        val keysToDelete =
            mutableListOf<String>()

        val keys =
            history.keys()

        while (keys.hasNext()) {

            val key =
                keys.next()

            try {

                val date =
                    LocalDate.parse(
                        key
                    )

                if (
                    date.isBefore(
                        cutoffDate
                    )
                ) {

                    keysToDelete.add(
                        key
                    )
                }

            } catch (_: Exception) {

                keysToDelete.add(
                    key
                )
            }
        }

        keysToDelete.forEach { key ->

            history.remove(
                key
            )
        }
    }


    // =========================================================
    // WORKOUT DATE PARSER
    // =========================================================

    private fun parseWorkoutDate(
        completedAt: String
    ): LocalDate? {

        if (
            completedAt.isBlank()
        ) {
            return null
        }

        /*
         * MySQL timestamps normally arrive as:
         *
         * 2026-09-21 18:45:00
         *
         * Taking yyyy-MM-dd keeps this robust if a time or
         * ISO separator is also included.
         */
        val datePart =
            completedAt
                .trim()
                .take(10)

        return try {

            LocalDate.parse(
                datePart
            )

        } catch (_: Exception) {

            null
        }
    }


    // =========================
    // STEP DATABASE SYNC
    // =========================

    private fun syncStepsToServer(
        force: Boolean
    ) {

        if (!::preferences.isInitialized) {
            return
        }

        val currentSteps =
            preferences.getInt(
                KEY_DAILY_STEPS,
                0
            )

        // Do not create useless 0-step rows.
        if (currentSteps <= 0) {
            return
        }

        val lastSyncedSteps =
            preferences.getInt(
                KEY_LAST_SYNCED_STEPS,
                -1
            )

        val lastSyncTime =
            preferences.getLong(
                KEY_LAST_STEP_SYNC_TIME,
                0L
            )

        val now =
            System.currentTimeMillis()

        val enoughNewSteps =
            lastSyncedSteps < 0 ||
                    abs(
                        currentSteps -
                                lastSyncedSteps
                    ) >= 100

        val enoughTimePassed =
            now -
                    lastSyncTime >=
                    15L * 60L * 1000L

        if (
            !force &&
            !enoughNewSteps &&
            !enoughTimePassed
        ) {
            return
        }

        if (
            !force &&
            currentSteps == lastSyncedSteps
        ) {
            return
        }

        HistorySync.saveSteps(
            context = this,
            preferences = preferences,
            steps = currentSteps
        )

        preferences.edit {

            putInt(
                KEY_LAST_SYNCED_STEPS,
                currentSteps
            )

            putLong(
                KEY_LAST_STEP_SYNC_TIME,
                now
            )
        }
    }

    // =========================
    // LOAD ALL
    // =========================

    private fun loadAllData() {

        loadSteps()
        loadWeeklyGoal()
        loadCurrentWeight()
        renderWeightHistory()
        renderGoals()
    }

    // =========================================================
    // ACTIVITY STATISTICS / ANALYTICS
    // =========================================================

    private fun renderActivityStatistics(
        workouts: List<HistoryWorkoutItem>
    ) {

        val running =
            ActivityStats()

        val cycling =
            ActivityStats()

        val weightlifting =
            ActivityStats()


        workouts.forEach { workout ->

            val name =
                workout.workoutName
                    .trim()
                    .lowercase(
                        Locale.getDefault()
                    )

            val type =
                workout.workoutType
                    .trim()
                    .lowercase(
                        Locale.getDefault()
                    )


            when {

                name.contains("running") ||
                        type.contains("running") -> {

                    running.sessions +=
                        1

                    running.durationMinutes +=
                        workout.durationMinutes
                            .coerceAtLeast(
                                0
                            )

                    running.calories +=
                        workout.caloriesBurned
                            .coerceAtLeast(
                                0
                            )

                    running.distanceKm +=
                        workout.distanceKm
                            .coerceAtLeast(
                                0.0
                            )
                }


                name.contains("cycling") ||
                        type.contains("cycling") -> {

                    cycling.sessions +=
                        1

                    cycling.durationMinutes +=
                        workout.durationMinutes
                            .coerceAtLeast(
                                0
                            )

                    cycling.calories +=
                        workout.caloriesBurned
                            .coerceAtLeast(
                                0
                            )

                    cycling.distanceKm +=
                        workout.distanceKm
                            .coerceAtLeast(
                                0.0
                            )
                }


                name.contains("weightlifting") ||
                        type.contains("weightlifting") -> {

                    weightlifting.sessions +=
                        1

                    weightlifting.durationMinutes +=
                        workout.durationMinutes
                            .coerceAtLeast(
                                0
                            )

                    weightlifting.calories +=
                        workout.caloriesBurned
                            .coerceAtLeast(
                                0
                            )


                    /*
                     * WeightliftingActivity saves details like:
                     *
                     * Bench Press • 40 kg • 3 sets • 10 reps
                     */
                    val sets =
                        extractWeightliftingInt(
                            text =
                                workout.difficulty,

                            label =
                                "sets"
                        )


                    val repsPerSet =
                        extractWeightliftingInt(
                            text =
                                workout.difficulty,

                            label =
                                "reps"
                        )


                    val weightKg =
                        extractWeightliftingKg(
                            workout.difficulty
                        )


                    weightlifting.sets +=
                        sets

                    /*
                     * The Weightlifting form records reps per set.
                     * Total reps = sets × reps per set.
                     */
                    weightlifting.reps +=
                        sets *
                                repsPerSet


                    /*
                     * Training volume =
                     * weight × sets × reps.
                     */
                    weightlifting.volumeKg +=
                        weightKg *
                                sets.toDouble() *
                                repsPerSet.toDouble()
                }
            }
        }


        activityStatsStatusText.text =
            if (
                workouts.isEmpty()
            ) {

                "No saved workout statistics yet."

            } else {

                "All saved sessions • synced from workout history"
            }


        runningStatsText.text =
            String.format(
                Locale.getDefault(),
                "%d sessions • %.1f km • %d min • %,d kcal",
                running.sessions,
                running.distanceKm,
                running.durationMinutes,
                running.calories
            )


        cyclingStatsText.text =
            String.format(
                Locale.getDefault(),
                "%d sessions • %.1f km • %d min • %,d kcal",
                cycling.sessions,
                cycling.distanceKm,
                cycling.durationMinutes,
                cycling.calories
            )


        weightliftingStatsText.text =
            String.format(
                Locale.getDefault(),
                "%d sessions • %d min • %d sets • %d reps\nVolume %.0f kg • %,d kcal",
                weightlifting.sessions,
                weightlifting.durationMinutes,
                weightlifting.sets,
                weightlifting.reps,
                weightlifting.volumeKg,
                weightlifting.calories
            )
    }


    private fun extractWeightliftingInt(
        text: String,
        label: String
    ): Int {

        val regex =
            Regex(
                """(\d+)\s*${Regex.escape(label)}""",
                RegexOption.IGNORE_CASE
            )


        return regex
            .find(
                text
            )
            ?.groupValues
            ?.getOrNull(
                1
            )
            ?.toIntOrNull()
            ?.coerceAtLeast(
                0
            )
            ?: 0
    }


    private fun extractWeightliftingKg(
        text: String
    ): Double {

        val regex =
            Regex(
                """([0-9]+(?:\.[0-9]+)?)\s*kg""",
                RegexOption.IGNORE_CASE
            )


        return regex
            .find(
                text
            )
            ?.groupValues
            ?.getOrNull(
                1
            )
            ?.toDoubleOrNull()
            ?.coerceAtLeast(
                0.0
            )
            ?: 0.0
    }


    // =========================================================
    // CURRENT WEIGHT
    // =========================================================

    private fun loadCurrentWeight() {

        val history =
            loadWeightHistory()

        val latest =
            history.lastOrNull()

        if (latest == null) {

            weightValueText.text =
                getString(
                    R.string.weight_not_logged
                )

            weightSubText.text =
                getString(
                    R.string.weight_not_logged_sub
                )

            return
        }

        weightValueText.text =
            getString(
                R.string.weight_value_format,
                latest.weight
            )

        weightSubText.text =
            getString(
                R.string.last_updated_format,
                formatWeightDate(
                    latest.timestamp
                )
            )
    }

    // =========================================================
    // ADD WEIGHT
    // =========================================================

    private fun showWeightDialog() {

        val latest =
            loadWeightHistory()
                .lastOrNull()

        showWeightInputDialog(
            title =
                getString(
                    R.string.log_weight
                ),
            initialWeight =
                latest?.weight,
            onSave = { weight ->

                addNewWeight(
                    weight
                )

                refreshWeightSection()

                Toast.makeText(
                    this,
                    getString(
                        R.string.weight_saved
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // =========================================================
    // EDIT WEIGHT
    // =========================================================

    private fun showEditWeightDialog(
        historyIndex: Int
    ) {

        val history =
            loadWeightHistory()

        if (
            historyIndex !in
            history.indices
        ) {
            return
        }

        val currentEntry =
            history[
                historyIndex
            ]

        showWeightInputDialog(
            title =
                getString(
                    R.string.edit_weight
                ),
            initialWeight =
                currentEntry.weight,
            onSave = { newWeight ->

                history[
                    historyIndex
                ] =
                    currentEntry.copy(
                        weight = newWeight
                    )

                saveWeightHistory(
                    history
                )

                syncCurrentWeightFromHistory(
                    history
                )

                HistorySync.saveWeight(
                    context = this,
                    preferences = preferences,
                    weightKg = newWeight,
                    clientTimestamp =
                        currentEntry.timestamp
                )

                refreshWeightSection()

                Toast.makeText(
                    this,
                    getString(
                        R.string.weight_updated_success
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // =========================================================
    // WEIGHT INPUT DIALOG
    // =========================================================

    private fun showWeightInputDialog(
        title: String,
        initialWeight: Float?,
        onSave: (Float) -> Unit
    ) {

        val input =
            EditText(
                this
            )

        input.hint =
            getString(
                R.string.enter_weight_hint
            )

        input.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        input.setSingleLine(
            true
        )

        input.setPadding(
            dp(16),
            0,
            dp(16),
            0
        )

        if (
            initialWeight != null &&
            initialWeight > 0f
        ) {

            input.setText(
                formatWeightForInput(
                    initialWeight
                )
            )

            input.selectAll()
        }

        val container =
            LinearLayout(
                this
            )

        container.orientation =
            LinearLayout.VERTICAL

        container.setPadding(
            dp(24),
            dp(8),
            dp(24),
            dp(4)
        )

        container.addView(
            input,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(56)
            )
        )

        val dialog =
            AlertDialog.Builder(
                this
            )
                .setTitle(
                    title
                )
                .setMessage(
                    getString(
                        R.string.log_weight_dialog_description
                    )
                )
                .setView(
                    container
                )
                .setNegativeButton(
                    R.string.cancel,
                    null
                )
                .setPositiveButton(
                    R.string.save,
                    null
                )
                .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val weight =
                    validateWeightText(
                        input
                    )
                        ?: return@setOnClickListener

                onSave(
                    weight
                )

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun validateWeightText(
        input: EditText
    ): Float? {

        val text =
            input.text
                .toString()
                .trim()

        if (text.isEmpty()) {

            input.error =
                getString(
                    R.string.enter_weight
                )

            input.requestFocus()

            return null
        }

        val weight =
            text.toFloatOrNull()

        if (
            weight == null ||
            weight <= 0f ||
            weight > 500f
        ) {

            input.error =
                getString(
                    R.string.invalid_weight
                )

            input.requestFocus()

            return null
        }

        return weight
    }

    private fun addNewWeight(
        weight: Float
    ) {

        val history =
            loadWeightHistory()

        val timestamp =
            System.currentTimeMillis()

        history.add(
            WeightEntry(
                weight = weight,
                timestamp = timestamp
            )
        )

        while (
            history.size >
            MAX_WEIGHT_HISTORY
        ) {
            history.removeAt(
                0
            )
        }

        saveWeightHistory(
            history
        )

        syncCurrentWeightFromHistory(
            history
        )

        HistorySync.saveWeight(
            context = this,
            preferences = preferences,
            weightKg = weight,
            clientTimestamp = timestamp
        )
    }

    private fun refreshWeightSection() {
        loadCurrentWeight()
        renderWeightHistory()
    }

    // =========================================================
    // WEIGHT HISTORY
    // =========================================================

    private fun renderWeightHistory() {

        val history =
            loadWeightHistory()

        weightHistoryContainer.removeAllViews()

        if (history.isEmpty()) {

            weightHistoryEmptyText.visibility =
                View.VISIBLE

            return
        }

        weightHistoryEmptyText.visibility =
            View.GONE

        history.indices
            .reversed()
            .forEach { historyIndex ->

                val entry =
                    history[
                        historyIndex
                    ]

                val row =
                    createWeightHistoryRow(
                        history = history,
                        historyIndex = historyIndex,
                        entry = entry
                    )

                weightHistoryContainer.addView(
                    row
                )
            }
    }

    private fun createWeightHistoryRow(
        history: List<WeightEntry>,
        historyIndex: Int,
        entry: WeightEntry
    ): View {

        val outer =
            LinearLayout(
                this
            )

        outer.orientation =
            LinearLayout.VERTICAL

        outer.layoutParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        val row =
            LinearLayout(
                this
            )

        row.orientation =
            LinearLayout.HORIZONTAL

        row.gravity =
            Gravity.CENTER_VERTICAL

        row.setPadding(
            dp(12),
            dp(12),
            dp(4),
            dp(12)
        )

        outer.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val left =
            LinearLayout(
                this
            )

        left.orientation =
            LinearLayout.VERTICAL

        val leftParams =
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        leftParams.weight =
            1f

        row.addView(
            left,
            leftParams
        )

        val weightText =
            TextView(
                this
            )

        weightText.text =
            getString(
                R.string.weight_value_format,
                entry.weight
            )

        weightText.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.text_primary
            )
        )

        weightText.textSize =
            17f

        weightText.setTypeface(
            weightText.typeface,
            Typeface.BOLD
        )

        left.addView(
            weightText
        )

        val dateText =
            TextView(
                this
            )

        dateText.text =
            formatWeightHistoryDate(
                entry.timestamp
            )

        dateText.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.text_secondary
            )
        )

        dateText.textSize =
            11f

        val dateParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        dateParams.topMargin =
            dp(3)

        left.addView(
            dateText,
            dateParams
        )

        val changeText =
            TextView(
                this
            )

        changeText.gravity =
            Gravity.CENTER

        changeText.textSize =
            11f

        changeText.setTypeface(
            changeText.typeface,
            Typeface.BOLD
        )

        changeText.setPadding(
            dp(10),
            dp(5),
            dp(10),
            dp(5)
        )

        changeText.setBackgroundResource(
            R.drawable.action_chip_background
        )

        setWeightComparison(
            changeText = changeText,
            history = history,
            historyIndex = historyIndex
        )

        val changeParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        changeParams.topMargin =
            dp(7)

        left.addView(
            changeText,
            changeParams
        )

        val moreButton =
            TextView(
                this
            )

        moreButton.text =
            "⋮"

        moreButton.gravity =
            Gravity.CENTER

        moreButton.textSize =
            26f

        moreButton.setTextColor(
            ContextCompat.getColor(
                this,
                R.color.text_secondary_dark
            )
        )

        moreButton.contentDescription =
            getString(
                R.string.weight_history_options
            )

        moreButton.isClickable =
            true

        moreButton.isFocusable =
            true

        moreButton.setBackgroundResource(
            android.R.drawable.list_selector_background
        )

        row.addView(
            moreButton,
            LinearLayout.LayoutParams(
                dp(48),
                dp(48)
            )
        )

        moreButton.setOnClickListener {

            showWeightHistoryMenu(
                anchor = moreButton,
                historyIndex = historyIndex
            )
        }

        val divider =
            View(
                this
            )

        divider.setBackgroundColor(
            ContextCompat.getColor(
                this,
                R.color.divider
            )
        )

        val dividerParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
            )

        dividerParams.marginStart =
            dp(12)

        dividerParams.marginEnd =
            dp(12)

        outer.addView(
            divider,
            dividerParams
        )

        return outer
    }

    private fun setWeightComparison(
        changeText: TextView,
        history: List<WeightEntry>,
        historyIndex: Int
    ) {

        if (historyIndex == 0) {

            changeText.text =
                getString(
                    R.string.weight_first_record
                )

            changeText.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.primary_dark
                )
            )

            return
        }

        val current =
            history[
                historyIndex
            ].weight

        val previous =
            history[
                historyIndex - 1
            ].weight

        val difference =
            current -
                    previous

        when {

            difference > 0.01f -> {

                changeText.text =
                    getString(
                        R.string.weight_gained_format,
                        abs(
                            difference
                        )
                    )

                changeText.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.accent
                    )
                )
            }

            difference < -0.01f -> {

                changeText.text =
                    getString(
                        R.string.weight_lost_format,
                        abs(
                            difference
                        )
                    )

                changeText.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.water_color
                    )
                )
            }

            else -> {

                changeText.text =
                    getString(
                        R.string.weight_no_change
                    )

                changeText.setTextColor(
                    ContextCompat.getColor(
                        this,
                        R.color.text_secondary_dark
                    )
                )
            }
        }
    }

    private fun showWeightHistoryMenu(
        anchor: View,
        historyIndex: Int
    ) {

        val popup =
            PopupMenu(
                this,
                anchor
            )

        popup.menu.add(
            0,
            MENU_EDIT_WEIGHT,
            0,
            getString(
                R.string.edit_weight
            )
        )

        popup.menu.add(
            0,
            MENU_REMOVE_WEIGHT,
            1,
            getString(
                R.string.remove_weight
            )
        )

        popup.setOnMenuItemClickListener { item ->

            when (item.itemId) {

                MENU_EDIT_WEIGHT -> {

                    showEditWeightDialog(
                        historyIndex
                    )

                    true
                }

                MENU_REMOVE_WEIGHT -> {

                    showRemoveWeightConfirmation(
                        historyIndex
                    )

                    true
                }

                else ->
                    false
            }
        }

        popup.show()
    }

    private fun showRemoveWeightConfirmation(
        historyIndex: Int
    ) {

        AlertDialog.Builder(
            this
        )
            .setTitle(
                R.string.remove_weight
            )
            .setMessage(
                R.string.remove_weight_confirmation
            )
            .setPositiveButton(
                R.string.remove_weight
            ) { _, _ ->

                val history =
                    loadWeightHistory()

                if (
                    historyIndex in
                    history.indices
                ) {

                    val removedEntry =
                        history[
                            historyIndex
                        ]

                    history.removeAt(
                        historyIndex
                    )

                    saveWeightHistory(
                        history
                    )

                    syncCurrentWeightFromHistory(
                        history
                    )

                    refreshWeightSection()

                    HistorySync.deleteWeight(
                        context = this,
                        preferences = preferences,
                        clientTimestamp =
                            removedEntry.timestamp
                    )

                    Toast.makeText(
                        this,
                        getString(
                            R.string.weight_removed_success
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(
                R.string.cancel,
                null
            )
            .show()
    }

    private fun loadWeightHistory():
            MutableList<WeightEntry> {

        val result =
            mutableListOf<WeightEntry>()

        val json =
            preferences.getString(
                KEY_WEIGHT_HISTORY,
                "[]"
            )
                ?: "[]"

        try {

            val array =
                JSONArray(
                    json
                )

            for (
            index in
            0 until array.length()
            ) {

                val obj =
                    array.getJSONObject(
                        index
                    )

                val weight =
                    obj
                        .optDouble(
                            "weight",
                            -1.0
                        )
                        .toFloat()

                val timestamp =
                    obj.optLong(
                        "timestamp",
                        0L
                    )

                if (
                    weight > 0f &&
                    timestamp > 0L
                ) {

                    result.add(
                        WeightEntry(
                            weight = weight,
                            timestamp = timestamp
                        )
                    )
                }
            }

        } catch (_: Exception) {
            // Invalid old history = empty list.
        }

        return result
    }

    private fun saveWeightHistory(
        history: List<WeightEntry>
    ) {

        val array =
            JSONArray()

        history.forEach { entry ->

            val obj =
                JSONObject()

            obj.put(
                "weight",
                entry.weight.toDouble()
            )

            obj.put(
                "timestamp",
                entry.timestamp
            )

            array.put(
                obj
            )
        }

        preferences.edit {

            putString(
                KEY_WEIGHT_HISTORY,
                array.toString()
            )
        }
    }

    private fun syncCurrentWeightFromHistory(
        history: List<WeightEntry>
    ) {

        val latest =
            history.lastOrNull()

        if (latest == null) {

            preferences.edit {

                remove(
                    KEY_WEIGHT_VALUE
                )

                remove(
                    KEY_WEIGHT_DATE
                )

                remove(
                    KEY_WEIGHT_TIMESTAMP
                )

                remove(
                    LEGACY_WEIGHT_KEY
                )
            }

            return
        }

        preferences.edit {

            putFloat(
                KEY_WEIGHT_VALUE,
                latest.weight
            )

            putString(
                KEY_WEIGHT_DATE,
                formatWeightDate(
                    latest.timestamp
                )
            )

            putLong(
                KEY_WEIGHT_TIMESTAMP,
                latest.timestamp
            )

            putString(
                LEGACY_WEIGHT_KEY,
                formatWeightForInput(
                    latest.weight
                )
            )
        }
    }

    private fun migrateExistingWeightToHistory() {

        if (
            loadWeightHistory()
                .isNotEmpty()
        ) {
            return
        }

        val oldWeight =
            readExistingWeight()
                ?: return

        if (oldWeight <= 0f) {
            return
        }

        var timestamp =
            preferences.getLong(
                KEY_WEIGHT_TIMESTAMP,
                0L
            )

        if (timestamp <= 0L) {
            timestamp =
                System.currentTimeMillis()
        }

        val history =
            mutableListOf(
                WeightEntry(
                    weight = oldWeight,
                    timestamp = timestamp
                )
            )

        saveWeightHistory(
            history
        )

        syncCurrentWeightFromHistory(
            history
        )
    }

    private fun readExistingWeight():
            Float? {

        val raw =
            preferences.all[
                KEY_WEIGHT_VALUE
            ]

        val value =
            when (raw) {

                is Float ->
                    raw

                is Double ->
                    raw.toFloat()

                is Number ->
                    raw.toFloat()

                is String ->
                    raw.toFloatOrNull()

                else ->
                    null
            }

        if (
            value != null &&
            value > 0f
        ) {
            return value
        }

        return preferences
            .getString(
                LEGACY_WEIGHT_KEY,
                null
            )
            ?.toFloatOrNull()
    }

    // =========================================================
    // GOALS
    // =========================================================

    private fun showGoalDialog(
        editIndex: Int? = null
    ) {

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_goal,
                null
            )

        val titleInput =
            dialogView.findViewById<EditText>(
                R.id.goalTitleInput
            )

        val targetInput =
            dialogView.findViewById<EditText>(
                R.id.goalTargetInput
            )

        val cancelButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.cancelGoalButton
            )

        val saveButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.saveGoalButton
            )

        val goals =
            loadGoals()

        if (
            editIndex != null &&
            editIndex in
            goals.indices
        ) {

            val goal =
                goals[
                    editIndex
                ]

            titleInput.setText(
                goal.title
            )

            targetInput.setText(
                goal.target
            )
        }

        val dialog =
            AlertDialog.Builder(
                this
            )
                .setView(
                    dialogView
                )
                .create()

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        saveButton.setOnClickListener {

            val title =
                titleInput.text
                    .toString()
                    .trim()

            val target =
                targetInput.text
                    .toString()
                    .trim()

            if (title.isEmpty()) {

                titleInput.error =
                    getString(
                        R.string.enter_goal_title
                    )

                titleInput.requestFocus()

                return@setOnClickListener
            }

            if (target.isEmpty()) {

                targetInput.error =
                    getString(
                        R.string.enter_goal_target
                    )

                targetInput.requestFocus()

                return@setOnClickListener
            }

            if (
                editIndex != null &&
                editIndex in
                goals.indices
            ) {

                goals[
                    editIndex
                ] =
                    GoalItem(
                        title = title,
                        target = target
                    )

                Toast.makeText(
                    this,
                    getString(
                        R.string.goal_updated
                    ),
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                goals.add(
                    GoalItem(
                        title = title,
                        target = target
                    )
                )

                Toast.makeText(
                    this,
                    getString(
                        R.string.goal_added
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }

            saveGoals(
                goals
            )

            renderGoals()

            dialog.dismiss()
        }

        showCustomDialog(
            dialog
        )
    }

    private fun renderGoals() {

        val goals =
            loadGoals()

        goalsContainer.removeAllViews()

        if (goals.isEmpty()) {

            emptyGoalsText.visibility =
                View.VISIBLE

            return
        }

        emptyGoalsText.visibility =
            View.GONE

        goals.forEachIndexed {
                index,
                goal ->

            val view =
                LayoutInflater
                    .from(this)
                    .inflate(
                        R.layout.item_goal,
                        goalsContainer,
                        false
                    )

            val titleText =
                view.findViewById<TextView>(
                    R.id.goalTitleText
                )

            val targetText =
                view.findViewById<TextView>(
                    R.id.goalTargetText
                )

            val editButton =
                view.findViewById<TextView>(
                    R.id.editGoalButton
                )

            val removeButton =
                view.findViewById<TextView>(
                    R.id.removeGoalButton
                )

            titleText.text =
                goal.title

            targetText.text =
                getString(
                    R.string.goal_target_format,
                    goal.target
                )

            editButton.setOnClickListener {

                showGoalDialog(
                    index
                )
            }

            removeButton.setOnClickListener {

                showRemoveGoalConfirmation(
                    index
                )
            }

            goalsContainer.addView(
                view
            )
        }
    }

    private fun showRemoveGoalConfirmation(
        index: Int
    ) {

        AlertDialog.Builder(
            this
        )
            .setTitle(
                R.string.remove_goal
            )
            .setMessage(
                R.string.remove_goal_confirmation
            )
            .setPositiveButton(
                R.string.remove_goal
            ) { _, _ ->

                val goals =
                    loadGoals()

                if (
                    index in
                    goals.indices
                ) {

                    goals.removeAt(
                        index
                    )

                    saveGoals(
                        goals
                    )

                    renderGoals()

                    Toast.makeText(
                        this,
                        getString(
                            R.string.goal_removed
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(
                R.string.cancel,
                null
            )
            .show()
    }

    private fun loadGoals():
            MutableList<GoalItem> {

        val result =
            mutableListOf<GoalItem>()

        val json =
            preferences.getString(
                KEY_GOALS,
                "[]"
            )
                ?: "[]"

        try {

            val array =
                JSONArray(
                    json
                )

            for (
            index in
            0 until array.length()
            ) {

                val obj =
                    array.getJSONObject(
                        index
                    )

                val title =
                    obj
                        .optString(
                            "title"
                        )
                        .trim()

                val target =
                    obj
                        .optString(
                            "target"
                        )
                        .trim()

                if (title.isNotEmpty()) {

                    result.add(
                        GoalItem(
                            title = title,
                            target = target
                        )
                    )
                }
            }

        } catch (_: Exception) {
            // Ignore invalid goal JSON.
        }

        if (result.isEmpty()) {

            val oldName =
                preferences
                    .getString(
                        LEGACY_GOAL_NAME,
                        null
                    )
                    ?.trim()

            val oldTarget =
                preferences
                    .getString(
                        LEGACY_GOAL_TARGET,
                        null
                    )
                    ?.trim()

            if (!oldName.isNullOrBlank()) {

                result.add(
                    GoalItem(
                        title = oldName,
                        target =
                            oldTarget ?: ""
                    )
                )

                saveGoals(
                    result
                )
            }
        }

        return result
    }

    private fun saveGoals(
        goals: List<GoalItem>
    ) {

        val array =
            JSONArray()

        goals.forEach { goal ->

            val obj =
                JSONObject()

            obj.put(
                "title",
                goal.title
            )

            obj.put(
                "target",
                goal.target
            )

            array.put(
                obj
            )
        }

        preferences.edit {

            putString(
                KEY_GOALS,
                array.toString()
            )

            if (goals.isNotEmpty()) {

                putString(
                    LEGACY_GOAL_NAME,
                    goals.first().title
                )

                putString(
                    LEGACY_GOAL_TARGET,
                    goals.first().target
                )

            } else {

                remove(
                    LEGACY_GOAL_NAME
                )

                remove(
                    LEGACY_GOAL_TARGET
                )
            }
        }
    }

    // =========================================================
    // DIALOG / FORMAT HELPERS
    // =========================================================

    private fun showCustomDialog(
        dialog: AlertDialog
    ) {

        dialog.show()

        dialog.window
            ?.setBackgroundDrawableResource(
                android.R.color.transparent
            )

        val width =
            (
                    resources
                        .displayMetrics
                        .widthPixels *
                            0.90f
                    )
                .toInt()

        dialog.window
            ?.setLayout(
                width,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
    }

    private fun formatWeightForInput(
        weight: Float
    ): String {

        return if (
            weight % 1f == 0f
        ) {

            weight
                .toInt()
                .toString()

        } else {

            String.format(
                Locale.getDefault(),
                "%.1f",
                weight
            )
        }
    }

    private fun formatWeightDate(
        timestamp: Long
    ): String {

        return SimpleDateFormat(
            "d MMM yyyy",
            Locale.getDefault()
        ).format(
            Date(
                timestamp
            )
        )
    }

    private fun formatWeightHistoryDate(
        timestamp: Long
    ): String {

        return SimpleDateFormat(
            "d MMM yyyy, h:mm a",
            Locale.getDefault()
        ).format(
            Date(
                timestamp
            )
        )
    }

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources
                            .displayMetrics
                            .density
                )
            .toInt()
    }

    // =========================================================
    // BOTTOM NAVIGATION
    // =========================================================

    private fun setupBottomNavigation() {

        BottomNavManager.setup(
            activity = this,
            bottomNavigation = bottomNavigation,
            currentItemId = R.id.navProgress
        )
    }
}
