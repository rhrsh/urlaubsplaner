package de.urlaubsplaner.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.urlaubsplaner.app.PLANUNGSJAHR
import de.urlaubsplaner.kalender.Arbeitstage
import de.urlaubsplaner.kalender.Brueckentag
import de.urlaubsplaner.kalender.Brueckentage
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.FeiertageHessen
import de.urlaubsplaner.kalender.Planung
import de.urlaubsplaner.kalender.SchulferienHessen
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun KalenderScreen(
    eintraege: List<Eintrag>,
    onTag: (LocalDate) -> Unit,
    onEintrag: (Eintrag) -> Unit,
    onBrueckentag: (Brueckentag) -> Unit,
) {
    val heute = LocalDate.now()
    val startSeite = if (heute.year == PLANUNGSJAHR) heute.monthValue - 1 else 0
    val pager = rememberPagerState(initialPage = startSeite) { 12 }
    val scope = rememberCoroutineScope()
    val brueckentage = Brueckentage.fuer(PLANUNGSJAHR)

    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { seite ->
        val monat = YearMonth.of(PLANUNGSJAHR, seite + 1)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 88.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { scope.launch { pager.animateScrollToPage(seite - 1) } }, enabled = seite > 0) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Vorheriger Monat")
                }
                Text(
                    "${monatsname(monat.month)} ${monat.year}",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { scope.launch { pager.animateScrollToPage(seite + 1) } }, enabled = seite < 11) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Nächster Monat")
                }
            }

            MonatsRaster(monat, eintraege, onTag)
            Legende()

            val imMonat = Planung.sortiert(eintraege).filter { e ->
                val von = e.von ?: return@filter false
                !von.isAfter(monat.atEndOfMonth()) && !e.ende!!.isBefore(monat.atDay(1))
            }
            val vorschlaege = brueckentage.filter { b ->
                YearMonth.from(b.datum) == monat && eintraege.none { it.umfasst(b.datum) }
            }

            if (imMonat.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Abschnitt("Im ${monatsname(monat.month)}")
                imMonat.forEach { EintragZeile(it) { onEintrag(it) } }
            }
            if (vorschlaege.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Abschnitt("Brückentag-Vorschläge")
                vorschlaege.forEach { b ->
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(kurz(b.datum), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "neben ${b.anlass}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { onBrueckentag(b) }) { Text("Übernehmen") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonatsRaster(monat: YearMonth, eintraege: List<Eintrag>, onTag: (LocalDate) -> Unit) {
    val f = planFarben()
    val erster = monat.atDay(1)
    val leer = erster.dayOfWeek.value - 1
    val tage = monat.lengthOfMonth()
    val wochen = (leer + tage + 6) / 7

    Column(Modifier.padding(horizontal = 12.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So").forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(bottom = 4.dp),
                )
            }
        }
        for (w in 0 until wochen) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (t in 0 until 7) {
                    val nr = w * 7 + t - leer + 1
                    Box(Modifier.weight(1f).height(46.dp)) {
                        if (nr in 1..tage) {
                            Tag(monat.atDay(nr), eintraege, f, onTag)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tag(datum: LocalDate, eintraege: List<Eintrag>, f: PlanFarben, onTag: (LocalDate) -> Unit) {
    val ferien = SchulferienHessen.am(datum) != null
    val feiertag = FeiertageHessen.istFeiertag(datum)
    val arbeitstag = Arbeitstage.istArbeitstag(datum)
    val eintrag = eintraege.firstOrNull { it.umfasst(datum) }

    val (hintergrund, textfarbe) = when {
        eintrag != null && arbeitstag -> f.fuer(eintrag.abdeckung).let { it.stark to it.aufStark }
        eintrag != null -> f.fuer(eintrag.abdeckung).let { it.hell to it.stark }
        else -> Color.Transparent to
            if (arbeitstag) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(if (ferien) f.ferien else Color.Transparent)
            .clickable { onTag(datum) },
        contentAlignment = Alignment.Center,
    ) {
        var kreis = Modifier.size(36.dp).clip(CircleShape).background(hintergrund)
        if (feiertag) kreis = kreis.border(1.5.dp, f.feiertag, CircleShape)
        Box(kreis, contentAlignment = Alignment.Center) {
            Text(
                datum.dayOfMonth.toString(),
                color = if (feiertag && eintrag == null) f.feiertag else textfarbe,
                fontWeight = if (eintrag != null || feiertag) FontWeight.SemiBold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legende() {
    val f = planFarben()
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LegendenPunkt(f.ferien, "Schulferien")
        LegendenPunkt(f.urlaub.stark, "Urlaub")
        LegendenPunkt(f.saldo.stark, "Saldo")
        LegendenPunkt(f.abgedeckt.stark, "Abgedeckt")
        LegendenPunkt(f.offen.stark, "Offen")
        LegendenPunkt(Color.Transparent, "Feiertag", rand = f.feiertag)
    }
}

@Composable
private fun LegendenPunkt(farbe: Color, text: String, rand: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        var m = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(farbe)
        if (rand != null) m = m.border(1.5.dp, rand, RoundedCornerShape(3.dp))
        Box(m)
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 5.dp),
        )
    }
}
