package com.lifeos.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.lifeos.domain.model.NotificationRecord
import com.lifeos.domain.repository.NotificationRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Receives notifications posted by any app and stores them in Room so the
 * Notification Summarizer (feature-ai) can digest them later. The service stays
 * alive across app restarts once the user grants notification access.
 */
@AndroidEntryPoint
class LifeOSNotificationListenerService : NotificationListenerService() {

    @Inject
    lateinit var notificationRepository: NotificationRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        setActive(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn ?: return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()
        val pkg = sbn.packageName.orEmpty()
        val appName = try {
            val pm = packageManager
            val ai = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(ai).toString()
        } catch (e: Exception) {
            pkg
        }

        if (title.isBlank() && text.isBlank()) return

        val record = NotificationRecord(
            packageName = pkg,
            appName = appName,
            title = title,
            text = text,
            timestamp = java.time.Instant.ofEpochMilli(sbn.postTime),
            isRead = false
        )

        serviceScope.launch {
            notificationRepository.insert(record)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
    }

    override fun onDestroy() {
        super.onDestroy()
        activeService = null
    }

    companion object {
        @Volatile
        private var activeService: LifeOSNotificationListenerService? = null

        @Synchronized
        fun setActive(service: LifeOSNotificationListenerService) {
            activeService = service
        }

        fun getActiveService(): LifeOSNotificationListenerService? = activeService
    }
}