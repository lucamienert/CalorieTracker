-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-keep class com.example.simplecalorie.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class com.example.simplecalorie.data.local.** { *; }
-keep class com.example.simplecalorie.data.remote.** { *; }

-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

-keepclassmembers class * {
    *** Companion;
    @androidx.room.* <fields>;
    @androidx.room.* <methods>;
}
