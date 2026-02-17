package com.example.academicreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getStringExtra("event_id") ?: return
        val eventTitle = intent.getStringExtra("event_title") ?: "Academic Event"
        val eventDescription = intent.getStringExtra("event_description") ?: ""
        val eventDate = intent.getStringExtra("event_date") ?: ""
        val isFaculty = intent.getBooleanExtra("is_faculty", false)
        
        val action = intent.action ?: return

        // Ensure notification channel exists
        NotificationHelper.ensureChannel(context)

        // Determine reminder type based on action
        val reminderType = when (action) {
            AlarmNotificationScheduler.ACTION_REMINDER_ONE_DAY_BEFORE -> ReminderType.ONE_DAY_BEFORE
            AlarmNotificationScheduler.ACTION_REMINDER_ON_DAY -> ReminderType.ON_DAY
            else -> ReminderType.ON_DAY
        }

        // Generate unique notification ID based on event ID and reminder type
        val notificationId = generateNotificationId(eventId, reminderType)

        // Show notification
        NotificationHelper.showEventReminderNotification(
            context = context,
            notificationId = notificationId,
            eventId = eventId,
            title = eventTitle,
            message = buildReminderMessage(eventDescription, eventDate, reminderType),
            isFaculty = isFaculty
        )
    }

    private fun buildReminderMessage(
        description: String,
        date: String,
        reminderType: ReminderType
    ): String {
        val prefix = when (reminderType) {
            ReminderType.ONE_DAY_BEFORE -> "Reminder: You have an event tomorrow"
            ReminderType.ON_DAY -> "Reminder: You have an event today"
        }
        
        val dateFormatted = try {
            val parsedDate = java.time.LocalDate.parse(date, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
            parsedDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"))
        } catch (e: Exception) {
            date
        }
        
        return "$prefix ($dateFormatted).\n${if (description.isNotBlank()) description else "No additional details."}"
    }

    private fun generateNotificationId(eventId: String, reminderType: ReminderType): Int {
        return (eventId.hashCode() and 0x7FFFFFFF) * 10 + reminderType.ordinal
    }

    private enum class ReminderType {
        ONE_DAY_BEFORE,
        ON_DAY
    }
}
