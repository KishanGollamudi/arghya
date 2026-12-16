# R8 / ProGuard rules for Arghya

# Keep Room database & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# Keep DataStore preferences & Kotlin coroutines safely
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep line numbers for clean crash diagnostics
-keepattributes SourceFile,LineNumberTable
