package com.smartdash.data.repository

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import com.smartdash.data.model.AppUsageInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val packageManager = context.packageManager

    // Packages to exclude (system apps, launchers, settings)
    private val excludedPackages = setOf(
        "com.android.launcher",
        "com.android.launcher3",
        "com.android.systemui",
        "com.android.settings",
        "com.android.vending",  // Play Store
        "com.google.android.permissioncontroller",
        "com.google.android.packageinstaller",
        "com.smartdash",  // Exclude ourselves
        "com.android.providers.downloads",
        "com.android.inputmethod.latin",
        "com.google.android.inputmethod.latin"
    )

    fun getTopApps(count: Int = 6, daysBack: Int = 7): List<AppUsageInfo> {
        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -daysBack)
        val startTime = calendar.timeInMillis

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, startTime, endTime
        )

        if (usageStatsList.isNullOrEmpty()) return emptyList()

        // Aggregate by package
        val aggregated = mutableMapOf<String, AggregatedUsage>()
        for (stat in usageStatsList) {
            if (stat.packageName in excludedPackages) continue
            if (stat.totalTimeInForeground <= 0) continue

            val existing = aggregated[stat.packageName]
            if (existing != null) {
                aggregated[stat.packageName] = existing.copy(
                    totalTimeMs = existing.totalTimeMs + stat.totalTimeInForeground,
                    lastUsed = maxOf(existing.lastUsed, stat.lastTimeUsed)
                )
            } else {
                aggregated[stat.packageName] = AggregatedUsage(
                    totalTimeMs = stat.totalTimeInForeground,
                    lastUsed = stat.lastTimeUsed
                )
            }
        }

        return aggregated.entries
            .sortedByDescending { it.value.totalTimeMs }
            .take(count)
            .mapNotNull { (packageName, usage) ->
                try {
                    val appInfo = packageManager.getApplicationInfo(packageName, 0)
                    val appName = packageManager.getApplicationLabel(appInfo).toString()
                    val icon = try {
                        packageManager.getApplicationIcon(packageName)
                    } catch (e: Exception) {
                        null
                    }

                    AppUsageInfo(
                        packageName = packageName,
                        appName = appName,
                        usageTimeMs = usage.totalTimeMs,
                        lastUsed = usage.lastUsed,
                        launchCount = 0, // Not easily available pre-API 30
                        icon = icon
                    )
                } catch (e: PackageManager.NameNotFoundException) {
                    null
                }
            }
    }

    fun hasPermission(): Boolean {
        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val startTime = calendar.timeInMillis

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, startTime, endTime
        )
        return stats != null && stats.isNotEmpty()
    }

    private data class AggregatedUsage(
        val totalTimeMs: Long,
        val lastUsed: Long
    )
}
