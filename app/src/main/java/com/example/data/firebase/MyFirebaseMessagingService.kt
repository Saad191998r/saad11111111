package com.example.data.firebase

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        // Handle receiving notifications
    }

    override fun onNewToken(token: String) {
        // Update user token in Firestore
    }
}
