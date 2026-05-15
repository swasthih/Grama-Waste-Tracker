package com.gramawaste.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.gramawaste.R
import com.gramawaste.ui.MainActivity

object NotificationHelper {

    const val CHANNEL_TRACKING = "channel_tracking"
    const val CHANNEL_ALERTS   = "channel_alerts"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)

            // Silent channel for the foreground tracking service
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_TRACKING,
                    "Tractor Tracking",
                    NotificationManager.IMPORTANCE_LOW
                ).apply { description = "Background tractor location tracking" }
            )

            // High-importance channel for arrival alerts
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ALERTS,
                    "Arrival Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when the collection tractor is nearby"
                    enableVibration(true)
                }
            )
        }
    }

    fun sendArrivalAlert(context: Context, title: String, body: String) {
        val pendingIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.drawable.ic_tractor_small)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
