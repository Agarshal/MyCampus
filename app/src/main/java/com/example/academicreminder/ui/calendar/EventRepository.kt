package com.example.academicreminder.data

import android.util.Log
import com.example.academicreminder.model.CalendarEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

object EventRepository {

    private val db = FirebaseFirestore.getInstance()
    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events: StateFlow<List<CalendarEvent>> = _events

    private var listenerRegistration: ListenerRegistration? = null
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun startListening(role: String) {
        // Remove existing listener if any
        listenerRegistration?.remove()

        listenerRegistration = db.collection("events")
            .whereArrayContains("visibleTo", role)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _error.value = "Error loading events: ${error.message}"
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val eventList = snapshot.documents.mapNotNull { doc ->
                        try {
                            CalendarEvent.fromMap(
                                id = doc.id,
                                map = doc.data ?: emptyMap()
                            )
                        } catch (e: Exception) {
                            _error.value = "Error parsing event: ${e.message}"
                            null
                        }
                    }
                    _events.value = eventList
                    _error.value = null
                } else {
                    _events.value = emptyList()
                }
            }
    }

    suspend fun addEvent(event: CalendarEvent): Result<String> {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            return Result.failure(IllegalStateException("User must be authenticated to add events"))
        }
        return try {
            val docRef = db.collection("events").add(event.toMap()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEvent(event: CalendarEvent): Result<Unit> {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            return Result.failure(IllegalStateException("User must be authenticated to update events"))
        }
        return try {
            if (event.id.isEmpty()) {
                return Result.failure(IllegalArgumentException("Event ID is required for update"))
            }
            db.collection("events").document(event.id)
                .set(event.toMap())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            return Result.failure(IllegalStateException("User must be authenticated to delete events"))
        }
        return try {
            if (eventId.isEmpty()) {
                return Result.failure(IllegalArgumentException("Event ID is required for delete"))
            }
            db.collection("events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }
}
