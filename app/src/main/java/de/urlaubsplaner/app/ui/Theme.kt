package de.urlaubsplaner.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import de.urlaubsplaner.kalender.Abdeckung

@Composable
fun UrlaubsplanerTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val farben = if (isSystemInDarkTheme()) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    MaterialTheme(colorScheme = farben, content = content)
}

/** Kräftige Farbe (Text, gefüllte Kalendertage) und helle Farbe (Hintergrund). */
data class Farbpaar(val stark: Color, val hell: Color, val aufStark: Color)

data class PlanFarben(
    val urlaub: Farbpaar,
    val saldo: Farbpaar,
    val abgedeckt: Farbpaar,
    val offen: Farbpaar,
    val ferien: Color,
    val feiertag: Color,
    val warnung: Farbpaar,
) {
    fun fuer(abdeckung: Abdeckung): Farbpaar = when (abdeckung) {
        Abdeckung.URLAUB -> urlaub
        Abdeckung.SALDO -> saldo
        Abdeckung.ABGEDECKT -> abgedeckt
        Abdeckung.OFFEN -> offen
    }
}

private val hell = PlanFarben(
    urlaub = Farbpaar(Color(0xFF2E7D5B), Color(0xFFC8ECD9), Color.White),
    saldo = Farbpaar(Color(0xFFB8621B), Color(0xFFFFDCC2), Color.White),
    abgedeckt = Farbpaar(Color(0xFF3F5AA9), Color(0xFFDCE3FF), Color.White),
    offen = Farbpaar(Color(0xFF79747E), Color(0xFFE7E0EC), Color.White),
    ferien = Color(0xFFFFF3C4),
    feiertag = Color(0xFFC62828),
    warnung = Farbpaar(Color(0xFFB3261E), Color(0xFFF9DEDC), Color.White),
)

private val dunkel = PlanFarben(
    urlaub = Farbpaar(Color(0xFF8BD8B0), Color(0xFF1E4D38), Color(0xFF00210F)),
    saldo = Farbpaar(Color(0xFFFFB77C), Color(0xFF5A3410), Color(0xFF2E1500)),
    abgedeckt = Farbpaar(Color(0xFFB4C5FF), Color(0xFF283E7A), Color(0xFF00174B)),
    offen = Farbpaar(Color(0xFFCAC4D0), Color(0xFF3A3640), Color(0xFF1D1B20)),
    ferien = Color(0xFF3F3A1E),
    feiertag = Color(0xFFFF8A80),
    warnung = Farbpaar(Color(0xFFF2B8B5), Color(0xFF601410), Color(0xFF370B07)),
)

@Composable
fun planFarben(): PlanFarben = if (isSystemInDarkTheme()) dunkel else hell
