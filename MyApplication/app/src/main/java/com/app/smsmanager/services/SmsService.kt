package com.app.smsmanager.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.telephony.TelephonyManager
import android.util.Log

/**
 * Service для ответа на SMS (заглушка)
 * Нужен для работы как SMS приложение по умолчанию
 */
class SmsService : Service() {
    
    companion object {
        private const val TAG = "SmsService"
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "SmsService started")
        return START_NOT_STICKY
    }
}
