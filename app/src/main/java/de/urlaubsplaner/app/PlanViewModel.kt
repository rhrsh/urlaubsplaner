package de.urlaubsplaner.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.Planung
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class PlanViewModel(app: Application) : AndroidViewModel(app) {

    private val speicher = Speicher(File(app.filesDir, "planung.json"))
    private val _daten = MutableStateFlow(speicher.laden())
    val daten: StateFlow<Daten> = _daten.asStateFlow()

    private fun aendern(neu: Daten) {
        _daten.value = neu
        speicher.speichern(neu)
    }

    fun speichere(eintrag: Eintrag) {
        val bereinigt = Planung.bereinigt(eintrag)
        val liste = _daten.value.eintraege
        val neu = if (liste.any { it.id == bereinigt.id }) {
            liste.map { if (it.id == bereinigt.id) bereinigt else it }
        } else {
            liste + bereinigt
        }
        aendern(_daten.value.copy(eintraege = neu))
    }

    fun loesche(id: String) {
        aendern(_daten.value.copy(eintraege = _daten.value.eintraege.filterNot { it.id == id }))
    }

    fun setzeAnspruch(tage: Int) {
        aendern(_daten.value.copy(anspruch = tage))
    }

    fun exportJson(): String = Speicher.zuJson(_daten.value)

    /** Prüft eine Sicherung, ohne sie zu übernehmen. Null, wenn ungültig. */
    fun pruefeImport(text: String): Daten? = runCatching { Speicher.ausJson(text) }.getOrNull()

    fun uebernimm(daten: Daten) {
        aendern(daten)
    }
}
