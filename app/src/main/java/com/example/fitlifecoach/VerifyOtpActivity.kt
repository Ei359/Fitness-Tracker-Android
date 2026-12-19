package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class VerifyOtpActivity : BaseActivity() {


    private lateinit var otpInput:
            EditText

    private lateinit var verifyButton:
            AppCompatButton

    private lateinit var debugOtpText:
            TextView


    private lateinit var email:
            String


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_verify_otp
        )


        email =
            intent.getStringExtra(
                EXTRA_EMAIL
            )
                .orEmpty()


        val debugOtp =
            intent.getStringExtra(
                EXTRA_DEBUG_OTP
            )


        otpInput =
            findViewById(
                R.id.otpInput
            )


        verifyButton =
            findViewById(
                R.id.verifyOtpButton
            )


        debugOtpText =
            findViewById(
                R.id.debugOtpText
            )


        if (
            !debugOtp.isNullOrBlank()
        ) {

            debugOtpText.visibility =
                View.VISIBLE


            debugOtpText.text =
                "Testing OTP: $debugOtp"
        }


        findViewById<TextView>(
            R.id.otpDescriptionText
        )
            .text =
            "Enter the 6-digit code for $email"


        findViewById<TextView>(
            R.id.backFromOtpText
        )
            .setOnClickListener {

                finish()
            }


        verifyButton
            .setOnClickListener {

                verifyOtp()
            }
    }


    private fun verifyOtp() {


        otpInput.error =
            null


        val otp =
            otpInput
                .text
                .toString()
                .trim()


        if (
            otp.length != 6
        ) {

            otpInput.error =
                "Enter the 6-digit code"

            otpInput.requestFocus()

            return
        }


        verifyButton.isEnabled =
            false


        verifyButton.text =
            "Verifying..."


        RetrofitClient
            .apiService
            .verifyResetOtp(
                VerifyOtpRequest(
                    email = email,
                    otp = otp
                )
            )
            .enqueue(

                object :
                    Callback<VerifyOtpResponse> {


                    override fun onResponse(
                        call: Call<VerifyOtpResponse>,
                        response: Response<VerifyOtpResponse>
                    ) {


                        restoreButton()


                        if (
                            response.isSuccessful
                        ) {


                            val result =
                                response.body()


                            if (
                                result != null &&
                                result.success &&
                                !result.resetToken.isNullOrBlank()
                            ) {


                                val intent =
                                    Intent(
                                        this@VerifyOtpActivity,
                                        ResetPasswordActivity::class.java
                                    )


                                intent.putExtra(
                                    ResetPasswordActivity.EXTRA_EMAIL,
                                    email
                                )


                                intent.putExtra(
                                    ResetPasswordActivity.EXTRA_RESET_TOKEN,
                                    result.resetToken
                                )


                                startActivity(
                                    intent
                                )


                                finish()


                            } else {


                                Toast.makeText(
                                    this@VerifyOtpActivity,
                                    result?.message
                                        ?: "Invalid verification code",
                                    Toast.LENGTH_LONG
                                )
                                    .show()
                            }


                        } else {


                            Toast.makeText(
                                this@VerifyOtpActivity,
                                readErrorMessage(
                                    response
                                ),
                                Toast.LENGTH_LONG
                            )
                                .show()
                        }
                    }


                    override fun onFailure(
                        call: Call<VerifyOtpResponse>,
                        t: Throwable
                    ) {


                        restoreButton()


                        Toast.makeText(
                            this@VerifyOtpActivity,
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


        verifyButton.isEnabled =
            true


        verifyButton.text =
            "Verify Code"
    }


    private fun readErrorMessage(
        response: Response<VerifyOtpResponse>
    ): String {


        return try {


            val body =
                response
                    .errorBody()
                    ?.string()


            if (
                body.isNullOrBlank()
            ) {

                "Invalid verification code"

            } else {

                JSONObject(
                    body
                )
                    .optString(
                        "message",
                        "Invalid verification code"
                    )
            }


        } catch (
            _: Exception
        ) {

            "Invalid verification code"
        }
    }


    companion object {

        const val EXTRA_EMAIL =
            "reset_email"


        const val EXTRA_DEBUG_OTP =
            "debug_otp"
    }
}