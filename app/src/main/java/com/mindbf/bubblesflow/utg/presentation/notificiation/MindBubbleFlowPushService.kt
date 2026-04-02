package com.mindbf.bubblesflow.utg.presentation.notificiation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.os.bundleOf
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mindbf.bubblesflow.MindBubbleFlowActivity
import com.mindbf.bubblesflow.R
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication

private const val MIND_BUBBLE_FLOW_CHANNEL_ID = "mind_bubble_flow_notifications"
private const val MIND_BUBBLE_FLOW_CHANNEL_NAME = "MindBubbleFlow Notifications"
private const val MIND_BUBBLE_FLOW_NOT_TAG = "MindBubbleFlow"

class MindBubbleFlowPushService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Обработка notification payload
        remoteMessage.notification?.let {
            if (remoteMessage.data.contains("url")) {
                mindBubbleFlowShowNotification(it.title ?: MIND_BUBBLE_FLOW_NOT_TAG, it.body ?: "", data = remoteMessage.data["url"])
            } else {
                mindBubbleFlowShowNotification(it.title ?: MIND_BUBBLE_FLOW_NOT_TAG, it.body ?: "", data = null)
            }
        }

        // Обработка data payload
        if (remoteMessage.data.isNotEmpty()) {
            mindBubbleFlowHandleDataPayload(remoteMessage.data)
        }
    }

    private fun mindBubbleFlowShowNotification(title: String, message: String, data: String?) {
        val mindBubbleFlowNotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Создаем канал уведомлений для Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MIND_BUBBLE_FLOW_CHANNEL_ID,
                MIND_BUBBLE_FLOW_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            mindBubbleFlowNotificationManager.createNotificationChannel(channel)
        }

        val mindBubbleFlowIntent = Intent(this, MindBubbleFlowActivity::class.java).apply {
            putExtras(bundleOf(
                "url" to data
            ))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val mindBubbleFlowPendingIntent = PendingIntent.getActivity(
            this,
            0,
            mindBubbleFlowIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mindBubbleFlowNotification = NotificationCompat.Builder(this, MIND_BUBBLE_FLOW_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.mind_bubble_flow_noti_ic)
            .setAutoCancel(true)
            .setContentIntent(mindBubbleFlowPendingIntent)
            .build()

        mindBubbleFlowNotificationManager.notify(System.currentTimeMillis().toInt(), mindBubbleFlowNotification)
    }

    private fun mindBubbleFlowHandleDataPayload(data: Map<String, String>) {
        data.forEach { (key, value) ->
            Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Data key=$key value=$value")
        }
    }
}