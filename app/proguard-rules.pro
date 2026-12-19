# Keep foreground service and launcher activity entry points intact under R8
-keep class com.you1mak.ds4light.Ds4LightService { *; }
-keep class com.you1mak.ds4light.MainActivity { *; }
-keepattributes SourceFile,LineNumberTable
-dontwarn androidx.compose.ui.tooling.**
