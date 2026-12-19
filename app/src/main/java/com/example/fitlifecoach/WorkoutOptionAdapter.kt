package com.example.fitlifecoach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton


class WorkoutOptionAdapter(

    private val workouts:
    List<WorkoutOption>,

    private val onWorkoutClick:
        (WorkoutOption) -> Unit

) : RecyclerView.Adapter<
        WorkoutOptionAdapter.WorkoutViewHolder
        >() {


    // =====================================================
    // CREATE VIEW
    // =====================================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkoutViewHolder {

        val view =
            LayoutInflater
                .from(parent.context)
                .inflate(
                    R.layout.item_workout_option,
                    parent,
                    false
                )

        return WorkoutViewHolder(
            view
        )
    }


    // =====================================================
    // BIND DATA
    // =====================================================

    override fun onBindViewHolder(
        holder: WorkoutViewHolder,
        position: Int
    ) {

        val workout =
            workouts[position]

        holder.workoutImage
            .setImageResource(
                workout.imageRes
            )

        holder.workoutTitle.text =
            workout.title

        holder.workoutDescription.text =
            workout.description

        holder.workoutDetails.text =
            workout.details

        holder.startButton.text =
            workout.buttonText


        holder.startButton
            .setOnClickListener {

                onWorkoutClick(
                    workout
                )
            }


        holder.itemView
            .setOnClickListener {

                onWorkoutClick(
                    workout
                )
            }
    }


    // =====================================================
    // NUMBER OF ITEMS
    // =====================================================

    override fun getItemCount():
            Int {

        return workouts.size
    }


    // =====================================================
    // VIEW HOLDER
    // =====================================================

    class WorkoutViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(
        itemView
    ) {

        val workoutImage:
                ImageView =
            itemView.findViewById(
                R.id.workoutOptionImage
            )


        val workoutTitle:
                TextView =
            itemView.findViewById(
                R.id.workoutOptionTitle
            )


        val workoutDescription:
                TextView =
            itemView.findViewById(
                R.id.workoutOptionDescription
            )


        val workoutDetails:
                TextView =
            itemView.findViewById(
                R.id.workoutOptionDetails
            )


        val startButton:
                MaterialButton =
            itemView.findViewById(
                R.id.workoutOptionButton
            )
    }
}