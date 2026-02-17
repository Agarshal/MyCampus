package com.example.academicreminder.model

data class UserProfile(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val department: String = "",
    val year: String = "",
    val semester: String = "",
    val role: String = "" // "student" or "faculty" (from login choice)
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "phoneNumber" to phoneNumber,
            "department" to department,
            "year" to year,
            "semester" to semester,
            "role" to role
        )
    }

    companion object {
        fun fromMap(userId: String, map: Map<String, Any>): UserProfile {
            return UserProfile(
                userId = userId,
                name = map["name"] as? String ?: "",
                email = map["email"] as? String ?: "",
                phoneNumber = map["phoneNumber"] as? String ?: "",
                department = map["department"] as? String ?: "",
                year = map["year"] as? String ?: "",
                semester = map["semester"] as? String ?: "",
                role = map["role"] as? String ?: ""
            )
        }
    }
}
