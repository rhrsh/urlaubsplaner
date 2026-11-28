package de.urlaubsplaner.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.urlaubsplaner.app.ImportVorschau
import de.urlaubsplaner.app.PLANUNGSJAHR
import de.urlaubsplaner.app.PlanViewModel

@Composable
fun EinstellungenDialog(vm: PlanViewModel, anspruch: Int, onSchliessen: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf(anspruch.toString()) }
    var importKandidat by remember { mutableStateOf<ImportVorschau?>(null) }

    val exportStarter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(vm.exportJson().toByteArray()) }
            }.isSuccess
            Toast.makeText(context, if (ok) "Gesichert" else "Sichern fehlgeschlagen", Toast.LENGTH_SHORT).show()
        }
    }
    val importStarter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val inhalt = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
            }.getOrNull()
            val daten = inhalt?.let(vm::pruefeImport)
            if (daten == null) {
                Toast.makeText(context, "Keine gültige Sicherung", Toast.LENGTH_SHORT).show()
            } else {
                importKandidat = daten
            }
        }
    }

    fun uebernehmenUndSchliessen() {
        text.toIntOrNull()?.takeIf { it in 0..366 }?.let { if (it != anspruch) vm.setzeAnspruch(it) }
        onSchliessen()
    }

    AlertDialog(
        onDismissRequest = ::uebernehmenUndSchliessen,
        title = { Text("Einstellungen") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { neu -> text = neu.filter(Char::isDigit).take(3) },
                    label = { Text("Urlaubsanspruch $PLANUNGSJAHR (Tage)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(20.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Text("Datensicherung", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Deine Daten liegen nur auf diesem Handy. Sichere sie ab und zu als Datei, z. B. in Google Drive.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { exportStarter.launch("urlaubsplaner-sicherung.json") },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Sichern (Export)") }
                OutlinedButton(
                    onClick = { importStarter.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Importieren / Wiederherstellen") }
            }
        },
        confirmButton = { TextButton(onClick = ::uebernehmenUndSchliessen) { Text("Fertig") } },
    )

    importKandidat?.let { vorschau ->
        val daten = vorschau.daten
        val hinweis = if (vorschau.uebersprungen > 0) {
            "\n\n${vorschau.uebersprungen} Einträge außerhalb von $PLANUNGSJAHR werden übersprungen."
        } else {
            ""
        }
        AlertDialog(
            onDismissRequest = { importKandidat = null },
            title = { Text("Daten importieren?") },
            text = {
                Text(
                    "${daten.eintraege.size} Einträge für $PLANUNGSJAHR, Urlaubsanspruch ${daten.anspruch} Tage. " +
                        "Dein aktueller Stand wird dabei ersetzt.$hinweis",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.uebernimm(daten)
                    text = daten.anspruch.toString()
                    importKandidat = null
                    Toast.makeText(context, "Importiert", Toast.LENGTH_SHORT).show()
                }) { Text("Ersetzen") }
            },
            dismissButton = { TextButton(onClick = { importKandidat = null }) { Text("Abbrechen") } },
        )
    }
}
