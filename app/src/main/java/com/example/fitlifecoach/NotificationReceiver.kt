package com.example.fitlifecoach

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import org.json.JSONArray
import java.util.Calendar

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val reminderId =
            intent.getIntExtra(
                "reminder_id",
                1001
            )


        val reminderType =
            intent.getStringExtra(
                "reminder_type"
            ) ?: "Fitness Reminder"


        val reminderHour =
            intent.getIntExtra(
                "reminder_hour",
                8
            )


        val reminderMinute =
            intent.getIntExtra(
                "reminder_minute",
                0
            )


        // =====================================================
        // CHECK THAT THIS REMINDER IS STILL ENABLED
        // =====================================================

        if (
            !isReminderStillEnabled(
                context,
                reminderId
            )
        ) {

            return
        }


        // =====================================================
        // SCHEDULE THIS SAME REMINDER FOR TOMORROW
        // =====================================================

        scheduleNextOccurrence(
            context = context,
            reminderId = reminderId,
            reminderType = reminderType,
            hour = reminderHour,
            minute = reminderMinute
        )


        // =====================================================
        // CREATE CHANNEL
        // =====================================================

        createNotificationChannel(
            context
        )


        // =====================================================
        // MESSAGE
        // =====================================================

        val message =
            when (reminderType) {

                "Workout Reminder" ->
                    "It is time for your workout."

                "Water Reminder" ->
                    "Time to drink some water."

                "Meal Reminder" ->
                    "Remember to log your meal."

                else ->
                    "Time to check your FitLife Coach."
            }


        // =====================================================
        // OPEN NOTIFICATION ACTIVITY
        // =====================================================

        val openIntent =
            Intent(
                context,
                NotificationActivity::class.java
            ).apply {


                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
            }


        val contentPendingIntent =
            PendingIntent.getActivity(
                context,
                100000 + reminderId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        // =====================================================
        // BUILD NOTIFICATION
        // =====================================================

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(
                    R.drawable.ic_notification
                )
                .setContentTitle(
                    reminderType
                )
                .setContentText(
                    message
                )
                .setStyle(
                    NotificationCompat
                        .BigTextStyle()
                        .bigText(
                            message
                        )
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .setCategory(
                    NotificationCompat.CATEGORY_REMINDER
                )
                .setContentIntent(
                    contentPendingIntent
                )
                .setAutoCancel(
                    true
                )
                .build()


        // =====================================================
        // ANDROID 13+ PERMISSION
        // =====================================================

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            return
        }


        // =====================================================
        // STORE LATEST REAL NOTIFICATION
        // =====================================================

        val preferences =
            context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )


        preferences.edit {


            putString(
                "last_notification_title",
                reminderType
            )


            putString(
                "last_notification_message",
                message
            )


            putLong(
                "last_notification_time",
                System.currentTimeMillis()
            )


            putBoolean(
                "notification_unread",
                true
            )
        }


        // Each reminder gets its own notification ID.

        NotificationManagerCompat
            .from(
                context
            )
            .notify(
                reminderId,
                notification
            )
    }


    // =========================================================
    // CHECK SAVED REMINDER STATE
    // =========================================================

    private fun isReminderStillEnabled(
        context: Context,
        reminderId: Int
    ): Boolean {

        val preferences =
            context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )


        val rawJson =
            preferences.getString(
                KEY_REMINDERS,
                null
            )


        // Compatibility with old reminder system.

        if (rawJson.isNullOrBlank()) {

            return preferences.getBoolean(
                "reminder_enabled",
                false
            )
        }


        return try {

            val array =
                JSONArray(
                    rawJson
                )


            for (
            index in
            0 until array.length()
            ) {

                val item =
                    array.getJSONObject(
                        index
                    )


                if (
                    item.getInt(
                        "id"
                    ) == reminderId
                ) {

                    return item.getBoolean(
                        "enabled"
                    )
                }
            }


            false

        } catch (_: Exception) {

            false
        }
    }


    // =========================================================
    // NEXT DAILY OCCURRENCE
    // =========================================================

    private fun scheduleNextOccurrence(
        context: Context,
        reminderId: Int,
        reminderType: String,
        hour: Int,
        minute: Int
    ) {

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager


        val intent =
            Intent(
                context,
                NotificationReceiver::class.java
            ).apply {


                action =
                    "fit-life_reminder_$reminderId"


                putExtra(
                    "reminder_id",
                    reminderId
                )


                putExtra(
                    "reminder_type",
                    reminderType
                )


                putExtra(
                    "reminder_hour",
                    hour
                )


                putExtra(
                    "reminder_minute",
                    minute
                )
            }


        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                reminderId,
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
                        hour
                    )


                    set(
                        Calendar.MINUTE,
                        minute
                    )


                    set(
                        Calendar.SECOND,
                        0
                    )


                    set(
                        Calendar.MILLISECOND,
                        0
                    )


                    add(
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
    // CHANNEL
    // =========================================================

    private fun createNotificationChannel(
        context: Context
    ) {

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                "FitLife Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {


                description =
                    "Workout, water and meal reminders"
            }


        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager


        manager.createNotificationChannel(
            channel
        )
    }


    companion object {

        private const val CHANNEL_ID =
            "fit-life_reminders"

        private const val PREFS_NAME =
            "FitLifePrefs"

        private const val KEY_REMINDERS =
            "saved_reminders_json"
    }
}