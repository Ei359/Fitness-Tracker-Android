package com.example.fitlifecoach

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class LogMealActivity :
    BaseActivity() {


    // =====================================================
    // FORM
    // =====================================================

    private lateinit var mealNameInput:
            EditText

    private lateinit var mealTypeSpinner:
            Spinner

    private lateinit var caloriesInput:
            EditText


    // =====================================================
    // HISTORY
    // =====================================================

    private lateinit var mealHistorySummary:
            TextView

    private lateinit var mealHistorySuggestion:
            TextView

    private lateinit var mealHistoryEmpty:
            TextView

    private lateinit var mealHistoryContainer:
            LinearLayout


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
            R.layout.activity_log_meal
        )


        bindViews()


        setupMealTypeSpinner()


        setupActions()


        renderMealHistory()
    }


    // =====================================================
    // BIND
    // =====================================================

    private fun bindViews() {

        mealNameInput =
            findViewById(
                R.id.mealNameInput
            )


        mealTypeSpinner =
            findViewById(
                R.id.mealTypeSpinner
            )


        caloriesInput =
            findViewById(
                R.id.caloriesInput
            )


        mealHistorySummary =
            findViewById(
                R.id.mealHistorySummary
            )


        mealHistorySuggestion =
            findViewById(
                R.id.mealHistorySuggestion
            )


        mealHistoryEmpty =
            findViewById(
                R.id.mealHistoryEmpty
            )


        mealHistoryContainer =
            findViewById(
                R.id.mealHistoryContainer
            )
    }


    // =====================================================
    // ACTIONS
    // =====================================================

    private fun setupActions() {

        findViewById<TextView>(
            R.id.backText
        ).setOnClickListener {

            onBackPressedDispatcher
                .onBackPressed()
        }


        findViewById<AppCompatButton>(
            R.id.saveMealButton
        ).setOnClickListener {

            saveMeal()
        }
    }


    // =====================================================
    // SPINNER
    // =====================================================

    private fun setupMealTypeSpinner() {

        val mealTypes =
            resources.getStringArray(
                R.array.meal_types
            )


        val popupBackgroundColor =
            ContextCompat.getColor(
                this,
                R.color.card_background
            )


        val textColor =
            ContextCompat.getColor(
                this,
                R.color.text_primary
            )


        mealTypeSpinner
            .setPopupBackgroundDrawable(
                popupBackgroundColor.toDrawable()
            )


        val adapter =
            object :
                ArrayAdapter<String>(
                    this,
                    android.R.layout.simple_spinner_item,
                    mealTypes.toList()
                ) {


                override fun getView(
                    position: Int,
                    convertView: View?,
                    parent: ViewGroup
                ): View {

                    return styleSpinnerText(

                        super.getView(
                            position,
                            convertView,
                            parent
                        ),

                        textColor,

                        Color.TRANSPARENT,

                        false
                    )
                }


                override fun getDropDownView(
                    position: Int,
                    convertView: View?,
                    parent: ViewGroup
                ): View {

                    return styleSpinnerText(

                        super.getDropDownView(
                            position,
                            convertView,
                            parent
                        ),

                        textColor,

                        popupBackgroundColor,

                        true
                    )
                }
            }


        mealTypeSpinner.adapter =
            adapter
    }


    private fun styleSpinnerText(
        view: View,
        textColor: Int,
        backgroundColor: Int,
        dropdown: Boolean
    ): View {

        if (
            view is TextView
        ) {

            view.setTextColor(
                textColor
            )


            view.setBackgroundColor(
                backgroundColor
            )


            view.textSize =
                15f


            view.gravity =
                Gravity.CENTER_VERTICAL


            view.isSingleLine =
                true


            if (
                dropdown
            ) {

                view.minHeight =
                    dp(
                        52
                    )


                view.setPadding(
                    dp(16),
                    dp(12),
                    dp(16),
                    dp(12)
                )

            } else {

                view.setPadding(
                    dp(4),
                    0,
                    dp(4),
                    0
                )
            }
        }


        return view
    }


    // =====================================================
    // SAVE MEAL
    // =====================================================

    private fun saveMeal() {

        mealNameInput.error =
            null


        caloriesInput.error =
            null


        val mealName =
            mealNameInput
                .text
                .toString()
                .trim()


        val mealType =
            mealTypeSpinner
                .selectedItem
                ?.toString()
                ?.trim()
                .orEmpty()


        val caloriesText =
            caloriesInput
                .text
                .toString()
                .trim()


        // -------------------------------------------------
        // NAME VALIDATION
        // -------------------------------------------------

        if (
            mealName.isEmpty()
        ) {

            mealNameInput.error =
                getString(
                    R.string.enter_meal_name
                )


            mealNameInput.requestFocus()


            return
        }


        // -------------------------------------------------
        // CALORIE VALIDATION
        // -------------------------------------------------

        if (
            caloriesText.isEmpty()
        ) {

            caloriesInput.error =
                getString(
                    R.string.enter_calories
                )


            caloriesInput.requestFocus()


            return
        }


        val calories =
            caloriesText
                .toIntOrNull()


        if (
            calories == null ||
            calories <= 0
        ) {

            caloriesInput.error =
                getString(
                    R.string.invalid_calories
                )


            caloriesInput.requestFocus()


            return
        }


        // -------------------------------------------------
        // STORE FULL HISTORY
        // -------------------------------------------------

        MealStorage.add(
            context = this,
            name = mealName,
            type = mealType,
            calories = calories
        )


        // -------------------------------------------------
        // RESET INPUT
        // -------------------------------------------------

        mealNameInput
            .text
            .clear()


        caloriesInput
            .text
            .clear()


        mealNameInput
            .clearFocus()


        caloriesInput
            .clearFocus()


        // -------------------------------------------------
        // REFRESH HISTORY
        // -------------------------------------------------

        renderMealHistory()


        Toast.makeText(

            this,

            getString(
                R.string.meal_saved_message,
                mealName,
                calories
            ),

            Toast.LENGTH_SHORT

        ).show()
    }


    // =====================================================
    // SHOW ALL MEALS
    // =====================================================

    private fun renderMealHistory() {

        val allMeals =
            MealStorage.getAll(
                this
            )


        val todaySummary =
            MealStorage.getTodaySummary(
                this
            )


        mealHistoryContainer
            .removeAllViews()


        // -------------------------------------------------
        // NOTHING LOGGED
        // -------------------------------------------------

        if (
            allMeals.isEmpty()
        ) {

            mealHistorySummary.text =
                "No meals logged yet"


            mealHistorySuggestion.text =
                "Tip: Log meals when you eat them so the timeline and daily total stay accurate."


            mealHistoryEmpty.visibility =
                View.VISIBLE


            return
        }


        // -------------------------------------------------
        // HISTORY EXISTS
        // -------------------------------------------------

        mealHistoryEmpty.visibility =
            View.GONE


        /*
         * Example:
         *
         * Today: 3 meals • 1,420 kcal
         * 8 total entries
         */
        mealHistorySummary.text =
            String.format(

                Locale.getDefault(),

                "Today: %d meal%s • %,d kcal   •   %d total entr%s",

                todaySummary.count,

                if (
                    todaySummary.count == 1
                ) {
                    ""
                } else {
                    "s"
                },

                todaySummary.calories,

                allMeals.size,

                if (
                    allMeals.size == 1
                ) {
                    "y"
                } else {
                    "ies"
                }
            )


        // -------------------------------------------------
        // USEFUL LOGGING SUGGESTION
        // -------------------------------------------------

        mealHistorySuggestion.text =
            when {

                todaySummary.count == 0 ->

                    "No meal logged today yet. Add each meal as you eat it to keep today's total accurate."


                todaySummary.count == 1 ->

                    "Good start. Keep logging the rest of today's meals so your daily intake is complete."


                else ->

                    "Your meals are being tracked with time. Use the timeline to review what you ate and when."
            }


        // -------------------------------------------------
        // ADD EVERY SAVED MEAL
        // -------------------------------------------------

        allMeals.forEach { meal ->

            mealHistoryContainer
                .addView(
                    createMealCard(
                        meal
                    )
                )
        }
    }


    // =====================================================
    // ONE MEAL HISTORY CARD
    // =====================================================

    private fun createMealCard(
        meal: MealEntry
    ): View {

        val primaryText =
            ContextCompat.getColor(
                this,
                R.color.text_primary
            )


        val secondaryText =
            ContextCompat.getColor(
                this,
                R.color.text_secondary_dark
            )


        val mutedText =
            ContextCompat.getColor(
                this,
                R.color.text_secondary
            )


        val accentColor =
            ContextCompat.getColor(
                this,
                R.color.primary_dark
            )


        // -------------------------------------------------
        // CARD
        // -------------------------------------------------

        val card =
            LinearLayout(
                this
            )
                .apply {

                    orientation =
                        LinearLayout.VERTICAL


                    setPadding(
                        dp(16),
                        dp(15),
                        dp(16),
                        dp(13)
                    )


                    setBackgroundResource(
                        R.drawable.card_background
                    )


                    elevation =
                        dp(2)
                            .toFloat()


                    layoutParams =
                        LinearLayout.LayoutParams(

                            LinearLayout.LayoutParams.MATCH_PARENT,

                            LinearLayout.LayoutParams.WRAP_CONTENT

                        )
                            .apply {

                                bottomMargin =
                                    dp(10)
                            }
                }


        // -------------------------------------------------
        // TOP ROW
        // -------------------------------------------------

        val topRow =
            LinearLayout(
                this
            )
                .apply {

                    orientation =
                        LinearLayout.HORIZONTAL


                    gravity =
                        Gravity.CENTER_VERTICAL
                }


        // -------------------------------------------------
        // ICON
        // -------------------------------------------------

        val mealIcon =
            ImageView(
                this
            )
                .apply {

                    setImageResource(
                        R.drawable.ic_meal
                    )


                    contentDescription =
                        null


                    layoutParams =
                        LinearLayout.LayoutParams(
                            dp(34),
                            dp(34)
                        )
                }


        // -------------------------------------------------
        // MEAL INFORMATION
        // -------------------------------------------------

        val information =
            LinearLayout(
                this
            )
                .apply {

                    orientation =
                        LinearLayout.VERTICAL


                    layoutParams =
                        LinearLayout.LayoutParams(

                            0,

                            LinearLayout.LayoutParams.WRAP_CONTENT,

                            1f

                        )
                            .apply {

                                marginStart =
                                    dp(12)


                                marginEnd =
                                    dp(8)
                            }
                }


        information.addView(

            makeText(
                value =
                    meal.name,

                size =
                    16f,

                color =
                    primaryText,

                bold =
                    true
            )
        )


        information.addView(

            makeText(
                value =
                    "${meal.type} • ${meal.calories} kcal",

                size =
                    13f,

                color =
                    secondaryText
            )
                .apply {

                    setPadding(
                        0,
                        dp(3),
                        0,
                        0
                    )
                }
        )


        /*
         * Example:
         *
         * Today • 8:42 PM
         *
         * or:
         *
         * Sep 20, 2026 • 7:15 PM
         */
        information.addView(

            makeText(
                value =
                    formatMealTime(
                        meal.timestamp
                    ),

                size =
                    12f,

                color =
                    mutedText
            )
                .apply {

                    setPadding(
                        0,
                        dp(4),
                        0,
                        0
                    )
                }
        )


        // -------------------------------------------------
        // CALORIE NUMBER
        // -------------------------------------------------

        val calorieColumn =
            LinearLayout(
                this
            )
                .apply {

                    orientation =
                        LinearLayout.VERTICAL


                    gravity =
                        Gravity.END


                    addView(

                        makeText(
                            value =
                                "${meal.calories}",

                            size =
                                17f,

                            color =
                                accentColor,

                            bold =
                                true
                        )
                            .apply {

                                gravity =
                                    Gravity.END
                            }
                    )


                    addView(

                        makeText(
                            value =
                                "kcal",

                            size =
                                10f,

                            color =
                                mutedText
                        )
                            .apply {

                                gravity =
                                    Gravity.END
                            }
                    )
                }


        topRow.addView(
            mealIcon
        )


        topRow.addView(
            information
        )


        topRow.addView(
            calorieColumn
        )


        // -------------------------------------------------
        // REMOVE
        // -------------------------------------------------

        val removeButton =
            AppCompatButton(
                this
            )
                .apply {

                    text =
                        "Remove"


                    isAllCaps =
                        false


                    textSize =
                        12f


                    setTextColor(

                        ContextCompat.getColor(
                            this@LogMealActivity,
                            R.color.fire_color
                        )
                    )


                    setBackgroundResource(
                        R.drawable.action_chip_background
                    )


                    minWidth =
                        0


                    minHeight =
                        0


                    setPadding(
                        0,
                        0,
                        0,
                        0
                    )


                    layoutParams =
                        LinearLayout.LayoutParams(
                            dp(92),
                            dp(40)
                        )
                            .apply {

                                gravity =
                                    Gravity.END


                                topMargin =
                                    dp(10)
                            }


                    setOnClickListener {

                        confirmRemoveMeal(
                            meal
                        )
                    }
                }


        card.addView(
            topRow
        )


        card.addView(
            removeButton
        )


        return card
    }


    // =====================================================
    // TEXT HELPER
    // =====================================================

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {

        return TextView(
            this
        )
            .apply {

                text =
                    value


                textSize =
                    size


                setTextColor(
                    color
                )


                if (
                    bold
                ) {

                    setTypeface(
                        typeface,
                        Typeface.BOLD
                    )
                }
            }
    }


    // =====================================================
    // REMOVE MEAL
    // =====================================================

    private fun confirmRemoveMeal(
        meal: MealEntry
    ) {

        AlertDialog
            .Builder(
                this
            )
            .setTitle(
                "Remove meal?"
            )
            .setMessage(
                "Remove ${meal.name} from your meal history?"
            )
            .setPositiveButton(
                R.string.remove
            ) { _, _ ->


                MealStorage.remove(
                    this,
                    meal.id
                )


                renderMealHistory()


                Toast.makeText(
                    this,
                    R.string.meal_removed,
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
    // DATE + TIME
    // =====================================================

    private fun formatMealTime(
        timestamp: Long
    ): String {

        val dayFormat =
            SimpleDateFormat(
                "yyyyMMdd",
                Locale.getDefault()
            )


        val mealDate =
            Date(
                timestamp
            )


        return if (
            dayFormat.format(
                Date()
            ) ==
            dayFormat.format(
                mealDate
            )
        ) {

            "Today • " +

                    SimpleDateFormat(
                        "h:mm a",
                        Locale.getDefault()
                    )
                        .format(
                            mealDate
                        )

        } else {

            SimpleDateFormat(
                "MMM d, yyyy • h:mm a",
                Locale.getDefault()
            )
                .format(
                    mealDate
                )
        }
    }


    // =====================================================
    // DP
    // =====================================================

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
}