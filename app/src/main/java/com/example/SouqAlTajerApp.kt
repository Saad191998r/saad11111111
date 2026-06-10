package com.example

import android.app.Application
import android.util.Log
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class SouqAlTajerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("SouqAlTajerApp", "onCreate called")
        try {
            // Check if already initialized first
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
                Log.d("SouqAlTajerApp", "FirebaseApp initialized with default")
            }
        } catch (e: Exception) {
            Log.e("SouqAlTajerApp", "Default FirebaseApp initialization failed, trying manual", e)
            try {
                // Manual initialization with dummy options if resources are missing
                val options = FirebaseOptions.Builder()
                    .setApiKey("AI_STUDIO_MOCK_KEY")
                    .setApplicationId("com.aistudio.souqaltajer.xzkqjy")
                    .setProjectId("ai-studio-project")
                    .build()
                FirebaseApp.initializeApp(this, options)
                Log.d("SouqAlTajerApp", "FirebaseApp initialized with manual options as [DEFAULT]")
            } catch (e2: Exception) {
                Log.e("SouqAlTajerApp", "Manual FirebaseApp initialization failed", e2)
            }
        }
    }
}
