package com.example.academicreminder.model

data class CalendarEvent(
    val id: String = "", // Firestore document ID
    val title: String = "",
    val description: String = "",
    val date: String = "", // yyyy-MM-dd
    val category: String = "",
    val visibleTo: List<String> = emptyList(),
    val isCompleted: Boolean = false,

    // 🔔 ADD THESE TWO
    val dayReminderSent: Boolean = false,
    val morningReminderSent: Boolean = false
) {

    fun toMap(): Map<String, Any> {
        return mapOf(
            "title" to title,
            "description" to description,
            "date" to date,
            "category" to category,
            "visibleTo" to visibleTo,
            "isCompleted" to isCompleted,

            // 🔔 ADD HERE TOO
            "dayReminderSent" to dayReminderSent,
            "morningReminderSent" to morningReminderSent
        )
    }

    companion object {
        fun fromMap(id: String, map: Map<String, Any>): CalendarEvent {
            return CalendarEvent(
                id = id,
                title = map["title"] as? String ?: "",
                description = map["description"] as? String ?: "",
                date = map["date"] as? String ?: "",
                category = map["category"] as? String ?: "",
                visibleTo = (map["visibleTo"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                isCompleted = map["isCompleted"] as? Boolean ?: false,

                // 🔔 ADD HERE TOO (important)
                dayReminderSent = map["dayReminderSent"] as? Boolean ?: false,
                morningReminderSent = map["morningReminderSent"] as? Boolean ?: false
            )
        }
    }
}
