package de.urlaubsplaner.app.ui

import de.urlaubsplaner.kalender.Eintrag
import java.time.LocalDate
import java.time.Month
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale

private val wochentage = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")

fun wochentagKurz(datum: LocalDate): String = wochentage[datum.dayOfWeek.value - 1]

/** z. B. "Fr 26.03." */
fun kurz(datum: LocalDate): String =
    "%s %02d.%02d.".format(wochentagKurz(datum), datum.dayOfMonth, datum.monthValue)

/** z. B. "Fr 26.03.2027" */
fun lang(datum: LocalDate): String = kurz(datum) + datum.year

/** Tageszahl mit Komma, z. B. "6", "0,5", "5,5". */
fun tageText(tage: Double): String =
    if (tage % 1.0 == 0.0) tage.toLong().toString() else tage.toString().replace('.', ',')

fun tageMitEinheit(tage: Double): String = tageText(tage) + if (tage == 1.0) " Tag" else " Tage"

/** Saldo als Stunden, z. B. "−8 h", "−4 h", "0 h". */
fun saldoText(stunden: Double): String = if (stunden == 0.0) "0 h" else "−${tageText(stunden)} h"

fun zeitraum(eintrag: Eintrag): String {
    val von = eintrag.von ?: return "Datum noch nicht bekannt"
    val bis = eintrag.ende!!
    val text = if (bis == von) kurz(von) else "${kurz(von)} – ${kurz(bis)}"
    return if (eintrag.tage == 0.0) "$text · nur Feiertage/Wochenende" else text
}

fun monatsname(monat: Month): String = monat.getDisplayName(TextStyle.FULL_STANDALONE, Locale.GERMAN)

fun LocalDate.zuMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun millisZuDatum(millis: Long): LocalDate =
    java.time.Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
