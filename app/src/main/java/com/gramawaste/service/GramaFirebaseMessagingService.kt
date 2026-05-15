package com.gramawaste.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.gramawaste.utils.NotificationHelper

class GramaFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"] ?: "Grama Waste"
        val body = message.notification?.body ?: message.data["body"] ?: ""

        NotificationHelper.sendArrivalAlert(this, title, body)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // In production: send this token to your server/Firebase to enable targeted push notifications
    }
}
