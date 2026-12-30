# Consumer proguard rules for :core module
-keep class kotlin.coroutines.jvm.internal.SpillingKt { *; }
-keep class com.dokar.quickjs.** { *; }
-keep class com.mla.core.sync.supabase.** { *; }
-keepclassmembers class com.mla.core.sync.supabase.** { *; }
-keep class com.mla.core.gifts.** { *; }
-keepclassmembers class com.mla.core.gifts.** { *; }
