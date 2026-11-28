package de.urlaubsplaner.kalender

import java.time.DayOfWeek
import java.time.LocalDate

object Arbeitstage {

    fun istWochenende(datum: LocalDate): Boolean =
        datum.dayOfWeek == DayOfWeek.SATURDAY || datum.dayOfWeek == DayOfWeek.SUNDAY

    /** Montag bis Freitag und kein hessischer Feiertag. */
    fun istArbeitstag(datum: LocalDate): Boolean =
        !istWochenende(datum) && !FeiertageHessen.istFeiertag(datum)

    /** Alle Arbeitstage von [von] bis einschließlich [bis]. */
    fun liste(von: LocalDate, bis: LocalDate): List<LocalDate> {
        if (bis.isBefore(von)) return emptyList()
        return generateSequence(von) { it.plusDays(1) }
            .takeWhile { !it.isAfter(bis) }
            .filter(::istArbeitstag)
            .toList()
    }

    fun zaehle(von: LocalDate, bis: LocalDate): Int = liste(von, bis).size
}

data class Brueckentag(val datum: LocalDate, val anlass: String)

object Brueckentage {

    /**
     * Arbeitstage, die zwischen zwei freien Tagen liegen, von denen mindestens
     * einer ein Feiertag ist (z. B. Freitag nach Christi Himmelfahrt).
     */
    fun fuer(jahr: Int): List<Brueckentag> {
        val start = LocalDate.of(jahr, 1, 1)
        val ende = LocalDate.of(jahr, 12, 31)
        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(ende) }
            .filter { Arbeitstage.istArbeitstag(it) }
            .mapNotNull { tag ->
                val vorher = tag.minusDays(1)
                val nachher = tag.plusDays(1)
                if (Arbeitstage.istArbeitstag(vorher) || Arbeitstage.istArbeitstag(nachher)) return@mapNotNull null
                val feiertag = FeiertageHessen.name(vorher) ?: FeiertageHessen.name(nachher)
                feiertag?.let { Brueckentag(tag, it) }
            }
            .toList()
    }
}
