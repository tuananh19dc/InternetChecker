package com.example.internetchecker

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class InternetCheckService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private val checkInterval = 15000L // 15 seconds
    private var ringtone: Ringtone? = null
    private var checking = true

    private val stopAlertReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            stopAlert()
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(stopAlertReceiver, IntentFilter("STOP_ALERT"))
        startForeground(1, createNotification("Đang kiểm tra kết nối..."))
        scheduleCheck()
    }

    private fun scheduleCheck() {
        handler.postDelayed({
            if (checking) {
                if (!isInternetAvailable()) {
                    showAlert()
                }
                scheduleCheck()
            }
        }, checkInterval)
    }

    private fun isInternetAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(network) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun showAlert() {
        // Play alarm ringtone
        if (ringtone == null || !ringtone!!.isPlaying) {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ringtone = RingtoneManager.getRingtone(applicationContext, uri)
            ringtone?.play()
        }

        // Create stop action
        val stopIntent = Intent("STOP_ALERT")
        val stopPendingIntent = PendingIntent.getBroadcast(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = createNotification("⚠️ Mất kết nối Internet!", stopPendingIntent)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(2, notification)
    }

    private fun stopAlert() {
        ringtone?.stop()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(2)
    }

    private fun createNotification(text: String, actionIntent: PendingIntent? = null): Notification {
        val channelId = "internet_check_channel"
        val channelName = "Internet Checker"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // create channel if not exists
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(channel)
        }

        val builder = Notification.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("Internet Checker")
            .setContentText(text)
            .setOngoing(true)

        actionIntent?.let {
            builder.addAction(android.R.drawable.ic_delete, "Tắt báo", it)
        }

        return builder.build()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        unregisterReceiver(stopAlertReceiver)
        ringtone?.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
