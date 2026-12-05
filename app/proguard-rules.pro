# Khizana ProGuard / R8 Release Rules

# Keep Kotlinx Serialization serializers, annotations & models
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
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

# Keep Navigation Compose type-safe routes, Domain models, Backup & Updater DTOs
-keep class com.khizana.app.presentation.navigation.KhizanaRoute** { *; }
-keep class com.khizana.app.domain.model.** { *; }
-keep class com.khizana.app.data.backup.** { *; }
-keep class com.khizana.app.data.updater.** { *; }
-keep class com.khizana.app.data.worker.** { *; }

# Keep Google Filament & SceneView 3D JNI / reflection classes
-keep class com.google.android.filament.** { *; }
-keep class io.github.sceneview.** { *; }
-keep class dev.romainguy.kotlin.math.** { *; }
-dontwarn com.google.android.filament.**
-dontwarn io.github.sceneview.**

# Keep Firebase / Firestore / Credential Manager / ML Kit
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-dontwarn com.google.firebase.**
-dontwarn com.google.mlkit.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn okhttp3.**
-dontwarn okio.**
