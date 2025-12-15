package com.app.smsmanager.workers

import android.content.Context
import android.util.Log
import androidx.work.*
import com.app.smsmanager.network.SupabaseClient
import java.util.concurrent.TimeUnit

/**
 * Worker для периодического обновления статуса онлайн
 * Запускается каждые 15 минут
 */
class PingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        private const val TAG = "PingWorker"
        private const val WORK_NAME = "ping_worker"
        
        /**
         * Запланировать периодический пинг
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val request = PeriodicWorkRequestBuilder<PingWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.LINEAR,
                    1, TimeUnit.MINUTES
                )
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            
            Log.d(TAG, "PingWorker scheduled")
        }
        
        /**
         * Отменить периодический пинг
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
    
    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "Sending ping...")
            
            val result = SupabaseClient.updateDeviceLastSeen(applicationContext)
            
            if (result.isSuccess) {
                Log.d(TAG, "Ping successful")
                Result.success()
            } else {
                Log.e(TAG, "Ping failed: ${result.exceptionOrNull()?.message}")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ping error: ${e.message}")
            Result.retry()
        }
    }
}
