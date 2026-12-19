package com.example.fitlifecoach

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class HistoryActivity : BaseActivity() {

    // =========================================================
    // FILTER BUTTONS
    // =========================================================

    private lateinit var allButton:
            MaterialButton

    private lateinit var workoutsButton:
            MaterialButton

    private lateinit var weightButton:
            MaterialButton

    private lateinit var stepsButton:
            MaterialButton


    // =========================================================
    // VIEWS
    // =========================================================

    private lateinit var progressBar:
            ProgressBar

    private lateinit var emptyText:
            TextView

    private lateinit var historyContainer:
            LinearLayout


    // =========================================================
    // DATA
    // =========================================================

    private var selectedTab =
        TAB_ALL


    private var workouts:
            List<HistoryWorkoutItem> =
        emptyList()


    private var weights:
            List<HistoryWeightItem> =
        emptyList()


    private var steps:
            List<HistoryStepItem> =
        emptyList()


    // =========================================================
    // PREFERENCES
    // =========================================================

    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =========================================================
    // CREATE
    // =========================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_history
        )


        bindViews()

        setupButtons()

        updateFilterButtons()

        loadHistory()
    }


    // =========================================================
    // BIND
    // =========================================================

    private fun bindViews() {

        allButton =
            findViewById(
                R.id.historyAllButton
            )


        workoutsButton =
            findViewById(
                R.id.historyWorkoutsButton
            )


        weightButton =
            findViewById(
                R.id.historyWeightButton
            )


        stepsButton =
            findViewById(
                R.id.historyStepsButton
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
                R.id.historyContainer
            )
    }


    // =========================================================
    // BUTTONS
    // =========================================================

    private fun setupButtons() {

        findViewById<MaterialButton>(
            R.id.historyBackButton
        )
            .setOnClickListener {

                finish()
            }


        allButton.setOnClickListener {

            selectTab(
                TAB_ALL
            )
        }


        workoutsButton.setOnClickListener {

            selectTab(
                TAB_WORKOUTS
            )
        }


        weightButton.setOnClickListener {

            selectTab(
                TAB_WEIGHT
            )
        }


        stepsButton.setOnClickListener {

            selectTab(
                TAB_STEPS
            )
        }
    }


    private fun selectTab(
        tab: Int
    ) {

        selectedTab =
            tab


        updateFilterButtons()

        renderSelectedTab()
    }


    // =========================================================
    // FILTER BUTTON DESIGN
    // =========================================================

    private fun updateFilterButtons() {

        styleFilterButton(
            allButton,
            selectedTab == TAB_ALL
        )


        styleFilterButton(
            workoutsButton,
            selectedTab == TAB_WORKOUTS
        )


        styleFilterButton(
            weightButton,
            selectedTab == TAB_WEIGHT
        )


        styleFilterButton(
            stepsButton,
            selectedTab == TAB_STEPS
        )
    }


    private fun styleFilterButton(
        button: MaterialButton,
        selected: Boolean
    ) {

        if (selected) {

            button.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )


            button.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.on_primary
                )
            )


            button.strokeColor =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        this,
                        R.color.primary
                    )
                )

        } else {

            button.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        this,
                        R.color.card_background
                    )
                )


            button.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.text_primary
                )
            )


            button.strokeColor =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        this,
                        R.color.divider
                    )
                )
        }
    }

    // =========================================================
    // LOAD HISTORY
    // =========================================================

    private fun loadHistory() {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (
            userId <= 0
        ) {

            progressBar.visibility =
                View.GONE


            showEmpty(
                getString(
                    R.string.history_login_required
                )
            )


            return
        }


        progressBar.visibility =
            View.VISIBLE


        emptyText.visibility =
            View.GONE


        historyContainer
            .removeAllViews()


        RetrofitClient
            .apiService
            .getAllHistory(
                userId
            )
            .enqueue(

                object :
                    Callback<HistoryResponse> {


                    override fun onResponse(
                        call:
                        Call<HistoryResponse>,
                        response:
                        Response<HistoryResponse>
                    ) {

                        progressBar.visibility =
                            View.GONE


                        val body =
                            response.body()


                        if (
                            !response.isSuccessful ||
                            body == null ||
                            !body.success
                        ) {

                            showLoadError(
                                body?.message
                                    ?: "HTTP ${response.code()}"
                            )


                            return
                        }


                        workouts =
                            body.workouts


                        weights =
                            body.weights


                        steps =
                            body.steps


                        renderSelectedTab()
                    }


                    override fun onFailure(
                        call:
                        Call<HistoryResponse>,
                        t:
                        Throwable
                    ) {

                        progressBar.visibility =
                            View.GONE


                        showLoadError(
                            t.message
                                ?: getString(
                                    R.string.history_connection_error
                                )
                        )
                    }
                }
            )
    }


    // =========================================================
    // RENDER SELECTED FILTER
    // =========================================================

    private fun renderSelectedTab() {

        historyContainer
            .removeAllViews()


        when (
            selectedTab
        ) {

            TAB_WORKOUTS ->

                renderWorkouts()


            TAB_WEIGHT ->

                renderWeights()


            TAB_STEPS ->

                renderSteps()


            else ->

                renderAll()
        }
    }


    // =========================================================
    // ALL
    // =========================================================

    private fun renderAll() {

        val rows =
            mutableListOf<HistoryRow>()


        workouts.forEach { workout ->

            rows.add(

                HistoryRow(

                    recordType =
                        TYPE_WORKOUT,

                    itemId =
                        workout.sessionId,

                    category =
                        getString(
                            R.string.history_category_workout
                        ),

                    title =
                        workout.workoutName,

                    details =
                        workoutDetails(
                            workout
                        ),

                    dateText =
                        formatServerDate(
                            workout.completedAt
                        ),

                    sortTime =
                        parseServerDate(
                            workout.completedAt
                        )
                )
            )
        }


        weights.forEach { weight ->

            rows.add(

                HistoryRow(

                    recordType =
                        TYPE_WEIGHT,

                    itemId =
                        weight.weightId,

                    category =
                        getString(
                            R.string.history_category_weight
                        ),

                    title =
                        getString(
                            R.string.history_weight_title
                        ),

                    details =
                        getString(
                            R.string.history_weight_value,
                            weight.weightKg
                        ),

                    dateText =
                        formatWeightDate(
                            weight
                        ),

                    sortTime =
                        weight.clientTimestamp
                )
            )
        }


        steps.forEach { step ->

            rows.add(

                HistoryRow(

                    recordType =
                        TYPE_STEPS,

                    itemId =
                        step.stepId,

                    category =
                        getString(
                            R.string.history_category_steps
                        ),

                    title =
                        getString(
                            R.string.history_steps_title
                        ),

                    details =
                        getString(
                            R.string.history_steps_value,
                            NumberFormat
                                .getIntegerInstance()
                                .format(
                                    step.steps
                                )
                        ),

                    dateText =
                        formatStepDate(
                            step.stepDate
                        ),

                    sortTime =
                        parseStepDate(
                            step.stepDate
                        )
                )
            )
        }


        if (
            rows.isEmpty()
        ) {

            showEmpty(
                getString(
                    R.string.history_empty_all
                )
            )

            return
        }


        hideEmpty()


        rows
            .sortedByDescending {

                it.sortTime
            }
            .forEach { row ->

                historyContainer
                    .addView(
                        createHistoryCard(
                            row
                        )
                    )
            }
    }


    // =========================================================
    // WORKOUTS
    // =========================================================

    private fun renderWorkouts() {

        if (
            workouts.isEmpty()
        ) {

            showEmpty(
                getString(
                    R.string.history_empty_workouts
                )
            )

            return
        }


        hideEmpty()


        workouts.forEach { workout ->

            historyContainer
                .addView(

                    createHistoryCard(

                        HistoryRow(

                            recordType =
                                TYPE_WORKOUT,

                            itemId =
                                workout.sessionId,

                            category =
                                getString(
                                    R.string.history_category_workout
                                ),

                            title =
                                workout.workoutName,

                            details =
                                workoutDetails(
                                    workout
                                ),

                            dateText =
                                formatServerDate(
                                    workout.completedAt
                                ),

                            sortTime =
                                parseServerDate(
                                    workout.completedAt
                                )
                        )
                    )
                )
        }
    }


    // =========================================================
    // WEIGHT
    // =========================================================

    private fun renderWeights() {

        if (
            weights.isEmpty()
        ) {

            showEmpty(
                getString(
                    R.string.history_empty_weight
                )
            )

            return
        }


        hideEmpty()


        weights.forEach { weight ->

            historyContainer
                .addView(

                    createHistoryCard(

                        HistoryRow(

                            recordType =
                                TYPE_WEIGHT,

                            itemId =
                                weight.weightId,

                            category =
                                getString(
                                    R.string.history_category_weight
                                ),

                            title =
                                getString(
                                    R.string.history_weight_title
                                ),

                            details =
                                getString(
                                    R.string.history_weight_value,
                                    weight.weightKg
                                ),

                            dateText =
                                formatWeightDate(
                                    weight
                                ),

                            sortTime =
                                weight.clientTimestamp
                        )
                    )
                )
        }
    }


    // =========================================================
    // STEPS
    // =========================================================

    private fun renderSteps() {

        if (
            steps.isEmpty()
        ) {

            showEmpty(
                getString(
                    R.string.history_empty_steps
                )
            )

            return
        }


        hideEmpty()


        steps.forEach { step ->

            historyContainer
                .addView(

                    createHistoryCard(

                        HistoryRow(

                            recordType =
                                TYPE_STEPS,

                            itemId =
                                step.stepId,

                            category =
                                getString(
                                    R.string.history_category_steps
                                ),

                            title =
                                getString(
                                    R.string.history_steps_title
                                ),

                            details =
                                getString(
                                    R.string.history_steps_value,
                                    NumberFormat
                                        .getIntegerInstance()
                                        .format(
                                            step.steps
                                        )
                                ),

                            dateText =
                                formatStepDate(
                                    step.stepDate
                                ),

                            sortTime =
                                parseStepDate(
                                    step.stepDate
                                )
                        )
                    )
                )
        }
    }


    // =========================================================
    // WORKOUT DETAILS
    // =========================================================

    private fun workoutDetails(
        workout:
        HistoryWorkoutItem
    ): String {

        return if (
            workout.distanceKm > 0.0
        ) {

            getString(
                R.string
                    .history_workout_details_distance,
                workout.durationMinutes,
                workout.caloriesBurned,
                workout.distanceKm
            )

        } else {

            getString(
                R.string
                    .history_workout_details,
                workout.durationMinutes,
                workout.caloriesBurned
            )
        }
    }


    // =========================================================
    // CREATE CARD
    // =========================================================

    @SuppressLint("SetTextI18n")
    private fun createHistoryCard(
        row: HistoryRow
    ): View {

        val card =
            MaterialCardView(
                this
            ).apply {

                radius =
                    dp(
                        18
                    ).toFloat()


                cardElevation =
                    0f


                strokeWidth =
                    dp(
                        1
                    )


                strokeColor = ContextCompat.getColor(
                    this@HistoryActivity,
                    R.color.divider
                )


                setCardBackgroundColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.card_background
                    )
                )


                layoutParams =
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams
                            .MATCH_PARENT,
                        ViewGroup.LayoutParams
                            .WRAP_CONTENT
                    ).apply {

                        bottomMargin =
                            dp(
                                12
                            )
                    }
            }


        val content =
            LinearLayout(
                this
            ).apply {

                orientation =
                    LinearLayout.VERTICAL


                setPadding(
                    dp(16),
                    dp(14),
                    dp(16),
                    dp(14)
                )
            }


        // =====================================================
        // TOP ROW
        // category + remove
        // =====================================================

        val topRow =
            LinearLayout(
                this
            ).apply {

                orientation =
                    LinearLayout.HORIZONTAL


                gravity =
                    Gravity.CENTER_VERTICAL
            }


        val category =
            TextView(
                this
            ).apply {

                text =
                    row.category


                textSize =
                    11f


                setTextColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.primary_dark
                    )
                )


                setTypeface(
                    typeface,
                    Typeface.BOLD
                )


                layoutParams =
                    LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams
                            .WRAP_CONTENT,
                        1f
                    )
            }


        val removeButton =
            MaterialButton(
                this
            ).apply {

                text =
                    "Remove"


                isAllCaps =
                    false


                textSize =
                    11f


                minWidth =
                    0


                minimumWidth =
                    0


                minimumHeight =
                    0


                setPadding(
                    dp(12),
                    0,
                    dp(12),
                    0
                )


                setTextColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.fire_color
                    )
                )


                backgroundTintList =
                    ColorStateList.valueOf(
                        0xFFFFF1F2.toInt()
                    )


                strokeColor =
                    ColorStateList.valueOf(
                        0xFFFECACA.toInt()
                    )


                strokeWidth =
                    dp(
                        1
                    )


                cornerRadius =
                    dp(
                        12
                    )


                layoutParams =
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams
                            .WRAP_CONTENT,
                        dp(36)
                    )


                setOnClickListener {

                    showRemoveConfirmation(
                        row
                    )
                }
            }


        topRow.addView(
            category
        )


        topRow.addView(
            removeButton
        )


        // =====================================================
        // TITLE
        // =====================================================

        val title =
            TextView(
                this
            ).apply {

                text =
                    row.title


                textSize =
                    17f


                setTextColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.text_primary
                    )
                )


                setTypeface(
                    typeface,
                    Typeface.BOLD
                )


                setPadding(
                    0,
                    dp(7),
                    0,
                    0
                )
            }


        // =====================================================
        // DETAILS
        // =====================================================

        val details =
            TextView(
                this
            ).apply {

                text =
                    row.details


                textSize =
                    13f


                setTextColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.text_secondary_dark
                    )
                )


                setPadding(
                    0,
                    dp(7),
                    0,
                    0
                )
            }


        // =====================================================
        // DATE
        // =====================================================

        val date =
            TextView(
                this
            ).apply {

                text =
                    row.dateText


                textSize =
                    11f


                setTextColor(
                    ContextCompat.getColor(
                        this@HistoryActivity,
                        R.color.text_secondary
                    )
                )


                setPadding(
                    0,
                    dp(7),
                    0,
                    0
                )
            }


        content.addView(
            topRow
        )


        content.addView(
            title
        )


        content.addView(
            details
        )


        content.addView(
            date
        )


        card.addView(
            content
        )


        return card
    }


    // =========================================================
    // REMOVE CONFIRMATION
    // =========================================================

    private fun showRemoveConfirmation(
        row: HistoryRow
    ) {

        MaterialAlertDialogBuilder(
            this
        )
            .setTitle(
                "Remove history?"
            )
            .setMessage(
                "Remove this ${row.category.lowercase(Locale.getDefault())} record? This cannot be undone."
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Remove"
            ) { _, _ ->

                deleteHistory(
                    row
                )
            }
            .show()
    }


    // =========================================================
    // DELETE HISTORY FROM MYSQL
    // =========================================================

    private fun deleteHistory(
        row: HistoryRow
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


        progressBar.visibility =
            View.VISIBLE


        val request =
            DeleteHistoryRequest(

                userId =
                    userId,

                historyType =
                    row.recordType,

                itemId =
                    row.itemId
            )


        RetrofitClient
            .apiService
            .deleteHistory(
                request
            )
            .enqueue(

                object :
                    Callback<HistoryActionResponse> {


                    override fun onResponse(
                        call:
                        Call<HistoryActionResponse>,
                        response:
                        Response<HistoryActionResponse>
                    ) {

                        progressBar.visibility =
                            View.GONE


                        val body =
                            response.body()


                        if (
                            response.isSuccessful &&
                            body?.success == true
                        ) {

                            Toast.makeText(
                                this@HistoryActivity,
                                "History removed",
                                Toast.LENGTH_SHORT
                            ).show()


                            loadHistory()

                        } else {

                            Toast.makeText(
                                this@HistoryActivity,
                                body?.message
                                    ?: "Unable to remove history",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<HistoryActionResponse>,
                        t:
                        Throwable
                    ) {

                        progressBar.visibility =
                            View.GONE


                        Toast.makeText(
                            this@HistoryActivity,
                            t.message
                                ?: "Connection error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )
    }


    // =========================================================
    // EMPTY
    // =========================================================

    private fun showEmpty(
        text: String
    ) {

        historyContainer
            .removeAllViews()


        emptyText.text =
            text


        emptyText.visibility =
            View.VISIBLE
    }


    private fun hideEmpty() {

        emptyText.visibility =
            View.GONE
    }


    // =========================================================
    // ERROR
    // =========================================================

    private fun showLoadError(
        detail: String
    ) {

        showEmpty(
            getString(
                R.string.history_load_error
            )
        )


        Toast.makeText(
            this,
            detail,
            Toast.LENGTH_LONG
        ).show()
    }


    // =========================================================
    // WEIGHT DATE
    // =========================================================

    private fun formatWeightDate(
        item:
        HistoryWeightItem
    ): String {

        if (
            item.clientTimestamp > 0L
        ) {

            return SimpleDateFormat(
                "dd MMM yyyy • h:mm a",
                Locale.getDefault()
            )
                .format(
                    Date(
                        item.clientTimestamp
                    )
                )
        }


        return formatServerDate(
            item.recordedAt
        )
    }


    // =========================================================
    // SERVER DATE
    // =========================================================

    private fun formatServerDate(
        value: String
    ): String {

        val timestamp =
            parseServerDate(
                value
            )


        if (
            timestamp <= 0L
        ) {

            return value
        }


        return SimpleDateFormat(
            "dd MMM yyyy • h:mm a",
            Locale.getDefault()
        )
            .format(
                Date(
                    timestamp
                )
            )
    }


    private fun parseServerDate(
        value: String
    ): Long {

        return try {

            SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            )
                .parse(
                    value
                )
                ?.time
                ?: 0L

        } catch (
            _: Exception
        ) {

            0L
        }
    }


    // =========================================================
    // STEP DATE
    // =========================================================

    private fun formatStepDate(
        value: String
    ): String {

        val timestamp =
            parseStepDate(
                value
            )


        if (
            timestamp <= 0L
        ) {

            return value
        }


        return SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )
            .format(
                Date(
                    timestamp
                )
            )
    }


    private fun parseStepDate(
        value: String
    ): Long {

        return try {

            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )
                .parse(
                    value
                )
                ?.time
                ?: 0L

        } catch (
            _: Exception
        ) {

            0L
        }
    }


    // =========================================================
    // DP
    // =========================================================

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
    // ROW
    // =========================================================

    private data class HistoryRow(

        val recordType:
        String,

        val itemId:
        Int,

        val category:
        String,

        val title:
        String,

        val details:
        String,

        val dateText:
        String,

        val sortTime:
        Long
    )


    // =========================================================
    // CONSTANTS
    // =========================================================

    companion object {

        private const val PREFS_NAME =
            "FitLifePrefs"


        private const val TAB_ALL =
            0


        private const val TAB_WORKOUTS =
            1


        private const val TAB_WEIGHT =
            2


        private const val TAB_STEPS =
            3


        private const val TYPE_WORKOUT =
            "workout"


        private const val TYPE_WEIGHT =
            "weight"


        private const val TYPE_STEPS =
            "steps"
    }
}