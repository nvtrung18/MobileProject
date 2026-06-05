package com.example.ui_emoney.service

import com.example.ui_emoney.data.AppNotificationNotifier
import com.example.ui_emoney.data.AppDependencies
import com.example.ui_emoney.data.NotificationEventBus
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        AppDependencies.init(applicationContext)
        scope.launch {
            val tokenStore = AppDependencies.getTokenStore()
            tokenStore.saveFcmToken(token)
            
            val accessToken = tokenStore.accessToken.first()
            if (!accessToken.isNullOrEmpty()) {
                AppDependencies.notificationRepository.registerFcmToken(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        val title = message.notification?.title ?: message.data["title"] ?: "E-Money"
        val body = message.notification?.body ?: message.data["message"] ?: message.data["body"] ?: ""
        
        NotificationEventBus.show(title, body)
        AppNotificationNotifier.show(this, title, body)
    }
}
