# Keep Room entities and generated code
-keep class com.ni6hant.smsforwarder.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**