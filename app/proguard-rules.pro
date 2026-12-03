# Proguard Rules for Radion Browser (GeckoView + Rust JNI + Compose)

# Keep obfuscation disabled for 100% stability across Android TV & Mobile devices
-dontobfuscate

# Keep Mozilla GeckoView classes & native callbacks intact
-keep class org.mozilla.** { *; }
-keep interface org.mozilla.** { *; }
-dontwarn org.mozilla.**

# Keep Radion Browser package, data models, & Room entities
-keep class org.helium.tv.browser.** { *; }
-keepclassmembers class org.helium.tv.browser.** { *; }

# Keep Native JNI methods for Rust Core
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class org.helium.tv.browser.core.RadionRustCore { *; }

# Keep Kotlin Coroutines and reflection
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-dontwarn kotlin.**
-dontwarn kotlinx.**
-dontwarn java.beans.**
-dontwarn org.yaml.snakeyaml.**
-dontwarn javax.naming.**
