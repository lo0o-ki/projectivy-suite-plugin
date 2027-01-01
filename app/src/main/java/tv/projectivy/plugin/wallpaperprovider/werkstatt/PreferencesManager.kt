package tv.projectivy.plugin.wallpaperprovider.werkstatt

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Einstellungen des Plugins: Server-Adresse und Token der Werkstatt-Suite,
 * Anzahl der Wallpaper je Anfrage plus der letzte erfolgreiche Abruf als
 * Offline-Fallback. getPreferences/setPreferences der Plugin-API exportieren
 * und importieren dieselben Werte als JSON.
 */
object PreferencesManager {

    private const val DATEI = "werkstatt_suite_einstellungen"
    private const val K_SERVER = "server_url"
    private const val K_TOKEN = "token"
    private const val K_ANZAHL = "anzahl"
    private const val K_FALLBACK = "fallback_urls"

    private lateinit var prefs: SharedPreferences

    fun init(kontext: Context) {
        if (!::prefs.isInitialized) {
            prefs = kontext.getSharedPreferences(DATEI, Context.MODE_PRIVATE)
        }
    }

    var serverUrl: String
        get() = prefs.getString(K_SERVER, "") ?: ""
        set(wert) { prefs.edit().putString(K_SERVER, wert.trim()).apply() }

    var token: String
        get() = prefs.getString(K_TOKEN, "") ?: ""
        set(wert) { prefs.edit().putString(K_TOKEN, wert.trim()).apply() }

    var anzahl: Int
        get() = try { (prefs.getString(K_ANZAHL, "8") ?: "8").toInt() } catch (e: Exception) { 8 }
        set(wert) { prefs.edit().putString(K_ANZAHL, wert.toString()).apply() }

    fun fallbackSpeichern(urls: List<String>) {
        prefs.edit().putString(K_FALLBACK, urls.joinToString("\n")).apply()
    }

    fun fallbackLaden(): List<String> {
        val roh = prefs.getString(K_FALLBACK, "") ?: ""
        return if (roh.isBlank()) emptyList() else roh.split("\n")
    }

    fun export(): String {
        val json = JSONObject()
        json.put("serverUrl", serverUrl)
        json.put("token", token)
        json.put("anzahl", anzahl)
        return json.toString()
    }

    fun import(text: String) {
        try {
            val json = JSONObject(text)
            if (json.has("serverUrl")) serverUrl = json.getString("serverUrl")
            if (json.has("token")) token = json.getString("token")
            if (json.has("anzahl")) anzahl = json.getInt("anzahl")
        } catch (e: Exception) {
            // Ungueltiger Import: still ueberspringen
        }
    }
}
