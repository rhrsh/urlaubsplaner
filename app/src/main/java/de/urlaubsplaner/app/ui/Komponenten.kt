package de.urlaubsplaner.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.urlaubsplaner.kalender.Abdeckung
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.Planung
import de.urlaubsplaner.kalender.Zusammenfassung

/** Gestrichelter Rahmen mit abgerundeten Ecken. */
fun Modifier.gestrichelt(farbe: Color, radius: Dp = 10.dp): Modifier = drawBehind {
    drawRoundRect(
        color = farbe,
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
        ),
    )
}

@Composable
fun Kopfzeile(z: Zusammenfassung, modifier: Modifier = Modifier) {
    val f = planFarben()
    val urlaubFarbe = if (z.ueberplant) f.warnung else f.urlaub
    val freiText = if (z.ueberplant) "${tageText(-z.urlaubFrei)} zu viel" else "${tageText(z.urlaubFrei)} frei"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Kachel("Urlaub", "${tageText(z.urlaubVerplant)}/${z.anspruch} · $freiText", urlaubFarbe, 1.5f)
        Kachel("Saldo", saldoText(z.saldoStunden), f.saldo, 1f)
        Kachel("Offen", "${z.offeneEintraege}", f.offen, 0.8f)
    }
}

@Composable
private fun RowScope.Kachel(label: String, wert: String, farbe: Farbpaar, gewicht: Float) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)) {
                append(label)
                append(" ")
            }
            withStyle(SpanStyle(color = farbe.stark, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)) {
                append(wert)
            }
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .weight(gewicht)
            .clip(RoundedCornerShape(10.dp))
            .background(farbe.hell)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
fun AbdeckungsPille(tage: Double?, abdeckung: Abdeckung) {
    val f = planFarben()
    val form = RoundedCornerShape(10.dp)
    val (farbe, label) = when {
        tage == 0.0 -> f.offen to "Tage"
        abdeckung == Abdeckung.URLAUB -> f.urlaub to "Urlaub"
        abdeckung == Abdeckung.SALDO -> f.saldo to "Saldo"
        abdeckung == Abdeckung.ABGEDECKT -> f.abgedeckt to "abgedeckt"
        else -> f.offen to "offen"
    }
    // Saldo wird in Stunden angezeigt (8 h pro Tag), alles andere in Tagen.
    val zahl = when {
        tage == null -> "?"
        abdeckung == Abdeckung.SALDO && tage != 0.0 -> saldoText(tage * Planung.STUNDEN_PRO_TAG)
        else -> tageText(tage)
    }
    val gestrichelt = abdeckung == Abdeckung.OFFEN && tage != 0.0
    val basis = if (gestrichelt) {
        Modifier.gestrichelt(f.offen.stark.copy(alpha = 0.6f))
    } else {
        Modifier.clip(form).background(farbe.hell)
    }
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp)) { append(zahl) }
            append(" ")
            append(label)
        },
        color = farbe.stark,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = basis.padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

@Composable
fun EintragZeile(eintrag: Eintrag, onKlick: () -> Unit) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onKlick)
                .padding(start = 20.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        ) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    eintrag.titel,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    buildAnnotatedString {
                        append(zeitraum(eintrag))
                        if (eintrag.notiz.isNotBlank()) {
                            append(" · ")
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.tertiary)) {
                                append(eintrag.notiz.lines().first())
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AbdeckungsPille(eintrag.tage, eintrag.abdeckung)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Composable
fun Abschnitt(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 20.dp, top = 10.dp, bottom = 4.dp),
    )
}
