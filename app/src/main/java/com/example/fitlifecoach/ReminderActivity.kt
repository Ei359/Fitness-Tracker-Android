package com.example.fitlifecoach

import android.Manifest
import android.app.AlarmManager
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.drawable.toDrawable
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderActivity : BaseActivity() {

    private lateinit var reminderRoot: ScrollView
    private lateinit var reminderTypeSpinner: Spinner
    private lateinit var selectedTimeText: TextView
    private lateinit var savedRemindersContainer: LinearLayout
    private lateinit var noSavedRemindersText: TextView

    private var selectedHour = 8
    private var selectedMinute = 0


    private val preferences by lazy {

        getSharedPreferences(
            PREFS_NAME,
            MODE_PRIVATE
        )
    }


    companion object {

        private const val PREFS_NAME =
            "FitLifePrefs"

        private const val KEY_REMINDERS =
            "saved_reminders_json"

        private const val KEY_CUSTOM_TYPES =
            "custom_reminder_types_json"

        private const val KEY_NEXT_ID =
            "next_reminder_id"

        private const val NOTIFICATION_PERMISSION_CODE =
            2001
    }


    data class SavedReminder(
        val id: Int,
        val type: String,
        val hour: Int,
        val minute: Int,
        val enabled: Boolean
    )


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_reminder
        )


        // =====================================================
        // VIEWS
        // =====================================================

        reminderRoot =
            findViewById(
                R.id.reminderRoot
            )


        val backText =
            findViewById<TextView>(
                R.id.backText
            )


        reminderTypeSpinner =
            findViewById(
                R.id.reminderTypeSpinner
            )


        selectedTimeText =
            findViewById(
                R.id.selectedTimeText
            )


        val chooseTimeButton =
            findViewById<AppCompatImageButton>(
                R.id.chooseTimeButton
            )


        val addCustomTypeButton =
            findViewById<AppCompatButton>(
                R.id.addCustomTypeButton
            )


        val addReminderButton =
            findViewById<AppCompatButton>(
                R.id.addReminderButton
            )


        savedRemindersContainer =
            findViewById(
                R.id.savedRemindersContainer
            )


        noSavedRemindersText =
            findViewById(
                R.id.noSavedRemindersText
            )


        // =====================================================
        // BACK
        // =====================================================

        backText.setOnClickListener {

            onBackPressedDispatcher
                .onBackPressed()
        }


        // =====================================================
        // REMINDER TYPE DROPDOWN
        // =====================================================

        refreshReminderTypeSpinner()


        // =====================================================
        // + BUTTON
        // ONLY ADDS NEW TYPE TO DROPDOWN
        // =====================================================

        addCustomTypeButton.setOnClickListener {

            showAddCustomTypeDialog()
        }


        // =====================================================
        // CURRENT TIME
        // =====================================================

        updateSelectedTimeText()


        selectedTimeText.setOnClickListener {

            showReadableTimePicker(
                initialHour = selectedHour,
                initialMinute = selectedMinute
            ) { hour, minute ->

                selectedHour =
                    hour

                selectedMinute =
                    minute

                updateSelectedTimeText()
            }
        }


        chooseTimeButton.setOnClickListener {

            showReadableTimePicker(
                initialHour = selectedHour,
                initialMinute = selectedMinute
            ) { hour, minute ->

                selectedHour =
                    hour

                selectedMinute =
                    minute

                updateSelectedTimeText()
            }
        }


        // =====================================================
        // ADD ACTUAL REMINDER
        // =====================================================

        addReminderButton.setOnClickListener {

            saveCurrentReminder()
        }


        // =====================================================
        // PERMISSION
        // =====================================================

        requestNotificationPermission()


        // =====================================================
        // OLD REMINDER MIGRATION
        // =====================================================

        migrateOldReminderIfNeeded()


        // =====================================================
        // DISPLAY SAVED REMINDERS
        // =====================================================

        renderSavedReminders()


        // =====================================================
        // RESTORE ENABLED REMINDERS
        // =====================================================

        rescheduleEnabledReminders()
    }

    // =========================================================
    // ALL DROPDOWN TYPES
    // =========================================================

    private fun getAllReminderTypes():
            List<String> {

        val defaultTypes =
            resources
                .getStringArray(
                    R.array.reminder_types
                )
                .toList()


        val customTypes =
            loadCustomReminderTypes()


        return (
                defaultTypes +
                        customTypes
                )
            .distinctBy {

                it.lowercase(
                    Locale.getDefault()
                )
            }
    }


    // =========================================================
    // REMINDER TYPE SPINNER
    // =========================================================

    private fun refreshReminderTypeSpinner(
        selectType: String? = null
    ) {

        val types =
            getAllReminderTypes()


        val adapter =
            createReadableSpinnerAdapter(
                types
            )


        reminderTypeSpinner.adapter =
            adapter


        reminderTypeSpinner
            .setPopupBackgroundDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.card_background
                ).toDrawable()
            )


        if (!selectType.isNullOrBlank()) {

            val index =
                types.indexOfFirst {

                    it.equals(
                        selectType,
                        ignoreCase = true
                    )
                }


            if (index >= 0) {

                reminderTypeSpinner.setSelection(
                    index
                )
            }
        }
    }


    // =========================================================
    // READABLE SPINNER ADAPTER
    // =========================================================

    private fun createReadableSpinnerAdapter(
        items: List<String>
    ): ArrayAdapter<String> {

        val textColor =
            ContextCompat.getColor(
                this,
                R.color.text_primary
            )


        val surfaceColor =
            ContextCompat.getColor(
                this,
                R.color.card_background
            )


        return object :
            ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
            ) {


            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val view =
                    super.getView(
                        position,
                        convertView,
                        parent
                    )


                if (view is TextView) {

                    view.setTextColor(
                        textColor
                    )


                    view.setBackgroundColor(
                        Color.TRANSPARENT
                    )


                    view.textSize =
                        15f


                    view.gravity =
                        Gravity.CENTER_VERTICAL


                    view.isSingleLine =
                        true


                    view.setPadding(
                        dp(8),
                        0,
                        dp(8),
                        0
                    )
                }


                return view
            }


            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {

                val view =
                    super.getDropDownView(
                        position,
                        convertView,
                        parent
                    )


                if (view is TextView) {

                    view.setTextColor(
                        textColor
                    )


                    view.setBackgroundColor(
                        surfaceColor
                    )


                    view.textSize =
                        15f


                    view.gravity =
                        Gravity.CENTER_VERTICAL


                    view.minHeight =
                        dp(52)


                    view.setPadding(
                        dp(16),
                        dp(12),
                        dp(16),
                        dp(12)
                    )
                }


                return view
            }

        }.apply {

            setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    // =========================================================
    // CUSTOM LIGHT ADD-TYPE DIALOG
    // =========================================================

    private fun showAddCustomTypeDialog() {

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_add_reminder_type,
                null
            )


        val input =
            dialogView.findViewById<EditText>(
                R.id.customReminderInput
            )


        val cancelButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.cancelCustomTypeButton
            )


        val addButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.confirmCustomTypeButton
            )


        val dialog =
            AlertDialog
                .Builder(
                    this
                )
                .setView(
                    dialogView
                )
                .create()


        dialog.requestWindowFeature(
            Window.FEATURE_NO_TITLE
        )


        cancelButton.setOnClickListener {

            dialog.dismiss()
        }


        addButton.setOnClickListener {

            val newType =
                input
                    .text
                    .toString()
                    .trim()


            if (newType.isBlank()) {

                input.error =
                    getString(
                        R.string.enter_reminder_type
                    )

                input.requestFocus()

                return@setOnClickListener
            }


            if (newType.length > 40) {

                input.error =
                    getString(
                        R.string.reminder_type_too_long
                    )

                input.requestFocus()

                return@setOnClickListener
            }


            val exists =
                getAllReminderTypes()
                    .any {

                        it.equals(
                            newType,
                            ignoreCase = true
                        )
                    }


            if (exists) {

                input.error =
                    getString(
                        R.string.reminder_type_exists
                    )

                input.requestFocus()

                return@setOnClickListener
            }


            val customTypes =
                loadCustomReminderTypes()
                    .toMutableList()


            customTypes.add(
                newType
            )


            saveCustomReminderTypes(
                customTypes
            )


            refreshReminderTypeSpinner(
                selectType = newType
            )


            Toast.makeText(
                this,
                getString(
                    R.string.custom_type_added,
                    newType
                ),
                Toast.LENGTH_SHORT
            ).show()


            dialog.dismiss()
        }


        dialog.setOnShowListener {

            dialog.window
                ?.setBackgroundDrawable(
                    Color.TRANSPARENT.toDrawable()
                )


            dialog.window
                ?.setLayout(
                    (resources.displayMetrics.widthPixels * 0.90)
                        .toInt(),

                    ViewGroup.LayoutParams.WRAP_CONTENT
                )


            input.requestFocus()
        }


        dialog.show()
    }


    // =========================================================
    // CUSTOM TIME PICKER
    //
    // FIXES PALE AM / PM PROBLEM
    // =========================================================

    private fun showReadableTimePicker(
        initialHour: Int,
        initialMinute: Int,
        onTimeSelected: (Int, Int) -> Unit
    ) {

        val dialogView =
            layoutInflater.inflate(
                R.layout.dialog_time_picker,
                null
            )


        val hourSpinner =
            dialogView.findViewById<Spinner>(
                R.id.hourSpinner
            )


        val minuteSpinner =
            dialogView.findViewById<Spinner>(
                R.id.minuteSpinner
            )


        val periodGroup =
            dialogView.findViewById<RadioGroup>(
                R.id.periodGroup
            )


        val amRadioButton =
            dialogView.findViewById<RadioButton>(
                R.id.amRadioButton
            )


        val pmRadioButton =
            dialogView.findViewById<RadioButton>(
                R.id.pmRadioButton
            )


        val cancelButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.cancelTimeButton
            )


        val confirmButton =
            dialogView.findViewById<AppCompatButton>(
                R.id.confirmTimeButton
            )


        // =====================================================
        // HOURS
        // =====================================================

        val hours =
            (1..12)
                .map {

                    it.toString()
                }


        hourSpinner.adapter =
            createReadableSpinnerAdapter(
                hours
            )


        // =====================================================
        // MINUTES
        // =====================================================

        val minutes =
            (0..59)
                .map {

                    String.format(
                        Locale.getDefault(),
                        "%02d",
                        it
                    )
                }


        minuteSpinner.adapter =
            createReadableSpinnerAdapter(
                minutes
            )


        hourSpinner
            .setPopupBackgroundDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.card_background
                ).toDrawable()
            )


        minuteSpinner
            .setPopupBackgroundDrawable(
                ContextCompat.getColor(
                    this,
                    R.color.card_background
                ).toDrawable()
            )


        // =====================================================
        // CURRENT HOUR → 12 HOUR FORMAT
        // =====================================================

        val hour12 =
            when {

                initialHour == 0 ->
                    12

                initialHour > 12 ->
                    initialHour - 12

                else ->
                    initialHour
            }


        hourSpinner.setSelection(
            hour12 - 1
        )


        minuteSpinner.setSelection(
            initialMinute.coerceIn(
                0,
                59
            )
        )


        // =====================================================
        // CLEAR AM / PM SELECTION
        // =====================================================

        if (initialHour >= 12) {

            pmRadioButton.isChecked =
                true

        } else {

            amRadioButton.isChecked =
                true
        }


        // =====================================================
        // DIALOG
        // =====================================================

        val dialog =
            AlertDialog
                .Builder(
                    this
                )
                .setView(
                    dialogView
                )
                .create()


        dialog.requestWindowFeature(
            Window.FEATURE_NO_TITLE
        )


        cancelButton.setOnClickListener {

            dialog.dismiss()
        }


        confirmButton.setOnClickListener {

            val selectedHour12 =
                hourSpinner
                    .selectedItem
                    .toString()
                    .toInt()


            val selectedMinuteValue =
                minuteSpinner
                    .selectedItem
                    .toString()
                    .toInt()


            val isPm =
                periodGroup.checkedRadioButtonId ==
                        R.id.pmRadioButton


            val hour24 =
                when {

                    isPm &&
                            selectedHour12 < 12 ->

                        selectedHour12 + 12


                    !isPm &&
                            selectedHour12 == 12 ->

                        0


                    else ->

                        selectedHour12
                }


            onTimeSelected(
                hour24,
                selectedMinuteValue
            )


            dialog.dismiss()
        }


        dialog.setOnShowListener {

            dialog.window
                ?.setBackgroundDrawable(
                    Color.TRANSPARENT.toDrawable()
                )


            dialog.window
                ?.setLayout(
                    (resources.displayMetrics.widthPixels * 0.90)
                        .toInt(),

                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
        }


        dialog.show()
    }


    // =========================================================
    // CUSTOM TYPE STORAGE
    // =========================================================

    private fun loadCustomReminderTypes():
            List<String> {

        val json =
            preferences.getString(
                KEY_CUSTOM_TYPES,
                "[]"
            ) ?: "[]"


        return try {

            val array =
                JSONArray(
                    json
                )


            val result =
                mutableListOf<String>()


            for (
            index in
            0 until array.length()
            ) {

                val value =
                    array
                        .optString(
                            index
                        )
                        .trim()


                if (value.isNotBlank()) {

                    result.add(
                        value
                    )
                }
            }


            result

        } catch (_: Exception) {

            emptyList()
        }
    }


    private fun saveCustomReminderTypes(
        items: List<String>
    ) {

        val array =
            JSONArray()


        items
            .distinctBy {

                it.lowercase(
                    Locale.getDefault()
                )
            }
            .forEach {

                array.put(
                    it
                )
            }


        preferences.edit {

            putString(
                KEY_CUSTOM_TYPES,
                array.toString()
            )
        }
    }


    // =========================================================
    // SELECTED TIME TEXT
    // =========================================================

    private fun updateSelectedTimeText() {

        selectedTimeText.text =
            formatTime(
                selectedHour,
                selectedMinute
            )
    }


    // =========================================================
    // SAVE NEW REMINDER
    // =========================================================

    private fun saveCurrentReminder() {

        val selectedType =
            reminderTypeSpinner
                .selectedItem
                ?.toString()
                ?.trim()


        if (selectedType.isNullOrBlank()) {

            Toast.makeText(
                this,
                getString(
                    R.string.choose_reminder_type
                ),
                Toast.LENGTH_SHORT
            ).show()


            return
        }


        val reminders =
            loadReminders()
                .toMutableList()


        val duplicate =
            reminders.any {

                it.type.equals(
                    selectedType,
                    ignoreCase = true
                ) &&
                        it.hour ==
                        selectedHour &&
                        it.minute ==
                        selectedMinute
            }


        if (duplicate) {

            Toast.makeText(
                this,
                getString(
                    R.string.reminder_already_exists
                ),
                Toast.LENGTH_SHORT
            ).show()


            return
        }


        val newReminder =
            SavedReminder(
                id =
                    nextReminderId(),

                type =
                    selectedType,

                hour =
                    selectedHour,

                minute =
                    selectedMinute,

                enabled =
                    true
            )


        reminders.add(
            newReminder
        )


        saveReminders(
            reminders
        )


        scheduleReminder(
            newReminder
        )


        renderSavedReminders()


        Toast.makeText(
            this,
            getString(
                R.string.reminder_saved_message,
                formatTime(
                    selectedHour,
                    selectedMinute
                )
            ),
            Toast.LENGTH_SHORT
        ).show()
    }


    // =========================================================
    // DISPLAY SAVED REMINDERS
    // =========================================================

    private fun renderSavedReminders() {

        val reminders =
            loadReminders()


        savedRemindersContainer
            .removeAllViews()


        noSavedRemindersText.visibility =
            if (reminders.isEmpty()) {

                View.VISIBLE

            } else {

                View.GONE
            }


        reminders.forEach { reminder ->


            val item =
                layoutInflater.inflate(
                    R.layout.item_saved_reminder,
                    savedRemindersContainer,
                    false
                )


            val typeText =
                item.findViewById<TextView>(
                    R.id.itemReminderType
                )


            val timeText =
                item.findViewById<TextView>(
                    R.id.itemReminderTime
                )


            val itemSwitch =
                item.findViewById<SwitchCompat>(
                    R.id.itemReminderSwitch
                )


            val changeTimeButton =
                item.findViewById<AppCompatImageButton>(
                    R.id.itemChangeTimeButton
                )


            val removeButton =
                item.findViewById<AppCompatButton>(
                    R.id.itemRemoveReminderButton
                )


            typeText.text =
                reminder.type


            timeText.text =
                formatTime(
                    reminder.hour,
                    reminder.minute
                )


            itemSwitch.isChecked =
                reminder.enabled


            itemSwitch.setOnCheckedChangeListener {

                    _,
                    enabled ->


                updateReminderEnabled(
                    reminder.id,
                    enabled
                )
            }


            changeTimeButton.setOnClickListener {

                changeReminderTime(
                    reminder.id
                )
            }


            removeButton.setOnClickListener {

                removeReminder(
                    reminder.id
                )
            }


            savedRemindersContainer.addView(
                item
            )
        }
    }


    // =========================================================
    // ENABLE / DISABLE INDIVIDUAL REMINDER
    // =========================================================

    private fun updateReminderEnabled(
        reminderId: Int,
        enabled: Boolean
    ) {

        val reminders =
            loadReminders()
                .toMutableList()


        val index =
            reminders.indexOfFirst {

                it.id ==
                        reminderId
            }


        if (index < 0) {

            return
        }


        val updated =
            reminders[index]
                .copy(
                    enabled =
                        enabled
                )


        reminders[index] =
            updated


        saveReminders(
            reminders
        )


        if (enabled) {

            scheduleReminder(
                updated
            )

        } else {

            cancelReminder(
                reminderId
            )
        }


        Toast.makeText(
            this,
            if (enabled) {

                getString(
                    R.string.reminder_enabled
                )

            } else {

                getString(
                    R.string.reminder_disabled
                )
            },
            Toast.LENGTH_SHORT
        ).show()
    }


    // =========================================================
    // CHANGE SAVED REMINDER TIME
    // =========================================================

    private fun changeReminderTime(
        reminderId: Int
    ) {

        val reminders =
            loadReminders()
                .toMutableList()


        val index =
            reminders.indexOfFirst {

                it.id ==
                        reminderId
            }


        if (index < 0) {

            return
        }


        val oldReminder =
            reminders[index]


        showReadableTimePicker(
            initialHour =
                oldReminder.hour,

            initialMinute =
                oldReminder.minute

        ) { hour, minute ->


            val duplicate =
                reminders.any {

                    it.id !=
                            oldReminder.id &&

                            it.type.equals(
                                oldReminder.type,
                                ignoreCase = true
                            ) &&

                            it.hour ==
                            hour &&

                            it.minute ==
                            minute
                }


            if (duplicate) {

                Toast.makeText(
                    this,
                    getString(
                        R.string.reminder_already_exists
                    ),
                    Toast.LENGTH_SHORT
                ).show()


                return@showReadableTimePicker
            }


            cancelReminder(
                oldReminder.id
            )


            val updated =
                oldReminder.copy(
                    hour =
                        hour,

                    minute =
                        minute
                )


            reminders[index] =
                updated


            saveReminders(
                reminders
            )


            if (updated.enabled) {

                scheduleReminder(
                    updated
                )
            }


            renderSavedReminders()


            Toast.makeText(
                this,
                getString(
                    R.string.reminder_updated,
                    formatTime(
                        hour,
                        minute
                    )
                ),
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    // =========================================================
    // REMOVE
    // =========================================================

    private fun removeReminder(
        reminderId: Int
    ) {

        cancelReminder(
            reminderId
        )


        val remaining =
            loadReminders()
                .filter {

                    it.id !=
                            reminderId
                }


        saveReminders(
            remaining
        )


        renderSavedReminders()


        Toast.makeText(
            this,
            getString(
                R.string.reminder_removed
            ),
            Toast.LENGTH_SHORT
        ).show()
    }


    // =========================================================
    // LOAD REMINDERS
    // =========================================================

    private fun loadReminders():
            List<SavedReminder> {

        val json =
            preferences.getString(
                KEY_REMINDERS,
                "[]"
            ) ?: "[]"


        return try {

            val array =
                JSONArray(
                    json
                )


            val result =
                mutableListOf<SavedReminder>()


            for (
            index in
            0 until array.length()
            ) {

                val item =
                    array.getJSONObject(
                        index
                    )


                result.add(
                    SavedReminder(
                        id =
                            item.getInt(
                                "id"
                            ),

                        type =
                            item.getString(
                                "type"
                            ),

                        hour =
                            item.getInt(
                                "hour"
                            ),

                        minute =
                            item.getInt(
                                "minute"
                            ),

                        enabled =
                            item.getBoolean(
                                "enabled"
                            )
                    )
                )
            }


            result

        } catch (_: Exception) {

            emptyList()
        }
    }


    // =========================================================
    // SAVE REMINDERS
    // =========================================================

    private fun saveReminders(
        reminders: List<SavedReminder>
    ) {

        val array =
            JSONArray()


        reminders.forEach { reminder ->


            array.put(
                JSONObject().apply {


                    put(
                        "id",
                        reminder.id
                    )


                    put(
                        "type",
                        reminder.type
                    )


                    put(
                        "hour",
                        reminder.hour
                    )


                    put(
                        "minute",
                        reminder.minute
                    )


                    put(
                        "enabled",
                        reminder.enabled
                    )
                }
            )
        }


        preferences.edit {

            putString(
                KEY_REMINDERS,
                array.toString()
            )
        }


        syncLegacyReminderKeys(
            reminders
        )
    }


    // =========================================================
    // OLD HOME / NOTIFICATION COMPATIBILITY
    // =========================================================

    private fun syncLegacyReminderKeys(
        reminders: List<SavedReminder>
    ) {

        val active =
            reminders.firstOrNull {

                it.enabled
            }


        preferences.edit {


            if (active != null) {

                putString(
                    "reminder_type",
                    active.type
                )


                putString(
                    "reminder_time",
                    formatTime(
                        active.hour,
                        active.minute
                    )
                )


                putInt(
                    "reminder_hour",
                    active.hour
                )


                putInt(
                    "reminder_minute",
                    active.minute
                )


                putBoolean(
                    "reminder_enabled",
                    true
                )

            } else {

                remove(
                    "reminder_type"
                )


                remove(
                    "reminder_time"
                )


                remove(
                    "reminder_hour"
                )


                remove(
                    "reminder_minute"
                )


                putBoolean(
                    "reminder_enabled",
                    false
                )
            }
        }
    }


    // =========================================================
    // MIGRATE OLD REMINDER
    // =========================================================

    private fun migrateOldReminderIfNeeded() {

        if (
            preferences.contains(
                KEY_REMINDERS
            )
        ) {

            return
        }


        val oldType =
            preferences.getString(
                "reminder_type",
                null
            )


        if (oldType.isNullOrBlank()) {

            preferences.edit {

                putString(
                    KEY_REMINDERS,
                    "[]"
                )
            }


            return
        }


        val migrated =
            SavedReminder(
                id =
                    nextReminderId(),

                type =
                    oldType,

                hour =
                    preferences.getInt(
                        "reminder_hour",
                        8
                    ),

                minute =
                    preferences.getInt(
                        "reminder_minute",
                        0
                    ),

                enabled =
                    preferences.getBoolean(
                        "reminder_enabled",
                        false
                    )
            )


        saveReminders(
            listOf(
                migrated
            )
        )
    }


    // =========================================================
    // NEXT ID
    // =========================================================

    private fun nextReminderId():
            Int {

        val id =
            preferences.getInt(
                KEY_NEXT_ID,
                3000
            )


        preferences.edit {

            putInt(
                KEY_NEXT_ID,
                id + 1
            )
        }


        return id
    }


    // =========================================================
    // RESTORE ACTIVE REMINDERS
    // =========================================================

    private fun rescheduleEnabledReminders() {

        loadReminders()
            .filter {

                it.enabled
            }
            .forEach {

                scheduleReminder(
                    it
                )
            }
    }


    // =========================================================
    // SCHEDULE
    // =========================================================

    private fun scheduleReminder(
        reminder: SavedReminder
    ) {

        val alarmManager =
            getSystemService(
                ALARM_SERVICE
            ) as AlarmManager


        val intent =
            Intent(
                this,
                NotificationReceiver::class.java
            ).apply {


                action =
                    "fit-life_reminder_${reminder.id}"


                putExtra(
                    "reminder_id",
                    reminder.id
                )


                putExtra(
                    "reminder_type",
                    reminder.type
                )


                putExtra(
                    "reminder_hour",
                    reminder.hour
                )


                putExtra(
                    "reminder_minute",
                    reminder.minute
                )
            }


        val pendingIntent =
            PendingIntent.getBroadcast(
                this,
                reminder.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        val calendar =
            Calendar
                .getInstance()
                .apply {


                    set(
                        Calendar.HOUR_OF_DAY,
                        reminder.hour
                    )


                    set(
                        Calendar.MINUTE,
                        reminder.minute
                    )


                    set(
                        Calendar.SECOND,
                        0
                    )


                    set(
                        Calendar.MILLISECOND,
                        0
                    )
                }


        if (
            calendar.timeInMillis <=
            System.currentTimeMillis()
        ) {

            calendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )
        }


        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }


    // =========================================================
    // CANCEL
    // =========================================================

    private fun cancelReminder(
        reminderId: Int
    ) {

        val alarmManager =
            getSystemService(
                ALARM_SERVICE
            ) as AlarmManager


        val intent =
            Intent(
                this,
                NotificationReceiver::class.java
            ).apply {


                action =
                    "fit-life_reminder_$reminderId"
            }


        val pendingIntent =
            PendingIntent.getBroadcast(
                this,
                reminderId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        alarmManager.cancel(
            pendingIntent
        )


        pendingIntent.cancel()
    }


    // =========================================================
    // FORMAT TIME
    // =========================================================

    private fun formatTime(
        hour: Int,
        minute: Int
    ): String {

        val calendar =
            Calendar
                .getInstance()
                .apply {


                    set(
                        Calendar.HOUR_OF_DAY,
                        hour
                    )


                    set(
                        Calendar.MINUTE,
                        minute
                    )
                }


        val pattern =
            if (
                DateFormat.is24HourFormat(
                    this
                )
            ) {

                "HH:mm"

            } else {

                "h:mm a"
            }


        return SimpleDateFormat(
            pattern,
            Locale.getDefault()
        ).format(
            calendar.time
        )
    }


    // =========================================================
    // NOTIFICATION PERMISSION
    // =========================================================

    private fun requestNotificationPermission() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestPermissions(
                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }
    }


    // =========================================================
    // DP
    // =========================================================

    private fun dp(
        value: Int
    ): Int {

        return (
                value *
                        resources.displayMetrics.density
                ).toInt()
    }
}