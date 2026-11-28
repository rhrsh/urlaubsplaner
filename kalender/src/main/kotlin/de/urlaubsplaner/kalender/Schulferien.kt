package de.urlaubsplaner.kalender

import java.time.LocalDate

data class Ferien(val name: String, val von: LocalDate, val bis: LocalDate) {
    fun enthaelt(datum: LocalDate): Boolean = !datum.isBefore(von) && !datum.isAfter(bis)
}

/**
 * Schulferien Hessen (Quelle: Hessisches Kultusministerium, übernommen aus
 * übereinstimmenden Ferienübersichten, die sich darauf berufen).
 * Bewegliche Ferientage legt jede Schule selbst fest – sie sind nicht enthalten.
 */
object SchulferienHessen {

    val alle: List<Ferien> = listOf(
        Ferien("Weihnachtsferien", LocalDate.of(2026, 12, 23), LocalDate.of(2027, 1, 12)),
        Ferien("Osterferien", LocalDate.of(2027, 3, 22), LocalDate.of(2027, 4, 2)),
        Ferien("Sommerferien", LocalDate.of(2027, 6, 28), LocalDate.of(2027, 8, 6)),
        Ferien("Herbstferien", LocalDate.of(2027, 10, 4), LocalDate.of(2027, 10, 16)),
        Ferien("Weihnachtsferien", LocalDate.of(2027, 12, 23), LocalDate.of(2028, 1, 11)),
    )

    fun am(datum: LocalDate): Ferien? = alle.firstOrNull { it.enthaelt(datum) }

    /** Ferien, die den Zeitraum berühren. */
    fun imZeitraum(von: LocalDate, bis: LocalDate): List<Ferien> =
        alle.filter { !it.bis.isBefore(von) && !it.von.isAfter(bis) }
}
