# Preserve kotlinx.serialization metadata
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.seon.camera.core.model.**$$serializer { *; }
-keepclassmembers class com.seon.camera.core.model.** { *** Companion; }
-keepclasseswithmembers class com.seon.camera.core.model.** { kotlinx.serialization.KSerializer serializer(...); }

# Keep CameraX extension vendor classes and video recorder interfaces
-keep class androidx.camera.extensions.impl.** { *; }
-keep class androidx.camera.video.** { *; }

# Keep ExifInterface constants
-keep class androidx.exifinterface.media.ExifInterface { *; }

# Keep diagnostics class names readable in crash reports
-keep class com.seon.camera.diagnostics.** { *; }
