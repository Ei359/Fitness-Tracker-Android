package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ProfileActivity : BaseActivity() {


    // =====================================================
    // PROFILE TEXT
    // =====================================================

    private lateinit var profileNameText:
            TextView

    private lateinit var profileEmailText:
            TextView

    private lateinit var profileHeightText:
            TextView

    private lateinit var profileWeightText:
            TextView

    private lateinit var profileGoalText:
            TextView


    // =====================================================
    // BUTTONS
    // =====================================================

    private lateinit var editProfileButton:
            MaterialButton

    private lateinit var reminderButton:
            MaterialButton

    private lateinit var notificationsButton:
            MaterialButton

    private lateinit var settingsButton:
            MaterialButton

    private lateinit var logoutButton:
            MaterialButton


    // =====================================================
    // BOTTOM NAVIGATION
    // =====================================================

    private lateinit var bottomNavigation:
            BottomNavigationView


    // =====================================================
    // SHARED PREFERENCES
    // =====================================================

    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    // =====================================================
    // ON CREATE
    // =====================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        setContentView(
            R.layout.activity_profile
        )


        bindViews()

        setupButtons()

        setupBottomNavigation()

        // Show the last saved profile immediately.
        loadProfile()

        // Then refresh it from MySQL so database and pages stay identical.
        syncProfileFromDatabase()
    }


    // =====================================================
    // ON RESUME
    // =====================================================

    override fun onResume() {

        super.onResume()


        // Keep the last saved value on screen.
        loadProfile()

        // Re-check MySQL whenever Profile becomes visible.
        // If the name/email/profile was changed in the database,
        // this page updates and refreshes the local cache too.
        syncProfileFromDatabase()


        if (
            ::bottomNavigation.isInitialized
        ) {

            bottomNavigation.selectedItemId =
                R.id.navProfile
        }
    }


    // =====================================================
    // BIND VIEWS
    // =====================================================

    private fun bindViews() {


        profileNameText =
            findViewById(
                R.id.profileNameText
            )


        profileEmailText =
            findViewById(
                R.id.profileEmailText
            )


        profileHeightText =
            findViewById(
                R.id.profileHeightText
            )


        profileWeightText =
            findViewById(
                R.id.profileWeightText
            )


        profileGoalText =
            findViewById(
                R.id.profileGoalText
            )


        editProfileButton =
            findViewById(
                R.id.editProfileButton
            )


        reminderButton =
            findViewById(
                R.id.reminderButton
            )


        notificationsButton =
            findViewById(
                R.id.notificationsButton
            )


        settingsButton =
            findViewById(
                R.id.settingsButton
            )


        logoutButton =
            findViewById(
                R.id.logoutButton
            )


        bottomNavigation =
            findViewById(
                R.id.bottomNavigation
            )
    }


    // =====================================================
    // LOAD PROFILE
    // =====================================================

    private fun loadProfile() {


        // -------------------------------------------------
        // NAME
        // -------------------------------------------------

        val name =
            preferences.getString(
                KEY_USER_NAME,
                null
            )
                ?.trim()
                ?.takeIf {

                    it.isNotEmpty()
                }
                ?: "FitLife User"


        // -------------------------------------------------
        // EMAIL
        // -------------------------------------------------

        val email =
            preferences.getString(
                KEY_USER_EMAIL,
                null
            )
                ?.trim()
                ?.takeIf {

                    it.isNotEmpty()
                }
                ?: "No email"


        // -------------------------------------------------
        // HEIGHT
        // -------------------------------------------------

        val height =
            preferences.getString(
                KEY_HEIGHT,
                null
            )
                ?.trim()
                ?.takeIf {

                    it.isNotEmpty()
                }


        // -------------------------------------------------
        // WEIGHT
        // -------------------------------------------------

        val weight =
            preferences.getString(
                KEY_WEIGHT,
                null
            )
                ?.trim()
                ?.takeIf {

                    it.isNotEmpty()
                }
                ?: preferences
                    .getFloat(
                        KEY_WEIGHT_VALUE,
                        0f
                    )
                    .takeIf {

                        it > 0f
                    }
                    ?.let {

                        formatWeight(
                            it
                        )
                    }


        // -------------------------------------------------
        // FITNESS GOAL
        // -------------------------------------------------

        val goal =
            preferences.getString(
                KEY_FITNESS_GOAL,
                null
            )
                ?.trim()
                ?.takeIf {

                    it.isNotEmpty()
                }


        // =================================================
        // SHOW PROFILE
        // =================================================

        profileNameText.text =
            name


        profileEmailText.text =
            email


        profileHeightText.text =

            if (
                height.isNullOrBlank()
            ) {

                "Not set"

            } else {

                "$height cm"
            }


        profileWeightText.text =

            if (
                weight.isNullOrBlank()
            ) {

                "Not set"

            } else {

                "$weight kg"
            }


        profileGoalText.text =

            if (
                goal.isNullOrBlank()
            ) {

                "Not set"

            } else {

                goal
            }
    }


    // =====================================================
    // SYNC PROFILE FROM MYSQL
    // =====================================================

    private fun syncProfileFromDatabase() {


        val userId =
            preferences.getInt(
                KEY_USER_ID,
                0
            )


        if (
            userId <= 0
        ) {

            /*
             * Logged out / no active user.
             *
             * IMPORTANT:
             * We do NOT erase user_name, email, height, weight
             * or goal. The last saved profile remains cached.
             */
            return
        }


        RetrofitClient
            .apiService
            .getProfile(
                userId
            )
            .enqueue(

                object :
                    Callback<GetProfileResponse> {


                    override fun onResponse(
                        call: Call<GetProfileResponse>,
                        response: Response<GetProfileResponse>
                    ) {


                        val result =
                            response.body()


                        if (
                            !response.isSuccessful ||
                            result?.success != true ||
                            result.user == null
                        ) {

                            // Keep the last local profile if server fails.
                            return
                        }


                        saveServerProfileLocally(
                            result.user
                        )


                        /*
                         * Refresh this page immediately.
                         */
                        loadProfile()
                    }


                    override fun onFailure(
                        call: Call<GetProfileResponse>,
                        t: Throwable
                    ) {

                        /*
                         * Offline:
                         * keep the last successfully saved local values.
                         */
                    }
                }
            )
    }


    // =====================================================
    // SAVE SERVER PROFILE TO LOCAL CACHE
    // =====================================================

    private fun saveServerProfileLocally(
        user: GetProfileUser
    ) {


        preferences.edit {


            if (
                user.fullName.isNotBlank()
            ) {

                putString(
                    KEY_USER_NAME,
                    user.fullName.trim()
                )
            }


            if (
                user.email.isNotBlank()
            ) {

                putString(
                    KEY_USER_EMAIL,
                    user.email.trim()
                )
            }


            if (
                user.heightCm != null
            ) {

                putString(
                    KEY_HEIGHT,
                    user.heightCm.toString()
                )

            } else {

                remove(
                    KEY_HEIGHT
                )
            }


            if (
                user.weightKg != null &&
                user.weightKg > 0f
            ) {

                putString(
                    KEY_WEIGHT,
                    formatWeight(
                        user.weightKg
                    )
                )


                putFloat(
                    KEY_WEIGHT_VALUE,
                    user.weightKg
                )

            } else {

                remove(
                    KEY_WEIGHT
                )


                remove(
                    KEY_WEIGHT_VALUE
                )
            }


            if (
                !user.fitnessGoal.isNullOrBlank()
            ) {

                putString(
                    KEY_FITNESS_GOAL,
                    user.fitnessGoal.trim()
                )

            } else {

                remove(
                    KEY_FITNESS_GOAL
                )
            }
        }
    }


    // =====================================================
    // BUTTONS
    // =====================================================

    private fun setupButtons() {


        // -------------------------------------------------
        // EDIT PROFILE
        // -------------------------------------------------

        editProfileButton
            .setOnClickListener {

                showEditProfileDialog()
            }


        // -------------------------------------------------
        // REMINDERS
        // -------------------------------------------------

        reminderButton
            .setOnClickListener {

                startActivity(

                    Intent(
                        this,
                        ReminderActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // NOTIFICATIONS
        // -------------------------------------------------

        notificationsButton
            .setOnClickListener {

                startActivity(

                    Intent(
                        this,
                        NotificationActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // SETTINGS
        // -------------------------------------------------

        settingsButton
            .setOnClickListener {

                startActivity(

                    Intent(
                        this,
                        SettingsActivity::class.java
                    )
                )
            }


        // -------------------------------------------------
        // LOGOUT
        // -------------------------------------------------

        logoutButton
            .setOnClickListener {

                showLogoutDialog()
            }
    }


    // =====================================================
    // EDIT PROFILE
    // =====================================================

    private fun showEditProfileDialog() {


        // =================================================
        // CONTAINER
        // =================================================

        val container =
            LinearLayout(
                this
            )
                .apply {

                    orientation =
                        LinearLayout.VERTICAL


                    val padding =
                        (
                                20 *
                                        resources
                                            .displayMetrics
                                            .density
                                )
                            .toInt()


                    setPadding(
                        padding,
                        padding,
                        padding,
                        0
                    )
                }


        // =================================================
        // CURRENT SAVED VALUES
        // =================================================

        val savedName =
            preferences.getString(
                KEY_USER_NAME,
                ""
            )
                .orEmpty()


        val savedEmail =
            preferences.getString(
                KEY_USER_EMAIL,
                ""
            )
                .orEmpty()


        val savedHeight =
            preferences.getString(
                KEY_HEIGHT,
                ""
            )
                .orEmpty()


        val savedWeight =
            preferences.getString(
                KEY_WEIGHT,
                null
            )
                ?.takeIf {

                    it.isNotBlank()
                }
                ?: preferences
                    .getFloat(
                        KEY_WEIGHT_VALUE,
                        0f
                    )
                    .takeIf {

                        it > 0f
                    }
                    ?.let {

                        formatWeight(
                            it
                        )
                    }
                    .orEmpty()


        val savedGoal =
            preferences.getString(
                KEY_FITNESS_GOAL,
                ""
            )
                .orEmpty()


        // =================================================
        // NAME INPUT
        // =================================================

        val nameInput =
            createEditText(

                hintText =
                    "Full name",

                value =
                    savedName,

                inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_PERSON_NAME
            )


        // =================================================
        // EMAIL INPUT
        // =================================================

        val emailInput =
            createEditText(

                hintText =
                    "Email",

                value =
                    savedEmail,

                inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            )


        // =================================================
        // HEIGHT INPUT
        // =================================================

        val heightInput =
            createEditText(

                hintText =
                    "Height (cm)",

                value =
                    savedHeight,

                inputType =
                    InputType.TYPE_CLASS_NUMBER
            )


        // =================================================
        // WEIGHT INPUT
        // =================================================

        val weightInput =
            createEditText(

                hintText =
                    "Weight (kg)",

                value =
                    savedWeight,

                inputType =
                    InputType.TYPE_CLASS_NUMBER or
                            InputType.TYPE_NUMBER_FLAG_DECIMAL
            )


        // =================================================
        // FITNESS GOAL INPUT
        // =================================================

        val goalInput =
            createEditText(

                hintText =
                    "Fitness goal",

                value =
                    savedGoal,

                inputType =
                    InputType.TYPE_CLASS_TEXT or
                            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            )


        // =================================================
        // ADD INPUTS
        // =================================================

        container.addView(
            nameInput
        )


        container.addView(
            emailInput
        )


        container.addView(
            heightInput
        )


        container.addView(
            weightInput
        )


        container.addView(
            goalInput
        )


        // =================================================
        // CREATE DIALOG
        // =================================================

        val dialog =
            AlertDialog.Builder(
                this
            )
                .setTitle(
                    "Edit Profile"
                )
                .setView(
                    container
                )
                .setNegativeButton(
                    "Cancel",
                    null
                )
                .setPositiveButton(
                    "Save",
                    null
                )
                .create()


        // =================================================
        // SAVE
        // =================================================

        dialog.setOnShowListener {


            val saveButton =
                dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
                )


            saveButton
                .setOnClickListener {


                    // =================================================
                    // READ VALUES
                    // =================================================

                    val newName =
                        nameInput
                            .text
                            .toString()
                            .trim()


                    val newEmail =
                        emailInput
                            .text
                            .toString()
                            .trim()


                    val newHeightText =
                        heightInput
                            .text
                            .toString()
                            .trim()


                    val newWeightText =
                        weightInput
                            .text
                            .toString()
                            .trim()


                    val newGoal =
                        goalInput
                            .text
                            .toString()
                            .trim()


                    // =================================================
                    // NAME VALIDATION
                    // =================================================

                    if (
                        newName.length < 2
                    ) {

                        nameInput.error =
                            "Enter a valid name"


                        nameInput.requestFocus()


                        return@setOnClickListener
                    }


                    // =================================================
                    // EMAIL VALIDATION
                    // =================================================

                    if (
                        newEmail.isEmpty()
                    ) {

                        emailInput.error =
                            "Enter your email"


                        emailInput.requestFocus()


                        return@setOnClickListener
                    }


                    if (
                        !Patterns.EMAIL_ADDRESS
                            .matcher(
                                newEmail
                            )
                            .matches()
                    ) {

                        emailInput.error =
                            "Enter a valid email address"


                        emailInput.requestFocus()


                        return@setOnClickListener
                    }


                    // =================================================
                    // HEIGHT
                    // =================================================

                    val newHeight =

                        if (
                            newHeightText.isBlank()
                        ) {

                            null

                        } else {

                            newHeightText
                                .toIntOrNull()
                        }


                    if (
                        newHeightText.isNotBlank() &&
                        (
                                newHeight == null ||
                                        newHeight !in 80..250
                                )
                    ) {

                        heightInput.error =
                            "Height must be between 80 and 250 cm"


                        heightInput.requestFocus()


                        return@setOnClickListener
                    }


                    // =================================================
                    // WEIGHT
                    // =================================================

                    val newWeight =

                        if (
                            newWeightText.isBlank()
                        ) {

                            null

                        } else {

                            newWeightText
                                .toFloatOrNull()
                        }


                    if (
                        newWeightText.isNotBlank() &&
                        (
                                newWeight == null ||
                                        newWeight <= 0f ||
                                        newWeight > 500f
                                )
                    ) {

                        weightInput.error =
                            "Enter a valid weight"


                        weightInput.requestFocus()


                        return@setOnClickListener
                    }


                    // =================================================
                    // USER ID
                    // =================================================

                    val userId =
                        preferences.getInt(
                            KEY_USER_ID,
                            0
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


                        return@setOnClickListener
                    }


                    // =================================================
                    // REQUEST
                    // =================================================

                    val request =
                        UpdateProfileRequest(

                            userId =
                                userId,

                            fullName =
                                newName,

                            email =
                                newEmail,

                            heightCm =
                                newHeight,

                            weightKg =
                                newWeight,

                            fitnessGoal =
                                newGoal.takeIf {

                                    it.isNotBlank()
                                }
                        )


                    // =================================================
                    // DISABLE BUTTON
                    // =================================================

                    saveButton.isEnabled =
                        false


                    saveButton.text =
                        "Saving..."


                    // =================================================
                    // SEND TO PHP + MYSQL
                    // =================================================

                    RetrofitClient
                        .apiService
                        .updateProfile(
                            request
                        )
                        .enqueue(

                            object :
                                Callback<UpdateProfileResponse> {


                                // =====================================
                                // SERVER RESPONSE
                                // =====================================

                                override fun onResponse(
                                    call: Call<UpdateProfileResponse>,
                                    response: Response<UpdateProfileResponse>
                                ) {


                                    saveButton.isEnabled =
                                        true


                                    saveButton.text =
                                        "Save"


                                    val result =
                                        response.body()


                                    if (
                                        response.isSuccessful &&
                                        result?.success == true
                                    ) {


                                        /*
                                         * Database successfully changed.
                                         *
                                         * Only NOW do we update
                                         * SharedPreferences.
                                         */

                                        saveProfileLocally(

                                            name =
                                                newName,

                                            email =
                                                newEmail,

                                            height =
                                                newHeight,

                                            weight =
                                                newWeight,

                                            goal =
                                                newGoal
                                        )


                                        // Refresh UI
                                        loadProfile()


                                        Toast.makeText(
                                            this@ProfileActivity,

                                            result.message.ifBlank {
                                                "Profile updated successfully"
                                            },

                                            Toast.LENGTH_SHORT
                                        )
                                            .show()


                                        dialog.dismiss()


                                    } else {


                                        /*
                                         * Database failed.
                                         *
                                         * DO NOT save anything locally.
                                         */

                                        Toast.makeText(
                                            this@ProfileActivity,

                                            result?.message
                                                ?: getServerErrorMessage(
                                                    response
                                                ),

                                            Toast.LENGTH_LONG
                                        )
                                            .show()
                                    }
                                }


                                // =====================================
                                // CONNECTION FAILURE
                                // =====================================

                                override fun onFailure(
                                    call: Call<UpdateProfileResponse>,
                                    t: Throwable
                                ) {


                                    saveButton.isEnabled =
                                        true


                                    saveButton.text =
                                        "Save"


                                    /*
                                     * No local update.
                                     *
                                     * User keeps their previous
                                     * profile information.
                                     */

                                    Toast.makeText(
                                        this@ProfileActivity,
                                        "Cannot connect to server. Profile was not changed.",
                                        Toast.LENGTH_LONG
                                    )
                                        .show()
                                }
                            }
                        )
                }
        }


        dialog.show()
    }


    // =====================================================
    // SAVE PROFILE LOCALLY
    //
    // IMPORTANT:
    // This runs ONLY after MySQL success.
    // =====================================================

    private fun saveProfileLocally(
        name: String,
        email: String,
        height: Int?,
        weight: Float?,
        goal: String
    ) {


        preferences.edit {


            // -------------------------------------------------
            // NAME
            // -------------------------------------------------

            putString(
                KEY_USER_NAME,
                name
            )


            // -------------------------------------------------
            // EMAIL
            // -------------------------------------------------

            putString(
                KEY_USER_EMAIL,
                email
            )


            // -------------------------------------------------
            // HEIGHT
            // -------------------------------------------------

            if (
                height != null
            ) {

                putString(
                    KEY_HEIGHT,
                    height.toString()
                )

            } else {

                remove(
                    KEY_HEIGHT
                )
            }


            // -------------------------------------------------
            // WEIGHT
            // -------------------------------------------------

            if (
                weight != null
            ) {

                /*
                 * Keep both versions because other parts
                 * of your project may already use them.
                 */

                putString(
                    KEY_WEIGHT,
                    formatWeight(
                        weight
                    )
                )


                putFloat(
                    KEY_WEIGHT_VALUE,
                    weight
                )

            } else {

                remove(
                    KEY_WEIGHT
                )


                remove(
                    KEY_WEIGHT_VALUE
                )
            }


            // -------------------------------------------------
            // FITNESS GOAL
            // -------------------------------------------------

            if (
                goal.isNotBlank()
            ) {

                putString(
                    KEY_FITNESS_GOAL,
                    goal
                )

            } else {

                remove(
                    KEY_FITNESS_GOAL
                )
            }
        }
    }


    // =====================================================
    // SERVER ERROR MESSAGE
    // =====================================================

    private fun getServerErrorMessage(
        response: Response<UpdateProfileResponse>
    ): String {


        return try {


            val errorBody =
                response
                    .errorBody()
                    ?.string()


            if (
                errorBody.isNullOrBlank()
            ) {

                "Unable to update profile"

            } else {


                JSONObject(
                    errorBody
                )
                    .optString(
                        "message",
                        "Unable to update profile"
                    )
            }


        } catch (
            _: Exception
        ) {

            "Unable to update profile"
        }
    }


    // =====================================================
    // CREATE EDIT TEXT
    // =====================================================

    private fun createEditText(
        hintText: String,
        value: String,
        inputType: Int
    ): EditText {


        return EditText(
            this
        )
            .apply {


                hint =
                    hintText


                setText(
                    value
                )


                this.inputType =
                    inputType


                isSingleLine =
                    true


                val margin =
                    (
                            6 *
                                    resources
                                        .displayMetrics
                                        .density
                            )
                        .toInt()


                layoutParams =
                    LinearLayout.LayoutParams(

                        LinearLayout.LayoutParams.MATCH_PARENT,

                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                        .apply {

                            setMargins(
                                0,
                                margin,
                                0,
                                margin
                            )
                        }
            }
    }


    // =====================================================
    // FORMAT WEIGHT
    // =====================================================

    private fun formatWeight(
        weight: Float
    ): String {


        return if (
            weight % 1f == 0f
        ) {

            weight
                .toInt()
                .toString()

        } else {

            weight.toString()
        }
    }


    // =====================================================
    // LOGOUT
    // =====================================================

    private fun showLogoutDialog() {


        AlertDialog.Builder(
            this
        )
            .setTitle(
                "Log out"
            )
            .setMessage(
                "Are you sure you want to log out?"
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Log out"
            ) {
                    _,
                    _ ->


                preferences.edit {


                    /*
                     * Log out the session only.
                     *
                     * DO NOT remove:
                     * user_name
                     * user_email
                     * height
                     * weight
                     * fitness_goal
                     *
                     * That keeps the last saved profile until it
                     * is changed again. After the next login,
                     * Home/Profile refresh from MySQL.
                     */
                    putBoolean(
                        KEY_LOGGED_IN,
                        false
                    )


                    remove(
                        KEY_USER_ID
                    )
                }


                val intent =
                    Intent(
                        this,
                        LoginActivity::class.java
                    )


                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK


                startActivity(
                    intent
                )


                finish()
            }
            .show()
    }


    // =====================================================
    // BOTTOM NAVIGATION
    // =====================================================

    private fun setupBottomNavigation() {


        bottomNavigation.selectedItemId =
            R.id.navProfile


        bottomNavigation
            .setOnItemSelectedListener { item ->


                when (
                    item.itemId
                ) {


                    // -------------------------------------------------
                    // HOME
                    // -------------------------------------------------

                    R.id.navHome -> {


                        startActivity(

                            Intent(
                                this,
                                HomeActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    // -------------------------------------------------
                    // ACTIVITIES
                    // -------------------------------------------------

                    R.id.navActivities -> {


                        startActivity(

                            Intent(
                                this,
                                ActivitiesActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    // -------------------------------------------------
                    // PROGRESS
                    // -------------------------------------------------

                    R.id.navProgress -> {


                        startActivity(

                            Intent(
                                this,
                                ProgressActivity::class.java
                            )
                        )


                        finish()


                        true
                    }


                    // -------------------------------------------------
                    // PROFILE
                    // -------------------------------------------------

                    R.id.navProfile -> {


                        true
                    }


                    else -> {


                        false
                    }
                }
            }
    }


    // =====================================================
    // CONSTANTS
    // =====================================================

    companion object {


        private const val PREFS_NAME =
            "FitLifePrefs"


        // Needed to identify which MySQL user to update.
        private const val KEY_USER_ID =
            "user_id"


        private const val KEY_USER_NAME =
            "user_name"


        private const val KEY_USER_EMAIL =
            "user_email"


        /*
         * Keep these existing keys because your
         * current ProfileActivity already uses them.
         */
        private const val KEY_HEIGHT =
            "user_height"


        private const val KEY_WEIGHT =
            "user_weight"


        private const val KEY_WEIGHT_VALUE =
            "weight_value"


        private const val KEY_FITNESS_GOAL =
            "fitness_goal"


        private const val KEY_LOGGED_IN =
            "is_logged_in"
    }
}