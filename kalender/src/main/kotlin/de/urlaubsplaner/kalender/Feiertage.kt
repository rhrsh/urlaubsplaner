package de.urlaubsplaner.kalender

import java.time.LocalDate
import java.time.Month

/** Gesetzliche Feiertage in Hessen. */
object FeiertageHessen {

    /** Ostersonntag nach der Gaußschen Osterformel (anonymer gregorianischer Algorithmus). */
    fun ostersonntag(jahr: Int): LocalDate {
        val a = jahr % 19
        val b = jahr / 100
        val c = jahr % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val monat = (h + l - 7 * m + 114) / 31
        val tag = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(jahr, monat, tag)
    }

    fun feiertage(jahr: Int): Map<LocalDate, String> {
        val ostern = ostersonntag(jahr)
        return sortedMapOf(
            LocalDate.of(jahr, Month.JANUARY, 1) to "Neujahr",
            ostern.minusDays(2) to "Karfreitag",
            ostern.plusDays(1) to "Ostermontag",
            LocalDate.of(jahr, Month.MAY, 1) to "Tag der Arbeit",
            ostern.plusDays(39) to "Christi Himmelfahrt",
            ostern.plusDays(50) to "Pfingstmontag",
            ostern.plusDays(60) to "Fronleichnam",
            LocalDate.of(jahr, Month.OCTOBER, 3) to "Tag der Deutschen Einheit",
            LocalDate.of(jahr, Month.DECEMBER, 25) to "1. Weihnachtsfeiertag",
            LocalDate.of(jahr, Month.DECEMBER, 26) to "2. Weihnachtsfeiertag",
        )
    }

    private val cache = mutableMapOf<Int, Map<LocalDate, String>>()

    fun name(datum: LocalDate): String? =
        cache.getOrPut(datum.year) { feiertage(datum.year) }[datum]

    fun istFeiertag(datum: LocalDate): Boolean = name(datum) != null
}
