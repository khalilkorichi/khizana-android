package com.khizana.app.data.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.khizana.app.MainActivity
import com.khizana.app.R
import com.khizana.app.core.database.PreferencesDataStore
import com.khizana.app.domain.repository.AuthRepository
import com.khizana.app.domain.repository.AuthSessionState
import com.khizana.app.domain.repository.WardrobeRepository
import com.khizana.app.domain.usecase.GarmentCareEngine
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Background Hilt WorkManager worker inspecting wardrobe laundry readiness and garment wear health.
 * Sends a smart grouped Arabic notification when >= 3 compatible garments share wash settings.
 */
@HiltWorker
class LaundryAutomationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val authRepository: AuthRepository,
    private val wardrobeRepository: WardrobeRepository,
    private val careEngine: GarmentCareEngine,
    private val preferencesDataStore: PreferencesDataStore,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!preferencesDataStore.laundryNotificationsEnabled.first()) return Result.success()
        val session = authRepository.sessionState.first { it !is AuthSessionState.Loading }
        if (session !is AuthSessionState.Authenticated) return Result.success()

        val garments = wardrobeRepository
            .observeWardrobe(session.user.uid, session.user.isGuest)
            .first()
        if (garments.isEmpty()) return Result.success()

        val readyBatch = careEngine.groupSmartLaundryBatches(garments)
            .firstOrNull { it.isReadyForWashNotification }

        if (readyBatch != null) {
            val count = readyBatch.garments.size
            val body = if (readyBatch.dryCleanOnly) {
                "لديك $count قطع جاهزة للتنظيف الجاف."
            } else {
                val bleachNote = if (readyBatch.allowBleach) "" else " بدون مبيض"
                "لديك $count قطع ${readyBatch.colorGroup.labelAr} جاهزة للغسيل على ${readyBatch.washTempCelsius}°C$bleachNote."
            }
            postLaundryNotification(
                title = "تذكير الغسيل الذكي",
                message = body,
            )
        }
        return Result.success()
    }

    private fun postLaundryNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureNotificationChannel()

        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            1042,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureNotificationChannel() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "تنبيهات العناية والغسيل",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "إشعارات ذكية لتجميع دفعات الغسيل المتشابهة ومتابعة حالة الملابس"
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "khizana_laundry_care"
        private const val NOTIFICATION_ID = 4001
        private const val PERIODIC_WORK_NAME = "khizana_daily_laundry_check"

        fun schedulePeriodicCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<LaundryAutomationWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun triggerImmediateCheck(context: Context) {
            val request = OneTimeWorkRequestBuilder<LaundryAutomationWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
