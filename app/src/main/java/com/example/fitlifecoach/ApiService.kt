package com.example.fitlifecoach

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("forgot_password.php")
    fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Call<ForgotPasswordResponse>

    @GET("get_profile.php")
    fun getProfile(
        @Query("user_id")
        userId: Int
    ): Call<GetProfileResponse>

    @POST("update_profile.php")
    fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Call<UpdateProfileResponse>

    @POST("verify_reset_otp.php")
    fun verifyResetOtp(
        @Body request: VerifyOtpRequest
    ): Call<VerifyOtpResponse>


    @POST("reset_password.php")
    fun resetForgottenPassword(
        @Body request: ResetPasswordRequest
    ): Call<ResetPasswordResponse>

    @POST("change_password.php")
    fun changePassword(
        @Body request: ChangePasswordRequest
    ): Call<ChangePasswordResponse>

    @POST("register.php")
    fun registerUser(
        @Body request: RegisterRequest
    ): Call<RegisterResponse>

    @POST("login.php")
    fun loginUser(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @POST("save_workout.php")
    fun saveWorkout(
        @Body request: WorkoutRequest
    ): Call<WorkoutResponse>

    @GET("get_workouts.php")
    fun getWorkouts(
        @Query("user_id")
        userId: Int
    ): Call<WorkoutHistoryResponse>

    @POST("save_weight.php")
    fun saveWeightHistory(
        @Body request: SaveWeightRequest
    ): Call<HistoryActionResponse>

    @POST("delete_weight.php")
    fun deleteWeightHistory(
        @Body request: DeleteWeightRequest
    ): Call<HistoryActionResponse>

    @POST("save_steps.php")
    fun saveStepsHistory(
        @Body request: SaveStepsRequest
    ): Call<HistoryActionResponse>

    @GET("get_history.php")
    fun getAllHistory(
        @Query("user_id")
        userId: Int
    ): Call<HistoryResponse>

    @POST("delete_history.php")
    fun deleteHistory(
        @Body request: DeleteHistoryRequest
    ): Call<HistoryActionResponse>
}