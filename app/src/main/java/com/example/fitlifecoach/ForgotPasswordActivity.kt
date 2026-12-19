package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ForgotPasswordActivity : BaseActivity() {


    private lateinit var emailInput:
            EditText

    private lateinit var resetButton:
            AppCompatButton

    private lateinit var backToLogin:
            TextView

    private lateinit var resetStatusText:
            TextView


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_forgot_password
        )


        bindViews()

        setupListeners()
    }


    private fun bindViews() {


        emailInput =
            findViewById(
                R.id.resetEmailInput
            )


        resetButton =
            findViewById(
                R.id.resetPasswordButton
            )


        backToLogin =
            findViewById(
                R.id.backToLoginText
            )


        resetStatusText =
            findViewById(
                R.id.resetStatusText
            )
    }


    private fun setupListeners() {


        resetButton
            .setOnClickListener {

                validateEmail()
            }


        backToLogin
            .setOnClickListener {

                finish()
            }
    }


    private fun validateEmail() {


        emailInput.error =
            null


        resetStatusText.visibility =
            View.GONE


        val email =
            emailInput
                .text
                .toString()
                .trim()


        when {


            email.isEmpty() -> {

                emailInput.error =
                    getString(
                        R.string.enter_email
                    )

                emailInput.requestFocus()
            }


            !Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches() -> {

                emailInput.error =
                    getString(
                        R.string.invalid_email
                    )

                emailInput.requestFocus()
            }


            else -> {

                requestPasswordReset(
                    email
                )
            }
        }
    }


    private fun requestPasswordReset(
        email: String
    ) {


        resetButton.isEnabled =
            false


        resetButton.text =
            "Sending..."


        resetStatusText.visibility =
            View.VISIBLE


        resetStatusText.text =
            "Please wait..."


        val request =
            ForgotPasswordRequest(
                email = email
            )


        RetrofitClient
            .apiService
            .forgotPassword(
                request
            )
            .enqueue(

                object :
                    Callback<ForgotPasswordResponse> {


                    override fun onResponse(
                        call: Call<ForgotPasswordResponse>,
                        response: Response<ForgotPasswordResponse>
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


                                val intent =
                                    Intent(
                                        this@ForgotPasswordActivity,
                                        VerifyOtpActivity::class.java
                                    )


                                intent.putExtra(
                                    VerifyOtpActivity.EXTRA_EMAIL,
                                    email
                                )


                                /*
                                 * Development/testing only.
                                 *
                                 * When real email sending is enabled,
                                 * debugOtp will be null.
                                 */
                                if (
                                    !result.debugOtp.isNullOrBlank()
                                ) {

                                    intent.putExtra(
                                        VerifyOtpActivity.EXTRA_DEBUG_OTP,
                                        result.debugOtp
                                    )
                                }


                                Toast.makeText(
                                    this@ForgotPasswordActivity,
                                    result.message,
                                    Toast.LENGTH_LONG
                                )
                                    .show()


                                startActivity(
                                    intent
                                )


                            } else {


                                showStatus(
                                    result?.message
                                        ?: "Unable to reset password"
                                )
                            }


                        } else {


                            showStatus(
                                readErrorMessage(
                                    response
                                )
                            )
                        }
                    }


                    override fun onFailure(
                        call: Call<ForgotPasswordResponse>,
                        t: Throwable
                    ) {


                        restoreButton()


                        showStatus(
                            getString(
                                R.string.connection_error
                            )
                        )
                    }
                }
            )
    }


    private fun showStatus(
        message: String
    ) {


        resetStatusText.visibility =
            View.VISIBLE


        resetStatusText.text =
            message
    }


    private fun restoreButton() {


        resetButton.isEnabled =
            true


        resetButton.text =
            getString(
                R.string.reset_password
            )
    }


    private fun readErrorMessage(
        response: Response<ForgotPasswordResponse>
    ): String {


        return try {


            val body =
                response
                    .errorBody()
                    ?.string()


            if (
                body.isNullOrBlank()
            ) {

                "Unable to process reset request"

            } else {

                JSONObject(
                    body
                )
                    .optString(
                        "message",
                        "Unable to process reset request"
                    )
            }


        } catch (
            _: Exception
        ) {

            "Unable to process reset request"
        }
    }
}