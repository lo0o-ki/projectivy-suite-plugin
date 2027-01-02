package tv.projectivy.plugin.wallpaperprovider.werkstatt

import android.os.Build
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Spricht mit der Werkstatt-Suite (projectivy_suite.py, Port 8769):
 *   GET  /plugin/wallpapers?count=N&token=T   -> Wallpaper-Liste (Pin zuerst)
 *   POST /plugin/herzschlag?token=T            -> Statusmeldung fuer das Web-UI
 *   GET  /api/status                           -> Verbindungstest (offen im LAN)
 *
 * Nur java.net und org.json - keine zusaetzlichen Abhaengigkeiten.
 */
object SuiteClient {

    /** Diagnose 02.01.2027: letzte Fehlerursache des Verbindungstests. */
    @Volatile var letzterFehler: String? = null

    data class SuiteWallpaper(val url: String, val titel: String)

    /** Basis-Adresse normalisieren: Protokoll ergaenzen, Schraegstriche hinten weg. */
    private fun basis(server: String): String {
        var s = server.trim()
        if (s.isEmpty()) return ""
        if (!s.startsWith("http")) s = "http://" + s
        while (s.endsWith("/")) s = s.dropLast(1)
        return s
    }

    /** Verbindungstest fuer die Einstellungen: /api/status ist offen im Heimnetz. */
    fun verbindungOk(server: String): Boolean {
        val adresse = basis(server)
        Log.e("WerkstattSuite", "Teste Adresse: '" + adresse + "' (Laenge " +
              adresse.length + ", Roh-Eingabe '" + server + "')")
        if (adresse.isEmpty()) return false
        return try {
            letzterFehler = null
            val verbindung = URL(adresse + "/api/status").openConnection() as HttpURLConnection
            verbindung.connectTimeout = 4000
            verbindung.readTimeout = 5000
            val antwort = verbindung.inputStream.bufferedReader().use { it.readText() }
            verbindung.disconnect()
            JSONObject(antwort).optBoolean("ok", false)
        } catch (e: Exception) {
            letzterFehler = e.javaClass.simpleName + ": " + e.message
            Log.e("WerkstattSuite", "Verbindungstest fehlgeschlagen: " + letzterFehler)
            false
        }
    }

    /**
     * Wallpaper von der Suite holen. Schlaegt der Abruf fehl (PC aus, Suite
     * nicht gestartet), kommt der letzte bekannte Stand zurueck - Projectivy
     * behaelt dann einfach, was es hat.
     */
    fun holeWallpapers(): List<SuiteWallpaper> {
        val adresse = basis(PreferencesManager.serverUrl)
        val token = PreferencesManager.token
        if (adresse.isEmpty() || token.isEmpty()) return emptyList()
        val anzahl = PreferencesManager.anzahl.coerceIn(1, 30)
        return try {
            val verbindung = URL(adresse + "/plugin/wallpapers?count=" + anzahl + "&token=" + token)
                .openConnection() as HttpURLConnection
            verbindung.connectTimeout = 4000
            verbindung.readTimeout = 8000
            val antwort = verbindung.inputStream.bufferedReader().use { it.readText() }
            verbindung.disconnect()
            val json = JSONObject(antwort)
            if (!json.optBoolean("ok", false)) return leerOderFallback()
            val wallpapers = ArrayList<SuiteWallpaper>()
            val details = json.optJSONArray("details")
            val urls = json.optJSONArray("wallpapers")
            if (details != null) {
                for (i in 0 until details.length()) {
                    val eintrag = details.optJSONObject(i) ?: continue
                    wallpapers.add(SuiteWallpaper(eintrag.optString("url"), eintrag.optString("titel")))
                }
            } else if (urls != null) {
                for (i in 0 until urls.length()) {
                    wallpapers.add(SuiteWallpaper(urls.optString(i), ""))
                }
            }
            if (wallpapers.isNotEmpty()) {
                PreferencesManager.fallbackSpeichern(wallpapers.map { it.url })
                herzschlagSenden(adresse, token)
            }
            wallpapers
        } catch (e: Exception) {
            Log.e("WerkstattSuite", "Wallpaper-Abruf fehlgeschlagen: " +
                  e.javaClass.simpleName + ": " + e.message)
            leerOderFallback()
        }
    }

    private fun leerOderFallback(): List<SuiteWallpaper> {
        return PreferencesManager.fallbackLaden().map { SuiteWallpaper(it, "") }
    }

    /** Statusmeldung an die Suite (Geraete-Liste im Web-UI). Feuer-und-vergessen. */
    fun herzschlagSenden(adresse: String, token: String) {
        Thread {
            try {
                val verbindung = URL(adresse + "/plugin/herzschlag?token=" + token)
                    .openConnection() as HttpURLConnection
                verbindung.requestMethod = "POST"
                verbindung.doOutput = true
                verbindung.setRequestProperty("Content-Type", "application/json")
                verbindung.connectTimeout = 4000
                verbindung.readTimeout = 5000
                val koerper = JSONObject()
                    .put("geraet", "Shield (" + Build.MODEL + ")")
                    .put("version", BuildConfig.VERSION_NAME)
                verbindung.outputStream.use { it.write(koerper.toString().toByteArray()) }
                verbindung.inputStream.bufferedReader().use { it.readText() }
                verbindung.disconnect()
            } catch (e: Exception) {
                // Suite aus? Kein Problem, der naechste Abruf versucht es wieder.
            }
        }.start()
    }
}
