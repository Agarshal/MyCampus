package com.example.academicreminder.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.academicreminder.model.CalendarEvent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

object AlarmNotificationScheduler {
    const val ACTION_REMINDER_ONE_DAY_BEFORE = "com.example.academicreminder.REMINDER_ONE_DAY_BEFORE"
    const val ACTION_REMINDER_ON_DAY = "com.example.academicreminder.REMINDER_ON_DAY"
    
    // Notification times (9 AM for one day before, 8 AM on the day)
    private val REMINDER_TIME_ONE_DAY_BEFORE = LocalTime.of(9, 0) // 9:00 AM
    private val REMINDER_TIME_ON_DAY = LocalTime.of(8, 0) // 8:00 AM

    /**
     * Schedule alarms for an event (one day before and on the day)
     */
    fun scheduleEventReminders(context: Context, event: CalendarEvent) {
        if (event.id.isEmpty() || event.date.isEmpty()) return

        val eventDate = try {
            LocalDate.parse(event.date, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Schedule reminder one day before
        val oneDayBefore = eventDate.minusDays(1)
        if (oneDayBefore.isAfter(LocalDate.now()) || oneDayBefore.isEqual(LocalDate.now())) {
            scheduleAlarm(
                context = context,
                alarmManager = alarmManager,
                event = event,
                targetDate = oneDayBefore,
                targetTime = REMINDER_TIME_ONE_DAY_BEFORE,
                action = ACTION_REMINDER_ONE_DAY_BEFORE,
                requestCode = generateRequestCode(event.id, 1)
            )
        }

        // Schedule reminder on the day of the event
        if (eventDate.isAfter(LocalDate.now()) || eventDate.isEqual(LocalDate.now())) {
            scheduleAlarm(
                context = context,
                alarmManager = alarmManager,
                event = event,
                targetDate = eventDate,
                targetTime = REMINDER_TIME_ON_DAY,
                action = ACTION_REMINDER_ON_DAY,
                requestCode = generateRequestCode(event.id, 2)
            )
        }
    }

    /**
     * Cancel all alarms for an event
     */
    fun cancelEventReminders(context: Context, event: CalendarEvent) {
        if (event.id.isEmpty()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel one day before reminder
        val intent1Day = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER_ONE_DAY_BEFORE
            putExtra("event_id", event.id)
            putExtra("event_title", event.title)
            putExtra("event_description", event.description)
            putExtra("event_date", event.date)
            putExtra("is_faculty", event.visibleTo.contains("faculty"))
        }
        val pendingIntent1Day = PendingIntent.getBroadcast(
            context,
            generateRequestCode(event.id, 1),
            intent1Day,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent1Day)

        // Cancel on-day reminder
        val intentOnDay = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER_ON_DAY
            putExtra("event_id", event.id)
            putExtra("event_title", event.title)
            putExtra("event_description", event.description)
            putExtra("event_date", event.date)
            putExtra("is_faculty", event.visibleTo.contains("faculty"))
        }
        val pendingIntentOnDay = PendingIntent.getBroadcast(
            context,
            generateRequestCode(event.id, 2),
            intentOnDay,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntentOnDay)
    }

    /**
     * Reschedule all reminders for all events (useful on app start or when events are updated)
     */
    fun rescheduleAllReminders(context: Context, events: List<CalendarEvent>) {
        events.forEach { event ->
            cancelEventReminders(context, event)
            scheduleEventReminders(context, event)
        }
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        event: CalendarEvent,
        targetDate: LocalDate,
        targetTime: LocalTime,
        action: String,
        requestCode: Int
    ) {
        val targetDateTime = LocalDateTime.of(targetDate, targetTime)
        val now = LocalDateTime.now()

        // Only schedule if the target time is in the future
        if (targetDateTime.isBefore(now)) {
            return
        }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, targetDate.year)
            set(Calendar.MONTH, targetDate.monthValue - 1) // Calendar months are 0-indexed
            set(Calendar.DAY_OF_MONTH, targetDate.dayOfMonth)
            set(Calendar.HOUR_OF_DAY, targetTime.hour)
            set(Calendar.MINUTE, targetTime.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra("event_id", event.id)
            putExtra("event_title", event.title)
            putExtra("event_description", event.description)
            putExtra("event_date", event.date)
            putExtra("is_faculty", event.visibleTo.contains("faculty"))
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use setExactAndAllowWhileIdle to ensure alarms fire even in doze mode
        // minSdk is 26, so this is always available
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    /**
     * Generate a unique request code for each alarm
     * Uses event ID hash + reminder type to ensure uniqueness
     */
    private fun generateRequestCode(eventId: String, reminderType: Int): Int {
        return (eventId.hashCode() and 0x7FFFFFFF) * 10 + reminderType
    }
}
