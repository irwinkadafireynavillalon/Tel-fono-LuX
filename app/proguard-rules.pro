# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# at /usr/local/android-sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# --- Protect KDF A&O Security Logic ---
-keep class com.example.data.security.** { *; }

# --- Keep Room Database entities and DAO ---
-keep class com.example.data.local.** { *; }
-keep class androidx.room.** { *; }
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes *EnclosingMethod*

# --- Keep Models and Data Classes ---
-keep class com.example.model.** { *; }
-keepclassmembers class com.example.model.** {
    <fields>;
    <methods>;
}

# --- General Optimizations ---
-optimizations !class/unboxing/enum
-allowaccessmodification
-repackageclasses ''
-keeppackagenames com.example.**
-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,*Annotation*,EnclosingMethod
