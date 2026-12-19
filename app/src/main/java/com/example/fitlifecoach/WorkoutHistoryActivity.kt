package com.example.fitlifecoach

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class WorkoutHistoryActivity : BaseActivity() {

    private lateinit var backButton: MaterialButton

    private lateinit var progressBar: ProgressBar

    private lateinit var emptyText: TextView

    private lateinit var historyContainer: LinearLayout

    private val preferences by lazy {
        getSharedPreferences(
            "FitLifePrefs",
            Context.MODE_PRIVATE
        )
    }

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_workout_history
        )

        initViews()

        setupButtons()

        loadWorkoutHistory()
    }

    private fun initViews() {

        backButton =
            findViewById(
                R.id.historyBackButton
            )

        progressBar =
            findViewById(
                R.id.historyProgressBar
            )

        emptyText =
            findViewById(
                R.id.historyEmptyText
            )

        historyContainer =
            findViewById(
                R.id.workoutHistoryContainer
            )
    }

    private fun setupButtons() {

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun loadWorkoutHistory() {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )

        if (userId <= 0) {

            progressBar.visibility =
                View.GONE

            emptyText.visibility =
                View.VISIBLE

            emptyText.text =
                getString(
                    R.string.workout_history_login_required
                )

            return
        }

        progressBar.visibility =
            View.VISIBLE

        emptyText.visibility =
            View.GONE

        historyContainer.removeAllViews()

        RetrofitClient
            .apiService
            .getWorkouts(userId)
            .enqueue(
                object :
                    Callback<WorkoutHistoryResponse> {

                    override fun onResponse(
                        call:
                        Call<WorkoutHistoryResponse>,

                        response:
                        Response<WorkoutHistoryResponse>
                    ) {

                        progressBar.visibility =
                            View.GONE

                        if (!response.isSuccessful) {

                            showLoadError(
                                "HTTP ${response.code()}"
                            )

                            return
                        }

                        val body =
                            response.body()

                        if (
                            body == null ||
                            !body.success
                        ) {

                            showLoadError(
                                body?.message
                                    ?: "Unable to load workouts"
                            )

                            return
                        }

                        showWorkouts(
                            body.workouts
                        )
                    }

                    override fun onFailure(
                        call:
                        Call<WorkoutHistoryResponse>,

                        t: Throwable
                    ) {

                        progressBar.visibility =
                            View.GONE

                        Log.e(
                            "WORKOUT_HISTORY",
                            "Connection error",
                            t
                        )

                        showLoadError(
                            t.message
                                ?: "Connection error"
                        )
                    }
                }
            )
    }

    private fun showWorkouts(
        workouts: List<WorkoutHistoryItem>
    ) {

        historyContainer.removeAllViews()

        if (workouts.isEmpty()) {

            emptyText.visibility =
                View.VISIBLE

            emptyText.text =
                getString(
                    R.string.no_workout_history
                )

            return
        }

        emptyText.visibility =
            View.GONE

        workouts.forEach { workout ->

            historyContainer.addView(
                createWorkoutCard(
                    workout
                )
            )
        }
    }

    private fun createWorkoutCard(
        workout: WorkoutHistoryItem
    ): MaterialCardView {

        val card =
            MaterialCardView(this).apply {

                radius =
                    dp(18).toFloat()

                cardElevation =
                    0f

                strokeWidth =
                    dp(1)

                setStrokeColor(
                    getColor(
                        R.color.divider
                    )
                )

                setCardBackgroundColor(
                    getColor(
                        R.color.card_background
                    )
                )

                layoutParams =
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {

                        bottomMargin =
                            dp(12)
                    }
            }

        val content =
            LinearLayout(this).apply {

                orientation =
                    LinearLayout.VERTICAL

                setPadding(
                    dp(18),
                    dp(17),
                    dp(18),
                    dp(17)
                )
            }

        val title =
            TextView(this).apply {

                text =
                    workout.workoutName

                textSize =
                    17f

                setTextColor(
                    getColor(
                        R.color.text_primary
                    )
                )

                setTypeface(
                    typeface,
                    android.graphics.Typeface.BOLD
                )
            }

        val type =
            TextView(this).apply {

                text =
                    getString(
                        R.string.workout_history_type_format,
                        workout.workoutType,
                        workout.difficulty
                    )

                textSize =
                    13f

                setTextColor(
                    getColor(
                        R.color.primary
                    )
                )

                setPadding(
                    0,
                    dp(5),
                    0,
                    0
                )
            }

        val details =
            TextView(this).apply {

                text =
                    if (workout.distanceKm > 0.0) {

                        getString(
                            R.string.workout_history_details_distance,
                            workout.durationMinutes,
                            workout.caloriesBurned,
                            workout.distanceKm
                        )

                    } else {

                        getString(
                            R.string.workout_history_details,
                            workout.durationMinutes,
                            workout.caloriesBurned
                        )
                    }

                textSize =
                    14f

                setTextColor(
                    getColor(
                        R.color.text_secondary_dark
                    )
                )

                setPadding(
                    0,
                    dp(12),
                    0,
                    0
                )
            }

        val date =
            TextView(this).apply {

                text =
                    formatDate(
                        workout.completedAt
                    )

                textSize =
                    12f

                setTextColor(
                    getColor(
                        R.color.text_secondary
                    )
                )

                setPadding(
                    0,
                    dp(8),
                    0,
                    0
                )
            }

        content.addView(title)

        content.addView(type)

        content.addView(details)

        content.addView(date)

        card.addView(content)

        return card
    }

    private fun formatDate(
        value: String
    ): String {

        return try {

            val input =
                SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
                )

            val output =
                SimpleDateFormat(
                    "dd MMM yyyy • h:mm a",
                    Locale.getDefault()
                )

            val date =
                input.parse(value)

            if (date != null) {

                output.format(date)

            } else {

                value
            }

        } catch (
            exception: Exception
        ) {

            value
        }
    }

    private fun showLoadError(
        message: String
    ) {

        emptyText.visibility =
            View.VISIBLE

        emptyText.text =
            getString(
                R.string.workout_history_load_error
            )

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources
                            .displayMetrics
                            .density
                ).toInt()
    }
}