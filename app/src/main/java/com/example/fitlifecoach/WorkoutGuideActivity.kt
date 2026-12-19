package com.example.fitlifecoach

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate


class WorkoutGuideActivity :
    BaseActivity() {


    // =========================================================
    // VIEWS
    // =========================================================

    private lateinit var guideWorkoutTitle:
            TextView

    private lateinit var guideWorkoutMeta:
            TextView

    private lateinit var guideStepBadge:
            TextView

    private lateinit var stepProgressText:
            TextView

    private lateinit var stepProgressBar:
            ProgressBar

    private lateinit var guideStepImage:
            ImageView

    private lateinit var stepNumberText:
            TextView

    private lateinit var stepTitleText:
            TextView

    private lateinit var stepDurationText:
            TextView

    private lateinit var stepDescriptionText:
            TextView

    private lateinit var previousStepButton:
            MaterialButton

    private lateinit var nextStepButton:
            MaterialButton


    // =========================================================
    // PREFERENCES
    // =========================================================

    private val preferences by lazy {

        getSharedPreferences(
            ActivitiesActivity.PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =========================================================
    // WORKOUT STATE
    // =========================================================

    private lateinit var workoutPlan:
            WorkoutPlan


    private var currentStep =
        0


    private var completionSaved =
        false


    // =========================================================
    // ON CREATE
    // =========================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_workout_guide
        )


        bindViews()


        val workoutKey =
            intent.getStringExtra(
                EXTRA_WORKOUT
            )
                ?: WORKOUT_FULL_BODY


        workoutPlan =
            createWorkoutPlan(
                workoutKey
            )


        currentStep =
            savedInstanceState
                ?.getInt(
                    KEY_CURRENT_STEP,
                    0
                )
                ?: 0


        setupButtons()

        displayCurrentStep()
    }


    // =========================================================
    // BIND VIEWS
    // =========================================================

    private fun bindViews() {

        guideWorkoutTitle =
            findViewById(
                R.id.guideWorkoutTitle
            )


        guideWorkoutMeta =
            findViewById(
                R.id.guideWorkoutMeta
            )


        guideStepBadge =
            findViewById(
                R.id.guideStepBadge
            )


        stepProgressText =
            findViewById(
                R.id.stepProgressText
            )


        stepProgressBar =
            findViewById(
                R.id.stepProgressBar
            )


        guideStepImage =
            findViewById(
                R.id.guideStepImage
            )


        stepNumberText =
            findViewById(
                R.id.stepNumberText
            )


        stepTitleText =
            findViewById(
                R.id.stepTitleText
            )


        stepDurationText =
            findViewById(
                R.id.stepDurationText
            )


        stepDescriptionText =
            findViewById(
                R.id.stepDescriptionText
            )


        previousStepButton =
            findViewById(
                R.id.previousStepButton
            )


        nextStepButton =
            findViewById(
                R.id.nextStepButton
            )
    }


    // =========================================================
    // BUTTONS
    // =========================================================

    private fun setupButtons() {

        findViewById<MaterialButton>(
            R.id.guideBackButton
        )
            .setOnClickListener {

                finish()
            }


        previousStepButton
            .setOnClickListener {

                if (
                    currentStep > 0
                ) {

                    currentStep--

                    displayCurrentStep()
                }
            }


        nextStepButton
            .setOnClickListener {

                val finalStep =
                    workoutPlan.steps.lastIndex


                if (
                    currentStep <
                    finalStep
                ) {

                    currentStep++

                    displayCurrentStep()

                } else {

                    completeWorkout()
                }
            }
    }


    // =========================================================
    // DISPLAY CURRENT STEP
    // =========================================================

    private fun displayCurrentStep() {

        val step =
            workoutPlan.steps[
                currentStep
            ]


        val totalSteps =
            workoutPlan.steps.size


        val stepNumber =
            currentStep + 1


        // WORKOUT TITLE

        guideWorkoutTitle.text =
            workoutPlan.name


        // META

        guideWorkoutMeta.text =
            getString(
                R.string.workout_guide_meta,
                workoutPlan.minutes,
                workoutPlan.difficulty,
                workoutPlan.calories
            )


        // STEP BADGE

        guideStepBadge.text =
            getString(
                R.string.workout_guide_step_badge,
                stepNumber
            )


        // PROGRESS TEXT

        stepProgressText.text =
            getString(
                R.string.workout_guide_step_progress,
                stepNumber,
                totalSteps
            )


        // PROGRESS BAR

        stepProgressBar.progress =
            (
                    stepNumber.toFloat() /
                            totalSteps.toFloat() *
                            100f
                    )
                .toInt()


        // STEP NUMBER

        stepNumberText.text =
            getString(
                R.string.workout_guide_step_number,
                stepNumber
            )


        // EXERCISE

        stepTitleText.text =
            step.title


        stepDurationText.text =
            step.duration


        stepDescriptionText.text =
            step.description


        // IMAGE

        guideStepImage.setImageResource(
            step.imageRes
        )


        // PREVIOUS

        previousStepButton.isEnabled =
            currentStep > 0


        previousStepButton.alpha =
            if (
                currentStep > 0
            ) {

                1f

            } else {

                0.45f
            }


        // NEXT / COMPLETE

        val isLastStep =
            currentStep ==
                    workoutPlan.steps.lastIndex


        if (
            isLastStep
        ) {

            nextStepButton.text =
                getString(
                    R.string.complete_workout
                )


            nextStepButton
                .backgroundTintList =
                ColorStateList.valueOf(

                    ContextCompat.getColor(
                        this,
                        R.color.primary_dark
                    )
                )

        } else {

            nextStepButton.text =
                getString(
                    R.string.next_step
                )


            nextStepButton
                .backgroundTintList =
                ColorStateList.valueOf(

                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )
        }
    }


    // =========================================================
    // COMPLETE WORKOUT
    // =========================================================

    private fun completeWorkout() {

        if (
            completionSaved
        ) {

            return
        }


        completionSaved =
            true


        nextStepButton.isEnabled =
            false


        saveWorkoutLocally()

        saveWorkoutToDatabase()


        Toast.makeText(
            this,
            getString(
                R.string.workout_completed_message,
                workoutPlan.name
            ),
            Toast.LENGTH_SHORT
        ).show()


        finish()
    }


    // =========================================================
    // SAVE LOCALLY
    // =========================================================

    private fun saveWorkoutLocally() {

        resetDailyTotalsIfNeeded()


        val currentMinutes =
            preferences.getInt(
                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_MINUTES,
                0
            )


        val currentCalories =
            preferences.getInt(
                ActivitiesActivity
                    .PREF_TODAY_CALORIES_BURNED,
                0
            )


        preferences.edit {

            putInt(
                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_MINUTES,

                currentMinutes +
                        workoutPlan.minutes
            )


            putInt(
                ActivitiesActivity
                    .PREF_TODAY_CALORIES_BURNED,

                currentCalories +
                        workoutPlan.calories
            )


            putString(
                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_NAME,

                workoutPlan.name
            )


            putString(
                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_DIFFICULTY,

                workoutPlan.difficulty
            )


            putString(
                ActivitiesActivity
                    .PREF_TODAY_DATE,

                LocalDate
                    .now()
                    .toString()
            )
        }
    }


    // =========================================================
    // MYSQL
    // =========================================================

    private fun saveWorkoutToDatabase() {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

            Log.w(
                TAG,
                "Workout not synced because user_id is missing."
            )


            return
        }


        val request =
            WorkoutRequest(

                userId =
                    userId,

                workoutName =
                    workoutPlan.name,

                workoutType =
                    workoutPlan.type,

                durationMinutes =
                    workoutPlan.minutes,

                caloriesBurned =
                    workoutPlan.calories,

                difficulty =
                    workoutPlan.difficulty,

                distanceKm =
                    0.0
            )


        RetrofitClient
            .apiService
            .saveWorkout(
                request
            )
            .enqueue(

                object :
                    Callback<WorkoutResponse> {


                    override fun onResponse(
                        call:
                        Call<WorkoutResponse>,

                        response:
                        Response<WorkoutResponse>
                    ) {

                        val body =
                            response.body()


                        if (
                            response.isSuccessful &&
                            body?.success == true
                        ) {

                            Log.d(
                                TAG,
                                "Workout saved. Session ID = ${body.sessionId}"
                            )

                        } else {

                            Log.e(
                                TAG,
                                body?.message
                                    ?: "Workout save failed. HTTP ${response.code()}"
                            )
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<WorkoutResponse>,

                        t:
                        Throwable
                    ) {

                        Log.e(
                            TAG,
                            "Workout API connection failed",
                            t
                        )
                    }
                }
            )
    }


    // =========================================================
    // RESET TODAY DATA IF DATE CHANGED
    // =========================================================

    private fun resetDailyTotalsIfNeeded() {

        val today =
            LocalDate
                .now()
                .toString()


        val savedDate =
            preferences.getString(
                ActivitiesActivity
                    .PREF_TODAY_DATE,
                null
            )


        if (
            savedDate != today
        ) {

            preferences.edit {

                putString(
                    ActivitiesActivity
                        .PREF_TODAY_DATE,
                    today
                )


                putInt(
                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_MINUTES,
                    0
                )


                putInt(
                    ActivitiesActivity
                        .PREF_TODAY_CALORIES_BURNED,
                    0
                )


                remove(
                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_NAME
                )


                remove(
                    ActivitiesActivity
                        .PREF_TODAY_WORKOUT_DIFFICULTY
                )
            }
        }
    }


    // =========================================================
    // WORKOUT PLANS
    // =========================================================

    private fun createWorkoutPlan(
        key: String
    ): WorkoutPlan {

        return when (
            key
        ) {


            // =====================================================
            // CARDIO
            // =====================================================

            WORKOUT_CARDIO ->

                WorkoutPlan(

                    name =
                        getString(
                            R.string.guide_cardio_name
                        ),

                    type =
                        "Cardio",

                    minutes =
                        25,

                    calories =
                        180,

                    difficulty =
                        getString(
                            R.string.guide_intermediate
                        ),

                    steps =
                        listOf(

                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_warm_up
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.cardio_warmup_instruction
                                    ),

                                imageRes =
                                    R.drawable.warm_up
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_jumping_jacks
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_45_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.jumping_jacks_instruction
                                    ),

                                imageRes =
                                    R.drawable.jumping_jack
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_high_knees
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_40_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.high_knees_instruction
                                    ),

                                imageRes =
                                    R.drawable.high_knees
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_mountain_climbers
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_30_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.mountain_climbers_instruction
                                    ),

                                imageRes =
                                    R.drawable.mountain_climbers
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_burpees
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_8_reps
                                    ),

                                description =
                                    getString(
                                        R.string.burpees_instruction
                                    ),

                                imageRes =
                                    R.drawable.burpees
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_cool_down
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.cardio_cooldown_instruction
                                    ),

                                imageRes =
                                    R.drawable.cool_down
                            )
                        )
                )


            // =====================================================
            // CORE
            // =====================================================

            WORKOUT_CORE ->

                WorkoutPlan(

                    name =
                        getString(
                            R.string.guide_core_name
                        ),

                    type =
                        "Core",

                    minutes =
                        20,

                    calories =
                        100,

                    difficulty =
                        getString(
                            R.string.guide_beginner
                        ),

                    steps =
                        listOf(

                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_cat_cow
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_60_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.cat_cow_instruction
                                    ),

                                imageRes =
                                    R.drawable.cat_cow
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_dead_bug
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_10_reps
                                    ),

                                description =
                                    getString(
                                        R.string.dead_bug_instruction
                                    ),

                                imageRes =
                                    R.drawable.dead_bug
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_bird_dog
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_10_each_side
                                    ),

                                description =
                                    getString(
                                        R.string.bird_dog_instruction
                                    ),

                                imageRes =
                                    R.drawable.bird_dog
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_bicycle_crunch
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_12_each_side
                                    ),

                                description =
                                    getString(
                                        R.string.bicycle_crunch_instruction
                                    ),

                                imageRes =
                                    R.drawable.bicycle_crunch
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_forearm_plank
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_30_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.forearm_plank_instruction
                                    ),

                                imageRes =
                                    R.drawable.plank
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_mobility_cooldown
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.mobility_cooldown_instruction
                                    ),

                                imageRes =
                                    R.drawable.cool_down
                            )
                        )
                )


            // =====================================================
            // STRENGTH
            // =====================================================

            WORKOUT_STRENGTH ->

                WorkoutPlan(

                    name =
                        getString(
                            R.string.guide_strength_name
                        ),

                    type =
                        "Strength",

                    minutes =
                        35,

                    calories =
                        240,

                    difficulty =
                        getString(
                            R.string.guide_intermediate
                        ),

                    steps =
                        listOf(

                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_warm_up
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_4_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.strength_warmup_instruction
                                    ),

                                imageRes =
                                    R.drawable.warm_up
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_bodyweight_squats
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_4_sets_10_reps
                                    ),

                                description =
                                    getString(
                                        R.string.squat_instruction
                                    ),

                                imageRes =
                                    R.drawable.bodyweight_squats
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_pushups
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_4_sets_8_reps
                                    ),

                                description =
                                    getString(
                                        R.string.pushup_instruction
                                    ),

                                imageRes =
                                    R.drawable.push_up
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_glute_bridges
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_4_sets_12_reps
                                    ),

                                description =
                                    getString(
                                        R.string.glute_bridge_instruction
                                    ),

                                imageRes =
                                    R.drawable.glute_bridges
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_reverse_lunges
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_10_each_side
                                    ),

                                description =
                                    getString(
                                        R.string.reverse_lunge_instruction
                                    ),

                                imageRes =
                                    R.drawable.reverse_lunges
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_pike_pushups
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_8_reps
                                    ),

                                description =
                                    getString(
                                        R.string.pike_pushup_instruction
                                    ),

                                imageRes =
                                    R.drawable.pike_pushup
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_cool_down
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_4_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.strength_cooldown_instruction
                                    ),

                                imageRes =
                                    R.drawable.cool_down
                            )
                        )
                )


            // =====================================================
            // FULL BODY
            // =====================================================

            else ->

                WorkoutPlan(

                    name =
                        getString(
                            R.string.guide_full_body_name
                        ),

                    type =
                        "Full Body",

                    minutes =
                        30,

                    calories =
                        210,

                    difficulty =
                        getString(
                            R.string.guide_intermediate
                        ),

                    steps =
                        listOf(

                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_warm_up
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.full_body_warmup_instruction
                                    ),

                                imageRes =
                                    R.drawable.warm_up
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_squats
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_12_reps
                                    ),

                                description =
                                    getString(
                                        R.string.squat_instruction
                                    ),

                                imageRes =
                                    R.drawable.squats
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_pushups
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_10_reps
                                    ),

                                description =
                                    getString(
                                        R.string.pushup_instruction
                                    ),

                                imageRes =
                                    R.drawable.push_up
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_reverse_lunges
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_10_each_side
                                    ),

                                description =
                                    getString(
                                        R.string.reverse_lunge_instruction
                                    ),

                                imageRes =
                                    R.drawable.reverse_lunges
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_plank
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_sets_30_seconds
                                    ),

                                description =
                                    getString(
                                        R.string.plank_instruction
                                    ),

                                imageRes =
                                    R.drawable.high_plank
                            ),


                            ExerciseStep(

                                title =
                                    getString(
                                        R.string.exercise_cool_down
                                    ),

                                duration =
                                    getString(
                                        R.string.exercise_3_minutes
                                    ),

                                description =
                                    getString(
                                        R.string.full_body_cooldown_instruction
                                    ),

                                imageRes =
                                    R.drawable.cool_down
                            )
                        )
                )
        }
    }


    // =========================================================
    // SAVE STEP ON ROTATION
    // =========================================================

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        outState.putInt(
            KEY_CURRENT_STEP,
            currentStep
        )


        super.onSaveInstanceState(
            outState
        )
    }


    // =========================================================
    // DATA CLASSES
    // =========================================================

    data class ExerciseStep(

        val title:
        String,

        val duration:
        String,

        val description:
        String,

        val imageRes:
        Int
    )


    data class WorkoutPlan(

        val name:
        String,

        val type:
        String,

        val minutes:
        Int,

        val calories:
        Int,

        val difficulty:
        String,

        val steps:
        List<ExerciseStep>
    )


    // =========================================================
    // CONSTANTS
    // =========================================================

    companion object {

        private const val TAG =
            "WORKOUT_GUIDE"


        const val EXTRA_WORKOUT =
            "workout_type"


        const val WORKOUT_FULL_BODY =
            "full_body"


        const val WORKOUT_CARDIO =
            "cardio"


        const val WORKOUT_CORE =
            "core"


        const val WORKOUT_STRENGTH =
            "strength"


        private const val KEY_CURRENT_STEP =
            "current_step"
    }
}