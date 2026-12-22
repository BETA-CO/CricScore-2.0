# Preserve generic signatures and inner-class/annotation metadata for Gson & Room under R8 full mode
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# Gson TypeToken and parameterized type helpers
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class com.google.gson.internal.$Gson$Types$* { *; }

# Keep Gson/Serializable model classes and all fields/constructors
-keep class com.example.cricscore.activity.ScoringActivity$PlayerStats { *; }
-keep class com.example.cricscore.activity.ScoringActivity$ScoreState { *; }
-keep class com.example.cricscore.dataBase.LiveMatchStore$Draft { *; }
-keep class com.example.cricscore.dataTypes.Match { *; }

# Room Database and generated _Impl classes (prevent stripping no-arg constructors under R8 full mode)
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class com.example.cricscore.dataBase.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**
