package com.smartdash.service

import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.smartdash.data.model.NotificationInfo
import com.smartdash.data.repository.NotificationRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SmartDashNotificationListener : NotificationListenerService() {

    @Inject
    lateinit var notificationRepository: NotificationRepository

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        val packageName = sbn.packageName ?: return
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val content = extras.getCharSequence("android.text")?.toString() ?: ""

        // Skip empty notifications
        if (title.isBlank() && content.isBlank()) return

        // Skip ongoing notifications (like media players, navigation)
        if (sbn.isOngoing) return

        val appName = try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast(".")
        }

        val icon = try {
            packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }

        val notificationInfo = NotificationInfo(
            packageName = packageName,
            appName = appName,
            title = title,
            content = content,
            timestamp = sbn.postTime,
            icon = icon
        )

        notificationRepository.addNotification(notificationInfo)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Optionally remove from our list
        sbn ?: return
        val title = sbn.notification?.extras?.getCharSequence("android.title")?.toString() ?: ""
        notificationRepository.removeNotification(sbn.packageName, title)
    }
}
