# Die Plugin-API wird per AIDL/IPC von Projectivy gebunden und darf
# von R8 nicht verschlankt oder umbenannt werden.
-keep class tv.projectivy.plugin.wallpaperprovider.api.** { *; }
