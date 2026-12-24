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

# Keep source file names and line numbers for readable crash stack traces in Play Console
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses

# App models & BuildConfig
-keep class com.example.BuildConfig { *; }
-keep class com.example.data.model.** { *; }
-keep class com.example.data.local.** { *; }

# Room entities, DAOs, and Kotlin serialization/JSON helpers
-keep class * extends androidx.room.RoomDatabase
-dontwarn org.xerial.snappy.**

# AndroidX Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.playservices.**

# Firebase AI Logic, Auth, Firestore, App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.appcheck.** { *; }

# Keep manifest-registered receivers, widget provider, and tile service
-keep class com.example.notifications.WazifaReminderReceiver { *; }
-keep class com.example.widget.WazifaHomeWidgetProvider { *; }
-keep class com.example.widget.TasbihQuickTileService { *; }
-keep class com.example.AppCheckDebugResolver { *; }

# Keep org.json & Kotlin coroutines metadata
-keep class org.json.** { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

