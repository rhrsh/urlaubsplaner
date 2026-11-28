package de.urlaubsplaner.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.urlaubsplaner.app.PlanViewModel
import de.urlaubsplaner.app.PLANUNGSJAHR
import de.urlaubsplaner.kalender.Abdeckung
import de.urlaubsplaner.kalender.Eintrag
import de.urlaubsplaner.kalender.Planung
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

private fun neuerEintrag(titel: String = "", von: LocalDate? = null) =
    Eintrag(id = UUID.randomUUID().toString(), titel = titel, von = von, abdeckung = Abdeckung.OFFEN)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(vm: PlanViewModel = viewModel()) {
    val daten by vm.daten.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var bearbeiten by remember { mutableStateOf<Eintrag?>(null) }
    var einstellungen by remember { mutableStateOf(false) }
    val zusammenfassung = remember(daten) { Planung.zusammenfassung(daten.eintraege, daten.anspruch) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun loeschenMitRueckgaengig(eintrag: Eintrag) {
        vm.loesche(eintrag.id)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val ergebnis = snackbar.showSnackbar(
                message = "„${eintrag.titel}“ gelöscht",
                actionLabel = "Rückgängig",
                duration = SnackbarDuration.Long,
            )
            if (ergebnis == SnackbarResult.ActionPerformed) vm.speichere(eintrag)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Urlaub $PLANUNGSJAHR") },
                actions = {
                    IconButton(onClick = { einstellungen = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Einstellungen")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Liste") },
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("Kalender") },
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { bearbeiten = neuerEintrag() }) {
                Icon(Icons.Default.Add, contentDescription = "Neuer Eintrag")
            }
        },
    ) { innen ->
        Column(Modifier.padding(innen)) {
            Kopfzeile(zusammenfassung)
            when (tab) {
                0 -> ListeScreen(daten.eintraege) { bearbeiten = it }
                else -> KalenderScreen(
                    eintraege = daten.eintraege,
                    onTag = { datum ->
                        bearbeiten = daten.eintraege.firstOrNull { it.umfasst(datum) } ?: neuerEintrag(von = datum)
                    },
                    onEintrag = { bearbeiten = it },
                    onBrueckentag = { b ->
                        vm.speichere(neuerEintrag(titel = "Brückentag ${b.anlass}", von = b.datum))
                    },
                )
            }
        }
    }

    bearbeiten?.let { eintrag ->
        EintragSheet(
            start = eintrag,
            istNeu = daten.eintraege.none { it.id == eintrag.id },
            onSpeichern = {
                vm.speichere(it)
                bearbeiten = null
            },
            onLoeschen = {
                bearbeiten = null
                daten.eintraege.firstOrNull { it.id == eintrag.id }?.let(::loeschenMitRueckgaengig)
            },
            onSchliessen = { bearbeiten = null },
        )
    }

    if (einstellungen) {
        EinstellungenDialog(vm, daten.anspruch) { einstellungen = false }
    }
}
