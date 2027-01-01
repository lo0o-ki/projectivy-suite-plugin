package tv.projectivy.plugin.wallpaperprovider.werkstatt

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.leanback.app.GuidedStepSupportFragment
import tv.projectivy.plugin.wallpaperprovider.api.WallpaperProviderContract

/**
 * Einstellungen: wird von Projectivy aufgerufen, laesst sich aber auch direkt
 * aus dem App-Drawer der Shield oeffnen (LEANBACK_LAUNCHER).
 */
class SettingsActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PreferencesManager.init(this)

        if (!packageManager.istInstalliert(PROJECTIVY_PAKET)) {
            Toast.makeText(this, R.string.projectivy_nicht_installiert, Toast.LENGTH_LONG).show()
        }

        if (savedInstanceState == null) {
            GuidedStepSupportFragment.addAsRoot(this, SettingsFragment(), android.R.id.content)
        }
    }

    /**
     * Projectivy mitteilen, dass sich die Einstellungen geaendert haben und
     * ein frischer Abruf noetig ist. (Nicht noetig, wenn die Einstellungen
     * direkt aus Projectivys Wallpaper-Bildschirm geoeffnet wurden.)
     */
    fun wallpaperUpdateAnfordern() {
        val intent = Intent(WallpaperProviderContract.ACTION_WALLPAPER_PROVIDER_UPDATED).apply {
            setPackage(PROJECTIVY_PAKET)
            putExtra(WallpaperProviderContract.EXTRA_PROVIDER_ID, getString(R.string.plugin_uuid))
            putExtra(WallpaperProviderContract.EXTRA_UPDATE_REASON,
                WallpaperProviderContract.UpdateReason.PREFS_CHANGED)
        }
        sendBroadcast(intent)
    }

    private fun PackageManager.istInstalliert(paket: String): Boolean {
        return try {
            getApplicationInfo(paket, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    companion object {
        private const val PROJECTIVY_PAKET = "com.spocky.projengmenu"
    }
}
