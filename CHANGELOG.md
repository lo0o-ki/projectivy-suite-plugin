# Changelog

## 0.1.0 - M2-Erstversion (01.01.2027)

- Wallpaper-Provider fuer den Projectivy Launcher (AIDL-API v1, updateMode TIME_ELAPSED, 5-Min-Cache)
- Holt die Wallpaper-Liste live von der Werkstatt-Suite (projectivy_suite.py, Port 8769): gepinntes Bild zuerst, dahinter Zufall aus Playlist oder Sammlung
- Einstellungen per D-pad (GuidedStep): Server-Adresse, Pairing-Token, Anzahl je Abruf
- "Speichern und Verbindung testen" mit Statusmeldung, danach Refresh-Anforderung an Projectivy
- Herzschlag an die Suite (Geraete-Status im Web-UI)
- Offline-Fallback: letzter bekannter Wallpaper-Stand
