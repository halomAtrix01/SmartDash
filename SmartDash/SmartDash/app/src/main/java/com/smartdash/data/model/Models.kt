package com.smartdash.data.model

import android.graphics.drawable.Drawable

// ─── Weather ────────────────────────────────────────────────────────────────

data class WeatherData(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val description: String,
    val iconCode: String,
    val cityName: String,
    val windSpeed: Double,
    val tempMin: Double,
    val tempMax: Double,
    val sunrise: Long,
    val sunset: Long
) {
    val temperatureInt: Int get() = temperature.toInt()
    val feelsLikeInt: Int get() = feelsLike.toInt()
    val tempMinInt: Int get() = tempMin.toInt()
    val tempMaxInt: Int get() = tempMax.toInt()

    val weatherEmoji: String get() = when {
        iconCode.startsWith("01") -> if (iconCode.endsWith("d")) "☀️" else "🌙"
        iconCode.startsWith("02") -> if (iconCode.endsWith("d")) "⛅" else "☁️"
        iconCode.startsWith("03") -> "☁️"
        iconCode.startsWith("04") -> "☁️"
        iconCode.startsWith("09") -> "🌧️"
        iconCode.startsWith("10") -> "🌦️"
        iconCode.startsWith("11") -> "⛈️"
        iconCode.startsWith("13") -> "❄️"
        iconCode.startsWith("50") -> "🌫️"
        else -> "🌡️"
    }
}

// ─── OpenWeatherMap API Response Models ─────────────────────────────────────

data class WeatherApiResponse(
    val main: MainWeather,
    val weather: List<WeatherDescription>,
    val wind: WindData,
    val sys: SysData,
    val name: String
)

data class MainWeather(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int,
    val temp_min: Double,
    val temp_max: Double
)

data class WeatherDescription(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class WindData(
    val speed: Double
)

data class SysData(
    val sunrise: Long,
    val sunset: Long
)

// ─── Quotes ─────────────────────────────────────────────────────────────────

data class Quote(
    val text: String,
    val author: String,
    val isOffline: Boolean = false
)

// ZenQuotes API response
data class ZenQuoteResponse(
    val q: String,   // quote text
    val a: String,   // author
    val h: String    // html formatted
)

// ─── App Usage ──────────────────────────────────────────────────────────────

data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long,
    val lastUsed: Long,
    val launchCount: Int,
    val icon: Drawable?
) {
    val usageTimeFormatted: String get() {
        val hours = usageTimeMs / (1000 * 60 * 60)
        val minutes = (usageTimeMs / (1000 * 60)) % 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "<1m"
        }
    }
}

// ─── Notifications ──────────────────────────────────────────────────────────

data class NotificationInfo(
    val packageName: String,
    val appName: String,
    val title: String,
    val content: String,
    val timestamp: Long,
    val icon: Drawable?
)

// ─── Dashboard State ────────────────────────────────────────────────────────

data class DashboardState(
    val weather: WeatherData? = null,
    val quote: Quote? = null,
    val topApps: List<AppUsageInfo> = emptyList(),
    val recentNotifications: List<NotificationInfo> = emptyList(),
    val isWeatherLoading: Boolean = true,
    val isQuoteLoading: Boolean = true,
    val weatherError: String? = null,
    val quoteError: String? = null,
    val isLockScreenEnabled: Boolean = false,
    val userName: String = "User"
)
