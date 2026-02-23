package com.example.academicreminder.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.academicreminder.data.EventRepository
import com.example.academicreminder.model.CalendarEvent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CalendarViewModel(role: String) : ViewModel() {

    val events: StateFlow<List<CalendarEvent>> = EventRepository.events
    val error: StateFlow<String?> = EventRepository.error

    // role still used by UI for permissions and labeling
    val userRole: String = role

    init {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            Log.d(
                "CalendarViewModel",
                "User authenticated (${currentUser.uid}), waiting for token before starting event listener"
            )
            currentUser.getIdToken(true)
                .addOnCompleteListener { task ->
                    if (FirebaseAuth.getInstance().currentUser != null) {
                        if (task.isSuccessful) {
                            Log.d("CalendarViewModel", "Token ready, starting global event listener")
                        }
                        EventRepository.startListening()
                    }
                }
        } else {
            Log.e("CalendarViewModel", "Cannot start listener: User is not authenticated")
            EventRepository.startListening()
        }
    }

    fun addEvent(event: CalendarEvent) {
        viewModelScope.launch {
            EventRepository.addEvent(event)
        }
    }

    fun updateEvent(event: CalendarEvent) {
        viewModelScope.launch {
            EventRepository.updateEvent(event)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            EventRepository.deleteEvent(eventId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        EventRepository.stopListening()
    }
}


