-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep class com.asciidreams.app.** { *; }
-keep class com.asciidreams.engine.** { *; }
