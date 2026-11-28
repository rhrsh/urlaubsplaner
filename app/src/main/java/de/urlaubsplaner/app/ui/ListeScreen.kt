package de.urlaubsplaner.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.Planung

@Composable
fun ListeScreen(eintraege: List<Eintrag>, onEintrag: (Eintrag) -> Unit) {
    if (eintraege.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                "Noch keine Einträge.\nMit + legst du deinen ersten geplanten Urlaub an.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    val sortiert = Planung.sortiert(eintraege)
    val mitDatum = sortiert.filter { it.von != null }
    val ohneDatum = sortiert.filter { it.von == null }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Platz unten, damit der +-Knopf den letzten Eintrag nicht verdeckt
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        items(mitDatum, key = { it.id }) { EintragZeile(it) { onEintrag(it) } }
        if (ohneDatum.isNotEmpty()) {
            item(key = "ohne-datum") { Abschnitt("Ohne Datum") }
            items(ohneDatum, key = { it.id }) { EintragZeile(it) { onEintrag(it) } }
        }
    }
}
