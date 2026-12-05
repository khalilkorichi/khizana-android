# Add project specific ProGuard rules here.
# Keep Kotlinx Serialization serializers & models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.khizana.app.**$$serializer { *; }
-keepclassmembers class com.khizana.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.khizana.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
