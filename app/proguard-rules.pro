# Keep Room entities
-keep class com.gyroyaooo.eyecare.data.db.** { *; }

# Keep data models used with serialization
-keep class com.gyroyaooo.eyecare.data.** { *; }

# Remove debug logging in release
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# Keep Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Strip debug-only entitlement and development features in release
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# Remove debug entitlement source from release builds
-keep class com.gyroyaooo.eyecare.data.db.EntitlementEntity { *; }
-keepclassmembers class com.gyroyaooo.eyecare.data.db.EntitlementEntity {
    !transient <fields>;
}
