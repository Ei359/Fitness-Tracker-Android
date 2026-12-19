package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class RegisterActivity : BaseActivity() {


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_register
        )


        // =====================================================
        // VIEWS
        // =====================================================

        val registerScrollView =
            findViewById<ScrollView>(
                R.id.registerScrollView
            )


        val registerContent =
            findViewById<LinearLayout>(
                R.id.registerContent
            )


        val nameInput =
            findViewById<EditText>(
                R.id.nameInput
            )


        val emailInput =
            findViewById<EditText>(
                R.id.emailInput
            )


        val passwordInput =
            findViewById<EditText>(
                R.id.passwordInput
            )


        val confirmPasswordInput =
            findViewById<EditText>(
                R.id.confirmPasswordInput
            )


        val passwordToggle =
            findViewById<ImageButton>(
                R.id.passwordToggle
            )


        val confirmPasswordToggle =
            findViewById<ImageButton>(
                R.id.confirmPasswordToggle
            )


        val createAccountButton =
            findViewById<AppCompatButton>(
                R.id.createAccountButton
            )


        val loginText =
            findViewById<TextView>(
                R.id.loginText
            )


        // =====================================================
        // KEYBOARD AUTO LIFT
        // =====================================================

        setupKeyboardLift(
            rootView = registerScrollView,
            contentView = registerContent,
            targetView = createAccountButton
        )


        // =====================================================
        // PASSWORD VISIBILITY
        // =====================================================

        setupPasswordToggle(
            editText = passwordInput,
            toggleButton = passwordToggle
        )


        setupPasswordToggle(
            editText = confirmPasswordInput,
            toggleButton = confirmPasswordToggle
        )


        // =====================================================
        // CREATE ACCOUNT
        // =====================================================

        createAccountButton
            .setOnClickListener {


                // Clear previous errors

                nameInput.error =
                    null


                emailInput.error =
                    null


                passwordInput.error =
                    null


                confirmPasswordInput.error =
                    null


                // -------------------------------------------------
                // READ VALUES
                // -------------------------------------------------

                val name =
                    nameInput
                        .text
                        .toString()
                        .trim()


                val email =
                    emailInput
                        .text
                        .toString()
                        .trim()


                val password =
                    passwordInput
                        .text
                        .toString()


                val confirmPassword =
                    confirmPasswordInput
                        .text
                        .toString()


                // -------------------------------------------------
                // VALIDATION
                // -------------------------------------------------

                when {


                    name.isEmpty() -> {


                        nameInput.error =
                            getString(
                                R.string.enter_name
                            )


                        nameInput.requestFocus()
                    }


                    email.isEmpty() -> {


                        emailInput.error =
                            getString(
                                R.string.enter_email
                            )


                        emailInput.requestFocus()
                    }


                    !Patterns.EMAIL_ADDRESS
                        .matcher(
                            email
                        )
                        .matches() -> {


                        emailInput.error =
                            getString(
                                R.string.invalid_email
                            )


                        emailInput.requestFocus()
                    }


                    password.isEmpty() -> {


                        passwordInput.error =
                            getString(
                                R.string.enter_password
                            )


                        passwordInput.requestFocus()
                    }


                    password.length < 6 -> {


                        passwordInput.error =
                            getString(
                                R.string.password_too_short
                            )


                        passwordInput.requestFocus()
                    }


                    confirmPassword.isEmpty() -> {


                        confirmPasswordInput.error =
                            getString(
                                R.string.enter_confirm_password
                            )


                        confirmPasswordInput.requestFocus()
                    }


                    password != confirmPassword -> {


                        confirmPasswordInput.error =
                            getString(
                                R.string.password_not_match
                            )


                        confirmPasswordInput.requestFocus()
                    }


                    else -> {


                        registerUser(
                            name = name,
                            email = email,
                            password = password,
                            button = createAccountButton
                        )
                    }
                }
            }


        // =====================================================
        // LOGIN
        // =====================================================

        loginText
            .setOnClickListener {


                finish()
            }
    }


    // =========================================================
    // KEYBOARD AUTO LIFT
    // =========================================================

    private fun setupKeyboardLift(
        rootView: View,
        contentView: View,
        targetView: View
    ) {


        val density =
            resources
                .displayMetrics
                .density


        /*
         * Space between CREATE ACCOUNT button
         * and keyboard.
         *
         * Increase 30 to 40 if you want
         * slightly more lift.
         */
        val extraGap =
            (
                    30 *
                            density
                    )
                .toInt()


        var originalButtonBottom =
            0


        // -----------------------------------------------------
        // SAVE ORIGINAL BUTTON POSITION
        // -----------------------------------------------------

        rootView.post {


            val location =
                IntArray(
                    2
                )


            targetView.getLocationOnScreen(
                location
            )


            originalButtonBottom =
                location[1] +
                        targetView.height
        }


        // -----------------------------------------------------
        // LISTEN TO KEYBOARD INSETS
        // -----------------------------------------------------

        ViewCompat
            .setOnApplyWindowInsetsListener(
                rootView
            ) { _, insets ->


                val keyboardVisible =
                    insets.isVisible(
                        WindowInsetsCompat
                            .Type
                            .ime()
                    )


                if (
                    keyboardVisible &&
                    originalButtonBottom > 0
                ) {


                    val keyboardInsets =
                        insets.getInsets(
                            WindowInsetsCompat
                                .Type
                                .ime()
                        )


                    val rootLocation =
                        IntArray(
                            2
                        )


                    rootView.getLocationOnScreen(
                        rootLocation
                    )


                    val keyboardTop =
                        rootLocation[1] +
                                rootView.height -
                                keyboardInsets.bottom


                    val safeBottom =
                        keyboardTop -
                                extraGap


                    val overlap =
                        originalButtonBottom -
                                safeBottom


                    val liftAmount =

                        if (
                            overlap > 0
                        ) {

                            overlap.toFloat()

                        } else {

                            0f
                        }


                    // Move the whole Register form upward

                    contentView
                        .animate()
                        .translationY(
                            -liftAmount
                        )
                        .setDuration(
                            180
                        )
                        .start()


                } else {


                    // Keyboard closed
                    // Return form to normal position

                    contentView
                        .animate()
                        .translationY(
                            0f
                        )
                        .setDuration(
                            180
                        )
                        .start()
                }


                insets
            }


        ViewCompat.requestApplyInsets(
            rootView
        )
    }


    // =========================================================
    // REGISTER USER
    // =========================================================

    private fun registerUser(
        name: String,
        email: String,
        password: String,
        button: AppCompatButton
    ) {


        // Prevent double click

        button.isEnabled =
            false


        button.text =
            getString(
                R.string.creating_account
            )


        // -----------------------------------------------------
        // CREATE REQUEST
        // -----------------------------------------------------

        val request =
            RegisterRequest(

                fullName = name,

                email = email,

                password = password
            )


        // -----------------------------------------------------
        // SEND TO PHP / MYSQL
        // -----------------------------------------------------

        RetrofitClient
            .apiService
            .registerUser(
                request
            )
            .enqueue(

                object :
                    Callback<RegisterResponse> {


                    // =========================================
                    // SERVER RESPONSE
                    // =========================================

                    override fun onResponse(
                        call: Call<RegisterResponse>,
                        response: Response<RegisterResponse>
                    ) {


                        // Restore button

                        button.isEnabled =
                            true


                        button.text =
                            getString(
                                R.string.create_account_button
                            )


                        // =====================================
                        // SUCCESSFUL HTTP RESPONSE
                        // =====================================

                        if (
                            response.isSuccessful
                        ) {


                            val result =
                                response.body()


                            if (
                                result != null &&
                                result.success &&
                                result.user != null
                            ) {


                                val user =
                                    result.user


                                // =================================
                                // SAVE LOGIN SESSION
                                // =================================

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


                                // =================================
                                // SUCCESS MESSAGE
                                // =================================

                                Toast.makeText(
                                    this@RegisterActivity,
                                    result.message,
                                    Toast.LENGTH_SHORT
                                )
                                    .show()


                                // =================================
                                // OPEN HOME
                                // =================================

                                val intent =
                                    Intent(
                                        this@RegisterActivity,
                                        HomeActivity::class.java
                                    )


                                intent.putExtra(
                                    "USER_NAME",
                                    user.fullName
                                )


                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK


                                startActivity(
                                    intent
                                )


                            } else {


                                Toast.makeText(
                                    this@RegisterActivity,

                                    result?.message
                                        ?: getString(
                                            R.string.registration_failed
                                        ),

                                    Toast.LENGTH_LONG
                                )
                                    .show()
                            }


                        } else {


                            // =================================
                            // PHP ERROR
                            // =================================

                            val errorMessage =
                                getServerErrorMessage(
                                    response
                                )


                            Toast.makeText(
                                this@RegisterActivity,
                                errorMessage,
                                Toast.LENGTH_LONG
                            )
                                .show()
                        }
                    }


                    // =========================================
                    // CONNECTION FAILURE
                    // =========================================

                    override fun onFailure(
                        call: Call<RegisterResponse>,
                        t: Throwable
                    ) {


                        button.isEnabled =
                            true


                        button.text =
                            getString(
                                R.string.create_account_button
                            )


                        Toast.makeText(
                            this@RegisterActivity,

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


    // =========================================================
    // SERVER ERROR MESSAGE
    // =========================================================

    private fun getServerErrorMessage(
        response: Response<RegisterResponse>
    ): String {


        return try {


            val errorBody =
                response
                    .errorBody()
                    ?.string()


            if (
                !errorBody.isNullOrBlank()
            ) {


                val jsonObject =
                    JSONObject(
                        errorBody
                    )


                jsonObject.optString(

                    "message",

                    getString(
                        R.string.registration_failed
                    )
                )


            } else {


                getString(
                    R.string.registration_failed
                )
            }


        } catch (
            _: Exception
        ) {


            getString(
                R.string.registration_failed
            )
        }
    }


    // =========================================================
    // PASSWORD SHOW / HIDE
    // =========================================================

    private fun setupPasswordToggle(
        editText: EditText,
        toggleButton: ImageButton
    ) {


        var passwordVisible =
            false


        toggleButton
            .setOnClickListener {


                passwordVisible =
                    !passwordVisible


                val cursorPosition =
                    editText.selectionStart


                if (
                    passwordVisible
                ) {


                    editText.inputType =
                        InputType.TYPE_CLASS_TEXT or
                                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD


                    toggleButton
                        .setImageResource(
                            R.drawable.ic_visibility_off
                        )


                    toggleButton.contentDescription =
                        getString(
                            R.string.hide_password
                        )


                } else {


                    editText.inputType =
                        InputType.TYPE_CLASS_TEXT or
                                InputType.TYPE_TEXT_VARIATION_PASSWORD


                    toggleButton
                        .setImageResource(
                            R.drawable.ic_visibility
                        )


                    toggleButton.contentDescription =
                        getString(
                            R.string.show_password
                        )
                }


                editText.setSelection(
                    cursorPosition
                        .coerceAtLeast(
                            0
                        )
                )
            }
    }
}