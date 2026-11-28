package de.urlaubsplaner.app

import de.urlaubsplaner.kalender.Abdeckung
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.Planung
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

data class Daten(
    val anspruch: Int = Planung.STANDARD_ANSPRUCH,
    val eintraege: List<Eintrag> = emptyList(),
)

@Serializable
private data class EintragDto(
    val id: String,
    val titel: String,
    val von: String? = null,
    val bis: String? = null,
    val abdeckung: String = "OFFEN",
    val notiz: String = "",
)

@Serializable
private data class DatenDto(
    val version: Int = 1,
    val anspruch: Int = Planung.STANDARD_ANSPRUCH,
    val eintraege: List<EintragDto> = emptyList(),
)

/** Speichert die Planung als JSON-Datei im privaten App-Speicher. */
class Speicher(private val datei: File) {

    fun laden(): Daten =
        runCatching { if (datei.exists()) ausJson(datei.readText()) else Daten() }
            .getOrDefault(Daten())

    fun speichern(daten: Daten) {
        val tmp = File(datei.parentFile, datei.name + ".tmp")
        tmp.writeText(zuJson(daten))
        tmp.renameTo(datei)
    }

    companion object {
        private val json = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        fun zuJson(daten: Daten): String = json.encodeToString(
            DatenDto.serializer(),
            DatenDto(
                anspruch = daten.anspruch,
                eintraege = daten.eintraege.map {
                    EintragDto(
                        id = it.id,
                        titel = it.titel,
                        von = it.von?.toString(),
                        bis = it.bis?.toString(),
                        abdeckung = it.abdeckung.name,
                        notiz = it.notiz,
                    )
                },
            ),
        )

        /** Wirft eine Ausnahme, wenn der Text keine gültige Sicherung ist. */
        fun ausJson(text: String): Daten {
            val dto = json.decodeFromString(DatenDto.serializer(), text)
            return Daten(
                anspruch = dto.anspruch,
                eintraege = dto.eintraege.map {
                    Eintrag(
                        id = it.id,
                        titel = it.titel,
                        von = it.von?.let(LocalDate::parse),
                        bis = it.bis?.let(LocalDate::parse),
                        abdeckung = runCatching { Abdeckung.valueOf(it.abdeckung) }.getOrDefault(Abdeckung.OFFEN),
                        notiz = it.notiz,
                    )
                },
            )
        }
    }
}
