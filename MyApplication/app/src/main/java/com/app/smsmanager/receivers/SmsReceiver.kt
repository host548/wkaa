package com.app.smsmanager.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.app.smsmanager.network.SupabaseClient
import com.app.smsmanager.network.TelegramNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Приёмник SMS сообщений
 * Перехватывает входящие SMS и отправляет в Supabase + Telegram
 *
 * КУДА КЛАСТЬ: app/src/main/java/com/app/smsmanager/receivers/SmsReceiver.kt
 */
class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SmsReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "SMS received, action: ${intent.action}")

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION &&
            intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) {
            return
        }

        try {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            if (messages.isNullOrEmpty()) {
                Log.w(TAG, "No messages in intent")
                return
            }

            // Группируем части многосоставных SMS
            val messageMap = mutableMapOf<String, StringBuilder>()
            var timestamp: Long = System.currentTimeMillis()

            for (sms in messages) {
                val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: "Unknown"
                val body = sms.messageBody ?: ""
                timestamp = sms.timestampMillis

                if (messageMap.containsKey(sender)) {
                    messageMap[sender]?.append(body)
                } else {
                    messageMap[sender] = StringBuilder(body)
                }
            }

            // Отправляем каждое уникальное сообщение
            for ((sender, bodyBuilder) in messageMap) {
                val messageText = bodyBuilder.toString()

                Log.d(TAG, "Processing SMS from: $sender, length: ${messageText.length}")

                // Отправляем асинхронно
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        // 1. Отправляем в Supabase
                        val result = SupabaseClient.sendSmsMessage(
                            context = context,
                            sender = sender,
                            message = messageText,
                            smsType = "incoming",
                            simSlot = 0,
                            smsTimestamp = timestamp
                        )

                        if (result.isSuccess) {
                            Log.d(TAG, "SMS saved to Supabase")
                        } else {
                            Log.e(TAG, "Failed to save SMS: ${result.exceptionOrNull()?.message}")
                        }

                        // 2. Отправляем в Telegram
                        TelegramNotifier.notifySmsReceived(
                            context = context,
                            sender = sender,
                            messageText = messageText
                        )

                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing SMS: ${e.message}")
                    }
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error in onReceive: ${e.message}")
            e.printStackTrace()
        }
    }
}