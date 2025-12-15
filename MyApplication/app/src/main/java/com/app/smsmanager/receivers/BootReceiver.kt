package com.app.smsmanager.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.app.smsmanager.network.SupabaseClient
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Запускается после перезагрузки устройства
 * Регистрирует устройство и обновляет FCM токен
 */
class BootReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON") {
            return
        }
        
        Log.d(TAG, "Device booted, registering...")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Получаем FCM токен
                val token = FirebaseMessaging.getInstance().token.await()
                
                // Регистрируем устройство
                SupabaseClient.registerDevice(context, token)
                
                // Логируем перезагрузку
                SupabaseClient.logAction(context, "device_boot_completed")
                
                Log.d(TAG, "Device registered after boot")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to register after boot: ${e.message}")
            }
        }
    }
}
