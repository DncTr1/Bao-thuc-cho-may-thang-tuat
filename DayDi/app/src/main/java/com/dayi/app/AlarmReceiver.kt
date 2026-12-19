package com.dayi.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        // Hẹn luôn lần của ngày mai trước, lỡ có chuyện gì thì mai vẫn bị mắng tiếp.
        AlarmScheduler.schedule(c)

        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("wake", "Báo thức mắng dậy", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null)
                enableVibration(false)
            }
        )
        val wake = Intent(c, WakeActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(
            c, 2, wake, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = Notification.Builder(c, "wake")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("DẬY ĐI!")
            .setContentText("Cổ nhân đang đứng chờ bạn.")
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
        nm.notify(1, n)

        try { c.startActivity(Intent(wake)) } catch (_: Exception) { }
    }
}
