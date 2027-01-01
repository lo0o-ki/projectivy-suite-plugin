package tv.projectivy.plugin.wallpaperprovider.werkstatt

import android.app.Service
import android.content.Intent
import android.os.IBinder
import tv.projectivy.plugin.wallpaperprovider.api.Event
import tv.projectivy.plugin.wallpaperprovider.api.IWallpaperProviderService
import tv.projectivy.plugin.wallpaperprovider.api.Wallpaper
import tv.projectivy.plugin.wallpaperprovider.api.WallpaperType

/**
 * Wallpaper-Provider-Plugin fuer Projectivy Launcher (AIDL-API v1).
 *
 * Zeitgesteuerte Rotation (updateMode TIME_ELAPSED): Bei jeder Anfrage haelt
 * das Plugin die aktuelle Liste aus der Werkstatt-Suite - gepinntes Bild
 * zuerst, dahinter Zufall aus Playlist oder gesamter Sammlung.
 */
class WallpaperProviderService : Service() {

    override fun onCreate() {
        super.onCreate()
        PreferencesManager.init(this)
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    private val binder = object : IWallpaperProviderService.Stub() {

        override fun getWallpapers(event: Event?): List<Wallpaper> {
            return when (event) {
                is Event.TimeElapsed -> {
                    val liste = SuiteClient.holeWallpapers()
                    liste.map {
                        Wallpaper(it.url, WallpaperType.IMAGE, title = it.titel, source = "Werkstatt Suite")
                    }
                }
                // Nur TIME_ELAPSED angemeldet (updateMode 1 im Manifest) -
                // alle anderen Ereignisse interessieren dieses Plugin nicht.
                else -> emptyList()
            }
        }

        override fun getPreferences(): String {
            return PreferencesManager.export()
        }

        override fun setPreferences(params: String?) {
            PreferencesManager.import(params ?: return)
        }
    }
}
