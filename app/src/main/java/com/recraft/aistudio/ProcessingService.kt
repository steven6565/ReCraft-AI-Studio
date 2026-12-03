package com.recraft.aistudio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class ProcessingService : Service() {

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            ProcessingManager.cancel()
            stopSelf()
            return START_NOT_STICKY
        }
        val name = intent?.getStringExtra(EXTRA_NAME) ?: "ReCraft export"
        val stage = intent?.getStringExtra(EXTRA_STAGE) ?: "Processing video"
        val progress = intent?.getFloatExtra(EXTRA_PROGRESS, 0f) ?: 0f
        startForeground(NOTIFICATION_ID, notification(name, stage, progress))
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Video processing",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "ReCraft export progress"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun notification(name: String, stage: String, progress: Float) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(name)
            .setContentText(stage)
            .setProgress(100, (progress * 100).toInt(), progress <= 0f)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openIntent())
            .addAction(0, "Cancel", cancelIntent())
            .build()

    private fun openIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        10,
        Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun cancelIntent(): PendingIntent = PendingIntent.getService(
        this,
        11,
        Intent(this, ProcessingService::class.java).setAction(ACTION_CANCEL),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    companion object {
        private const val CHANNEL_ID = "recraft_processing"
        private const val NOTIFICATION_ID = 1500
        private const val ACTION_CANCEL = "com.recraft.aistudio.action.CANCEL"
        private const val EXTRA_NAME = "name"
        private const val EXTRA_STAGE = "stage"
        private const val EXTRA_PROGRESS = "progress"

        fun start(context: Context, name: String, stage: String) {
            val intent = Intent(context, ProcessingService::class.java).apply {
                putExtra(EXTRA_NAME, name)
                putExtra(EXTRA_STAGE, stage)
                putExtra(EXTRA_PROGRESS, 0f)
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun update(context: Context, name: String, stage: String, progress: Float) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val manager = NotificationManagerCompat.from(context)
            if (!manager.areNotificationsEnabled()) return
            val open = PendingIntent.getActivity(
                context,
                10,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val cancel = PendingIntent.getService(
                context,
                11,
                Intent(context, ProcessingService::class.java).setAction(ACTION_CANCEL),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(name)
                .setContentText(stage)
                .setProgress(100, (progress * 100).toInt(), progress <= 0f)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setContentIntent(open)
                .addAction(0, "Cancel", cancel)
                .build()
            runCatching { manager.notify(NOTIFICATION_ID, notification) }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, ProcessingService::class.java)) }
        }
    }
}
