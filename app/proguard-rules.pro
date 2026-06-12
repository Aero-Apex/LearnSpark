# Keep kotlinx serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.learnspark.app.**$$serializer { *; }
-keepclassmembers class com.learnspark.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.learnspark.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# Coroutines
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
