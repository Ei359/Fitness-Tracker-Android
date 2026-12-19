package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.edit
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt


class HomeActivity :
    BaseActivity() {


    // =====================================================
    // VIEWS
    // =====================================================

    private lateinit var bottomNavigation:
            BottomNavigationView


    private lateinit var userGreeting:
            TextView

    private lateinit var userNameText:
            TextView

    private lateinit var todayDate:
            TextView

    private lateinit var notificationBadge:
            View


    private lateinit var caloriesValue:
            TextView

    private lateinit var caloriesProgress:
            ProgressBar

    private lateinit var caloriesGoalText:
            TextView

    private lateinit var caloriesSourceText:
            TextView


    private lateinit var workoutTime:
            TextView

    private lateinit var workoutStatusText:
            TextView

    private lateinit var workoutClearButton:
            AppCompatButton


    private lateinit var waterAmount:
            TextView

    private lateinit var waterStatusText:
            TextView

    private lateinit var waterMinusButton:
            AppCompatButton

    private lateinit var waterPlusButton:
            AppCompatButton


    private lateinit var todayWorkoutName:
            TextView

    private lateinit var todayWorkoutMeta:
            TextView


    private lateinit var homeMealStatus:
            TextView

    private lateinit var homeWeightStatus:
            TextView

    private lateinit var homeReminderStatus:
            TextView


    // =====================================================
    // VALUES
    // =====================================================

    private var waterCount =
        0

    private var workoutMinutes =
        0

    private var workoutCalories =
        0

    private var dailySteps =
        0


    // =====================================================
    // PREFERENCES
    // =====================================================

    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    companion object {

        private const val PREFS_NAME =
            "FitLifePrefs"


        const val PREF_TODAY_WORKOUT_MINUTES =
            "today_workout_minutes"


        const val PREF_TODAY_CALORIES_BURNED =
            "today_calories_burned"


        const val PREF_TODAY_WORKOUT_NAME =
            "today_workout_name"


        private const val PREF_DAILY_STEPS =
            "daily_steps"


        private const val PREF_WATER_COUNT =
            "water_count"


        private const val PREF_HOME_STATS_DATE =
            "home_stats_date"


        /*
         * This makes the calorie target ready to become
         * user-configurable later.
         *
         * If no custom value exists, 500 kcal is used.
         */
        private const val PREF_ACTIVE_CALORIE_GOAL =
            "active_calorie_goal"


        private const val WATER_GOAL =
            8


        private const val DEFAULT_ACTIVE_CALORIE_GOAL =
            500


        /*
         * Approximate active calories from steps.
         *
         * This is deliberately treated as an estimate.
         */
        private const val CALORIES_PER_STEP =
            0.04f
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
            R.layout.activity_home
        )


        bindViews()


        ensureDailyStatsForToday()


        updateHeader()

        updateTodayStats()

        updateQuickActionStatuses()

        updateNotificationBadge()

        /*
         * Refresh profile information from MySQL.
         * This makes the Home name match Edit Profile immediately
         * and also after logout -> login.
         */
        syncProfileFromDatabase()

        /*
         * Same source used by Progress Weekly Goal:
         * steps + ALL logged workouts / outdoor activities.
         */
        loadTodayActivityFromServer()


        setupActions()

        setupBottomNavigation()
    }


    // =====================================================
    // ON RESUME
    // =====================================================

    override fun onResume() {

        super.onResume()


        ensureDailyStatsForToday()


        updateHeader()

        updateTodayStats()

        updateQuickActionStatuses()

        updateNotificationBadge()

        /*
         * Always refresh the current user's name/profile from MySQL.
         */
        syncProfileFromDatabase()

        /*
         * Refresh from MySQL every time Home becomes visible,
         * so Calories Burned includes every activity completed today.
         */
        loadTodayActivityFromServer()


        BottomNavManager
            .selectCurrentTab(
                bottomNavigation,
                R.id.navHome
            )
    }


    // =====================================================
    // BIND
    // =====================================================

    private fun bindViews() {

        userGreeting =
            findViewById(
                R.id.userGreeting
            )


        userNameText =
            findViewById(
                R.id.userNameText
            )


        todayDate =
            findViewById(
                R.id.todayDate
            )


        notificationBadge =
            findViewById(
                R.id.notificationBadge
            )


        caloriesValue =
            findViewById(
                R.id.caloriesValue
            )


        caloriesProgress =
            findViewById(
                R.id.caloriesProgress
            )


        caloriesGoalText =
            findViewById(
                R.id.caloriesGoalText
            )


        caloriesSourceText =
            findViewById(
                R.id.caloriesSourceText
            )


        workoutTime =
            findViewById(
                R.id.workoutTime
            )


        workoutStatusText =
            findViewById(
                R.id.workoutStatusText
            )


        workoutClearButton =
            findViewById(
                R.id.workoutClearButton
            )


        waterAmount =
            findViewById(
                R.id.waterAmount
            )


        waterStatusText =
            findViewById(
                R.id.waterStatusText
            )


        waterMinusButton =
            findViewById(
                R.id.waterMinusButton
            )


        waterPlusButton =
            findViewById(
                R.id.waterPlusButton
            )


        todayWorkoutName =
            findViewById(
                R.id.todayWorkoutName
            )


        todayWorkoutMeta =
            findViewById(
                R.id.todayWorkoutMeta
            )


        homeMealStatus =
            findViewById(
                R.id.homeMealStatus
            )


        homeWeightStatus =
            findViewById(
                R.id.homeWeightStatus
            )


        homeReminderStatus =
            findViewById(
                R.id.homeReminderStatus
            )


        bottomNavigation =
            findViewById(
                R.id.bottomNavigation
            )
    }


    // =====================================================
    // ACTIONS
    // =====================================================

    private fun setupActions() {

        findViewById<ImageButton>(
            R.id.notificationIcon
        ).setOnClickListener {

            openScreen(
                NotificationActivity::class.java
            )
        }


        findViewById<LinearLayout>(
            R.id.caloriesCard
        ).setOnClickListener {

            openScreen(
                ProgressActivity::class.java
            )
        }


        findViewById<LinearLayout>(
            R.id.workoutCard
        ).setOnClickListener {

            openScreen(
                ActivitiesActivity::class.java
            )
        }


        workoutClearButton
            .setOnClickListener {

                removeTodayWorkout()
            }


        waterMinusButton
            .setOnClickListener {

                removeWater()
            }


        waterPlusButton
            .setOnClickListener {

                addWater()
            }


        findViewById<LinearLayout>(
            R.id.todayWorkoutCard
        ).setOnClickListener {

            openScreen(
                ActivitiesActivity::class.java
            )
        }


        findViewById<ImageButton>(
            R.id.startWorkoutButton
        ).setOnClickListener {

            openScreen(
                ActivitiesActivity::class.java
            )
        }


        findViewById<LinearLayout>(
            R.id.logMealCard
        ).setOnClickListener {

            openScreen(
                LogMealActivity::class.java
            )
        }


        findViewById<LinearLayout>(
            R.id.logWeightCard
        ).setOnClickListener {

            openScreen(
                ProgressActivity::class.java
            )
        }


        findViewById<LinearLayout>(
            R.id.reminderCard
        ).setOnClickListener {

            openScreen(
                ReminderActivity::class.java
            )
        }
    }


    // =====================================================
    // DAILY RESET
    // =====================================================

    private fun ensureDailyStatsForToday() {

        val today =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )
                .format(
                    Date()
                )


        val savedDate =
            preferences.getString(
                PREF_HOME_STATS_DATE,
                null
            )


        /*
         * First run:
         * remember the date without deleting existing values.
         */
        if (
            savedDate == null
        ) {

            preferences.edit {

                putString(
                    PREF_HOME_STATS_DATE,
                    today
                )
            }


            return
        }


        /*
         * New day:
         * daily activity resets.
         *
         * Meal history itself is NOT deleted.
         */
        if (
            savedDate != today
        ) {

            preferences.edit {

                putString(
                    PREF_HOME_STATS_DATE,
                    today
                )


                putInt(
                    PREF_WATER_COUNT,
                    0
                )


                putInt(
                    PREF_DAILY_STEPS,
                    0
                )


                putInt(
                    PREF_TODAY_WORKOUT_MINUTES,
                    0
                )


                putInt(
                    PREF_TODAY_CALORIES_BURNED,
                    0
                )


                remove(
                    PREF_TODAY_WORKOUT_NAME
                )
            }
        }
    }


    // =====================================================
    // LOAD TODAY'S ALL ACTIVITY FROM MYSQL
    // =====================================================

    /**
     * Keeps the Home "Calories Burned" card consistent with
     * Progress -> Weekly Goal.
     *
     * Today's active calories =
     *
     *     estimated calories from steps
     *     +
     *     calories_burned from ALL today's saved workouts/activities
     *
     * get_history.php returns the same workout + step history that
     * the Progress page uses.
     */
    private fun loadTodayActivityFromServer() {


        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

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

                            /*
                             * Keep the local values already displayed.
                             * Do not erase calories when the server
                             * returns an error.
                             */
                            return
                        }


                        val today =
                            todayDateKey()


                        // =============================================
                        // TODAY'S STEPS FROM MYSQL
                        // =============================================

                        val serverTodaySteps =
                            body.steps
                                .filter {

                                    it.stepDate ==
                                            today
                                }
                                .maxOfOrNull {

                                    it.steps
                                        .coerceAtLeast(
                                            0
                                        )
                                }
                                ?: 0


                        val localTodaySteps =
                            preferences
                                .getInt(
                                    PREF_DAILY_STEPS,
                                    0
                                )
                                .coerceAtLeast(
                                    0
                                )


                        /*
                         * Keep the larger value so a delayed server
                         * response cannot move today's live phone
                         * step counter backwards.
                         */
                        val mergedTodaySteps =
                            maxOf(
                                localTodaySteps,
                                serverTodaySteps
                            )


                        // =============================================
                        // ALL TODAY'S WORKOUT / ACTIVITY CALORIES
                        // =============================================

                        val serverTodayWorkoutCalories =
                            body.workouts
                                .filter { workout ->

                                    workout
                                        .completedAt
                                        .trim()
                                        .take(
                                            10
                                        ) ==
                                            today
                                }
                                .sumOf { workout ->

                                    workout
                                        .caloriesBurned
                                        .coerceAtLeast(
                                            0
                                        )
                                }


                        val localTodayWorkoutCalories =
                            preferences
                                .getInt(
                                    PREF_TODAY_CALORIES_BURNED,
                                    0
                                )
                                .coerceAtLeast(
                                    0
                                )


                        /*
                         * Local can be newer than MySQL for a few
                         * moments immediately after finishing a workout.
                         *
                         * Therefore use max() for today.
                         */
                        val mergedTodayWorkoutCalories =
                            maxOf(
                                localTodayWorkoutCalories,
                                serverTodayWorkoutCalories
                            )


                        // =============================================
                        // SAVE MERGED VALUES
                        // =============================================

                        preferences.edit {


                            putInt(
                                PREF_DAILY_STEPS,
                                mergedTodaySteps
                            )


                            putInt(
                                PREF_TODAY_CALORIES_BURNED,
                                mergedTodayWorkoutCalories
                            )
                        }


                        /*
                         * Redraw Home with the same calculation used
                         * by Progress Weekly Goal.
                         */
                        updateTodayStats()
                    }


                    override fun onFailure(
                        call: Call<HistoryResponse>,
                        t: Throwable
                    ) {

                        /*
                         * Offline:
                         * keep the current local values.
                         *
                         * No reset and no fake zero.
                         */
                    }
                }
            )
    }


    // =====================================================
    // TODAY DATE KEY
    // =====================================================

    private fun todayDateKey():
            String {


        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )
            .format(
                Date()
            )
    }


    // =====================================================
    // TODAY'S STATS
    // =====================================================

    private fun updateTodayStats() {


        // =================================================
        // STEP CALORIES
        // =================================================

        dailySteps =
            preferences
                .getInt(
                    PREF_DAILY_STEPS,
                    0
                )
                .coerceAtLeast(
                    0
                )


        val stepCalories =
            (
                    dailySteps *
                            CALORIES_PER_STEP
                    )
                .roundToInt()


        // =================================================
        // WORKOUT CALORIES
        // =================================================

        workoutMinutes =
            preferences
                .getInt(
                    PREF_TODAY_WORKOUT_MINUTES,
                    0
                )
                .coerceAtLeast(
                    0
                )


        val savedWorkoutCalories =
            preferences
                .getInt(
                    PREF_TODAY_CALORIES_BURNED,
                    0
                )
                .coerceAtLeast(
                    0
                )


        /*
         * IMPORTANT:
         *
         * This value is the merged calorie total for ALL activities
         * completed today. loadTodayActivityFromServer() refreshes
         * PREF_TODAY_CALORIES_BURNED using MySQL workout history.
         *
         * This intentionally matches Progress Weekly Goal instead of
         * estimating workout calories from minutes here.
         */
        workoutCalories =
            savedWorkoutCalories


        // =================================================
        // ACTIVE CALORIES
        // =================================================

        val activeCalories =
            stepCalories +
                    workoutCalories


        val activeCalorieGoal =
            preferences
                .getInt(
                    PREF_ACTIVE_CALORIE_GOAL,
                    DEFAULT_ACTIVE_CALORIE_GOAL
                )
                .coerceAtLeast(
                    100
                )


        val percentage =
            (
                    activeCalories
                        .toFloat() /
                            activeCalorieGoal
                                .toFloat() *
                            100f
                    )
                .roundToInt()
                .coerceIn(
                    0,
                    100
                )


        val remaining =
            (
                    activeCalorieGoal -
                            activeCalories
                    )
                .coerceAtLeast(
                    0
                )


        val aboveGoal =
            (
                    activeCalories -
                            activeCalorieGoal
                    )
                .coerceAtLeast(
                    0
                )


        /*
         * REAL-APP STYLE:
         *
         * Big number = today's active calories.
         *
         * Goal information goes underneath.
         */
        caloriesValue.text =
            String.format(
                Locale.getDefault(),
                "%,d kcal",
                activeCalories
            )


        caloriesProgress.progress =
            percentage


        /*
         * This gives the user useful feedback rather than
         * showing only "64% completed".
         */
        caloriesGoalText.text =
            when {

                activeCalories == 0 ->

                    "0% of $activeCalorieGoal kcal active goal • Start with some movement today"


                activeCalories <
                        activeCalorieGoal &&
                        percentage < 75 ->

                    "$percentage% of $activeCalorieGoal kcal active goal • $remaining kcal remaining"


                activeCalories <
                        activeCalorieGoal ->

                    "Almost there • $remaining kcal remaining to your $activeCalorieGoal kcal goal"


                aboveGoal == 0 ->

                    "Active calorie goal reached"


                else ->

                    "Goal reached • $aboveGoal kcal above your active goal"
            }


        /*
         * Tell the user where the estimate came from.
         *
         * This is much clearer than one unexplained number.
         */
        caloriesSourceText.text =
            String.format(
                Locale.getDefault(),
                "Steps: %,d ≈ %,d kcal  •  All activities: %,d kcal",
                dailySteps,
                stepCalories,
                workoutCalories
            )


        // =================================================
        // WORKOUT MINI CARD
        // =================================================

        workoutTime.text =
            getString(
                R.string.home_workout_minutes_format,
                workoutMinutes
            )


        if (
            workoutMinutes > 0 ||
            workoutCalories > 0
        ) {

            workoutStatusText.text =
                getString(
                    R.string.home_workout_open
                )


            workoutClearButton.isEnabled =
                true


            workoutClearButton.alpha =
                1f

        } else {

            workoutStatusText.text =
                getString(
                    R.string.home_no_workout_yet
                )


            workoutClearButton.isEnabled =
                false


            workoutClearButton.alpha =
                0.35f
        }


        // =================================================
        // WATER
        // =================================================

        waterCount =
            preferences
                .getInt(
                    PREF_WATER_COUNT,
                    0
                )
                .coerceIn(
                    0,
                    WATER_GOAL
                )


        waterAmount.text =
            getString(
                R.string.home_water_value_format,
                waterCount,
                WATER_GOAL
            )


        waterStatusText.text =
            getString(
                R.string.home_water_hint
            )


        waterMinusButton.isEnabled =
            waterCount > 0


        waterMinusButton.alpha =
            if (
                waterCount > 0
            ) {
                1f
            } else {
                0.35f
            }


        waterPlusButton.isEnabled =
            waterCount <
                    WATER_GOAL


        waterPlusButton.alpha =
            if (
                waterCount <
                WATER_GOAL
            ) {
                1f
            } else {
                0.35f
            }


        // =================================================
        // TODAY'S WORKOUT
        // =================================================

        val hasWorkout =
            workoutMinutes > 0 ||
                    workoutCalories > 0


        todayWorkoutName.text =
            if (
                hasWorkout
            ) {

                preferences
                    .getString(
                        PREF_TODAY_WORKOUT_NAME,
                        null
                    )
                    ?.trim()
                    ?.takeIf {
                        it.isNotEmpty()
                    }
                    ?: getString(
                        R.string.full_body_training
                    )

            } else {

                getString(
                    R.string.home_no_workout_yet
                )
            }


        todayWorkoutMeta.text =
            getString(
                R.string.home_today_workout_meta_format,
                workoutMinutes,
                workoutCalories
            )
    }


    // =====================================================
    // WATER +
    // =====================================================

    private fun addWater() {

        if (
            waterCount >=
            WATER_GOAL
        ) {

            Toast.makeText(
                this,
                R.string.water_goal_completed,
                Toast.LENGTH_SHORT
            ).show()


            return
        }


        waterCount++


        preferences.edit {

            putInt(
                PREF_WATER_COUNT,
                waterCount
            )
        }


        updateTodayStats()


        val message =
            if (
                waterCount ==
                WATER_GOAL
            ) {

                R.string.water_goal_completed

            } else {

                R.string.water_added
            }


        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }


    // =====================================================
    // WATER -
    // =====================================================

    private fun removeWater() {

        if (
            waterCount <= 0
        ) {

            return
        }


        waterCount--


        preferences.edit {

            putInt(
                PREF_WATER_COUNT,
                waterCount
            )
        }


        updateTodayStats()


        Toast.makeText(
            this,
            R.string.home_water_removed,
            Toast.LENGTH_SHORT
        ).show()
    }


    // =====================================================
    // REMOVE TODAY WORKOUT
    // =====================================================

    private fun removeTodayWorkout() {

        if (
            workoutMinutes <= 0 &&
            workoutCalories <= 0
        ) {

            return
        }


        AlertDialog
            .Builder(
                this
            )
            .setTitle(
                R.string.home_remove_workout
            )
            .setMessage(
                R.string.home_remove_workout_message
            )
            .setPositiveButton(
                R.string.remove
            ) { _, _ ->


                preferences.edit {

                    putInt(
                        PREF_TODAY_WORKOUT_MINUTES,
                        0
                    )


                    putInt(
                        PREF_TODAY_CALORIES_BURNED,
                        0
                    )


                    remove(
                        PREF_TODAY_WORKOUT_NAME
                    )
                }


                updateTodayStats()


                Toast.makeText(
                    this,
                    R.string.home_workout_removed,
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton(
                R.string.cancel,
                null
            )
            .show()
    }


    // =====================================================
    // SYNC PROFILE FROM MYSQL
    // =====================================================

    private fun syncProfileFromDatabase() {


        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

            return
        }


        RetrofitClient
            .apiService
            .getProfile(
                userId
            )
            .enqueue(

                object :
                    Callback<GetProfileResponse> {


                    override fun onResponse(
                        call: Call<GetProfileResponse>,
                        response: Response<GetProfileResponse>
                    ) {


                        val result =
                            response.body()


                        if (
                            !response.isSuccessful ||
                            result?.success != true ||
                            result.user == null
                        ) {

                            // Keep the last cached name if offline/server error.
                            return
                        }


                        val user =
                            result.user


                        preferences.edit {


                            if (
                                user.fullName.isNotBlank()
                            ) {

                                putString(
                                    "user_name",
                                    user.fullName.trim()
                                )
                            }


                            if (
                                user.email.isNotBlank()
                            ) {

                                putString(
                                    "user_email",
                                    user.email.trim()
                                )
                            }


                            if (
                                user.heightCm != null
                            ) {

                                putString(
                                    "user_height",
                                    user.heightCm.toString()
                                )

                            } else {

                                remove(
                                    "user_height"
                                )
                            }


                            if (
                                user.weightKg != null &&
                                user.weightKg > 0f
                            ) {

                                val formattedWeight =

                                    if (
                                        user.weightKg % 1f == 0f
                                    ) {

                                        user.weightKg
                                            .toInt()
                                            .toString()

                                    } else {

                                        user.weightKg.toString()
                                    }


                                putString(
                                    "user_weight",
                                    formattedWeight
                                )


                                putFloat(
                                    "weight_value",
                                    user.weightKg
                                )

                            } else {

                                remove(
                                    "user_weight"
                                )


                                remove(
                                    "weight_value"
                                )
                            }


                            if (
                                !user.fitnessGoal.isNullOrBlank()
                            ) {

                                putString(
                                    "fitness_goal",
                                    user.fitnessGoal.trim()
                                )

                            } else {

                                remove(
                                    "fitness_goal"
                                )
                            }
                        }


                        /*
                         * Update the visible Home name immediately.
                         */
                        updateHeader()

                        updateWeightStatus()
                    }


                    override fun onFailure(
                        call: Call<GetProfileResponse>,
                        t: Throwable
                    ) {

                        /*
                         * Offline:
                         * updateHeader() already showed the last
                         * successfully saved local name.
                         */
                    }
                }
            )
    }


    // =====================================================
    // HEADER
    // =====================================================

    private fun updateHeader() {

        val userName =
            preferences
                .getString(
                    "user_name",
                    "User"
                )
                ?.trim()
                ?.takeIf {
                    it.isNotEmpty()
                }
                ?: "User"


        userNameText.text =
            userName


        val hour =
            Calendar
                .getInstance()
                .get(
                    Calendar.HOUR_OF_DAY
                )


        userGreeting.text =
            when {

                hour < 12 ->

                    getString(
                        R.string.good_morning
                    )


                hour < 18 ->

                    getString(
                        R.string.good_afternoon
                    )


                else ->

                    getString(
                        R.string.good_evening
                    )
            }


        todayDate.text =
            SimpleDateFormat(
                "EEEE, d MMMM",
                Locale.getDefault()
            )
                .format(
                    Date()
                )
    }


    // =====================================================
    // QUICK ACTION STATUS
    // =====================================================

    private fun updateQuickActionStatuses() {

        updateMealStatus()

        updateWeightStatus()

        updateReminderStatus()
    }


    // =====================================================
    // MEAL STATUS
    // =====================================================

    private fun updateMealStatus() {

        /*
         * The Home page no longer shows only:
         *
         * Chicken Salad • 350 kcal
         *
         * It shows today's complete intake summary:
         *
         * 3 meals • 1,420 kcal today
         */
        val summary =
            MealStorage
                .getTodaySummary(
                    this
                )


        homeMealStatus.text =
            if (
                summary.count > 0
            ) {

                String.format(
                    Locale.getDefault(),
                    "%d meal%s • %,d kcal today",
                    summary.count,
                    if (
                        summary.count == 1
                    ) {
                        ""
                    } else {
                        "s"
                    },
                    summary.calories
                )

            } else {

                "Track meals and daily calorie intake"
            }
    }


    // =====================================================
    // WEIGHT STATUS
    // =====================================================

    private fun updateWeightStatus() {

        val savedWeight =
            preferences
                .getString(
                    "user_weight",
                    null
                )
                ?.trim()


        homeWeightStatus.text =
            if (
                !savedWeight.isNullOrBlank()
            ) {

                getString(
                    R.string.weight_value,
                    savedWeight
                )

            } else {

                getString(
                    R.string.weight_subtitle
                )
            }
    }


    // =====================================================
    // REMINDER STATUS
    // =====================================================

    private fun updateReminderStatus() {

        val enabled =
            preferences.getBoolean(
                "reminder_enabled",
                false
            )


        val reminderTime =
            preferences
                .getString(
                    "reminder_time",
                    null
                )
                ?.trim()


        homeReminderStatus.text =
            if (
                enabled &&
                !reminderTime.isNullOrBlank()
            ) {

                getString(
                    R.string.home_reminder_status,
                    reminderTime
                )

            } else {

                getString(
                    R.string.reminder_subtitle
                )
            }
    }


    // =====================================================
    // NOTIFICATION BADGE
    // =====================================================

    private fun updateNotificationBadge() {

        notificationBadge.visibility =
            if (
                preferences.getBoolean(
                    "notification_unread",
                    false
                )
            ) {

                View.VISIBLE

            } else {

                View.GONE
            }
    }


    // =====================================================
    // BOTTOM NAV
    // =====================================================

    private fun setupBottomNavigation() {

        bottomNavigation
            .itemBackgroundResource =
            android.R.color.transparent


        BottomNavManager.setup(
            this,
            bottomNavigation,
            R.id.navHome
        )
    }


    // =====================================================
    // OPEN SCREEN
    // =====================================================

    private fun openScreen(
        targetActivity:
        Class<out AppCompatActivity>
    ) {

        val intent =
            Intent(
                this,
                targetActivity
            )
                .apply {

                    addFlags(
                        Intent.FLAG_ACTIVITY_NO_ANIMATION
                    )
                }


        startActivity(
            intent
        )
    }
}