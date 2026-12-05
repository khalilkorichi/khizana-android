package com.wardrobefit.app.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.wardrobefit.app.domain.repository.WardrobeRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * مهمة خلفية دورية تفحص القطع التي تحتاج للغسيل وتجمعها حسب درجة الحرارة واللون لتنبيه المستخدم.
 */
@HiltWorker
class LaundryReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val wardrobeRepository: WardrobeRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val itemsNeedingWash = wardrobeRepository.getGarmentsNeedingWash()
            if (itemsNeedingWash.size >= 3) {
                // تجميع القطع المتوافقة في درجة الحرارة (مثلاً 30 درجة)
                val groupedByTemp = itemsNeedingWash.groupBy { it.careProfile.washTempCelsius }
                groupedByTemp.forEach { (temp, items) ->
                    if (items.size >= 3) {
                        // إرسال إشعار محلي للمستخدم بتفاصيل الغسلة المقترحة للحفاظ على الألوان
                        NotificationDispatcher.showLaundryBatchAlert(
                            context = applicationContext,
                            count = items.size,
                            recommendedTemp = temp
                        )
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
