package com.example.academicreminder.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.academicreminder.MainActivity
import com.example.academicreminder.R

object NotificationHelper {
    const val CHANNEL_ID = "event_reminders"
    const val ACTION_CONFIRM_COMPLETION = "com.example.academicreminder.CONFIRM_COMPLETION"
    const val ACTION_DISMISS = "com.example.academicreminder.DISMISS"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Event reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders for upcoming academic events"
            enableVibration(true)
            enableLights(true)
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    fun showEventReminder(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    /**
     * Show event reminder notification with action buttons for faculty members
     */
    fun showEventReminderNotification(
        context: Context,
        notificationId: Int,
        eventId: String,
        title: String,
        message: String,
        isFaculty: Boolean
    ) {
        ensureChannel(context)

        // Create intent to open app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        // Add action buttons for faculty members
        if (isFaculty) {
            // Confirm completion action
            val confirmIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_CONFIRM_COMPLETION
                putExtra("event_id", eventId)
                putExtra("notification_id", notificationId)
            }
            val confirmPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId * 100 + 1,
                confirmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.addAction(
                R.mipmap.ic_launcher,
                "Mark as Completed",
                confirmPendingIntent
            )
        }

        // Dismiss action
        val dismissIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra("notification_id", notificationId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 100 + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder.addAction(
            R.mipmap.ic_launcher,
            "Dismiss",
            dismissPendingIntent
        )

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}

