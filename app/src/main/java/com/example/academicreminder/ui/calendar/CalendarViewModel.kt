package com.example.academicreminder.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.academicreminder.data.EventRepository
import com.example.academicreminder.model.CalendarEvent
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalendarViewModel(role: String) : ViewModel() {

    val events: StateFlow<List<CalendarEvent>> = EventRepository.events
    val error: StateFlow<String?> = EventRepository.error

    private val userRole = role

    init {
        // CRITICAL: Verify authentication before starting Firestore listener
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            Log.d("CalendarViewModel", "User authenticated (${currentUser.uid}), starting event listener")
            EventRepository.startListening(userRole)
        } else {
            Log.e("CalendarViewModel", "Cannot start listener: User is not authenticated")
            // EventRepository will handle the error state
            EventRepository.startListening(userRole) // Will set error state internally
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


