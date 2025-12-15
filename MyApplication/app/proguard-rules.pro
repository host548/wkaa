# =====================================================
# PROGUARD / R8 RULES для SMS Manager
# =====================================================

# Общие правила
-optimizationpasses 5
-dontusemixedcaseclassnames
-verbose

# Сохраняем атрибуты для отладки
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# =====================================================
# FIREBASE
# =====================================================
-keepattributes Signature
-keepattributes *Annotation*

-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Firebase Messaging
-keep class com.google.firebase.messaging.** { *; }
-keep class com.app.smsmanager.services.FCMService { *; }

# =====================================================
# SUPABASE / NETWORK
# =====================================================
-keep class com.app.smsmanager.network.** { *; }
-keep class com.app.smsmanager.config.** { *; }

# JSON
-keepclassmembers class * {
    @org.json.* <fields>;
}

# =====================================================
# ANDROID COMPONENTS
# =====================================================

# Activities
-keep public class * extends android.app.Activity

# Services
-keep public class * extends android.app.Service
-keep class com.app.smsmanager.services.** { *; }

# Receivers
-keep public class * extends android.content.BroadcastReceiver
-keep class com.app.smsmanager.receivers.** { *; }

# Notification Listener
-keep class * extends android.service.notification.NotificationListenerService { *; }

# WorkManager
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keep class com.app.smsmanager.workers.** { *; }

# =====================================================
# KOTLIN
# =====================================================
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

-keepclassmembers class **$WhenMappings {
    <fields>;
}

# Coroutines
-keepclassmembers class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# =====================================================
# COMPOSE
# =====================================================
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# =====================================================
# АГРЕССИВНАЯ ОБФУСКАЦИЯ (опционально)
# Раскомментируй для максимальной защиты
# =====================================================

# -repackageclasses ''
# -allowaccessmodification
# -overloadaggressively

# =====================================================
# УДАЛЕНИЕ ЛОГОВ В RELEASE
# =====================================================
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}
