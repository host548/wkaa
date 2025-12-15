package com.app.smsmanager.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.app.smsmanager.network.SupabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Получает MMS сообщения
 */
class MmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "MmsReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "MMS received")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SupabaseClient.sendSmsMessage(
                    context = context,
                    sender = "MMS",
                    message = "[MMS сообщение получено]",
                    smsType = "mms"
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error logging MMS: ${e.message}")
            }
        }
    }
}
