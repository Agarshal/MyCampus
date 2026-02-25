package com.example.academicreminder.notifications

import android.util.Log
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object FcmTokenManager {

    private const val TAG = "FcmTokenManager"
    private const val FIELD_FCM_TOKEN = "fcmToken"

    /**
     * Store the given FCM token under users/{uid}/fcmToken, but only if a user
     * is currently authenticated.
     */
    fun storeCurrentUserToken(token: String?) {
        if (token.isNullOrBlank()) {
            Log.w(TAG, "FCM token is null or blank, skipping save")
            return
        }

        val user = Firebase.auth.currentUser
        if (user == null) {
            Log.d(TAG, "User not authenticated, skipping FCM token save")
            return
        }

        val uid = user.uid
        val db = Firebase.firestore
        val data = mapOf(FIELD_FCM_TOKEN to token)

        db.collection("users")
            .document(uid)
            .set(data, SetOptions.merge())
            .addOnSuccessListener {
                Log.d(TAG, "FCM token saved for uid=$uid")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Failed to save FCM token for uid=$uid", e)
            }
    }
}

