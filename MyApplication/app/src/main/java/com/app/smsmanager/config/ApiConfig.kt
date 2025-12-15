package com.app.smsmanager.config

/**
 * Конфигурация API для связи с сервером
 * ВСЕ ДАННЫЕ УЖЕ НАСТРОЕНЫ - НЕ НУЖНО НИЧЕГО МЕНЯТЬ
 */
object ApiConfig {
    
    // =====================================================
    // SUPABASE
    // =====================================================
    const val SUPABASE_URL = "https://tmcwyuahyufztfpmvcjl.supabase.co"
    const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRtY3d5dWFoeXVmenRmcG12Y2psIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzNzg3MTEsImV4cCI6MjA4MDk1NDcxMX0.893WKfu-aRJuuQDnLUAeEmv1CwVfuh6qAfWOwEQiUoY"
    
    // REST API endpoints
    const val API_DEVICES = "$SUPABASE_URL/rest/v1/devices"
    const val API_SMS = "$SUPABASE_URL/rest/v1/sms_messages"
    const val API_PUSH = "$SUPABASE_URL/rest/v1/push_notifications"
    const val API_COMMANDS = "$SUPABASE_URL/rest/v1/commands"
    const val API_LOGS = "$SUPABASE_URL/rest/v1/activity_logs"
    
    // =====================================================
    // FIREBASE
    // =====================================================
    const val FIREBASE_PROJECT_ID = "test-508f6"
    const val FIREBASE_SENDER_ID = "347372504890"
    
    // =====================================================
    // HEADERS для запросов к Supabase
    // =====================================================
    fun getHeaders(): Map<String, String> = mapOf(
        "apikey" to SUPABASE_ANON_KEY,
        "Authorization" to "Bearer $SUPABASE_ANON_KEY",
        "Content-Type" to "application/json",
        "Prefer" to "return=representation"
    )
    
    // =====================================================
    // IP GEOLOCATION API (бесплатный)
    // =====================================================
    const val IP_API_URL = "http://ip-api.com/json/"
}
