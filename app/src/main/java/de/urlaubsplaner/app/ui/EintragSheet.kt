package de.urlaubsplaner.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import de.urlaubsplaner.app.PLANUNGSJAHR
import de.urlaubsplaner.kalender.Abdeckung
import de.urlaubsplaner.kalender.Arbeitstage
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.FeiertageHessen
import de.urlaubsplaner.kalender.SchulferienHessen
import java.time.LocalDate


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EintragSheet(
    start: Eintrag,
    istNeu: Boolean,
    onSpeichern: (Eintrag) -> Unit,
    onLoeschen: () -> Unit,
    onSchliessen: () -> Unit,
) {
    var titel by remember { mutableStateOf(start.titel) }
    var von by remember { mutableStateOf(start.von) }
    var bis by remember { mutableStateOf(start.bis) }
    var abdeckung by remember { mutableStateOf(start.abdeckung) }
    var notiz by remember { mutableStateOf(start.notiz) }

    val entwurf = start.copy(titel = titel.trim(), von = von, bis = bis, abdeckung = abdeckung, notiz = notiz.trim())
    val tage = entwurf.tage

    ModalBottomSheet(
        onDismissRequest = onSchliessen,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding(),
        ) {
            Text(
                if (istNeu) "Neuer Eintrag" else "Eintrag bearbeiten",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 12.dp),
            )

            OutlinedTextField(
                value = titel,
                onValueChange = { titel = it },
                label = { Text("Titel") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatumFeld(
                    label = "Von",
                    datum = von,
                    fruehestes = null,
                    modifier = Modifier.weight(1f),
                ) { neu ->
                    von = neu
                    val b = bis
                    if (neu == null) bis = null else if (b != null && b.isBefore(neu)) bis = neu
                }
                DatumFeld(
                    label = "Bis",
                    datum = bis,
                    fruehestes = von,
                    aktiv = von != null,
                    modifier = Modifier.weight(1f),
                ) { neu -> bis = if (neu == von) null else neu }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                infoText(von, entwurf.ende, tage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 2.dp),
            )

            Spacer(Modifier.height(16.dp))
            Text("Abdeckung", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 6.dp))
            val optionen = listOf(
                Abdeckung.URLAUB to "Urlaub",
                Abdeckung.SALDO to "Saldo",
                Abdeckung.ABGEDECKT to "Abgedeckt",
                Abdeckung.OFFEN to "Offen",
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                optionen.forEachIndexed { i, (wert, label) ->
                    SegmentedButton(
                        selected = abdeckung == wert,
                        onClick = { abdeckung = wert },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = optionen.size),
                        icon = {},
                    ) { Text(label, maxLines = 1, softWrap = false) }
                }
            }
            val abdeckungsHinweis = when (abdeckung) {
                Abdeckung.SALDO -> tage?.let { "Saldo: " + saldoText(it * de.urlaubsplaner.kalender.Planung.STUNDEN_PRO_TAG) }
                Abdeckung.ABGEDECKT -> "Jemand anderes übernimmt – kostet nichts, zählt nicht als offen. Wer, kannst du in der Notiz festhalten."
                else -> null
            }
            if (abdeckungsHinweis != null) {
                Text(
                    abdeckungsHinweis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                )
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = notiz,
                onValueChange = { notiz = it },
                label = { Text("Notiz (optional)") },
                placeholder = { Text("z. B. Betreuung durch Partnerin") },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!istNeu) {
                    TextButton(onClick = onLoeschen) {
                        Text("Löschen", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    TextButton(onClick = onSchliessen) { Text("Abbrechen") }
                }
                Button(onClick = { onSpeichern(entwurf) }, enabled = titel.isNotBlank()) {
                    Text("Speichern")
                }
            }
        }
    }
}

private fun infoText(von: LocalDate?, ende: LocalDate?, tage: Double?): String {
    if (von == null || ende == null || tage == null) return "Ohne Datum – zählt noch nicht mit."
    val teile = mutableListOf(tageText(tage) + if (tage == 1.0) " Arbeitstag" else " Arbeitstage")
    val feiertage = generateSequence(von) { it.plusDays(1) }
        .takeWhile { !it.isAfter(ende) }
        .mapNotNull { FeiertageHessen.name(it) }
        .toList()
    if (feiertage.isNotEmpty()) teile += "Feiertag: " + feiertage.joinToString()
    val halbe = Arbeitstage.liste(von, ende).filter(Arbeitstage::istHalberTag)
    if (halbe.isNotEmpty()) teile += halbe.joinToString(" und ") { kurz(it) } + " zählt halb"
    val ferien = SchulferienHessen.imZeitraum(von, ende)
    if (ferien.isNotEmpty()) teile += "in den " + ferien.joinToString { it.name }
    return teile.joinToString(" · ")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatumFeld(
    label: String,
    datum: LocalDate?,
    fruehestes: LocalDate?,
    modifier: Modifier = Modifier,
    aktiv: Boolean = true,
    onAuswahl: (LocalDate?) -> Unit,
) {
    var offen by remember { mutableStateOf(false) }
    val anzeige = datum ?: if (label == "Bis") fruehestes else null

    Box(modifier) {
        OutlinedTextField(
            value = anzeige?.let(::lang) ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = aktiv,
            label = { Text(label) },
            placeholder = { Text("–") },
            singleLine = true,
            trailingIcon = if (datum != null) {
                { IconButton(onClick = { onAuswahl(null) }) { Icon(Icons.Default.Clear, "Datum entfernen") } }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )
        // Fängt Klicks auf das Feld ab (aber nicht auf das Löschen-Symbol).
        if (aktiv) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(end = if (datum != null) 48.dp else 0.dp)
                    .clickable { offen = true },
            )
        }
    }

    if (offen) {
        val start = datum ?: fruehestes ?: LocalDate.of(PLANUNGSJAHR, 1, 1)
        val untergrenze = fruehestes
        val state = rememberDatePickerState(
            initialSelectedDateMillis = datum?.zuMillis(),
            initialDisplayedMonthMillis = start.withDayOfMonth(1).zuMillis(),
            yearRange = PLANUNGSJAHR..PLANUNGSJAHR,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val tag = millisZuDatum(utcTimeMillis)
                    return tag.year == PLANUNGSJAHR && (untergrenze == null || !tag.isBefore(untergrenze))
                }

                override fun isSelectableYear(year: Int): Boolean = year == PLANUNGSJAHR
            },
        )
        DatePickerDialog(
            onDismissRequest = { offen = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onAuswahl(millisZuDatum(it)) }
                    offen = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { offen = false }) { Text("Abbrechen") } },
        ) {
            DatePicker(state = state, title = { Text(label, Modifier.padding(start = 24.dp, top = 16.dp)) }, showModeToggle = false)
        }
    }
}
