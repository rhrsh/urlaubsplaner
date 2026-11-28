# Urlaubsplaner – Spezifikation

Stand: November 2026 · Planungsjahr: 2027

## 1. Ziel

Eine persönliche Android-App, die das Urlaubsjahr als **eine Liste** plant –
wie eine Tabelle, nur mit automatischer Tagesberechnung.

Ablauf:
1. Freie Tage oder Zeiträume in die Liste eintragen (geplant oder nur angedacht).
2. Später zu jedem Eintrag festlegen, ob er mit **Urlaub** oder **Saldo**
   abgedeckt wird – oder ohne Angabe bleibt (z. B. wenn jemand anderes den Tag
   übernimmt).
3. Oben steht immer, wie viel Urlaub und Saldo verplant ist.

Reines Planungswerkzeug: keine Genehmigungen, keine Konten, kein Server.

## 2. Rahmenbedingungen

| Punkt | Festlegung |
|---|---|
| Plattform | Native Android-App, optimiert für Google Pixel 10 |
| Technik | Kotlin, Jetpack Compose, Material 3 |
| Datenhaltung | Nur lokal auf dem Gerät (Room-Datenbank) |
| Verteilung | APK, gebaut per GitHub Actions, manuell installiert |
| Bundesland | Hessen, fest hinterlegt |
| Planungsjahr | 2027 |
| Sprache | Deutsch |

## 3. Datenschutz

**Persönliche Daten landen niemals im Git-Repository.**

- Im Repo: nur Code, öffentliche Kalenderdaten (Feiertage, Schulferien) und Doku.
- Einträge und Einstellungen existieren nur auf dem Handy.
- Exporte speichert der Nutzer selbst, nie im Repo.
- Beispiele und Testdaten im Code sind erfunden und neutral.
- `.gitignore` schließt Tabellen- und Exportdateien aus.

## 4. Die Liste

### 4.1 Felder eines Eintrags

| Feld | Pflicht | Werte |
|---|---|---|
| Titel | ja | Freitext |
| Von / Bis | nein | Ein Tag oder Zeitraum. Darf leer bleiben, solange das Datum noch nicht feststeht. |
| Tage | – | Automatisch berechnet aus Von/Bis. Ohne Datum: von Hand schätzbar. |
| Status | ja | **Offen** (angedacht) oder **Fix** (steht fest). Standard: Offen |
| Abdeckung | nein | **Urlaub**, **Saldo** oder leer |
| Notiz | nein | Freitext |

### 4.2 Tagesberechnung

- Gezählt werden Montag bis Freitag.
- Gesetzliche Feiertage in Hessen werden automatisch abgezogen.
- Beispiel: Ein Zeitraum von Karfreitag bis Ostermontag kostet 0 Tage.

### 4.3 Abdeckung

- Die Abdeckung gilt für den ganzen Eintrag.
- **Urlaub**: Die Tage zählen gegen den Urlaubsanspruch.
- **Saldo**: Die Tage zählen als Saldoabbau (Tage × 8 h).
- **Leer**: Der Eintrag zählt nirgends mit. Passt für noch nicht entschiedene
  Einträge oder für Tage, die jemand anderes abdeckt.

### 4.4 Darstellung

- Chronologisch sortiert; Einträge ohne Datum stehen am Ende.
- Pro Zeile: Titel, Zeitraum, Tage, Status, Abdeckung.
- Status *Offen* wird optisch dezenter dargestellt als *Fix*.

## 5. Kopfbereich über der Liste

| Anzeige | Beispiel |
|---|---|
| Urlaub | „24 von 30 verplant · 6 übrig“ (davon x Fix, y Offen) |
| Saldo | „3 Tage · 24 h“ |
| Ohne Abdeckung | „2 Einträge ohne Angabe“ |

Warnung, wenn mehr Urlaub verplant ist als der Anspruch hergibt.

## 6. Kalender (Zusatzansicht)

- Monatsansicht, durch 2027 wischbar
- Schulferien Hessen als dezenter Hintergrund
- Feiertage Hessen markiert
- Einträge aus der Liste farbig (Urlaub / Saldo / ohne)
- Tipp auf einen Tag legt einen neuen Eintrag mit diesem Datum an

Die Liste bleibt die Hauptansicht; der Kalender dient nur dem Überblick.

## 7. Brückentag-Vorschläge

Die App zeigt Brückentage 2027 als Vorschläge an. Ein Tipp übernimmt den Tag
als Eintrag in die Liste (Status Offen, Abdeckung leer).

2027: Fr 07.05. (nach Christi Himmelfahrt), Fr 28.05. (nach Fronleichnam).

## 8. Einstellungen

| Einstellung | Standard |
|---|---|
| Urlaubsanspruch | 30 Tage |
| Sollstunden pro Tag | 8 h |

Kein Resturlaub, kein Saldo-Stand (der Saldo ist vorab nicht bekannt; es wird
nur gezeigt, wie viel verplant ist).

## 9. Datensicherung

- Export als JSON-Datei über den Android-Teilen-Dialog
- Import einer solchen Datei (nach Rückfrage ersetzt sie den aktuellen Stand)

## 10. Kalenderdaten

**Feiertage Hessen** – berechnet: Neujahr, Karfreitag, Ostermontag, 1. Mai,
Christi Himmelfahrt, Pfingstmontag, Fronleichnam, 3. Oktober, 25./26. Dezember.
2027 auf Werktagen: 01.01., 26.03., 29.03., 06.05., 17.05., 27.05.

**Schulferien Hessen 2027** – fest hinterlegt aus der offiziellen Liste des
Hessischen Kultusministeriums, beim Einpflegen gegen die Quelle geprüft.
Nur Hintergrundinformation.

**Kita-Konzeptionstage und Schließzeiten** – normale Einträge in der Liste.

## 11. Nicht im Umfang

- Halbe Urlaubstage
- Aufteilung eines Eintrags auf Urlaub und Saldo
- Genehmigungen, weitere Abwesenheitsarten, Resturlaub
- Sync, Konten, Cloud
- Andere Bundesländer, andere Jahre, iOS

## 12. Umsetzungsschritte

1. Projektgerüst und automatischer APK-Build
2. Kalenderlogik (Feiertage, Arbeitstage, Schulferien, Brückentage) mit Tests
3. Datenmodell und Speicherung
4. Liste mit Kopfbereich
5. Eintrag anlegen / bearbeiten / löschen
6. Kalenderansicht
7. Einstellungen, Export/Import
8. Feinschliff für das Pixel 10
