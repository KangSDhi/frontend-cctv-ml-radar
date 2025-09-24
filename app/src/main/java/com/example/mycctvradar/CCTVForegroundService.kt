package com.example.mycctvradar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CCTVForegroundService : Service() {

    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.IO + job)
    private lateinit var notificationManager: NotificationManager

    // The channel ID for the notification
    private val CHANNEL_ID = "CCTV_ANOMALY_CHANNEL"
    private val NOTIFICATION_ID = 1

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())

        // Start the background work using a coroutine
        scope.launch {
            while (true) {
                try {
                    val response = fetchCCTVList()
                    // Find any anomalies
                    val anomalyDetected = response.data.any {
                        getAnomaliStatus(it.objek, it.waktu) == "Anomali Terdeteksi"
                    }

                    // Update notification based on status
                    updateNotification(anomalyDetected)

                } catch (e: Exception) {
                    // Handle errors, maybe update notification to show an error state
                }
                delay(2000) // Repeat every 2 seconds
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        TODO("Not yet implemented")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val name = "CCTV Anomaly Alerts"
        val descriptionText = "Notifications for detected anomalies."
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(isAnomaly: Boolean = false): Notification {
        val title = "CCTV Monitoring"
        val content = if (isAnomaly) "Anomali Terdeteksi!" else "Memantau CCTV secara normal"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.cctv) // Replace with your own icon
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun updateNotification(isAnomaly: Boolean) {
        val notification = createNotification(isAnomaly)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

}

