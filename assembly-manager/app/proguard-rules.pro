# Assembly Manager — ProGuard / R8 rules.
# Minification is currently disabled in the release build type; these rules keep the
# reflection-based components safe if R8 is enabled later.

# Room generated implementations and entities
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { <fields>; }
-dontwarn androidx.room.paging.**

# Moshi reflective adapters (KotlinJsonAdapterFactory)
-keep class com.example.data.local.** { <fields>; }
-keepclasseswithmembers class * {
    @com.squareup.moshi.Json <methods>;
    @com.squareup.moshi.Json <fields>;
}
-dontwarn com.squareup.moshi.**

# Keep line numbers for meaningful crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
