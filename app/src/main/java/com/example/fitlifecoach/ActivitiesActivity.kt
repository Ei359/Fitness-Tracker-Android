package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.core.content.edit
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.time.LocalDate

class ActivitiesActivity : BaseActivity() {

    private lateinit var todayWorkoutMinutesText:
            TextView

    private lateinit var todayCaloriesText:
            TextView

    private lateinit var lastWorkoutText:
            TextView

    private lateinit var workoutRecyclerView:
            RecyclerView

    private lateinit var bottomNavigation:
            BottomNavigationView

    private lateinit var quickStartFab:
            FloatingActionButton

    private lateinit var weightliftingButton:
            MaterialButton


    // =====================================================
    // SHARED PREFERENCES
    // =====================================================

    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =====================================================
    // WORKOUT OPTIONS
    // =====================================================

    private val workoutOptions:
            List<WorkoutOption> by lazy {

        listOf(

            FullBodyWorkoutOption(),

            CardioWorkoutOption(),

            CoreWorkoutOption(),

            StrengthWorkoutOption(),

            OutdoorWorkoutOption()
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
            R.layout.activity_activities
        )


        bindViews()

        setupRecyclerView()

        setupActions()

        setupBottomNavigation()
    }


    // =====================================================
    // BIND VIEWS
    // =====================================================

    private fun bindViews() {

        todayWorkoutMinutesText =
            findViewById(
                R.id.todayWorkoutMinutesText
            )


        todayCaloriesText =
            findViewById(
                R.id.todayCaloriesText
            )


        lastWorkoutText =
            findViewById(
                R.id.lastWorkoutText
            )


        workoutRecyclerView =
            findViewById(
                R.id.workoutRecyclerView
            )


        bottomNavigation =
            findViewById(
                R.id.bottomNavigation
            )


        quickStartFab =
            findViewById(
                R.id.quickStartFab
            )


        weightliftingButton =
            findViewById(
                R.id.weightliftingButton
            )
    }


    // =====================================================
    // RECYCLER VIEW
    // =====================================================

    private fun setupRecyclerView() {

        workoutRecyclerView.layoutManager =
            LinearLayoutManager(
                this
            )


        workoutRecyclerView.adapter =
            WorkoutOptionAdapter(
                workoutOptions
            ) { workout ->

                handleWorkoutClick(
                    workout
                )
            }


        workoutRecyclerView.setHasFixedSize(
            true
        )
    }


    // =====================================================
    // ACTIONS
    // =====================================================

    private fun setupActions() {


        // -------------------------------------------------
        // HISTORY
        // -------------------------------------------------

        findViewById<MaterialButton>(
            R.id.activitiesHistoryButton
        )
            .setOnClickListener {

                startActivity(

                    Intent(
                        this,
                        HistoryActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // WEIGHTLIFTING
        // -------------------------------------------------

        weightliftingButton
            .setOnClickListener {

                startActivity(

                    Intent(
                        this,
                        WeightliftingActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // QUICK START FAB
        //
        quickStartFab
            .setOnClickListener {

                showQuickStartDialog()
            }
    }


    // =====================================================
    // QUICK START DIALOG
    // =====================================================

    private fun showQuickStartDialog() {

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_quick_start,
                null
            )


        val dialog =
            MaterialAlertDialogBuilder(
                this
            )
                .setView(
                    dialogView
                )
                .create()


        // =====================================================
        // FULL BODY
        // =====================================================

        dialogView
            .findViewById<MaterialButton>(
                R.id.quickFullBodyButton
            )
            .setOnClickListener {

                dialog.dismiss()


                openWorkoutGuide(
                    WorkoutGuideActivity.WORKOUT_FULL_BODY
                )
            }


        // =====================================================
        // CARDIO
        // =====================================================

        dialogView
            .findViewById<MaterialButton>(
                R.id.quickCardioButton
            )
            .setOnClickListener {

                dialog.dismiss()


                openWorkoutGuide(
                    WorkoutGuideActivity.WORKOUT_CARDIO
                )
            }


        // =====================================================
        // CORE
        // =====================================================

        dialogView
            .findViewById<MaterialButton>(
                R.id.quickCoreButton
            )
            .setOnClickListener {

                dialog.dismiss()


                openWorkoutGuide(
                    WorkoutGuideActivity.WORKOUT_CORE
                )
            }


        // =====================================================
        // STRENGTH
        // =====================================================

        dialogView
            .findViewById<MaterialButton>(
                R.id.quickStrengthButton
            )
            .setOnClickListener {

                dialog.dismiss()


                openWorkoutGuide(
                    WorkoutGuideActivity.WORKOUT_STRENGTH
                )
            }


        // =====================================================
        // CANCEL
        // =====================================================

        dialogView
            .findViewById<MaterialButton>(
                R.id.quickCancelButton
            )
            .setOnClickListener {

                dialog.dismiss()
            }


        dialog.show()
    }

    // =====================================================
    // WORKOUT CLICK
    //
    // Demonstrates polymorphism.
    // =====================================================

    private fun handleWorkoutClick(
        workout: WorkoutOption
    ) {

        when (
            val action =
                workout.action()
        ) {


            // ---------------------------------------------
            // GUIDED WORKOUT
            // ---------------------------------------------

            is WorkoutAction.Guide -> {

                openWorkoutGuide(
                    action.workoutType
                )
            }


            // ---------------------------------------------
            // OUTDOOR GPS
            // ---------------------------------------------

            WorkoutAction.Outdoor -> {

                startActivity(

                    Intent(
                        this,
                        OutdoorActivity::class.java
                    )
                )
            }
        }
    }


    // =====================================================
    // OPEN WORKOUT GUIDE
    // =====================================================

    private fun openWorkoutGuide(
        workoutType: String
    ) {

        val intent =
            Intent(
                this,
                WorkoutGuideActivity::class.java
            )


        intent.putExtra(
            WorkoutGuideActivity.EXTRA_WORKOUT,
            workoutType
        )


        startActivity(
            intent
        )
    }


    // =====================================================
    // ON RESUME
    // =====================================================

    override fun onResume() {

        super.onResume()


        resetDailyTotalsIfNeeded()

        loadTodaySummary()


        bottomNavigation.selectedItemId =
            R.id.navActivities
    }


    // =====================================================
    // LOAD TODAY SUMMARY
    // =====================================================

    private fun loadTodaySummary() {

        val minutes =
            preferences
                .getInt(
                    PREF_TODAY_WORKOUT_MINUTES,
                    0
                )
                .coerceAtLeast(
                    0
                )


        val calories =
            preferences
                .getInt(
                    PREF_TODAY_CALORIES_BURNED,
                    0
                )
                .coerceAtLeast(
                    0
                )


        val workoutName =
            preferences
                .getString(
                    PREF_TODAY_WORKOUT_NAME,
                    null
                )
                ?.trim()


        val difficulty =
            preferences
                .getString(
                    PREF_TODAY_WORKOUT_DIFFICULTY,
                    null
                )
                ?.trim()


        todayWorkoutMinutesText.text =
            "$minutes min"


        todayCaloriesText.text =
            "$calories kcal"


        lastWorkoutText.text =

            if (
                workoutName.isNullOrBlank()
            ) {

                "No workout completed yet"

            } else {

                buildString {

                    append(
                        "Latest: "
                    )


                    append(
                        workoutName
                    )


                    if (
                        !difficulty.isNullOrBlank()
                    ) {

                        append(
                            " • "
                        )


                        append(
                            difficulty
                        )
                    }
                }
            }
    }


    // =====================================================
    // DAILY RESET
    // =====================================================

    private fun resetDailyTotalsIfNeeded() {

        val today =
            LocalDate
                .now()
                .toString()


        val storedDate =
            preferences.getString(
                PREF_TODAY_DATE,
                null
            )


        /*
         * First launch.
         *
         * Save today's date but do not erase
         * existing workout information.
         */
        if (
            storedDate == null
        ) {

            preferences.edit {

                putString(
                    PREF_TODAY_DATE,
                    today
                )
            }


            return
        }


        // New day
        if (
            storedDate != today
        ) {

            preferences.edit {

                putString(
                    PREF_TODAY_DATE,
                    today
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


                remove(
                    PREF_TODAY_WORKOUT_DIFFICULTY
                )
            }
        }
    }


    // =====================================================
    // BOTTOM NAVIGATION
    // =====================================================

    private fun setupBottomNavigation() {

        bottomNavigation.selectedItemId =
            R.id.navActivities


        bottomNavigation
            .setOnItemSelectedListener { item ->


                when (
                    item.itemId
                ) {


                    // -------------------------------------
                    // HOME
                    // -------------------------------------

                    R.id.navHome -> {

                        startActivity(

                            Intent(
                                this,
                                HomeActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    // -------------------------------------
                    // ACTIVITIES
                    // -------------------------------------

                    R.id.navActivities -> {

                        true
                    }


                    // -------------------------------------
                    // PROGRESS
                    // -------------------------------------

                    R.id.navProgress -> {

                        startActivity(

                            Intent(
                                this,
                                ProgressActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    // -------------------------------------
                    // PROFILE
                    // -------------------------------------

                    R.id.navProfile -> {

                        startActivity(

                            Intent(
                                this,
                                ProfileActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    else -> {

                        false
                    }
                }
            }
    }


    // =====================================================
    // CONSTANTS
    // =====================================================

    companion object {

        const val PREFS_NAME =
            "FitLifePrefs"


        const val PREF_TODAY_WORKOUT_MINUTES =
            "today_workout_minutes"


        const val PREF_TODAY_CALORIES_BURNED =
            "today_calories_burned"


        const val PREF_TODAY_WORKOUT_NAME =
            "today_workout_name"


        const val PREF_TODAY_WORKOUT_DIFFICULTY =
            "today_workout_difficulty"


        const val PREF_TODAY_DATE =
            "today_workout_date"
    }
}
