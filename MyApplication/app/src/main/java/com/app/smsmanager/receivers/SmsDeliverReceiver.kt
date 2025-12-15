package com.app.smsmanager.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.app.smsmanager.network.SupabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Получает SMS когда приложение установлено как SMS по умолчанию
 * SMS_DELIVER имеет более высокий приоритет чем SMS_RECEIVED
 */
class SmsDeliverReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "SmsDeliverReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return
        
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return
        
        // Группируем части многочастного SMS
        val smsMap = mutableMapOf<String, StringBuilder>()
        var timestamp: Long = System.currentTimeMillis()
        
        for (sms in messages) {
            val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: "Unknown"
            val body = sms.messageBody ?: ""
            timestamp = sms.timestampMillis
            
            smsMap.getOrPut(sender) { StringBuilder() }.append(body)
        }
        
        // Отправляем каждое SMS в Supabase
        for ((sender, messageBuilder) in smsMap) {
            val message = messageBuilder.toString()
            
            Log.d(TAG, "SMS delivered from: $sender")
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    SupabaseClient.sendSmsMessage(
                        context = context,
                        sender = sender,
                        message = message,
                        smsType = "incoming",
                        smsTimestamp = timestamp
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error sending SMS: ${e.message}")
                }
            }
        }
    }
}
