package com.khizana.app.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.data.updater.GitHubReleaseUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Silent daily background check (every 24h) for newer Khizana app releases.
 */
@HiltWorker
class UpdateCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val preferencesDataStore: PreferencesDataStore,
    private val updater: GitHubReleaseUpdater,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val enabled = preferencesDataStore.autoUpdateCheckEnabled.first()
        if (!enabled) return Result.success()
        updater.checkLatestRelease()
        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "khizana_daily_update_check"

        fun scheduleDailyCheck(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
