package com.anamoldive.app.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.anamoldive.app.MainActivity

/**
 * Foreground service that hosts the floating agent overlay and a persistent STOP notification.
 * The overlay does not block touches outside its small panel.
 */
class AgentOverlayService : Service() {

    private lateinit var overlay: OverlayController

    override fun onCreate() {
        super.onCreate()
        overlay = OverlayController(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                // Broadcast/notify stop; for this build we just hide and stop.
                overlay.hide()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE -> {
                val status = intent.getStringExtra(EXTRA_STATUS) ?: "Working…"
                overlay.updateStatus(status)
                startForeground(NOTIF_ID, buildNotification(status))
                return START_STICKY
            }
            else -> {
                val status = intent?.getStringExtra(EXTRA_STATUS) ?: "Anamol Dive is running…"
                startForeground(NOTIF_ID, buildNotification(status))
                overlay.show(status) {
                    // Stop action from overlay button.
                    overlay.hide()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        overlay.hide()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(status: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or pendingIntentMutability()
        )
        val stopIntent = PendingIntent.getService(
            this, 2, Intent(this, AgentOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or pendingIntentMutability()
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Anamol Dive")
            .setContentText(status)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .setOngoing(true)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(CHANNEL_ID, "Agent Overlay", NotificationManager.IMPORTANCE_LOW)
            mgr.createNotificationChannel(channel)
        }
    }

    private fun pendingIntentMutability(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

    companion object {
        const val CHANNEL_ID = "anamol_agent_overlay"
        const val NOTIF_ID = 42
        const val ACTION_STOP = "com.anamoldive.app.overlay.STOP"
        const val ACTION_UPDATE = "com.anamoldive.app.overlay.UPDATE"
        const val EXTRA_STATUS = "extra_status"

        fun start(context: Context, status: String = "Anamol Dive is running…") {
            val intent = Intent(context, AgentOverlayService::class.java).putExtra(EXTRA_STATUS, status)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
        }

        fun update(context: Context, status: String) {
            val intent = Intent(context, AgentOverlayService::class.java).setAction(ACTION_UPDATE).putExtra(EXTRA_STATUS, status)
            context.startService(intent)
        }
    }
}
