package com.smartdash.data.repository

import android.content.Context
import android.content.pm.PackageManager
import com.smartdash.data.model.NotificationInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _notifications = MutableStateFlow<List<NotificationInfo>>(emptyList())
    val notifications: StateFlow<List<NotificationInfo>> = _notifications.asStateFlow()

    private val maxNotifications = 20
    private val packageManager = context.packageManager

    // Packages to exclude from notification feed
    private val excludedPackages = setOf(
        "com.android.systemui",
        "com.smartdash",
        "android",
        "com.android.providers.downloads"
    )

    fun addNotification(notification: NotificationInfo) {
        if (notification.packageName in excludedPackages) return
        if (notification.title.isBlank() && notification.content.isBlank()) return

        val current = _notifications.value.toMutableList()

        // Remove duplicates (same app + title + content)
        current.removeAll { existing ->
            existing.packageName == notification.packageName &&
            existing.title == notification.title &&
            existing.content == notification.content
        }

        current.add(0, notification)

        // Keep only the most recent
        if (current.size > maxNotifications) {
            _notifications.value = current.take(maxNotifications)
        } else {
            _notifications.value = current
        }
    }

    fun removeNotification(packageName: String, title: String) {
        _notifications.value = _notifications.value.filterNot {
            it.packageName == packageName && it.title == title
        }
    }

    fun clearAll() {
        _notifications.value = emptyList()
    }

    fun getRecentNotifications(count: Int = 5): List<NotificationInfo> {
        return _notifications.value.take(count)
    }

    fun getNotificationsForApp(packageName: String): List<NotificationInfo> {
        return _notifications.value.filter { it.packageName == packageName }
    }

    fun getAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName.substringAfterLast(".")
        }
    }
}
