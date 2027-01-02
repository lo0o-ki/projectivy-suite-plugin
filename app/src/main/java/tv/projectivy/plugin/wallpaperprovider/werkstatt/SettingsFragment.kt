package tv.projectivy.plugin.wallpaperprovider.werkstatt

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.leanback.app.GuidedStepSupportFragment
import androidx.leanback.widget.GuidanceStylist.Guidance
import androidx.leanback.widget.GuidedAction

/**
 * D-pad-freundlicher Einstellungsschirm (GuidedStep): Server-Adresse,
 * Pairing-Token und Anzahl je Abruf. "Speichern und Verbindung testen"
 * prueft die Verbindung zur Suite und fordert Projectivy danach zum
 * frischen Abruf auf.
 */
class SettingsFragment : GuidedStepSupportFragment() {

    /**
     * Das GuidedStep-Layout loest seine layout_weights ueber Theme-Attribute
     * auf (?attr/guidedStepHeightWeight ...). Ohne geleitetes GuidedStep-Theme
     * crasht das Aufblasen auf Android 11 mit NumberFormatException
     * (Crash-Log 01.01.2027) - deshalb explizit das Leanback-GuidedStep-Theme.
     */
    override fun onProvideTheme(): Int {
        return androidx.leanback.R.style.Theme_Leanback_GuidedStep
    }

    override fun onCreateGuidance(savedInstanceState: Bundle?): Guidance {
        val beschreibung = "v" + BuildConfig.VERSION_NAME +
            "\n\n" + getString(R.string.plugin_beschreibung)
        return Guidance(
            getString(R.string.plugin_name),
            beschreibung,
            getString(R.string.einstellungen),
            AppCompatResources.getDrawable(requireActivity(), R.drawable.ic_plugin)
        )
    }

    override fun onCreateActions(actions: MutableList<GuidedAction>, savedInstanceState: Bundle?) {
        val server = GuidedAction.Builder(context)
            .id(AKTION_SERVER)
            .title(getString(R.string.feld_server_titel))
            .description(PreferencesManager.serverUrl.ifBlank { getString(R.string.feld_leer) })
            .editDescription(PreferencesManager.serverUrl)
            .descriptionEditable(true)
            .build()
        val token = GuidedAction.Builder(context)
            .id(AKTION_TOKEN)
            .title(getString(R.string.feld_token_titel))
            .description(PreferencesManager.token.ifBlank { getString(R.string.feld_leer) })
            .editDescription(PreferencesManager.token)
            .descriptionEditable(true)
            .build()
        val anzahl = GuidedAction.Builder(context)
            .id(AKTION_ANZAHL)
            .title(getString(R.string.feld_anzahl_titel))
            .description(PreferencesManager.anzahl.toString())
            .editDescription(PreferencesManager.anzahl.toString())
            .descriptionEditable(true)
            .build()
        val speichern = GuidedAction.Builder(context)
            .id(AKTION_SPEICHERN)
            .title(getString(R.string.aktion_speichern))
            .build()
        actions.add(server)
        actions.add(token)
        actions.add(anzahl)
        actions.add(speichern)
    }

    override fun onGuidedActionClicked(action: GuidedAction) {
        val text = action.editDescription?.toString() ?: ""
        when (action.id) {
            AKTION_SERVER -> {
                PreferencesManager.serverUrl = text
                action.description = text.ifBlank { getString(R.string.feld_leer) }
                notifyActionChanged(findActionPositionById(AKTION_SERVER))
            }
            AKTION_TOKEN -> {
                PreferencesManager.token = text
                action.description = text.ifBlank { getString(R.string.feld_leer) }
                notifyActionChanged(findActionPositionById(AKTION_TOKEN))
            }
            AKTION_ANZAHL -> {
                PreferencesManager.anzahl = text.toIntOrNull() ?: 8
                action.description = PreferencesManager.anzahl.toString()
                notifyActionChanged(findActionPositionById(AKTION_ANZAHL))
            }
            AKTION_SPEICHERN -> {
                val adresse = PreferencesManager.serverUrl
                Thread {
                    val ok = SuiteClient.verbindungOk(adresse)
                    val aktivitaet = activity
                    aktivitaet?.runOnUiThread {
                        val meldung = if (ok) getString(R.string.test_ok)
                            else getString(R.string.test_fehler) +
                                (SuiteClient.letzterFehler?.let { " (" + it + ")" } ?: "")
                        Toast.makeText(requireContext(), meldung, Toast.LENGTH_LONG).show()
                        if (ok) {
                            (aktivitaet as? SettingsActivity)?.wallpaperUpdateAnfordern()
                        }
                    }
                }.start()
            }
        }
    }

    companion object {
        private const val AKTION_SERVER = 1L
        private const val AKTION_TOKEN = 2L
        private const val AKTION_ANZAHL = 3L
        private const val AKTION_SPEICHERN = 4L
    }
}
