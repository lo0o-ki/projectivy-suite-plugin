# Die Plugin-API wird per AIDL von Projectivy gebunden - nichts
# strippen oder umbenennen, sonst bricht der Binder.
-keep class tv.projectivy.plugin.wallpaperprovider.api.** { *; }
-keepclassmembers class tv.projectivy.plugin.wallpaperprovider.api.** { *; }
