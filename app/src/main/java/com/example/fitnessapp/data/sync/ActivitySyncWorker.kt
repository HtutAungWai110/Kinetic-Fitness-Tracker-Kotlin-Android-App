package com.example.fitnessapp.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.fitnessapp.FitnessApplication
import java.util.concurrent.TimeUnit

/**
 * Drains the pending activity queue when the network comes back.
 *
 * WorkManager retries with exponential backoff while the drain reports
 * [SyncResult.Retry], so a flaky connection cannot lose queued logs.
 */
internal class ActivitySyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as FitnessApplication).container
        return when (container.activitySyncEngine.drain()) {
            SyncResult.Done, SyncResult.SignedOut -> Result.success()
            SyncResult.Retry -> Result.retry()
        }
    }
}

/** Enqueues the unique sync job; safe to call on every offline write. */
internal object ActivitySyncScheduler {

    private const val WORK_NAME = "activity-sync"

    fun schedule(context: Context) {
        val request = OneTimeWorkRequestBuilder<ActivitySyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }
}
