package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.edit
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)


        // =========================================================
        // VIEWS
        // =========================================================

        val emailInput =
            findViewById<EditText>(
                R.id.emailInput
            )

        val passwordInput =
            findViewById<EditText>(
                R.id.passwordInput
            )

        val passwordToggle =
            findViewById<ImageButton>(
                R.id.passwordToggle
            )

        val forgotPassword =
            findViewById<TextView>(
                R.id.forgotPassword
            )

        forgotPassword.setOnClickListener {

            val intent =
                Intent(
                    this,
                    ForgotPasswordActivity::class.java
                )

            startActivity(intent)
        }

        val loginButton =
            findViewById<AppCompatButton>(
                R.id.loginButton
            )

        val registerText =
            findViewById<TextView>(
                R.id.registerText
            )


        // =========================================================
        // PASSWORD SHOW / HIDE
        // =========================================================

        setupPasswordToggle(
            passwordInput,
            passwordToggle
        )


        // =========================================================
        // LOGIN BUTTON
        // =========================================================

        loginButton.setOnClickListener {

            // Clear previous errors

            emailInput.error = null
            passwordInput.error = null


            val email =
                emailInput
                    .text
                    .toString()
                    .trim()


            val password =
                passwordInput
                    .text
                    .toString()


            when {

                // =================================================
                // EMAIL EMPTY
                // =================================================

                email.isEmpty() -> {

                    emailInput.error =
                        getString(
                            R.string.enter_email
                        )

                    emailInput.requestFocus()
                }


                // =================================================
                // INVALID EMAIL
                // =================================================

                !Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches() -> {

                    emailInput.error =
                        getString(
                            R.string.invalid_email
                        )

                    emailInput.requestFocus()
                }


                // =================================================
                // PASSWORD EMPTY
                // =================================================

                password.isEmpty() -> {

                    passwordInput.error =
                        getString(
                            R.string.enter_password
                        )

                    passwordInput.requestFocus()
                }


                // =================================================
                // VALID FORM
                // =================================================

                else -> {

                    loginUser(
                        email = email,
                        password = password,
                        button = loginButton
                    )
                }
            }
        }


        // =========================================================
        // FORGOT PASSWORD
        // =========================================================

        forgotPassword.setOnClickListener {

            val intent =
                Intent(
                    this,
                    ForgotPasswordActivity::class.java
                )

            startActivity(intent)
        }


        // =========================================================
        // CREATE ACCOUNT
        // =========================================================

        registerText.setOnClickListener {

            val intent =
                Intent(
                    this,
                    RegisterActivity::class.java
                )

            startActivity(intent)
        }
    }


    // =============================================================
    // LOGIN USER THROUGH PHP + MYSQL
    // =============================================================

    private fun loginUser(
        email: String,
        password: String,
        button: AppCompatButton
    ) {

        // =========================================================
        // PREVENT DOUBLE CLICK
        // =========================================================

        button.isEnabled = false

        button.text =
            getString(
                R.string.logging_in
            )


        // =========================================================
        // CREATE REQUEST
        // =========================================================

        val request =
            LoginRequest(
                email = email,
                password = password
            )


        // =========================================================
        // CALL PHP API
        // =========================================================

        RetrofitClient
            .apiService
            .loginUser(request)
            .enqueue(

                object : Callback<LoginResponse> {


                    // =================================================
                    // SERVER RESPONSE
                    // =================================================

                    override fun onResponse(
                        call: Call<LoginResponse>,
                        response: Response<LoginResponse>
                    ) {

                        // Restore login button

                        button.isEnabled = true

                        button.text =
                            getString(
                                R.string.login
                            )


                        // =================================================
                        // HTTP SUCCESS
                        // =================================================

                        if (response.isSuccessful) {

                            val result =
                                response.body()


                            if (
                                result != null &&
                                result.success &&
                                result.user != null
                            ) {

                                val user =
                                    result.user


                                // =================================================
                                // SAVE USER SESSION
                                // =================================================

                                val preferences =
                                    getSharedPreferences(
                                        "FitLifePrefs",
                                        MODE_PRIVATE
                                    )


                                preferences.edit {

                                    putInt(
                                        "user_id",
                                        user.id
                                    )

                                    putString(
                                        "user_name",
                                        user.fullName
                                    )

                                    putString(
                                        "user_email",
                                        user.email
                                    )

                                    putBoolean(
                                        "is_logged_in",
                                        true
                                    )
                                }


                                // =================================================
                                // SUCCESS MESSAGE
                                // =================================================

                                Toast.makeText(
                                    this@LoginActivity,
                                    result.message,
                                    Toast.LENGTH_SHORT
                                ).show()


                                // =================================================
                                // OPEN HOME
                                // =================================================

                                val intent =
                                    Intent(
                                        this@LoginActivity,
                                        HomeActivity::class.java
                                    )


                                intent.putExtra(
                                    "USER_NAME",
                                    user.fullName
                                )


                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK


                                startActivity(intent)

                                finish()

                            } else {

                                // =================================================
                                // WRONG EMAIL / PASSWORD
                                // =================================================

                                Toast.makeText(
                                    this@LoginActivity,
                                    result?.message
                                        ?: getString(
                                            R.string.login_failed
                                        ),
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } else {

                            // =================================================
                            // PHP ERROR
                            // =================================================

                            val errorMessage =
                                getServerErrorMessage(
                                    response
                                )


                            Toast.makeText(
                                this@LoginActivity,
                                errorMessage,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }


                    // =================================================
                    // CONNECTION FAILURE
                    // =================================================

                    override fun onFailure(
                        call: Call<LoginResponse>,
                        t: Throwable
                    ) {

                        button.isEnabled = true

                        button.text =
                            getString(
                                R.string.login
                            )


                        Toast.makeText(
                            this@LoginActivity,
                            getString(
                                R.string.connection_error
                            ),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )
    }


    // =============================================================
    // READ ERROR MESSAGE FROM PHP
    // =============================================================

    private fun getServerErrorMessage(
        response: Response<LoginResponse>
    ): String {

        return try {

            val errorBody =
                response
                    .errorBody()
                    ?.string()


            if (!errorBody.isNullOrBlank()) {

                val jsonObject =
                    JSONObject(
                        errorBody
                    )


                jsonObject.optString(
                    "message",
                    getString(
                        R.string.login_failed
                    )
                )

            } else {

                getString(
                    R.string.login_failed
                )
            }

        } catch (_: Exception) {

            getString(
                R.string.login_failed
            )
        }
    }


    // =============================================================
    // PASSWORD SHOW / HIDE
    // =============================================================

    private fun setupPasswordToggle(
        editText: EditText,
        toggleButton: ImageButton
    ) {

        var passwordVisible = false


        toggleButton.setOnClickListener {

            passwordVisible =
                !passwordVisible


            val cursorPosition =
                editText.selectionStart


            if (passwordVisible) {

                // Show password

                editText.inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD


                toggleButton.setImageResource(
                    R.drawable.ic_visibility_off
                )


                toggleButton.contentDescription =
                    getString(
                        R.string.hide_password
                    )

            } else {

                // Hide password

                editText.inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_PASSWORD


                toggleButton.setImageResource(
                    R.drawable.ic_visibility
                )


                toggleButton.contentDescription =
                    getString(
                        R.string.show_password
                    )
            }


            // Keep cursor at same position

            editText.setSelection(
                cursorPosition.coerceAtLeast(0)
            )
        }
    }
}