# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.stemledger.**$$serializer { *; }
-keepclassmembers class com.northfield.stemledger.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.stemledger.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Firebase AI Logic & Firestore
-keepattributes Signature
-keepclassmembers class com.google.firebase.ai.** { *; }
-keepclassmembers class com.northfield.stemledger.data.remote.** { *; }

# Glance AppWidget
-keep class com.northfield.stemledger.widget.** { *; }
