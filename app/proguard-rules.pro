# Keep the foreground service and its public entry points intact under R8
-keep class com.you1mak.ds4light.Ds4LightService { *; }
-keep class com.you1mak.ds4light.MainActivity { *; }
