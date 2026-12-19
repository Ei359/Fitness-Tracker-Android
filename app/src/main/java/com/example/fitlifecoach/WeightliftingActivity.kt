package com.example.fitlifecoach

import android.os.Bundle
import android.widget.Toast
import androidx.core.content.edit
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate

class WeightliftingActivity : BaseActivity() {

    private lateinit var exerciseEditText:
            TextInputEditText

    private lateinit var weightEditText:
            TextInputEditText

    private lateinit var setsEditText:
            TextInputEditText

    private lateinit var repsEditText:
            TextInputEditText

    private lateinit var durationEditText:
            TextInputEditText

    private lateinit var saveButton:
            MaterialButton


    private val preferences by lazy {

        getSharedPreferences(
            ActivitiesActivity.PREFS_NAME,
            MODE_PRIVATE
        )
    }


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_weightlifting
        )


        bindViews()

        setupActions()
    }


    // =====================================================
    // BIND VIEWS
    // =====================================================

    private fun bindViews() {

        exerciseEditText =
            findViewById(
                R.id.weightliftingExerciseEditText
            )


        weightEditText =
            findViewById(
                R.id.weightliftingWeightEditText
            )


        setsEditText =
            findViewById(
                R.id.weightliftingSetsEditText
            )


        repsEditText =
            findViewById(
                R.id.weightliftingRepsEditText
            )


        durationEditText =
            findViewById(
                R.id.weightliftingDurationEditText
            )


        saveButton =
            findViewById(
                R.id.saveWeightliftingButton
            )
    }


    // =====================================================
    // ACTIONS
    // =====================================================

    private fun setupActions() {

        findViewById<MaterialButton>(
            R.id.weightliftingBackButton
        )
            .setOnClickListener {

                finish()
            }


        saveButton
            .setOnClickListener {

                validateAndSave()
            }
    }


    // =====================================================
    // VALIDATION
    // =====================================================

    private fun validateAndSave() {

        val exercise =
            exerciseEditText
                .text
                ?.toString()
                ?.trim()
                .orEmpty()


        val weightKg =
            weightEditText
                .text
                ?.toString()
                ?.trim()
                ?.toDoubleOrNull()


        val sets =
            setsEditText
                .text
                ?.toString()
                ?.trim()
                ?.toIntOrNull()


        val reps =
            repsEditText
                .text
                ?.toString()
                ?.trim()
                ?.toIntOrNull()


        val durationMinutes =
            durationEditText
                .text
                ?.toString()
                ?.trim()
                ?.toIntOrNull()


        if (
            exercise.isBlank()
        ) {

            exerciseEditText.error =
                "Enter exercise name"

            exerciseEditText.requestFocus()

            return
        }


        if (
            weightKg == null ||
            weightKg <= 0.0
        ) {

            weightEditText.error =
                "Enter a valid weight"

            weightEditText.requestFocus()

            return
        }


        if (
            sets == null ||
            sets <= 0
        ) {

            setsEditText.error =
                "Enter valid sets"

            setsEditText.requestFocus()

            return
        }


        if (
            reps == null ||
            reps <= 0
        ) {

            repsEditText.error =
                "Enter valid reps"

            repsEditText.requestFocus()

            return
        }


        if (
            durationMinutes == null ||
            durationMinutes <= 0
        ) {

            durationEditText.error =
                "Enter valid duration"

            durationEditText.requestFocus()

            return
        }


        saveWeightliftingToDatabase(
            exercise = exercise,
            weightKg = weightKg,
            sets = sets,
            reps = reps,
            durationMinutes = durationMinutes
        )
    }


    // =====================================================
    // SAVE TO MYSQL
    // =====================================================

    private fun saveWeightliftingToDatabase(
        exercise: String,
        weightKg: Double,
        sets: Int,
        reps: Int,
        durationMinutes: Int
    ) {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

            Toast.makeText(
                this,
                "Please log in again.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val caloriesBurned =
            durationMinutes * 6

        val details =
            "$exercise • " +
                    "${formatWeight(weightKg)} kg • " +
                    "$sets sets • " +
                    "$reps reps"

        val request =
            WorkoutRequest(

                userId =
                    userId,

                workoutName =
                    "Weightlifting",

                workoutType =
                    "Weightlifting",

                durationMinutes =
                    durationMinutes,

                caloriesBurned =
                    caloriesBurned,

                difficulty =
                    details,

                distanceKm =
                    0.0
            )


        saveButton.isEnabled =
            false

        saveButton.text =
            "Saving..."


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


                        saveButton.isEnabled =
                            true

                        saveButton.text =
                            "Save Weightlifting"


                        if (
                            !response.isSuccessful
                        ) {

                            Toast.makeText(
                                this@WeightliftingActivity,
                                "Server error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()

                            return
                        }


                        val result =
                            response.body()


                        if (
                            result?.success == true
                        ) {


                            updateTodaySummary(

                                exercise =
                                    exercise,

                                durationMinutes =
                                    durationMinutes,

                                caloriesBurned =
                                    caloriesBurned
                            )


                            /*
                             * Keep detailed values locally.
                             * We can later use these for
                             * Activity Statistics.
                             */
                            preferences.edit {

                                putString(
                                    KEY_LAST_EXERCISE,
                                    exercise
                                )


                                putFloat(
                                    KEY_LAST_WEIGHT,
                                    weightKg.toFloat()
                                )


                                putInt(
                                    KEY_LAST_SETS,
                                    sets
                                )


                                putInt(
                                    KEY_LAST_REPS,
                                    reps
                                )


                                putInt(
                                    KEY_LAST_DURATION,
                                    durationMinutes
                                )
                            }


                            Toast.makeText(
                                this@WeightliftingActivity,
                                "Weightlifting workout saved.",
                                Toast.LENGTH_SHORT
                            ).show()


                            finish()

                        } else {


                            Toast.makeText(
                                this@WeightliftingActivity,

                                result?.message
                                    ?: "Could not save workout.",

                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<WorkoutResponse>,

                        t:
                        Throwable
                    ) {


                        saveButton.isEnabled =
                            true

                        saveButton.text =
                            "Save Weightlifting"


                        Toast.makeText(
                            this@WeightliftingActivity,

                            "Connection error: ${t.message}",

                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )
    }


    // =====================================================
    // UPDATE TODAY'S ACTIVITY
    // =====================================================

    private fun updateTodaySummary(
        exercise: String,
        durationMinutes: Int,
        caloriesBurned: Int
    ) {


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
                        durationMinutes
            )


            putInt(

                ActivitiesActivity
                    .PREF_TODAY_CALORIES_BURNED,

                currentCalories +
                        caloriesBurned
            )


            putString(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_NAME,

                "Weightlifting"
            )


            putString(

                ActivitiesActivity
                    .PREF_TODAY_WORKOUT_DIFFICULTY,

                exercise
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


    // =====================================================
    // DAILY RESET
    // =====================================================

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


        /*
         * First launch.
         */
        if (
            savedDate == null
        ) {

            preferences.edit {

                putString(

                    ActivitiesActivity
                        .PREF_TODAY_DATE,

                    today
                )
            }


            return
        }


        /*
         * New day.
         */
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


    // =====================================================
    // FORMAT WEIGHT
    // =====================================================

    private fun formatWeight(
        weightKg: Double
    ): String {


        return if (
            weightKg % 1.0 == 0.0
        ) {

            weightKg
                .toInt()
                .toString()

        } else {

            String.format(
                "%.1f",
                weightKg
            )
        }
    }


    // =====================================================
    // CONSTANTS
    // =====================================================

    companion object {


        const val KEY_LAST_EXERCISE =
            "last_weightlifting_exercise"


        const val KEY_LAST_WEIGHT =
            "last_weightlifting_weight"


        const val KEY_LAST_SETS =
            "last_weightlifting_sets"


        const val KEY_LAST_REPS =
            "last_weightlifting_reps"


        const val KEY_LAST_DURATION =
            "last_weightlifting_duration"
    }
}