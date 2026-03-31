package com.smartdash

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartdash.ui.screens.DashboardScreen
import com.smartdash.ui.theme.SmartDashTheme
import com.smartdash.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineGranted || coarseGranted) {
            // Permission granted, weather will be fetched in ViewModel
        }
    }

    private val notificationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestPermissions()

        setContent {
            SmartDashTheme {
                val viewModel: DashboardViewModel = hiltViewModel()
                val state by viewModel.state.collectAsState()

                DashboardScreen(
                    state = state,
                    onRefreshWeather = { viewModel.loadWeather(true) },
                    onRefreshQuote = { viewModel.loadQuote(true) },
                    onRefreshAll = { viewModel.refreshAll() },
                    onToggleLockScreen = { viewModel.toggleLockScreen(it) },
                    onAppClick = { packageName ->
                        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                        launchIntent?.let { startActivity(it) }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh when returning to app (permissions may have changed)
    }

    private fun requestPermissions() {
        // Location for weather
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        // Notification permission (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
