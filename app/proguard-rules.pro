# HoloComm ProGuard Rules

# Keep ML Kit classes
-keep class com.google.mlkit.** { *; }

# Keep Firebase
-keep class com.google.firebase.** { *; }

# Keep model classes
-keep class com.holocomm.models.** { *; }

# Keep Retrofit interfaces
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepclassmembernames interface * {
    @retrofit2.http.* <methods>;
}
