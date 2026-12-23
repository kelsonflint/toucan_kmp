# R8 / ProGuard rules for the Toucan Android release build.
# Most libraries (Compose, coroutines, Coil, Play Billing) ship their own consumer rules.
# These cover what they don't. Not verified by a build: test a release build on a device.

# Keep line numbers so Play Console / Crashlytics stack traces can be de-obfuscated.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Annotations and generic signatures needed by serialization and reflection-based libraries.
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions, EnclosingMethod

# ---- kotlinx.serialization (GameMessage, deck JSON, type-safe navigation routes) ----
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
# Generated serializers and companions for every serializable class in the app.
-keep,includedescriptorclasses class com.kelson.toucan.**$$serializer { *; }
-keepclassmembers class com.kelson.toucan.** { *** Companion; }
-keepclasseswithmembers class com.kelson.toucan.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ---- Ktor (in-app WebSocket server + client) ----
-keepclassmembers class io.ktor.** { volatile <fields>; }
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn javax.management.**
-dontwarn io.netty.**

# ---- Service discovery (mDNS) ----
-keep class com.appstractive.dnssd.** { *; }
-dontwarn com.appstractive.dnssd.**
