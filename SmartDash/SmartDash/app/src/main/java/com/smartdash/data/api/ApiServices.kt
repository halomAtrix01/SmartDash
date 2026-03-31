package com.smartdash.data.api

import com.smartdash.data.model.WeatherApiResponse
import com.smartdash.data.model.ZenQuoteResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherApiResponse

    @GET("data/2.5/weather")
    suspend fun getWeatherByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherApiResponse
}

interface QuoteApiService {
    @GET("api/random")
    suspend fun getRandomQuote(): List<ZenQuoteResponse>

    @GET("api/today")
    suspend fun getTodaysQuote(): List<ZenQuoteResponse>
}
