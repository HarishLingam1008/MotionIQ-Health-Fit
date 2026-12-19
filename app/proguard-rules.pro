# MotionIQ Production ProGuard / R8 Rules
# Applied when isMinifyEnabled = true on release builds.

# Preserve stack trace line numbers (without leaking original source names if desired)
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod,InnerClasses

# Keep Room entities, database, and DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keepclassmembers @androidx.room.Entity class * { *; }
-keep class com.example.data.local.** { *; }

# Keep Moshi generated adapters and reflection-serialized models
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.example.data.local.RoutePoint { *; }
-keep class *JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}

# Retrofit & OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Firebase Auth, Firestore & Google Play Services / Credentials
-keepattributes *Annotation*
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class androidx.credentials.** { *; }
-dontwarn androidx.credentials.**
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Google ML Kit (Text Recognition & Image Labeling)
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Lottie Animations
-keep class com.airbnb.lottie.** { *; }

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.**

# Keep BroadcastReceivers and Foreground Service referenced in AndroidManifest.xml
-keep class com.example.receiver.BootReceiver { *; }
-keep class com.example.service.StepTrackingService { *; }
-keep class com.example.util.WaterReminderReceiver { *; }

# Strip verbose and debug logs in minified release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
