package com.example.fitlifecoach

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


data class MealEntry(
    val id: Long,
    val name: String,
    val type: String,
    val calories: Int,
    val timestamp: Long
)


data class MealDaySummary(
    val count: Int,
    val calories: Int
)


object MealStorage {

    private const val PREFS_NAME =
        "FitLifePrefs"

    private const val KEY_HISTORY =
        "meal_history_json"

    private const val KEY_MIGRATION_DONE =
        "meal_history_migration_done"


    /*
     * Your old Log Meal page used these three keys.
     *
     * They are kept for migration so an existing meal
     * is not suddenly lost after updating the app.
     */
    private const val LEGACY_NAME =
        "last_meal_name"

    private const val LEGACY_TYPE =
        "last_meal_type"

    private const val LEGACY_CALORIES =
        "last_meal_calories"


    /*
     * SharedPreferences is fine for this student project,
     * but do not allow the JSON string to grow forever.
     */
    private const val MAX_SAVED_MEALS =
        200


    // =====================================================
    // GET ALL MEALS
    // =====================================================

    fun getAll(
        context: Context
    ): List<MealEntry> {

        migrateLegacyMealIfNeeded(
            context
        )


        val preferences =
            context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )


        val rawJson =
            preferences.getString(
                KEY_HISTORY,
                "[]"
            ) ?: "[]"


        return try {

            val array =
                JSONArray(
                    rawJson
                )


            buildList {

                for (
                index in 0 until array.length()
                ) {

                    val item =
                        array.optJSONObject(
                            index
                        )
                            ?: continue


                    val name =
                        item
                            .optString(
                                "name"
                            )
                            .trim()


                    val type =
                        item
                            .optString(
                                "type"
                            )
                            .trim()
                            .ifBlank {
                                "Meal"
                            }


                    val calories =
                        item.optInt(
                            "calories",
                            0
                        )


                    val timestamp =
                        item.optLong(
                            "timestamp",
                            0L
                        )


                    val id =
                        item.optLong(
                            "id",
                            timestamp
                        )


                    if (
                        name.isNotEmpty() &&
                        calories > 0 &&
                        timestamp > 0L
                    ) {

                        add(
                            MealEntry(
                                id = id,
                                name = name,
                                type = type,
                                calories = calories,
                                timestamp = timestamp
                            )
                        )
                    }
                }
            }
                .sortedByDescending {
                    it.timestamp
                }

        } catch (
            _: Exception
        ) {

            emptyList()
        }
    }


    // =====================================================
    // ADD MEAL
    // =====================================================

    fun add(
        context: Context,
        name: String,
        type: String,
        calories: Int
    ): MealEntry {

        val now =
            System.currentTimeMillis()


        val entry =
            MealEntry(
                id = now,
                name = name.trim(),
                type =
                    type
                        .trim()
                        .ifBlank {
                            "Meal"
                        },
                calories = calories,
                timestamp = now
            )


        val updatedMeals =
            (
                    listOf(
                        entry
                    ) +
                            getAll(
                                context
                            )
                    )
                .sortedByDescending {
                    it.timestamp
                }
                .take(
                    MAX_SAVED_MEALS
                )


        saveAll(
            context,
            updatedMeals
        )


        return entry
    }


    // =====================================================
    // REMOVE ONE MEAL
    // =====================================================

    fun remove(
        context: Context,
        id: Long
    ) {

        val updatedMeals =
            getAll(
                context
            )
                .filterNot {
                    it.id == id
                }


        saveAll(
            context,
            updatedMeals
        )
    }


    // =====================================================
    // TODAY'S SUMMARY
    // =====================================================

    fun getTodaySummary(
        context: Context
    ): MealDaySummary {

        val today =
            dayKey(
                System.currentTimeMillis()
            )


        val todayMeals =
            getAll(
                context
            )
                .filter {
                    dayKey(
                        it.timestamp
                    ) == today
                }


        return MealDaySummary(
            count =
                todayMeals.size,

            calories =
                todayMeals.sumOf {
                    it.calories
                }
        )
    }


    // =====================================================
    // SAVE HISTORY
    // =====================================================

    private fun saveAll(
        context: Context,
        meals: List<MealEntry>
    ) {

        val array =
            JSONArray()


        meals
            .sortedByDescending {
                it.timestamp
            }
            .take(
                MAX_SAVED_MEALS
            )
            .forEach { meal ->

                array.put(

                    JSONObject()
                        .apply {

                            put(
                                "id",
                                meal.id
                            )

                            put(
                                "name",
                                meal.name
                            )

                            put(
                                "type",
                                meal.type
                            )

                            put(
                                "calories",
                                meal.calories
                            )

                            put(
                                "timestamp",
                                meal.timestamp
                            )
                        }
                )
            }


        val preferences =
            context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )


        val editor =
            preferences
                .edit()
                .putString(
                    KEY_HISTORY,
                    array.toString()
                )


        /*
         * Keep old latest-meal fields updated too.
         *
         * This means an older screen/build that still
         * expects last_meal_name will continue to work.
         */
        val latestMeal =
            meals.maxByOrNull {
                it.timestamp
            }


        if (
            latestMeal != null
        ) {

            editor.putString(
                LEGACY_NAME,
                latestMeal.name
            )

            editor.putString(
                LEGACY_TYPE,
                latestMeal.type
            )

            editor.putInt(
                LEGACY_CALORIES,
                latestMeal.calories
            )

        } else {

            editor.remove(
                LEGACY_NAME
            )

            editor.remove(
                LEGACY_TYPE
            )

            editor.remove(
                LEGACY_CALORIES
            )
        }


        editor.apply()
    }


    // =====================================================
    // MIGRATE OLD "RECENT MEAL"
    // =====================================================

    private fun migrateLegacyMealIfNeeded(
        context: Context
    ) {

        val preferences =
            context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )


        if (
            preferences.getBoolean(
                KEY_MIGRATION_DONE,
                false
            )
        ) {

            return
        }


        val currentHistory =
            preferences.getString(
                KEY_HISTORY,
                null
            )


        if (
            currentHistory.isNullOrBlank() ||
            currentHistory == "[]"
        ) {

            val oldName =
                preferences
                    .getString(
                        LEGACY_NAME,
                        null
                    )
                    ?.trim()


            val oldType =
                preferences
                    .getString(
                        LEGACY_TYPE,
                        "Meal"
                    )
                    ?.trim()
                    .orEmpty()


            val oldCalories =
                preferences.getInt(
                    LEGACY_CALORIES,
                    0
                )


            if (
                !oldName.isNullOrBlank() &&
                oldCalories > 0
            ) {

                val now =
                    System.currentTimeMillis()


                val array =
                    JSONArray()
                        .put(

                            JSONObject()
                                .apply {

                                    put(
                                        "id",
                                        now
                                    )

                                    put(
                                        "name",
                                        oldName
                                    )

                                    put(
                                        "type",
                                        oldType.ifBlank {
                                            "Meal"
                                        }
                                    )

                                    put(
                                        "calories",
                                        oldCalories
                                    )

                                    put(
                                        "timestamp",
                                        now
                                    )
                                }
                        )


                preferences
                    .edit()
                    .putString(
                        KEY_HISTORY,
                        array.toString()
                    )
                    .apply()
            }
        }


        preferences
            .edit()
            .putBoolean(
                KEY_MIGRATION_DONE,
                true
            )
            .apply()
    }


    // =====================================================
    // DATE KEY
    // =====================================================

    private fun dayKey(
        timestamp: Long
    ): String {

        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )
            .format(
                Date(
                    timestamp
                )
            )
    }
}