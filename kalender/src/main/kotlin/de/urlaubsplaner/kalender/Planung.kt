package de.urlaubsplaner.kalender

import java.time.LocalDate

enum class Abdeckung { URLAUB, SALDO, OFFEN }

data class Eintrag(
    val id: String,
    val titel: String,
    val von: LocalDate? = null,
    val bis: LocalDate? = null,
    val abdeckung: Abdeckung = Abdeckung.OFFEN,
    val notiz: String = "",
) {
    /** Letzter Tag; ohne Bis-Datum gilt der Eintrag nur für den Von-Tag. */
    val ende: LocalDate? get() = bis ?: von

    /** Arbeitstage des Eintrags, oder null, wenn das Datum noch nicht feststeht. */
    val tage: Int? get() = von?.let { Arbeitstage.zaehle(it, ende!!) }

    fun umfasst(datum: LocalDate): Boolean {
        val start = von ?: return false
        return !datum.isBefore(start) && !datum.isAfter(ende!!)
    }
}

data class Zusammenfassung(
    val anspruch: Int,
    val urlaubVerplant: Int,
    val saldoTage: Int,
    val offeneEintraege: Int,
) {
    val urlaubFrei: Int get() = anspruch - urlaubVerplant
    val ueberplant: Boolean get() = urlaubVerplant > anspruch
}

object Planung {

    const val SALDO_MAX_TAGE = 2
    const val STANDARD_ANSPRUCH = 30

    /** Saldo ist nur für kurze Einträge (höchstens 2 Arbeitstage) gedacht. */
    fun saldoErlaubt(tage: Int?): Boolean = tage == null || tage <= SALDO_MAX_TAGE

    /** Korrigiert die Abdeckung, falls Saldo bei einem zu langen Eintrag gesetzt ist. */
    fun bereinigt(eintrag: Eintrag): Eintrag =
        if (eintrag.abdeckung == Abdeckung.SALDO && !saldoErlaubt(eintrag.tage)) {
            eintrag.copy(abdeckung = Abdeckung.OFFEN)
        } else {
            eintrag
        }

    fun zusammenfassung(eintraege: List<Eintrag>, anspruch: Int): Zusammenfassung =
        Zusammenfassung(
            anspruch = anspruch,
            urlaubVerplant = eintraege.filter { it.abdeckung == Abdeckung.URLAUB }.sumOf { it.tage ?: 0 },
            saldoTage = eintraege.filter { it.abdeckung == Abdeckung.SALDO }.sumOf { it.tage ?: 0 },
            // Einträge, die keinen Arbeitstag kosten (z. B. nur Feiertage), gelten nicht als offen.
            offeneEintraege = eintraege.count { it.abdeckung == Abdeckung.OFFEN && it.tage != 0 },
        )

    /**
     * Behält nur Einträge des Planungsjahres (oder ohne Datum). Ein Eintrag, der
     * über den Jahreswechsel hinausreicht, wird am 31.12. abgeschnitten.
     * Liefert die übernommenen Einträge und die Zahl der übersprungenen.
     */
    fun nurJahr(eintraege: List<Eintrag>, jahr: Int): Pair<List<Eintrag>, Int> {
        val jahresende = LocalDate.of(jahr, 12, 31)
        val behalten = eintraege.mapNotNull { e ->
            val von = e.von ?: return@mapNotNull e
            if (von.year != jahr) return@mapNotNull null
            val bis = e.bis
            if (bis != null && bis.isAfter(jahresende)) e.copy(bis = jahresende) else e
        }
        return behalten to (eintraege.size - behalten.size)
    }

    /** Chronologisch, Einträge ohne Datum am Ende (alphabetisch). */
    fun sortiert(eintraege: List<Eintrag>): List<Eintrag> =
        eintraege.sortedWith(
            compareBy<Eintrag>({ it.von == null }, { it.von }, { it.titel.lowercase() })
        )
}
