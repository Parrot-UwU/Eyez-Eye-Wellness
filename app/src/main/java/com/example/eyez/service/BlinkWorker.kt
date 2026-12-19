package com.example.eyez.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.example.eyez.R
import java.util.*
import java.util.concurrent.TimeUnit

class BlinkWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val usageStatsManager = applicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            calendar.timeInMillis,
            System.currentTimeMillis()
        )
        
        val totalScreenTime = stats.sumOf { it.totalTimeInForeground }
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(totalScreenTime)
        
        // Trigger every 20 minutes of cumulative screen time
        // We'll use a simple logic: if totalMinutes is a multiple of 20 (approximately)
        // Since workers run periodically, we might need a better way to track "last reminded"
        // For simplicity in this task, we'll check if it's > 20 and send a reminder if it's time
        
        val sharedPrefs = applicationContext.getSharedPreferences("eyez_prefs", Context.MODE_PRIVATE)
        val lastRemindedMinute = sharedPrefs.getLong("last_blink_reminder_minute", 0)
        
        if (totalMinutes >= lastRemindedMinute + 20) {
            showBlinkNotification()
            sharedPrefs.edit().putLong("last_blink_reminder_minute", totalMinutes).apply()
        }

        return Result.success()
    }

    private fun showBlinkNotification() {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "blink_reminders"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Blink Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders to blink and rest your eyes"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Fallback icon
            .setContentTitle("BLINK NOW")
            .setContentText("You've been on screen for a while. Take a 20-second break.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setColor(0xFC6FCF) // Neon Pink
            .build()

        notificationManager.notify(1002, notification)
    }

    companion object {
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val request = PeriodicWorkRequestBuilder<BlinkWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "BlinkReminderWork",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
