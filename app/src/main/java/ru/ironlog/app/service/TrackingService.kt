package ru.ironlog.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import android.content.pm.ServiceInfo

/** Location samples are consumed only in memory to accumulate distance; no coordinates are persisted. */
class TrackingService : Service() {
    private var lastAccepted: Location? = null
    private var distanceMeters = 0.0
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Активная тренировка", NotificationManager.IMPORTANCE_LOW))
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("IRON LOG")
            .setContentText("Тренировка продолжается").setOngoing(true).build()
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
    }
    fun acceptLocation(location: Location) {
        val previous = lastAccepted
        if (location.hasAccuracy() && location.accuracy <= 35f && location.latitude.isFinite() && location.longitude.isFinite()) {
            if (previous != null) {
                val delta = previous.distanceTo(location)
                val elapsed = (location.time - previous.time).coerceAtLeast(1L) / 1000.0
                val speed = delta / elapsed
                if (delta in 0.5..100.0 && speed <= 8.0) distanceMeters += delta
            }
            lastAccepted = location
        }
    }
    fun currentDistanceMeters() = distanceMeters
    override fun onBind(intent: Intent?): IBinder? = null
    companion object { private const val CHANNEL = "iron_log_tracking"; private const val NOTIFICATION_ID = 31 }
}
