package com.lifeos.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lifeos.app.service.LifeOSForegroundService
import com.lifeos.app.service.LifeOSNotificationListenerService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Start foreground service on boot
            val serviceIntent = Intent(context, LifeOSForegroundService::class.java)
            context.startForegroundService(serviceIntent)

            // Notification listener service will be auto-started by system
        }
    }
}