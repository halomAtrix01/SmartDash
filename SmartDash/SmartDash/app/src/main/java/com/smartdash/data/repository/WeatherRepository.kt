package com.smartdash.data.repository

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.smartdash.BuildConfig
import com.smartdash.data.api.WeatherApiService
import com.smartdash.data.model.WeatherData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val weatherApi: WeatherApiService
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var cachedWeather: WeatherData? = null
    private var lastFetchTime: Long = 0
    private val cacheValidityMs = 15 * 60 * 1000L // 15 minutes

    suspend fun getWeather(forceRefresh: Boolean = false): Result<WeatherData> {
        // Return cached if valid
        if (!forceRefresh && cachedWeather != null &&
            System.currentTimeMillis() - lastFetchTime < cacheValidityMs
        ) {
            return Result.success(cachedWeather!!)
        }

        return try {
            val location = getCurrentLocation()
            val response = weatherApi.getCurrentWeather(
                latitude = location.first,
                longitude = location.second,
                apiKey = BuildConfig.WEATHER_API_KEY
            )

            val weatherData = WeatherData(
                temperature = response.main.temp,
                feelsLike = response.main.feels_like,
                humidity = response.main.humidity,
                description = response.weather.firstOrNull()?.description?.replaceFirstChar {
                    it.titlecase()
                } ?: "Unknown",
                iconCode = response.weather.firstOrNull()?.icon ?: "01d",
                cityName = response.name,
                windSpeed = response.wind.speed,
                tempMin = response.main.temp_min,
                tempMax = response.main.temp_max,
                sunrise = response.sys.sunrise,
                sunset = response.sys.sunset
            )

            cachedWeather = weatherData
            lastFetchTime = System.currentTimeMillis()
            Result.success(weatherData)
        } catch (e: Exception) {
            // Try fallback city if location fails
            tryFallbackWeather() ?: Result.failure(e)
        }
    }

    suspend fun getWeatherByCity(city: String): Result<WeatherData> {
        return try {
            val response = weatherApi.getWeatherByCity(
                cityName = city,
                apiKey = BuildConfig.WEATHER_API_KEY
            )

            val weatherData = WeatherData(
                temperature = response.main.temp,
                feelsLike = response.main.feels_like,
                humidity = response.main.humidity,
                description = response.weather.firstOrNull()?.description?.replaceFirstChar {
                    it.titlecase()
                } ?: "Unknown",
                iconCode = response.weather.firstOrNull()?.icon ?: "01d",
                cityName = response.name,
                windSpeed = response.wind.speed,
                tempMin = response.main.temp_min,
                tempMax = response.main.temp_max,
                sunrise = response.sys.sunrise,
                sunset = response.sys.sunset
            )

            cachedWeather = weatherData
            lastFetchTime = System.currentTimeMillis()
            Result.success(weatherData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): Pair<Double, Double> {
        return suspendCancellableCoroutine { continuation ->
            val cancellationToken = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    continuation.resume(Pair(location.latitude, location.longitude))
                } else {
                    // Fallback: try last known location
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            continuation.resume(Pair(lastLoc.latitude, lastLoc.longitude))
                        } else {
                            continuation.resumeWithException(
                                Exception("Could not get location")
                            )
                        }
                    }.addOnFailureListener { e ->
                        continuation.resumeWithException(e)
                    }
                }
            }.addOnFailureListener { e ->
                continuation.resumeWithException(e)
            }

            continuation.invokeOnCancellation {
                cancellationToken.cancel()
            }
        }
    }

    private suspend fun tryFallbackWeather(): Result<WeatherData>? {
        return try {
            getWeatherByCity("Schmalkalden") // Default fallback
        } catch (e: Exception) {
            null
        }
    }
}
