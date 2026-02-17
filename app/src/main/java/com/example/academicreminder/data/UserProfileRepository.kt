package com.example.academicreminder.data

import com.example.academicreminder.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

object UserProfileRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getProfile(userId: String): UserProfile? {
        return try {
            val doc = db.collection("users").document(userId).get().await()
            if (!doc.exists()) return null
            UserProfile.fromMap(userId = doc.id, map = doc.data ?: emptyMap())
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        return try {
            db.collection("users")
                .document(profile.userId)
                .set(profile.toMap(), SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

