package com.d2s.emoney.config

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import jakarta.annotation.PostConstruct
import java.io.IOException

@Configuration
class FirebaseConfig {
    private val log = LoggerFactory.getLogger(FirebaseConfig::class.java)

    @PostConstruct
    fun initFirebase() {
        try {
            if (FirebaseApp.getApps().isNotEmpty()) {
                log.info("Firebase has already been initialized.")
                return
            }

            // 1. Try to load credentials from default environment variable location
            var credentials = try {
                GoogleCredentials.getApplicationDefault()
            } catch (e: IOException) {
                null
            }

            // 2. Fallback to reading file from classpath resource
            if (credentials == null) {
                val resource = ClassPathResource("firebase-service-account.json")
                if (resource.exists()) {
                    credentials = GoogleCredentials.fromStream(resource.inputStream)
                    log.info("Loaded Firebase credentials from classpath resource 'firebase-service-account.json'")
                }
            }

            if (credentials != null) {
                val options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build()
                FirebaseApp.initializeApp(options)
                log.info("Firebase Admin SDK initialized successfully.")
            } else {
                log.warn("==========================================================================")
                log.warn("Firebase credentials (firebase-service-account.json) not found!")
                log.warn("FCM Push notifications will not be sent. Please configure credentials to enable.")
                log.warn("==========================================================================")
            }
        } catch (e: Exception) {
            log.error("Failed to initialize Firebase Admin SDK", e)
        }
    }
}
