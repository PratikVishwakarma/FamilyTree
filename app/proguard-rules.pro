# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Keep generic signatures
-keepattributes Signature

# Keep Gson TypeToken
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep your model classes
-keep class com.pratik.learning.familyTree.data.** { *; }

# Keep Gson annotations
-keepattributes *Annotation*

# Keep Kotlin serialization metadata
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes Signature

# Keep kotlinx serialization runtime
-keep class kotlinx.serialization.** { *; }

# Keep all @Serializable classes
-keep @kotlinx.serialization.Serializable class * { *; }

# Keep generated serializer classes
-keepclassmembers class **$$serializer { *; }


-keep class com.pratik.learning.familyTree.navigation.** { *; }

-keep class com.pratik.learning.familyTree.** extends androidx.work.ListenableWorker
