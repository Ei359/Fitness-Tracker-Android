package com.example.fitlifecoach

import androidx.annotation.DrawableRes


// =========================================================
// ACTION
// =========================================================

sealed class WorkoutAction {

    data class Guide(
        val workoutType: String
    ) : WorkoutAction()


    object Outdoor :
        WorkoutAction()
}


// =========================================================
// PARENT CLASS
// =========================================================

abstract class WorkoutOption(

    val title: String,

    val description: String,

    val details: String,

    @DrawableRes
    val imageRes: Int,

    val buttonText: String
) {

    abstract fun action():
            WorkoutAction
}


// =========================================================
// INHERITANCE EXAMPLE 1
// =========================================================

class FullBodyWorkoutOption :
    WorkoutOption(

        title =
            "Full Body Training",

        description =
            "Train multiple muscle groups in one balanced session.",

        details =
            "30 min • Intermediate • Est. 210 kcal",

        imageRes =
            R.drawable.workout_full_body,

        buttonText =
            "Start Guided Workout"
    ) {

    override fun action():
            WorkoutAction {

        return WorkoutAction.Guide(
            WorkoutGuideActivity.WORKOUT_FULL_BODY
        )
    }
}


// =========================================================
// INHERITANCE EXAMPLE 2
// =========================================================

class CardioWorkoutOption :
    WorkoutOption(

        title =
            "Cardio Burn",

        description =
            "A faster workout focused on endurance and conditioning.",

        details =
            "25 min • Intermediate • Est. 180 kcal",

        imageRes =
            R.drawable.workout_cardio,

        buttonText =
            "Start Guided Workout"
    ) {

    override fun action():
            WorkoutAction {

        return WorkoutAction.Guide(
            WorkoutGuideActivity.WORKOUT_CARDIO
        )
    }
}


// =========================================================
// INHERITANCE EXAMPLE 3
// =========================================================

class CoreWorkoutOption :
    WorkoutOption(

        title =
            "Core & Mobility",

        description =
            "A lighter session for your core, balance and mobility.",

        details =
            "20 min • Beginner • Est. 100 kcal",

        imageRes =
            R.drawable.workout_core,

        buttonText =
            "Start Guided Workout"
    ) {

    override fun action():
            WorkoutAction {

        return WorkoutAction.Guide(
            WorkoutGuideActivity.WORKOUT_CORE
        )
    }
}


// =========================================================
// INHERITANCE EXAMPLE 4
// =========================================================

class StrengthWorkoutOption :
    WorkoutOption(

        title =
            "Strength Training",

        description =
            "Build strength with controlled resistance exercises.",

        details =
            "35 min • Intermediate • Est. 240 kcal",

        imageRes =
            R.drawable.workout_strength,

        buttonText =
            "Start Guided Workout"
    ) {

    override fun action():
            WorkoutAction {

        return WorkoutAction.Guide(
            WorkoutGuideActivity.WORKOUT_STRENGTH
        )
    }
}


// =========================================================
// INHERITANCE EXAMPLE 5
// =========================================================

class OutdoorWorkoutOption :
    WorkoutOption(

        title =
            "Outdoor Activity",

        description =
            "Track walking, running or cycling with GPS.",

        details =
            "GPS • Walking • Running • Cycling",

        imageRes =
            R.drawable.workout_outdoor,

        buttonText =
            "Open Map Tracker"
    ) {

    override fun action():
            WorkoutAction {

        return WorkoutAction.Outdoor
    }
}