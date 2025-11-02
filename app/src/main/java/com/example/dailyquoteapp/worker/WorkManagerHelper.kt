package com.example.dailyquoteapp.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object WorkManagerHelper {

    /**
     * Schedule periodic work to fetch quotes every 24 hours
     * Only runs when device has internet connection
     */
    fun schedulePeriodicQuoteFetch(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicWorkRequest = PeriodicWorkRequestBuilder<QuoteFetchWorker>(
            24, TimeUnit.HOURS, // Repeat every 24 hours
            15, TimeUnit.MINUTES // Flex interval
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            QuoteFetchWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Don't replace if already scheduled
            periodicWorkRequest
        )
    }

    /**
     * Trigger immediate one-time quote fetch (for manual refresh)
     */
    fun triggerImmediateFetch(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val oneTimeWorkRequest = OneTimeWorkRequestBuilder<QuoteFetchWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "ImmediateFetch",
            ExistingWorkPolicy.REPLACE,
            oneTimeWorkRequest
        )
    }

    /**
     * Cancel all scheduled work
     */
    fun cancelAllWork(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(QuoteFetchWorker.WORK_NAME)
    }
}
