# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep ML Kit classes
-keep class com.google.mlkit.** { *; }

# Keep ARCore classes
-keep class com.google.ar.core.** { *; }

# Keep data models
-keep class com.arclass.app.** { *; }

