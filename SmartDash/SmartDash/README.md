# 🚀 SmartDash — Smart Lock Screen Dashboard

A Material You Android lock screen replacement that shows you what matters most — **time, weather, motivational quotes, your most-used apps, and recent notifications** — all without unlocking your phone.

---

## ✨ Features

| Feature | Details |
|---|---|
| **Smart Lock Screen** | Overlay dashboard appears when screen wakes — before unlock |
| **Live Weather** | OpenWeatherMap API with GPS location, auto-refresh every 15min |
| **Motivational Quotes** | ZenQuotes API + 100+ curated offline fallback quotes |
| **Top Apps** | Shows your 6 most-used apps (last 7 days) via UsageStatsManager |
| **Quick Launch** | Tap any top app from lock screen to open it directly |
| **Notification Feed** | Recent notifications from all apps via NotificationListenerService |
| **Material You** | Dynamic color theming from your wallpaper (Android 12+) |
| **Persistent Service** | Survives reboots via BOOT_COMPLETED receiver |

---

## 🛠 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1) or newer
- JDK 17
- Android SDK 34 (Android 14)
- Physical device recommended (lock screen features need real hardware)

### Step 1: Clone & Open
```bash
git clone https://github.com/YOUR_USERNAME/SmartDash.git
cd SmartDash
```
Open in Android Studio.

### Step 2: Get OpenWeatherMap API Key (FREE)
1. Go to [openweathermap.org/api](https://openweathermap.org/api)
2. Sign up for a free account
3. Go to "API Keys" in your profile
4. Copy your API key

### Step 3: Add Your API Key
Open `app/build.gradle.kts` and replace:
```kotlin
buildConfigField("String", "WEATHER_API_KEY", "\"YOUR_OPENWEATHERMAP_API_KEY\"")
```
with your actual key:
```kotlin
buildConfigField("String", "WEATHER_API_KEY", "\"abc123your_key_here\"")
```

> **Security tip**: For production, use `local.properties` or environment variables instead of hardcoding.

### Step 4: Build & Run
```bash
./gradlew assembleDebug
```
Or just press ▶️ in Android Studio.

### Step 5: Grant Permissions
On first launch, SmartDash will ask for several permissions. You also need to manually grant:

| Permission | Where to Grant | Why |
|---|---|---|
| **Location** | Auto-prompted on launch | Weather for your city |
| **Usage Access** | Settings → Apps → Special Access → Usage Access | Track most-used apps |
| **Display Over Apps** | Settings → Apps → Special Access → Display Over Other Apps | Lock screen overlay |
| **Notification Access** | Settings → Notifications → Notification Access | Show recent notifications |

The app's **Permissions** card will guide you to each setting.

### Step 6: Enable Lock Screen
Toggle **"Smart Lock Screen"** ON in the dashboard. Done!

---

## 📁 Project Architecture

```
com.smartdash/
├── SmartDashApp.kt              # Application class (Hilt + notification channels)
├── MainActivity.kt              # Main entry, permission handling
├── di/
│   └── NetworkModule.kt         # Hilt DI for Retrofit, API services
├── data/
│   ├── model/
│   │   └── Models.kt            # All data classes (Weather, Quote, AppUsage, etc.)
│   ├── api/
│   │   └── ApiServices.kt       # Retrofit interfaces (Weather + Quotes)
│   ├── local/
│   │   └── OfflineQuotes.kt     # 100+ curated fallback quotes
│   └── repository/
│       ├── WeatherRepository.kt      # Weather fetching + caching + location
│       ├── QuoteRepository.kt        # API quotes + offline fallback
│       ├── UsageStatsRepository.kt   # Top apps via UsageStatsManager
│       └── NotificationRepository.kt # Notification capture + state
├── viewmodel/
│   └── DashboardViewModel.kt    # Central state management
├── ui/
│   ├── theme/
│   │   └── Theme.kt             # Material You dynamic color theme
│   ├── components/
│   │   └── DashboardComponents.kt  # Reusable widgets (Weather, Quote, Apps, etc.)
│   └── screens/
│       ├── DashboardScreen.kt   # Main in-app dashboard
│       └── LockScreenActivity.kt # Lock screen overlay activity
├── service/
│   ├── LockScreenService.kt     # Foreground service + screen state listener
│   └── SmartDashNotificationListener.kt  # Captures notifications
└── receiver/
    └── Receivers.kt             # Boot receiver + screen state receiver
```

---

## 🔑 How the Lock Screen Works

1. **LockScreenService** runs as a foreground service (survives app close)
2. It registers a `BroadcastReceiver` for `ACTION_SCREEN_OFF`
3. When screen turns off → it launches `LockScreenActivity`
4. `LockScreenActivity` uses `setShowWhenLocked(true)` + `setTurnScreenOn(true)` to appear **over** the system lock screen
5. User can:
   - View dashboard content
   - Tap any top app to launch it directly
   - Swipe up to dismiss and go to the normal lock screen

---

## 🎨 Customization

### Change Weather City Fallback
In `WeatherRepository.kt`, change the fallback city:
```kotlin
private suspend fun tryFallbackWeather(): Result<WeatherData>? {
    return try {
        getWeatherByCity("Schmalkalden")  // Your city here
    } catch (e: Exception) { null }
}
```

### Change Quote Refresh Interval
In `QuoteRepository.kt`, adjust `cacheValidityMs`:
```kotlin
private val cacheValidityMs = 60 * 60 * 1000L  // 1 hour (change as needed)
```

### Change Number of Top Apps
In `DashboardViewModel.kt`:
```kotlin
val topApps = usageStatsRepository.getTopApps(count = 8)  // Show more/fewer
```

---

## 🐛 Known Limitations

1. **Android 14+ restrictions**: Some OEMs (Samsung, Xiaomi) aggressively kill background services. You may need to disable battery optimization for SmartDash.
2. **Notification content**: Due to Android sandboxing, we can only read notification text, not interact with app data directly.
3. **First weather load**: Takes a few seconds to get GPS fix. Falls back to "Berlin" if location fails.
4. **ZenQuotes rate limit**: Free tier allows ~5 requests/30 seconds. Offline quotes kick in if rate-limited.

---

## 📦 Tech Stack

- **Kotlin** + **Jetpack Compose** (100% Compose UI)
- **Material 3** / Material You with dynamic colors
- **Hilt** for dependency injection
- **Retrofit + OkHttp** for networking
- **Coroutines + Flow** for async/reactive
- **FusedLocationProvider** for GPS
- **UsageStatsManager** for app usage tracking
- **NotificationListenerService** for notification capture

---

## 📄 License

MIT License — use it, modify it, ship it. Just don't blame me if your phone catches fire. 🔥
