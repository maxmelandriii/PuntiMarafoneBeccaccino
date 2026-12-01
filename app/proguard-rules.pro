# Regole ProGuard / R8 per ContaPuntiMarafone

# Preserva le Entity e le classi DAO di Room per il database locale
-keep class com.maxmelandriii.contapuntimarafone.data.local.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }

# Mantieni i numeri di riga negli stack trace per i report di crash
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
