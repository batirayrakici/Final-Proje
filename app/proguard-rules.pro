# kotlinx.serialization ile işaretli model sınıfları R8 tarafından değiştirilmesin
-keep class com.example.notkoprusu.data.** { *; }
-keepattributes *Annotation*, InnerClasses
-dontwarn org.slf4j.**
