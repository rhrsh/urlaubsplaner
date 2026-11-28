package de.urlaubsplaner.kalender

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KalenderTest {

    private fun d(t: Int, m: Int, j: Int = 2027) = LocalDate.of(j, m, t)

    @Test
    fun ostersonntag() {
        assertEquals(d(28, 3, 2027), FeiertageHessen.ostersonntag(2027))
        assertEquals(d(5, 4, 2026), FeiertageHessen.ostersonntag(2026))
        assertEquals(d(16, 4, 2028), FeiertageHessen.ostersonntag(2028))
    }

    @Test
    fun feiertage2027() {
        val f = FeiertageHessen.feiertage(2027).keys
        assertEquals(
            setOf(
                d(1, 1), d(26, 3), d(29, 3), d(1, 5), d(6, 5), d(17, 5), d(27, 5),
                d(3, 10), d(25, 12), d(26, 12),
            ),
            f,
        )
    }

    @Test
    fun arbeitstage() {
        // Karfreitag bis Ostermontag: nur Feiertage und Wochenende
        assertEquals(0.0, Arbeitstage.zaehle(d(26, 3), d(29, 3)))
        // Mi 16.06. bis Mo 21.06.
        assertEquals(4.0, Arbeitstage.zaehle(d(16, 6), d(21, 6)))
        // So 18.07. bis Sa 07.08.
        assertEquals(15.0, Arbeitstage.zaehle(d(18, 7), d(7, 8)))
        // Mo 04.10. bis Fr 15.10.
        assertEquals(10.0, Arbeitstage.zaehle(d(4, 10), d(15, 10)))
        // einzelner Tag
        assertEquals(1.0, Arbeitstage.zaehle(d(23, 12), d(23, 12)))
        // Bis vor Von
        assertEquals(0.0, Arbeitstage.zaehle(d(5, 1), d(4, 1)))
    }

    @Test
    fun brueckentage2027() {
        assertEquals(
            listOf(d(7, 5), d(28, 5)),
            Brueckentage.fuer(2027).map { it.datum },
        )
    }

    @Test
    fun schulferien() {
        assertEquals("Sommerferien", SchulferienHessen.am(d(20, 7))?.name)
        assertEquals("Weihnachtsferien", SchulferienHessen.am(d(5, 1))?.name)
        assertNull(SchulferienHessen.am(d(1, 6)))
    }

    @Test
    fun zusammenfassung() {
        val liste = listOf(
            Eintrag("a", "Ostern", d(26, 3), d(29, 3)),
            Eintrag("b", "Brücke", d(7, 5), abdeckung = Abdeckung.SALDO),
            Eintrag("c", "Sommer", d(18, 7), d(7, 8), Abdeckung.URLAUB),
            Eintrag("d", "Ohne Datum"),
            Eintrag("e", "Kita zu", d(12, 3)),
        )
        val z = Planung.zusammenfassung(liste, 30)
        assertEquals(15.0, z.urlaubVerplant)
        assertEquals(15.0, z.urlaubFrei)
        assertEquals(1.0, z.saldoTage)
        assertEquals(2, z.offeneEintraege)
        assertFalse(z.ueberplant)
    }

    @Test
    fun sortierung() {
        val liste = listOf(
            Eintrag("1", "Ohne"),
            Eintrag("2", "Sommer", d(18, 7)),
            Eintrag("3", "Ostern", d(26, 3)),
        )
        assertEquals(listOf("Ostern", "Sommer", "Ohne"), Planung.sortiert(liste).map { it.titel })
    }

    @Test
    fun importNurPlanungsjahr() {
        val liste = listOf(
            Eintrag("1", "Ohne Datum"),
            Eintrag("2", "2027", d(7, 5)),
            Eintrag("3", "2026", d(7, 5, 2026)),
            Eintrag("4", "Jahreswechsel", d(28, 12), d(3, 1, 2028)),
        )
        val (behalten, uebersprungen) = Planung.nurJahr(liste, 2027)
        assertEquals(listOf("1", "2", "4"), behalten.map { it.id })
        assertEquals(1, uebersprungen)
        assertEquals(d(31, 12), behalten.last().bis)
    }

    @Test
    fun weihnachtenUndSilvester() {
        // 24.12. und 31.12. zählen halb, 25./26.12. sind Feiertage
        assertEquals(0.5, Arbeitstage.zaehle(d(24, 12), d(24, 12)))
        assertEquals(0.5, Arbeitstage.zaehle(d(31, 12), d(31, 12)))
        // Do 23.12. bis Fr 31.12.2027: 1 + 0,5 + 4 + 0,5
        assertEquals(6.0, Arbeitstage.zaehle(d(23, 12), d(31, 12)))
        // 2026: 24.12. Do (halb), 25./26. Fr/Sa Feiertage, 28.–30. ganze Tage, 31. Do (halb)
        assertEquals(4.0, Arbeitstage.zaehle(d(24, 12, 2026), d(31, 12, 2026)))
        assertEquals(0.0, Arbeitstage.zaehle(d(25, 12, 2026), d(26, 12, 2026)))
    }

    @Test
    fun saldoOhneBegrenzung() {
        val lang = Eintrag("1", "Lang", d(14, 6), d(18, 6), Abdeckung.SALDO)
        val z = Planung.zusammenfassung(listOf(lang), 30)
        assertEquals(5.0, z.saldoTage)
    }

    @Test
    fun abgedecktUndSaldoStunden() {
        val liste = listOf(
            Eintrag("a", "Kita zu", d(11, 3), d(12, 3), Abdeckung.ABGEDECKT, "via Partnerin"),
            Eintrag("b", "Brücke", d(7, 5), abdeckung = Abdeckung.SALDO),
            Eintrag("c", "Heiligabend", d(24, 12), abdeckung = Abdeckung.SALDO),
            Eintrag("d", "Offen", d(1, 6)),
        )
        val z = Planung.zusammenfassung(liste, 30)
        assertEquals(0.0, z.urlaubVerplant)
        assertEquals(1.5, z.saldoTage)
        assertEquals(12.0, z.saldoStunden)
        assertEquals(1, z.offeneEintraege)
    }
}
