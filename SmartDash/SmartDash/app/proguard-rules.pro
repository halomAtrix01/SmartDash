# ─── SmartDash ProGuard Rules ────────────────────────────────────────────────

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Gson
-keep class com.smartdash.data.model.** { *; }
-keepclassmembers class com.smartdash.data.model.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Keep notification listener
-keep class com.smartdash.service.SmartDashNotificationListener { *; }

# Keep receivers
-keep class com.smartdash.receiver.** { *; }
