# Projectivy Suite Plugin (Werkstatt Suite)

Wallpaper-Provider-Plugin fuer den Projectivy Launcher auf Android TV (Nvidia Shield). Es holt seine Wallpaper live von der Werkstatt-Suite (projectivy_suite.py, Port 8769) - einem kleinen Python-Webserver im Heimnetz - und meldet sich per Herzschlag zurueck, damit das Web-UI den Shield-Status zeigt.

## APK

GitHub Actions baut bei jedem Push auf main:

    https://github.com/lo0o-ki/projectivy-suite-plugin/releases/latest/download/werkstatt-suite-provider.apk

Lokal bauen: JDK 17 + Android SDK (platform 35), dann gradle :app:assembleDebug.

## Installieren (Nvidia Shield)

Auf der Shield mit dem Downloader (AFTVnews) und der Download-URL oben, oder vom PC mit der bestehenden WLAN-ADB-Verbindung:

    adb connect 192.168.50.32:5555
    adb install -r werkstatt-suite-provider.apk

## Einrichten

1. Suite auf dem PC starten (Port 8769). Die Adresse fuer Geraete im WLAN und der Pairing-Token stehen im Startfenster und in der Web-UI.
2. Auf der Shield: Projectivy-Einstellungen - Aussehen - Wallpaper - als Wallpaper-Provider "Werkstatt Suite" waehlen, dann deren Einstellungen oeffnen.
3. Server-Adresse (z.B. http://192.168.x.x:8769), Pairing-Token und Anzahl eintragen, dann "Speichern und Verbindung testen".

Danach rotiert Projectivy durch die Suite-Bilder: gepinntes Bild zuerst, dahinter Zufall aus der aktiven Playlist oder der ganzen Sammlung.

## Verweise

- Plugin-API: spocky/projectivy-plugin-wallpaper-provider (AIDL-API v1, unveraendert uebernommen; Template-Basis)
- Build-Stapel (Gradle 8.9 / JDK 17 / Actions): nach dem bewaehrten immich-projectivy-provider
