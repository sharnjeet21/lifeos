package com.lifeos.app.receiver

import android.app.RemoteInput
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.lifeos.app.service.LifeOSNotificationListenerService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles direct replies sent from LifeOS's own notification actions.
 *
 * When a notification posted by LifeOS carries a RemoteInput reply action
 * (key = [KEY_REPLY_TEXT]), the system delivers the typed text here. We then:
 * 1. Re-post/acknowledge via the active NotificationListenerService (cancel the original).
 * 2. Forward the reply text into the LifeOS AI chat (RagEngine) so the user can
 *    "reply from this app only" — i.e. respond to AI-generated digests/messages
 *    without leaving LifeOS.
 */
@AndroidEntryPoint
class NotificationReplyReceiver : BroadcastReceiver() {

    @Inject
    lateinit var ragEngine: com.lifeos.feature.ai.rag.RagEngine

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val replyText = RemoteInput.getResultsFromIntent(intent)
            ?.getCharSequence(KEY_REPLY_TEXT)
            ?.toString()
            ?.trim()
            ?: return

        if (replyText.isEmpty()) return

        val key = intent.getStringExtra(EXTRA_NOTIFICATION_KEY) ?: return

        // Cancel the original notification via the listener service
        try {
            val service = LifeOSNotificationListenerService.getActiveService()
            service?.cancelNotification(key)
        } catch (e: Exception) {
            Log.w(TAG, "Could not cancel notification: ${e.message}")
        }

        // Send the reply into the AI chat as a user message
        scope.launch {
            try {
                ragEngine.sendMessage(replyText)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to forward reply to AI: ${e.message}")
            }
        }
    }

    companion object {
        private const val TAG = "NotificationReply"
        const val KEY_REPLY_TEXT = "key_reply_text"
        const val EXTRA_NOTIFICATION_KEY = "notification_key"
        const val ACTION_REPLY = "com.lifeos.app.action.NOTIFICATION_REPLY"
    }
}
