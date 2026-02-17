package com.example.academicreminder.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import com.example.academicreminder.data.EventRepository
import com.example.academicreminder.model.CalendarEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            NotificationHelper.ACTION_CONFIRM_COMPLETION -> {
                val eventId = intent.getStringExtra("event_id")
                val notificationId = intent.getIntExtra("notification_id", -1)
                
                if (eventId != null) {
                    handleCompletionConfirmation(context, eventId, notificationId)
                }
            }
            NotificationHelper.ACTION_DISMISS -> {
                val notificationId = intent.getIntExtra("notification_id", -1)
                if (notificationId != -1) {
                    NotificationManagerCompat.from(context).cancel(notificationId)
                }
            }
        }
    }

    private fun handleCompletionConfirmation(
        context: Context,
        eventId: String,
        notificationId: Int
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get the current event from Firestore
                val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                val doc = db.collection("events").document(eventId).get().await()
                
                if (doc.exists()) {
                    val event = CalendarEvent.fromMap(
                        id = doc.id,
                        map = doc.data ?: emptyMap()
                    )
                    
                    // Update event as completed
                    val updatedEvent = event.copy(isCompleted = true)
                    val result = EventRepository.updateEvent(updatedEvent)
                    
                    CoroutineScope(Dispatchers.Main).launch {
                        if (result.isSuccess) {
                            // Cancel the notification
                            if (notificationId != -1) {
                                NotificationManagerCompat.from(context).cancel(notificationId)
                            }
                            
                            // Show confirmation toast
                            Toast.makeText(
                                context,
                                "Event marked as completed",
                                Toast.LENGTH_SHORT
                            ).show()
                            
                            // Cancel any remaining alarms for this event
                            AlarmNotificationScheduler.cancelEventReminders(context, updatedEvent)
                        } else {
                            Toast.makeText(
                                context,
                                "Failed to mark event as completed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(
                        context,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
