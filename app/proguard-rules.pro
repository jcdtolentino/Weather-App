# Security Rules for Weather App

# Keep security-critical classes
-keep class com.example.myapplication.util.SecurityUtils { *; }
-keep class com.example.myapplication.data.session.SessionManager { *; }
-keep class com.example.myapplication.data.network.** { *; }

# Obfuscate sensitive classes
-repackageclasses ''
-allowaccessmodification

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# Keep Room database entities
-keep @androidx.room.Entity class * {
    *;
}

# Keep data models for Moshi
-keep class com.example.myapplication.data.model.** { *; }

# Encrypt strings
-obfuscationdictionary proguard-dict.txt
-classobfuscationdictionary proguard-dict.txt
-packageobfuscationdictionary proguard-dict.txt

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keepattributes *Annotation*

-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Moshi
-keep class com.squareup.moshi.** { *; }
-keep interface com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier @interface *

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel { *; }

# Keep Parcelable
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# Security: Remove debug information
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable