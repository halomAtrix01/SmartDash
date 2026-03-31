package com.smartdash.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.smartdash.service.LockScreenService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED ||
            intent?.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            context?.let {
                // Check if user had lock screen enabled (via shared prefs)
                val prefs = it.getSharedPreferences("smartdash_prefs", Context.MODE_PRIVATE)
                val isEnabled = prefs.getBoolean("lock_screen_enabled", false)

                if (isEnabled) {
                    LockScreenService.start(it)
                }
            }
        }
    }
}

class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        // Handled inside LockScreenService for tighter lifecycle control
    }
}
