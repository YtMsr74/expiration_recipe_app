package com.example.tfs2.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {

    fun scheduleDailyExpirationCheck(runImmediately: Boolean = false) {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<ExpirationCheckWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(if (runImmediately) 0 else 1, TimeUnit.MINUTES)
            .build()

        val policy = if (runImmediately) {
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork("daily_expiration_check", policy, dailyWorkRequest)
    }
}
