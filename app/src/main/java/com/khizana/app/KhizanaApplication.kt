package com.khizana.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import com.khizana.app.data.worker.LaundryAutomationWorker
import com.khizana.app.data.worker.UpdateCheckWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class KhizanaApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        configureFirestoreOfflinePersistence()
        runCatching { LaundryAutomationWorker.schedulePeriodicCheck(this) }
        runCatching { UpdateCheckWorker.scheduleDailyCheck(this) }
    }

    private fun configureFirestoreOfflinePersistence() {
        // Offline-First: keep measurements (cm) and wardrobe available inside stores without internet.
        runCatching {
            val settings = firestoreSettings {
                setLocalCacheSettings(
                    persistentCacheSettings {
                        setSizeBytes(FIRESTORE_CACHE_SIZE_BYTES)
                    }
                )
            }
            Firebase.firestore.firestoreSettings = settings
        }
    }

    companion object {
        private const val FIRESTORE_CACHE_SIZE_BYTES = 100L * 1024L * 1024L // 100 MB
    }
}
