# Keep Kotlinx Serialization classes used in Phone Bridge REST JSON
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.sakeena.launcher.bridge.**$$serializer { *; }
-keepclassmembers class com.sakeena.launcher.bridge.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.sakeena.launcher.data.**$$serializer { *; }
