package com.smartdash.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartdash.data.model.DashboardState
import com.smartdash.data.model.NotificationInfo
import com.smartdash.data.repository.NotificationRepository
import com.smartdash.data.repository.QuoteRepository
import com.smartdash.data.repository.UsageStatsRepository
import com.smartdash.data.repository.WeatherRepository
import com.smartdash.service.LockScreenService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val application: Application,
    private val weatherRepository: WeatherRepository,
    private val quoteRepository: QuoteRepository,
    private val usageStatsRepository: UsageStatsRepository,
    private val notificationRepository: NotificationRepository
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private val prefs = application.getSharedPreferences("smartdash_prefs", Context.MODE_PRIVATE)

    init {
        loadInitialState()
        observeNotifications()
    }

    private fun loadInitialState() {
        _state.update {
            it.copy(
                isLockScreenEnabled = prefs.getBoolean("lock_screen_enabled", false),
                userName = prefs.getString("user_name", "User") ?: "User"
            )
        }
        refreshAll()
    }

    fun refreshAll() {
        loadWeather()
        loadQuote()
        loadTopApps()
    }

    fun loadWeather(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.update { it.copy(isWeatherLoading = true, weatherError = null) }

            val result = weatherRepository.getWeather(forceRefresh)
            result.fold(
                onSuccess = { weather ->
                    _state.update {
                        it.copy(weather = weather, isWeatherLoading = false, weatherError = null)
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isWeatherLoading = false,
                            weatherError = error.message ?: "Weather unavailable"
                        )
                    }
                }
            )
        }
    }

    fun loadQuote(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.update { it.copy(isQuoteLoading = true) }

            try {
                val quote = quoteRepository.getQuote(forceRefresh)
                _state.update { it.copy(quote = quote, isQuoteLoading = false, quoteError = null) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isQuoteLoading = false, quoteError = e.message)
                }
            }
        }
    }

    fun loadTopApps() {
        viewModelScope.launch {
            if (usageStatsRepository.hasPermission()) {
                val topApps = usageStatsRepository.getTopApps(count = 6)
                _state.update { it.copy(topApps = topApps) }
            }
        }
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            notificationRepository.notifications.collect { notifications ->
                _state.update { it.copy(recentNotifications = notifications.take(5)) }
            }
        }
    }

    fun toggleLockScreen(enabled: Boolean) {
        prefs.edit().putBoolean("lock_screen_enabled", enabled).apply()
        _state.update { it.copy(isLockScreenEnabled = enabled) }

        if (enabled) {
            LockScreenService.start(application)
        } else {
            LockScreenService.stop(application)
        }
    }

    fun setUserName(name: String) {
        prefs.edit().putString("user_name", name).apply()
        _state.update { it.copy(userName = name) }
    }

    fun hasUsageStatsPermission(): Boolean = usageStatsRepository.hasPermission()
}
