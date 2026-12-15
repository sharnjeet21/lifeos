package com.lifeos.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.lifeos.app.MainActivity
import com.lifeos.app.receiver.NotificationReplyReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Posts LifeOS's own notifications (e.g. AI digests, reminders) with a
 * "Reply" action backed by [RemoteInput]. Replies are delivered to
 * [NotificationReplyReceiver], which forwards them into the AI chat —
 * enabling "reply from this app only" without leaving LifeOS.
 */
@Singleton
class NotificationPoster @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val manager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val aiChannel = NotificationChannel(
                CHANNEL_AI_DIGEST,
                "AI Digests",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "AI-generated summaries and messages from LifeOS"
                enableVibration(true)
            }
            manager.createNotificationChannel(aiChannel)
        }
    }

    /**
     * Posts a notification with a reply action. Tapping "Reply" opens an
     * inline text input; the typed text is sent to [NotificationReplyReceiver].
     */
    fun postAiDigest(notificationId: Int, title: String, text: String, notificationKey: String = notificationId.toString()) {
        val replyIntent = Intent(context, NotificationReplyReceiver::class.java).apply {
            action = NotificationReplyReceiver.ACTION_REPLY
            putExtra(NotificationReplyReceiver.EXTRA_NOTIFICATION_KEY, notificationKey)
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val remoteInput = RemoteInput.Builder(NotificationReplyReceiver.KEY_REPLY_TEXT)
            .setLabel("Reply to LifeOS...")
            .build()

        val replyAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            "Reply",
            replyPendingIntent
        ).addRemoteInput(remoteInput).build()

        val openIntent = Intent(context, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AI_DIGEST)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(openPendingIntent)
            .addAction(replyAction)
            .setAutoCancel(true)
            .build()

        manager.notify(notificationId, notification)
    }

    companion object {
        const val CHANNEL_AI_DIGEST = "lifeos_ai_digest"
    }
}
