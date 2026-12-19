@file:Suppress("DEPRECATION")

package com.example.fitlifecoach

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.math.max


class WeeklyGoalChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(
    context,
    attrs
) {


    // =====================================================
    // DATA
    // =====================================================

    private var weeklyValues =
        List(7) {
            0
        }


    private var dailyGoal =
        500


    private var todayIndex =
        -1


    private val dayLabels =
        listOf(
            "Mon",
            "Tue",
            "Wed",
            "Thu",
            "Fri",
            "Sat",
            "Sun"
        )


    // =====================================================
    // PAINT
    // =====================================================

    private val trackPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )


    private val barPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )


    private val todayBarPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )


    private val valuePaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )


    private val dayPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )


    // =====================================================
    // SET WEEKLY DATA
    // =====================================================

    fun setWeeklyValues(
        values: List<Int>,
        goal: Int,
        currentDayIndex: Int
    ) {


        weeklyValues =
            List(7) { index ->

                values
                    .getOrNull(
                        index
                    )
                    ?.coerceAtLeast(
                        0
                    )
                    ?: 0
            }


        dailyGoal =
            goal
                .coerceAtLeast(
                    1
                )


        todayIndex =
            currentDayIndex
                .coerceIn(
                    0,
                    6
                )


        invalidate()
    }


    /*
     * Keep this old function so any other existing code that
     * still calls setWeeklySteps() will continue to compile.
     */
    fun setWeeklySteps(
        values: List<Int>,
        goal: Int,
        currentDayIndex: Int
    ) {


        setWeeklyValues(
            values = values,
            goal = goal,
            currentDayIndex =
                currentDayIndex
        )
    }


    // =====================================================
    // DRAW
    // =====================================================

    override fun onDraw(
        canvas: Canvas
    ) {


        super.onDraw(
            canvas
        )


        if (
            width <= 0 ||
            height <= 0
        ) {

            return
        }


        setupPaints()


        val viewWidth =
            width.toFloat()


        val viewHeight =
            height.toFloat()


        val leftPadding =
            dp(
                8f
            )


        val rightPadding =
            dp(
                8f
            )


        val topValueArea =
            dp(
                26f
            )


        val bottomLabelArea =
            dp(
                30f
            )


        val chartTop =
            topValueArea


        val chartBottom =
            viewHeight -
                    bottomLabelArea


        val chartHeight =
            (
                    chartBottom -
                            chartTop
                    )
                .coerceAtLeast(
                    1f
                )


        val usableWidth =
            viewWidth -
                    leftPadding -
                    rightPadding


        val slotWidth =
            usableWidth /
                    7f


        val barWidth =
            minOf(
                dp(
                    30f
                ),
                slotWidth *
                        0.62f
            )


        val radius =
            barWidth /
                    2f


        weeklyValues
            .forEachIndexed {
                    index,
                    value ->


                val centerX =
                    leftPadding +
                            (
                                    slotWidth *
                                            index
                                    ) +
                            (
                                    slotWidth /
                                            2f
                                    )


                val barLeft =
                    centerX -
                            (
                                    barWidth /
                                            2f
                                    )


                val barRight =
                    centerX +
                            (
                                    barWidth /
                                            2f
                                    )


                // ---------------------------------------------
                // TRACK = 100% OF DAILY GOAL
                // ---------------------------------------------

                val trackRect =
                    RectF(
                        barLeft,
                        chartTop,
                        barRight,
                        chartBottom
                    )


                canvas.drawRoundRect(
                    trackRect,
                    radius,
                    radius,
                    trackPaint
                )


                // ---------------------------------------------
                // VALUE BAR
                // ---------------------------------------------

                if (
                    value > 0
                ) {


                    /*
                     * Bar height is relative to the user's daily
                     * active-calorie goal.
                     *
                     * Values above the goal remain a full bar,
                     * while the number above it still shows the
                     * true value.
                     */
                    val ratio =
                        (
                                value.toFloat() /
                                        dailyGoal.toFloat()
                                )
                            .coerceIn(
                                0f,
                                1f
                            )


                    val calculatedHeight =
                        chartHeight *
                                ratio


                    val barHeight =
                        max(
                            dp(
                                8f
                            ),
                            calculatedHeight
                        )


                    val valueTop =
                        chartBottom -
                                barHeight


                    val valueRect =
                        RectF(
                            barLeft,
                            valueTop,
                            barRight,
                            chartBottom
                        )


                    canvas.drawRoundRect(
                        valueRect,
                        radius,
                        radius,

                        if (
                            index ==
                            todayIndex
                        ) {

                            todayBarPaint

                        } else {

                            barPaint
                        }
                    )
                }


                // ---------------------------------------------
                // VALUE LABEL
                // ---------------------------------------------

                canvas.drawText(
                    formatValue(
                        value
                    ),
                    centerX,
                    dp(
                        17f
                    ),
                    valuePaint
                )


                // ---------------------------------------------
                // DAY LABEL
                // ---------------------------------------------

                canvas.drawText(
                    dayLabels[
                        index
                    ],
                    centerX,
                    viewHeight -
                            dp(
                                6f
                            ),
                    dayPaint
                )
            }
    }


    // =====================================================
    // PAINT SETTINGS
    // =====================================================

    private fun setupPaints() {


        trackPaint.color =
            ContextCompat.getColor(
                context,
                R.color.progress_background
            )


        barPaint.color =
            ContextCompat.getColor(
                context,
                R.color.primary
            )


        todayBarPaint.color =
            ContextCompat.getColor(
                context,
                R.color.accent
            )


        valuePaint.color =
            ContextCompat.getColor(
                context,
                R.color.text_secondary_dark
            )


        valuePaint.textSize =
            sp(
                10f
            )


        valuePaint.textAlign =
            Paint.Align.CENTER


        valuePaint.isFakeBoldText =
            true


        dayPaint.color =
            ContextCompat.getColor(
                context,
                R.color.text_secondary
            )


        dayPaint.textSize =
            sp(
                11f
            )


        dayPaint.textAlign =
            Paint.Align.CENTER
    }


    // =====================================================
    // VALUE FORMATTER
    // =====================================================

    private fun formatValue(
        value: Int
    ): String {


        return when {


            value >= 10000 ->

                String.format(
                    Locale.getDefault(),
                    "%.0fK",
                    value /
                            1000f
                )


            value >= 1000 ->

                String.format(
                    Locale.getDefault(),
                    "%.1fK",
                    value /
                            1000f
                )
                    .replace(
                        ".0K",
                        "K"
                    )


            else ->

                value.toString()
        }
    }


    // =====================================================
    // DP / SP
    // =====================================================

    private fun dp(
        value: Float
    ): Float {


        return value *
                resources
                    .displayMetrics
                    .density
    }


    private fun sp(
        value: Float
    ): Float {


        return value *
                resources
                    .displayMetrics
                    .scaledDensity
    }
}


