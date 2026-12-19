package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ResetPasswordActivity :
    BaseActivity() {


    private lateinit var newPasswordLayout:
            TextInputLayout

    private lateinit var confirmPasswordLayout:
            TextInputLayout

    private lateinit var newPasswordInput:
            TextInputEditText

    private lateinit var confirmPasswordInput:
            TextInputEditText

    private lateinit var resetButton:
            AppCompatButton


    private lateinit var email:
            String

    private lateinit var resetToken:
            String


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_reset_password
        )


        email =
            intent.getStringExtra(
                EXTRA_EMAIL
            )
                .orEmpty()


        resetToken =
            intent.getStringExtra(
                EXTRA_RESET_TOKEN
            )
                .orEmpty()


        newPasswordLayout =
            findViewById(
                R.id.resetNewPasswordLayout
            )


        confirmPasswordLayout =
            findViewById(
                R.id.resetConfirmPasswordLayout
            )


        newPasswordInput =
            findViewById(
                R.id.resetNewPasswordInput
            )


        confirmPasswordInput =
            findViewById(
                R.id.resetConfirmPasswordInput
            )


        resetButton =
            findViewById(
                R.id.confirmResetPasswordButton
            )


        resetButton
            .setOnClickListener {

                validateForm()
            }
    }


    private fun validateForm() {


        newPasswordLayout.error =
            null


        confirmPasswordLayout.error =
            null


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


            newPassword.isEmpty() -> {

                newPasswordLayout.error =
                    "Enter a new password"

                newPasswordInput.requestFocus()
            }


            newPassword.length < 6 -> {

                newPasswordLayout.error =
                    "Password must be at least 6 characters"

                newPasswordInput.requestFocus()
            }


            confirmPassword.isEmpty() -> {

                confirmPasswordLayout.error =
                    "Confirm your password"

                confirmPasswordInput.requestFocus()
            }


            newPassword != confirmPassword -> {

                confirmPasswordLayout.error =
                    "Passwords do not match"

                confirmPasswordInput.requestFocus()
            }


            else -> {

                resetPassword(
                    newPassword
                )
            }
        }
    }


    private fun resetPassword(
        newPassword: String
    ) {


        if (
            email.isBlank() ||
            resetToken.isBlank()
        ) {

            Toast.makeText(
                this,
                "Reset session is invalid. Please start again.",
                Toast.LENGTH_LONG
            )
                .show()


            return
        }


        resetButton.isEnabled =
            false


        resetButton.text =
            "Updating..."


        val request =
            ResetPasswordRequest(
                email = email,
                resetToken = resetToken,
                newPassword = newPassword
            )


        RetrofitClient
            .apiService
            .resetForgottenPassword(
                request
            )
            .enqueue(

                object :
                    Callback<ResetPasswordResponse> {


                    override fun onResponse(
                        call: Call<ResetPasswordResponse>,
                        response: Response<ResetPasswordResponse>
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
                                    this@ResetPasswordActivity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                )
                                    .show()


                                val intent =
                                    Intent(
                                        this@ResetPasswordActivity,
                                        LoginActivity::class.java
                                    )


                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK


                                startActivity(
                                    intent
                                )


                                finish()


                            } else {


                                Toast.makeText(
                                    this@ResetPasswordActivity,
                                    result?.message
                                        ?: "Unable to reset password",
                                    Toast.LENGTH_LONG
                                )
                                    .show()
                            }


                        } else {


                            Toast.makeText(
                                this@ResetPasswordActivity,
                                readErrorMessage(
                                    response
                                ),
                                Toast.LENGTH_LONG
                            )
                                .show()
                        }
                    }


                    override fun onFailure(
                        call: Call<ResetPasswordResponse>,
                        t: Throwable
                    ) {


                        restoreButton()


                        Toast.makeText(
                            this@ResetPasswordActivity,
                            getString(
                                R.string.connection_error
                            ),
                            Toast.LENGTH_LONG
                        )
                            .show()
                    }
                }
            )
    }


    private fun restoreButton() {


        resetButton.isEnabled =
            true


        resetButton.text =
            "Reset Password"
    }


    private fun readErrorMessage(
        response: Response<ResetPasswordResponse>
    ): String {


        return try {


            val body =
                response
                    .errorBody()
                    ?.string()


            if (
                body.isNullOrBlank()
            ) {

                "Unable to reset password"

            } else {

                JSONObject(
                    body
                )
                    .optString(
                        "message",
                        "Unable to reset password"
                    )
            }


        } catch (
            _: Exception
        ) {

            "Unable to reset password"
        }
    }


    companion object {


        const val EXTRA_EMAIL =
            "reset_email"


        const val EXTRA_RESET_TOKEN =
            "reset_token"
    }
}