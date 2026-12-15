package com.lifeos.app.notification

import android.app.Application
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.lifeos.common.Result
import com.lifeos.common.withIO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.time.Instant

enum class NotificationPriority {
    HIGH, MEDIUM, LOW
}

data class SmartNotification(
    val id: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Instant,
    val priority: NotificationPriority,
    val category: String,
    val suggestedReply: String? = null,
    val isRead: Boolean = false
)

@Singleton
class LifeOSNotificationManager @Inject constructor(
    private val application: Application,
    private val scope: CoroutineScope
) {
    private val _notifications = MutableStateFlow<List<SmartNotification>>(emptyList())
    val notifications: StateFlow<List<SmartNotification>> = _notifications

    private val _isListenerEnabled = MutableStateFlow(false)
    val isListenerEnabled: StateFlow<Boolean> = _isListenerEnabled

    init {
        loadSampleNotifications()
    }

    fun isNotificationAccessGranted(): Boolean {
        val pkgName = application.packageName
        val flat = Settings.Secure.getString(application.contentResolver, "enabled_notification_listeners")
        return flat != null && flat.contains(pkgName)
    }

    fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        application.startActivity(intent)
    }

    fun addNotification(
        packageName: String,
        appName: String,
        title: String,
        text: String,
        postTime: Long
    ) {
        val priority = classifyPriority(title, text, packageName)
        val category = classifyCategory(packageName, title, text)
        val suggestedReply = generateSmartReply(packageName, title, text, priority)

        val notification = SmartNotification(
            id = postTime.toString(),
            packageName = packageName,
            appName = appName,
            title = title,
            text = text,
            timestamp = Instant.ofEpochMilli(postTime),
            priority = priority,
            category = category,
            suggestedReply = suggestedReply,
            isRead = false
        )

        _notifications.value = (_notifications.value + notification)
            .distinctBy { it.id }
            .sortedByDescending { it.timestamp.toEpochMilli() }
            .take(100)
    }

    fun markAsRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
    }

    fun markAllAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun getNotificationsByPriority(priority: NotificationPriority): List<SmartNotification> {
        return _notifications.value.filter { it.priority == priority }
    }

    fun getHighPriorityNotifications(): List<SmartNotification> {
        return getNotificationsByPriority(NotificationPriority.HIGH)
    }

    fun getUnreadCount(): Int {
        return _notifications.value.count { !it.isRead }
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    fun dismissNotification(notificationId: String) {
        _notifications.value = _notifications.value.filter { it.id != notificationId }
    }

    fun clearAll() {
        clearNotifications()
        loadSampleNotifications()
    }

    fun refreshSampleData() {
        clearNotifications()
        loadSampleNotifications()
    }

    private fun loadSampleNotifications() {
        val now = Instant.now()
        _notifications.value = listOf(
            SmartNotification(
                id = "1",
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                title = "John Doe",
                text = "Hey, are we still on for lunch at 1pm?",
                timestamp = now.minusSeconds(300),
                priority = NotificationPriority.HIGH,
                category = "Messaging",
                suggestedReply = "Yes, see you there! On my way.",
                isRead = false
            ),
            SmartNotification(
                id = "2",
                packageName = "com.android.phone",
                appName = "Phone",
                title = "Missed Call",
                text = "Mom - 2 missed calls",
                timestamp = now.minusSeconds(600),
                priority = NotificationPriority.HIGH,
                category = "Calls",
                suggestedReply = "Calling back in 5 minutes",
                isRead = false
            ),
            SmartNotification(
                id = "3",
                packageName = "com.google.android.calendar",
                appName = "Calendar",
                title = "Upcoming: Product Review Meeting",
                text = "Starts in 15 minutes in Room 4B",
                timestamp = now.minusSeconds(900),
                priority = NotificationPriority.HIGH,
                category = "Calendar",
                suggestedReply = "Acknowledged. Joining the meeting room now.",
                isRead = false
            ),
            SmartNotification(
                id = "4",
                packageName = "com.google.android.gm",
                appName = "Gmail",
                title = "Bank Alert: Transaction Received",
                text = "$2,400.00 deposited into Account ending in *4829",
                timestamp = now.minusSeconds(3600),
                priority = NotificationPriority.MEDIUM,
                category = "Finance",
                suggestedReply = null,
                isRead = true
            ),
            SmartNotification(
                id = "5",
                packageName = "com.spotify.music",
                appName = "Spotify",
                title = "New Episode Available",
                text = "Tech Weekly - Deep Dive into On-Device AI Models",
                timestamp = now.minusSeconds(7200),
                priority = NotificationPriority.LOW,
                category = "Media",
                suggestedReply = null,
                isRead = true
            )
        )
    }

    private fun classifyPriority(title: String, text: String, pkg: String): NotificationPriority {
        val combined = "$title $text".lowercase()
        return when {
            combined.contains("urgent") || combined.contains("emergency") || combined.contains("call") || combined.contains("missed") || combined.contains("alert") || combined.contains("security")
                -> NotificationPriority.HIGH
            combined.contains("meeting") || combined.contains("calendar") || combined.contains("appointment") || combined.contains("reminder") || combined.contains("deadline") || combined.contains("bank") || combined.contains("transaction") || combined.contains("payment") || pkg.contains("calendar") || pkg.contains("bank")
                -> NotificationPriority.MEDIUM
            else -> NotificationPriority.LOW
        }
    }

    private fun classifyCategory(packageName: String, title: String, text: String): String {
        val combined = "$title $text".lowercase()
        return when {
            packageName.contains("whatsapp") || packageName.contains("telegram") || packageName.contains("messenger") || combined.contains("message") -> "Messaging"
            packageName.contains("phone") || packageName.contains("dialer") || combined.contains("call") || combined.contains("missed") -> "Calls"
            packageName.contains("calendar") || combined.contains("meeting") || combined.contains("appointment") || combined.contains("event") -> "Calendar"
            packageName.contains("gmail") || packageName.contains("mail") || combined.contains("email") -> "Email"
            packageName.contains("bank") || combined.contains("transaction") || combined.contains("payment") || combined.contains("deposit") || combined.contains("withdrawal") -> "Finance"
            packageName.contains("spotify") || packageName.contains("music") || packageName.contains("media") -> "Media"
            else -> "Other"
        }
    }

    private fun generateSmartReply(packageName: String, title: String, text: String, priority: NotificationPriority): String? {
        val combined = "$title $text".lowercase()
        return when {
            // WhatsApp/ Messaging replies
            packageName.contains("whatsapp") && combined.contains("?") -> "Sure, let me check and get back to you."
            packageName.contains("whatsapp") && combined.contains("call") -> "Can't talk right now, will call back in 10 mins."

            // Phone call replies
            packageName.contains("phone") && combined.contains("missed") -> "Saw your missed call, calling back shortly."

            // Calendar replies
            packageName.contains("calendar") && combined.contains("meeting") -> "Confirmed. Will be there on time."
            packageName.contains("calendar") && combined.contains("15 min") -> "On my way to the meeting room now."

            // Email replies
            packageName.contains("gmail") && combined.contains("urgent") -> "Received. Looking into this now."

            // Finance/Bank replies
            packageName.contains("bank") || combined.contains("transaction") || combined.contains("deposit") -> "Transaction confirmed. Thank you."

            // Default based on priority
            priority == NotificationPriority.HIGH -> "Received. Will respond shortly."
            priority == NotificationPriority.MEDIUM -> "Thanks for the update."
            else -> null
        }
    }
}