# R8 / ProGuard rules for Arghya

# Keep Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# Keep DataStore preferences protobuf models safely
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep Arghya JSON backup & data serialization models
-keep class com.kishan.arghya.data.model.** { *; }
-keep class com.kishan.arghya.data.local.BackupRestoreSummary { *; }
-keep class com.kishan.arghya.data.local.BackupManager$* { *; }

# Keep BroadcastReceivers referenced by AndroidManifest
-keep class com.kishan.arghya.alarm.SandhyaAlarmReceiver { *; }
-keep class com.kishan.arghya.alarm.BootCompletedReceiver { *; }

# Keep line numbers for clean crash diagnostics
-keepattributes SourceFile,LineNumberTable
