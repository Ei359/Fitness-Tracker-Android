package com.example.fitlifecoach

import android.os.Bundle
import android.widget.Toast
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ChangePasswordActivity :
    BaseActivity() {


    // =====================================================
    // UI
    // =====================================================

    private lateinit var currentPasswordLayout:
            TextInputLayout

    private lateinit var newPasswordLayout:
            TextInputLayout

    private lateinit var confirmPasswordLayout:
            TextInputLayout


    private lateinit var currentPasswordInput:
            TextInputEditText

    private lateinit var newPasswordInput:
            TextInputEditText

    private lateinit var confirmPasswordInput:
            TextInputEditText


    private lateinit var changePasswordButton:
            MaterialButton


    // =====================================================
    // PREFERENCES
    // =====================================================

    private val preferences by lazy {

        getSharedPreferences(
            "FitLifePrefs",
            MODE_PRIVATE
        )
    }


    // =====================================================
    // CREATE
    // =====================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_change_password
        )


        bindViews()

        setupListeners()
    }


    // =====================================================
    // BIND
    // =====================================================

    private fun bindViews() {


        currentPasswordLayout =
            findViewById(
                R.id.currentPasswordLayout
            )


        newPasswordLayout =
            findViewById(
                R.id.newPasswordLayout
            )


        confirmPasswordLayout =
            findViewById(
                R.id.confirmPasswordLayout
            )


        currentPasswordInput =
            findViewById(
                R.id.currentPasswordInput
            )


        newPasswordInput =
            findViewById(
                R.id.newPasswordInput
            )


        confirmPasswordInput =
            findViewById(
                R.id.confirmPasswordInput
            )


        changePasswordButton =
            findViewById(
                R.id.changePasswordButton
            )
    }


    // =====================================================
    // LISTENERS
    // =====================================================

    private fun setupListeners() {


        findViewById<MaterialToolbar>(
            R.id.changePasswordToolbar
        )
            .setNavigationOnClickListener {

                finish()
            }


        changePasswordButton
            .setOnClickListener {

                validateForm()
            }
    }


    // =====================================================
    // VALIDATE
    // =====================================================

    private fun validateForm() {


        clearErrors()


        /*
         * Do not trim passwords.
         * A password may legitimately contain spaces.
         */
        val currentPassword =
            currentPasswordInput
                .text
                ?.toString()
                .orEmpty()


        val newPassword =
            newPasswordInput
                .text
                ?.toString()
                .orEmpty()


        val confirmPassword =
            confirmPasswordInput
                .text
                ?.toString()
                .orEmpty()


        when {


            currentPassword.isEmpty() -> {

                currentPasswordLayout.error =
                    "Enter your current password"


                currentPasswordInput
                    .requestFocus()
            }


            newPassword.isEmpty() -> {

                newPasswordLayout.error =
                    "Enter your new password"


                newPasswordInput
                    .requestFocus()
            }


            newPassword.length < 6 -> {

                newPasswordLayout.error =
                    "Password must be at least 6 characters"


                newPasswordInput
                    .requestFocus()
            }


            newPassword == currentPassword -> {

                newPasswordLayout.error =
                    "New password must be different from current password"


                newPasswordInput
                    .requestFocus()
            }


            confirmPassword.isEmpty() -> {

                confirmPasswordLayout.error =
                    "Confirm your new password"


                confirmPasswordInput
                    .requestFocus()
            }


            newPassword != confirmPassword -> {

                confirmPasswordLayout.error =
                    "Passwords do not match"


                confirmPasswordInput
                    .requestFocus()
            }


            else -> {

                changePassword(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
            }
        }
    }


    // =====================================================
    // API
    // =====================================================

    private fun changePassword(
        currentPassword: String,
        newPassword: String
    ) {


        val userId =
            preferences.getInt(
                "user_id",
                -1
            )


        if (
            userId <= 0
        ) {

            Toast.makeText(
                this,
                "Please log in again.",
                Toast.LENGTH_LONG
            )
                .show()


            return
        }


        changePasswordButton.isEnabled =
            false


        changePasswordButton.text =
            "Updating..."


        val request =
            ChangePasswordRequest(

                userId =
                    userId,

                currentPassword =
                    currentPassword,

                newPassword =
                    newPassword
            )


        RetrofitClient
            .apiService
            .changePassword(
                request
            )
            .enqueue(

                object :
                    Callback<ChangePasswordResponse> {


                    override fun onResponse(
                        call: Call<ChangePasswordResponse>,
                        response: Response<ChangePasswordResponse>
                    ) {


                        restoreButton()


                        if (
                            response.isSuccessful
                        ) {

                            val result =
                                response.body()


                            if (
                                result != null &&
                                result.success
                            ) {

                                Toast.makeText(
                                    this@ChangePasswordActivity,
                                    result.message.ifBlank {
                                        "Password changed successfully"
                                    },
                                    Toast.LENGTH_LONG
                                )
                                    .show()


                                finish()

                            } else {

                                Toast.makeText(
                                    this@ChangePasswordActivity,
                                    result?.message
                                        ?: "Unable to change password",
                                    Toast.LENGTH_LONG
                                )
                                    .show()
                            }

                        } else {

                            Toast.makeText(
                                this@ChangePasswordActivity,
                                readErrorMessage(
                                    response
                                ),
                                Toast.LENGTH_LONG
                            )
                                .show()
                        }
                    }


                    override fun onFailure(
                        call: Call<ChangePasswordResponse>,
                        t: Throwable
                    ) {


                        restoreButton()


                        Toast.makeText(
                            this@ChangePasswordActivity,
                            "Cannot connect to the server.",
                            Toast.LENGTH_LONG
                        )
                            .show()
                    }
                }
            )
    }


    // =====================================================
    // SERVER ERROR MESSAGE
    // =====================================================

    private fun readErrorMessage(
        response: Response<ChangePasswordResponse>
    ): String {


        return try {


            val body =
                response
                    .errorBody()
                    ?.string()


            if (
                body.isNullOrBlank()
            ) {

                "Unable to change password"

            } else {

                JSONObject(
                    body
                )
                    .optString(
                        "message",
                        "Unable to change password"
                    )
            }


        } catch (
            _: Exception
        ) {

            "Unable to change password"
        }
    }


    // =====================================================
    // CLEAR ERRORS
    // =====================================================

    private fun clearErrors() {


        currentPasswordLayout.error =
            null


        newPasswordLayout.error =
            null


        confirmPasswordLayout.error =
            null
    }


    // =====================================================
    // RESTORE BUTTON
    // =====================================================

    private fun restoreButton() {


        changePasswordButton.isEnabled =
            true


        changePasswordButton.text =
            "Change Password"
    }
}