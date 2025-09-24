package com.example.mycctvradar.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.mycctvradar.R
import com.example.mycctvradar.utils.formatDate
import com.example.mycctvradar.utils.getAnomaliStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CCTVForegroundService : Service() {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val channelId = "CCTV_ANOMALY_CHANNEL"

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Pemantauan CCTV")
            .setContentText("Service berjalan memantau anomali...")
            .setSmallIcon(R.drawable.cctv)
            .setOngoing(true)
            .build()

        startForeground(1, notification)

        startMonitoring()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startMonitoring(){
        scope.launch {
            while (isActive){
                try {
                    val response = fetchCCTVList()
                    response.data.forEach { item ->
                        val status = getAnomaliStatus(item.objek, item.waktu)
                        if (status == "Anomali Terdeteksi") {
                            showAnomalyNotification(item.nama_cctv, item.objek,item.waktu)
                        }
                    }
                } catch (e: Exception){
                    e.printStackTrace()
                }
                delay(5000)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun showAnomalyNotification(nama: String, objek: Int, waktuIso: String) {
        val notif = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.warning)
            .setContentTitle("⚠\uFE0F Anomali Terdeteksi $objek")
            .setContentText("$nama pada ${formatDate(waktuIso)}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        // id unik per notifikasi
        manager.notify(1, notif)
    }

    private fun createNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pemantauan Anomali",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null


}