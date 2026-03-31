package com.smartdash

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SmartDashApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val serviceChannel = NotificationChannel(
            LOCK_SCREEN_CHANNEL_ID,
            "Lock Screen Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps SmartDash lock screen active"
            setShowBadge(false)
        }

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(serviceChannel)
    }

    companion object {
        const val LOCK_SCREEN_CHANNEL_ID = "smartdash_lock_screen"
    }
}
