# ==============================================================================
# EdibleFin Release R8 / ProGuard Rules (VERIFY on `./gradlew assembleRelease`)
# ==============================================================================

# Preserve annotations, generic signatures, inner classes, and line numbers for
# Kotlinx Serialization, Firebase Firestore, JNI reflection, and readable crash logs.
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable

# ------------------------------------------------------------------------------
# 1. TensorFlow Lite & Support Library (100% On-Device Inference)
# ------------------------------------------------------------------------------
-keep class org.tensorflow.lite.** { *; }
-keep interface org.tensorflow.lite.** { *; }
-keepclasseswithmembers class * {
    native <methods>;
}
# Optional GPU / NNAPI / Hexagon delegates & compile-time annotations in tflite-support
-dontwarn org.tensorflow.lite.**
-dontwarn org.checkerframework.**

# ------------------------------------------------------------------------------
# 2. Firebase Cloud Firestore (Read-Only Offline-Capable Client)
# ------------------------------------------------------------------------------
-keep class com.google.firebase.FirebaseApp { *; }
-keep class com.google.firebase.components.** { *; }
-keep class com.google.firebase.annotations.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep interface com.google.firebase.firestore.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.DocumentId <methods>;
    @com.google.firebase.firestore.IgnoreExtraProperties <fields>;
}

# Preserve Firestore internal protobuf message classes under R8 full mode
-keepclassmembers class * extends com.google.protobuf.GeneratedMessageLite { *; }

# Preserve EdibleFin data models & enums for Firestore mapping and JSON cache
-keep class com.ediblefin.app.data.model.** { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Optional compile-time / transitive annotations & unused server transports in Firestore/gRPC
-dontwarn com.google.errorprone.annotations.**
-dontwarn com.google.j2objc.annotations.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn io.grpc.**
-dontwarn org.conscrypt.**

# ------------------------------------------------------------------------------
# 3. Kotlinx Serialization (Seed JSON & DataStore Catalog Cache)
# ------------------------------------------------------------------------------
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.ediblefin.app.data.model.**$$serializer { *; }
-keepclassmembers class com.ediblefin.app.data.model.** {
    *** Companion;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# ------------------------------------------------------------------------------
# 4. AndroidX & CameraX Service/Lifecycle Stability
# ------------------------------------------------------------------------------
-keepnames class androidx.camera.camera2.Camera2Config$DefaultProvider
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
