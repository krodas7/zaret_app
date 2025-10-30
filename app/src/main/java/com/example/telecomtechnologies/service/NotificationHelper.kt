package com.example.telecomtechnologies.service

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

object NotificationHelper {
    
    /**
     * Sends a notification to coordinator when team leader's balance is below threshold
     */
    suspend fun notifyLowBalance(coordinatorId: String, teamLeaderName: String, balance: Double) {
        try {
            // Get coordinator's FCM token
            val firestore = FirebaseFirestore.getInstance()
            val coordinatorDoc = firestore.collection("users")
                .document(coordinatorId)
                .get()
                .await()
            
            val fcmToken = coordinatorDoc.getString("fcmToken")
            
            if (!fcmToken.isNullOrBlank()) {
                // In production, you would call your backend API to send the notification
                // For now, we'll use Firestore to store pending notifications
                val notification = hashMapOf(
                    "title" to "⚠️ Balance Bajo",
                    "body" to "$teamLeaderName tiene un balance de \$${"%.2f".format(balance)}",
                    "recipientId" to coordinatorId,
                    "timestamp" to System.currentTimeMillis(),
                    "read" to false
                )
                
                firestore.collection("notifications")
                    .add(notification)
                    .await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Gets the current device FCM token
     */
    suspend fun getCurrentToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            null
        }
    }
}





