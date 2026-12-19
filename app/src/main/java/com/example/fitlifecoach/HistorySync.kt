package com.example.fitlifecoach

import android.content.SharedPreferences
import android.util.Log
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate

object HistorySync {

    private const val TAG =
        "HISTORY_SYNC"


    // =========================================================
    // SAVE DAILY STEPS
    // =========================================================

    fun saveSteps(
        preferences: SharedPreferences,
        steps: Int,
        context: ProgressActivity
    ) {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (userId <= 0) {

            Log.e(
                TAG,
                "Cannot save steps. user_id is missing."
            )

            return
        }


        val request =
            SaveStepsRequest(
                userId = userId,
                steps = steps,
                stepDate =
                    LocalDate
                        .now()
                        .toString()
            )


        RetrofitClient
            .apiService
            .saveStepsHistory(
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

                        if (
                            !response.isSuccessful
                        ) {

                            Log.e(
                                TAG,
                                "Steps HTTP error: ${response.code()}"
                            )

                            return
                        }


                        val result =
                            response.body()


                        if (
                            result?.success == true
                        ) {

                            Log.d(
                                TAG,
                                "Steps saved successfully"
                            )

                        } else {

                            Log.e(
                                TAG,
                                result?.message
                                    ?: "Unable to save steps"
                            )
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<HistoryActionResponse>,

                        t: Throwable
                    ) {

                        Log.e(
                            TAG,
                            "Steps connection error",
                            t
                        )
                    }
                }
            )
    }


    // =========================================================
    // SAVE / UPDATE WEIGHT
    // =========================================================

    fun saveWeight(
        preferences: SharedPreferences,
        weightKg: Float,
        clientTimestamp: Long,
        context: ProgressActivity
    ) {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (userId <= 0) {

            Log.e(
                TAG,
                "Cannot save weight. user_id is missing."
            )

            return
        }


        val request =
            SaveWeightRequest(
                userId = userId,
                weightKg = weightKg,
                clientTimestamp =
                    clientTimestamp
            )


        RetrofitClient
            .apiService
            .saveWeightHistory(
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

                        if (
                            !response.isSuccessful
                        ) {

                            Log.e(
                                TAG,
                                "Weight HTTP error: ${response.code()}"
                            )

                            return
                        }


                        val result =
                            response.body()


                        if (
                            result?.success == true
                        ) {

                            Log.d(
                                TAG,
                                "Weight saved successfully"
                            )

                        } else {

                            Log.e(
                                TAG,
                                result?.message
                                    ?: "Unable to save weight"
                            )
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<HistoryActionResponse>,

                        t: Throwable
                    ) {

                        Log.e(
                            TAG,
                            "Weight connection error",
                            t
                        )
                    }
                }
            )
    }


    // =========================================================
    // DELETE WEIGHT
    // =========================================================

    fun deleteWeight(
        preferences: SharedPreferences,
        clientTimestamp: Long,
        context: ProgressActivity
    ) {

        val userId =
            preferences.getInt(
                "user_id",
                0
            )


        if (userId <= 0) {

            Log.e(
                TAG,
                "Cannot delete weight. user_id is missing."
            )

            return
        }


        val request =
            DeleteWeightRequest(
                userId = userId,
                clientTimestamp =
                    clientTimestamp
            )


        RetrofitClient
            .apiService
            .deleteWeightHistory(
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

                        if (
                            !response.isSuccessful
                        ) {

                            Log.e(
                                TAG,
                                "Delete weight HTTP error: ${response.code()}"
                            )

                            return
                        }


                        val result =
                            response.body()


                        if (
                            result?.success == true
                        ) {

                            Log.d(
                                TAG,
                                "Weight deleted successfully"
                            )

                        } else {

                            Log.e(
                                TAG,
                                result?.message
                                    ?: "Unable to delete weight"
                            )
                        }
                    }


                    override fun onFailure(
                        call:
                        Call<HistoryActionResponse>,

                        t: Throwable
                    ) {

                        Log.e(
                            TAG,
                            "Delete weight connection error",
                            t
                        )
                    }
                }
            )
    }
}