# Keep rules for Layla (kotlinx.serialization)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.krish.s26starter.data.**$$serializer { *; }
-keepclassmembers class com.krish.s26starter.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.krish.s26starter.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
