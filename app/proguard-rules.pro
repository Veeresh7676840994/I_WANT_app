# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Retrofit & OkHttp
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# App Data Models, Enums & UI
-keep class com.example.iwant.data.** { *; }
-keep enum com.example.iwant.data.** { *; }
-keep class com.example.iwant.ui.** { *; }
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.** { *; }

# Socket.io Client
-keep class io.socket.** { *; }
-keep class engine.io.** { *; }
-keep class org.json.** { *; }
