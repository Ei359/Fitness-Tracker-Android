package com.example.fitlifecoach

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationActivity : BaseActivity() {

    private lateinit var activeReminderTitle:
            TextView

    private lateinit var activeReminderDetails:
            TextView

    private lateinit var recentNotificationTitle:
            TextView

    private lateinit var recentNotificationMessage:
            TextView

    private lateinit var recentNotificationTime:
            TextView

    private lateinit var clearNotificationButton:
            AppCompatButton


    private val preferences by lazy {

        getSharedPreferences(
            "FitLifePrefs",
            MODE_PRIVATE
        )
    }


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_notifications
        )


        // =====================================================
        // VIEWS
        // =====================================================

        val backText =
            findViewById<TextView>(
                R.id.backText
            )

        val manageReminderButton =
            findViewById<AppCompatButton>(
                R.id.manageReminderButton
            )


        activeReminderTitle =
            findViewById(
                R.id.activeReminderTitle
            )

        activeReminderDetails =
            findViewById(
                R.id.activeReminderDetails
            )


        recentNotificationTitle =
            findViewById(
                R.id.recentNotificationTitle
            )

        recentNotificationMessage =
            findViewById(
                R.id.recentNotificationMessage
            )

        recentNotificationTime =
            findViewById(
                R.id.recentNotificationTime
            )

        clearNotificationButton =
            findViewById(
                R.id.clearNotificationButton
            )


        // =====================================================
        // BACK
        // =====================================================

        backText.setOnClickListener {

            onBackPressedDispatcher
                .onBackPressed()
        }


        // =====================================================
        // MANAGE REMINDER
        // =====================================================

        manageReminderButton.setOnClickListener {

            val intent =
                Intent(
                    this,
                    ReminderActivity::class.java
                )

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NO_ANIMATION
            )

            startActivity(intent)
        }


        // =====================================================
        // CLEAR RECENT NOTIFICATION
        // =====================================================

        clearNotificationButton.setOnClickListener {

            preferences.edit {

                remove(
                    "last_notification_title"
                )

                remove(
                    "last_notification_message"
                )

                remove(
                    "last_notification_time"
                )

                putBoolean(
                    "notification_unread",
                    false
                )
            }


            refreshPage()
        }
    }


    override fun onResume() {

        super.onResume()


        // Opening this page marks notifications as read.

        preferences.edit {

            putBoolean(
                "notification_unread",
                false
            )
        }


        refreshPage()
    }


    // =========================================================
    // REFRESH PAGE
    // =========================================================

    private fun refreshPage() {

        showActiveReminder()

        showRecentNotification()
    }


    // =========================================================
    // ACTIVE REMINDER
    // =========================================================

    private fun showActiveReminder() {

        val enabled =
            preferences.getBoolean(
                "reminder_enabled",
                false
            )


        val reminderType =
            preferences.getString(
                "reminder_type",
                null
            )


        val reminderTime =
            preferences.getString(
                "reminder_time",
                null
            )


        if (
            enabled &&
            !reminderType.isNullOrBlank() &&
            !reminderTime.isNullOrBlank()
        ) {

            activeReminderTitle.text =
                reminderType


            activeReminderDetails.text =
                getString(
                    R.string.reminder_scheduled_for,
                    reminderTime
                )

        } else {

            activeReminderTitle.text =
                getString(
                    R.string.no_active_reminder
                )


            activeReminderDetails.text =
                getString(
                    R.string.no_active_reminder_description
                )
        }
    }


    // =========================================================
    // RECENT REAL NOTIFICATION
    // =========================================================

    private fun showRecentNotification() {

        val title =
            preferences.getString(
                "last_notification_title",
                null
            )


        val message =
            preferences.getString(
                "last_notification_message",
                null
            )


        val time =
            preferences.getLong(
                "last_notification_time",
                0L
            )


        if (
            !title.isNullOrBlank() &&
            !message.isNullOrBlank() &&
            time > 0L
        ) {

            recentNotificationTitle.text =
                title


            recentNotificationMessage.text =
                message


            val formatter =
                SimpleDateFormat(
                    "d MMM, h:mm a",
                    Locale.getDefault()
                )


            recentNotificationTime.text =
                getString(
                    R.string.notification_sent_at,
                    formatter.format(
                        Date(time)
                    )
                )


            recentNotificationTime.visibility =
                View.VISIBLE


            clearNotificationButton.visibility =
                View.VISIBLE

        } else {

            recentNotificationTitle.text =
                getString(
                    R.string.no_recent_notification
                )


            recentNotificationMessage.text =
                getString(
                    R.string.no_recent_notification_description
                )


            recentNotificationTime.visibility =
                View.GONE


            clearNotificationButton.visibility =
                View.GONE
        }
    }
}