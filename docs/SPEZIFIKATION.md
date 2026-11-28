# Urlaubsplaner – Spezifikation

Stand: November 2026 · Planungsjahr: 2027

## 1. Ziel

Eine persönliche Android-App, mit der das Urlaubsjahr geplant wird. Ausgangspunkt
sind nicht die verfügbaren Urlaubstage, sondern die Tage, an denen man frei haben
möchte oder muss. Für jeden dieser Tage wird später entschieden, ob er mit Urlaub
oder mit Saldoabbau (Überstunden) abgedeckt wird.

Die App ist ein reines Planungswerkzeug. Es gibt keine Genehmigungen, keine
Konten und keinen Server.

## 2. Rahmenbedingungen

| Punkt | Festlegung |
|---|---|
| Plattform | Native Android-App, optimiert für Google Pixel 10 |
| Technik | Kotlin, Jetpack Compose, Material 3 (dynamische Farben) |
| Datenhaltung | Lokal auf dem Gerät (Room-Datenbank), kein Server, kein Konto |
| Verteilung | APK, gebaut per GitHub Actions, manuell installiert (kein Play Store) |
| Bundesland | Hessen, fest hinterlegt |
| Planungsjahr | 2027 (weitere Jahre später möglich) |
| Sprache | Deutsch |

## 3. Datenschutz-Grundsatz

**Persönliche Daten landen niemals im Git-Repository.**

- Im Repository liegen nur Code, öffentliche Kalenderdaten (Feiertage,
  Schulferien) und diese Dokumentation.
- Einträge, Einstellungen und Saldo-Stände existieren nur auf dem Handy.
- Exporte/Backups werden vom Nutzer lokal gespeichert, nie im Repo.
- Testdaten und Beispiele im Code sind frei erfunden und neutral
  (z. B. „Sommerurlaub“, „Kita geschlossen“), keine echten Namen oder Pläne.
- `.gitignore` schließt Exportdateien und Tabellen (`*.xlsx`, `*.csv`,
  Backup-Dateien) aus.

## 4. Begriffe

**Eintrag** – ein geplanter freier Tag oder Zeitraum, z. B. ein Urlaub, ein
Brückentag, ein Konzeptionstag der Kita oder eine Schließzeit.

**Status** des Eintrags – wie sicher der Eintrag ist:
- **Offen**: noch unsicher, eine Idee
- **Fix**: steht fest

**Abdeckung** – pro Arbeitstag eines Eintrags:
- **Urlaub** (1 Tag)
- **Halber Urlaub** (0,5 Tage; der Rest des Tages ist nicht Teil der Planung)
- **Saldo** (8 Stunden)
- **Ungeklärt**: es steht fest, dass der Tag frei sein muss, aber noch nicht, womit

> Status und Abdeckung sind unabhängig: Ein Eintrag kann *Fix* sein und trotzdem
> *ungeklärte* Tage haben (z. B. ein feststehender Konzeptionstag, bei dem
> Urlaub oder Saldo noch offen ist).

**Arbeitstag** – Montag bis Freitag, sofern kein gesetzlicher Feiertag in Hessen.

## 5. Funktionen

### 5.1 Einträge

Felder:

| Feld | Pflicht | Beschreibung |
|---|---|---|
| Titel | ja | Freitext |
| Von / Bis | nein | Ein Tag oder Zeitraum. Ohne Datum ist der Eintrag ein Merkposten. |
| Geschätzte Tage | nein | Nur für Einträge ohne Datum; fließt in die Planung ein. |
| Status | ja | Offen oder Fix (Standard: Offen) |
| Abdeckung | – | Pro Arbeitstag, siehe Abschnitt 4 |
| Notiz | nein | Freitext |

Verhalten:
- Die Zahl der Arbeitstage wird automatisch berechnet: Wochenenden und
  hessische Feiertage zählen nicht. Ein Zeitraum, der nur aus Feiertagen und
  Wochenende besteht, kostet 0 Tage.
- Abdeckung lässt sich für den ganzen Eintrag auf einmal setzen
  („alles Urlaub“, „alles Saldo“) oder für jeden Tag einzeln.
- Neue Tage starten mit der Abdeckung *Ungeklärt*.
- Bei Merkposten ohne Datum gelten die geschätzten Tage als *Ungeklärt*.
- Überschneiden sich zwei Einträge, wird ein Hinweis angezeigt; ein Tag wird
  nicht doppelt gezählt.

### 5.2 Übersicht (Startbildschirm)

Oben ein kompakter Kopfbereich:

- **Urlaub**: Anspruch 30 · verplant · Rest
  (getrennt nach Fix und Offen, z. B. „22 fix + 8 offen von 30“)
- **Saldo**: verplante Tage und Stunden (Tage × 8 h)
- **Ungeklärt**: Anzahl der Tage, für die noch keine Abdeckung gewählt ist
- Warnung, wenn mehr Urlaub verplant ist als Anspruch vorhanden

Darunter die **Liste** aller Einträge, chronologisch; Merkposten ohne Datum
stehen in einem eigenen Abschnitt oben oder unten. Pro Eintrag sichtbar: Titel,
Zeitraum, Arbeitstage, Status und eine farbige Aufteilung der Abdeckung.

Filter: alle · nur Offen · nur mit ungeklärten Tagen.

### 5.3 Jahreskalender

- Monatsansicht, wischbar durch das Jahr 2027
- Hintergrund: Schulferien Hessen (dezent eingefärbt)
- Feiertage Hessen markiert
- Eigene Einträge farbig nach Abdeckung; Status *Offen* z. B. gestrichelt
- Tipp auf einen freien Tag: neuen Eintrag für diesen Tag anlegen
- Tipp auf einen Ferienzeitraum: Eintrag mit diesen Daten anlegen

### 5.4 Brückentag-Vorschläge

Die App ermittelt Brückentage für 2027 (Arbeitstage zwischen Feiertag und
Wochenende) und zeigt sie als Vorschläge. Ein Tipp übernimmt den Vorschlag als
Eintrag mit Status *Offen* und Abdeckung *Ungeklärt*.

Für 2027 in Hessen: Fr 07.05. (nach Christi Himmelfahrt) und Fr 28.05.
(nach Fronleichnam).

### 5.5 Einstellungen

| Einstellung | Standard |
|---|---|
| Urlaubsanspruch pro Jahr | 30 Tage |
| Sollstunden pro Tag | 8 h |
| Aktueller Saldo (optional) | leer |

Ist ein aktueller Saldo eingetragen, zeigt die Übersicht zusätzlich, ob er für
die verplanten Saldo-Tage reicht. Ohne Eintrag wird nur der Bedarf angezeigt.

Es gibt keinen Resturlaub aus dem Vorjahr.

### 5.6 Datensicherung

- Export aller Einträge und Einstellungen als JSON-Datei über den
  Android-Teilen-Dialog (z. B. in Google Drive oder als Datei speichern)
- Import einer solchen Datei (ersetzt nach Rückfrage den aktuellen Stand)

## 6. Kalenderdaten

### 6.1 Feiertage Hessen

Werden aus dem Osterdatum berechnet (gilt damit auch für spätere Jahre):
Neujahr, Karfreitag, Ostermontag, 1. Mai, Christi Himmelfahrt, Pfingstmontag,
Fronleichnam, Tag der Deutschen Einheit, 1. und 2. Weihnachtsfeiertag.

2027 auf Werktagen: 01.01., 26.03., 29.03., 06.05., 17.05., 27.05.
(1. Mai, 3. Oktober und Weihnachten liegen auf dem Wochenende.)

### 6.2 Schulferien Hessen

Fest im Code hinterlegt, übernommen aus der offiziellen Liste des Hessischen
Kultusministeriums. Die Daten werden beim Einpflegen gegen die Quelle geprüft.
Schulferien sind nur Hintergrundinformation und erzeugen keinen Bedarf.

### 6.3 Kita-Schließtage

Konzeptionstage und Schließzeiten der Kita sind einrichtungsspezifisch und
werden als normale Einträge angelegt.

## 7. Nicht im Umfang

- Genehmigungs- oder Antragsprozess
- Weitere Abwesenheitsarten (Sonderurlaub, Krankheit usw.)
- Resturlaub und Verfallsfristen
- Synchronisation zwischen Geräten, Konten, Cloud
- Andere Bundesländer
- iOS, Tablet- oder Desktop-Version

## 8. Mögliche spätere Erweiterungen

- Weitere Jahre (2028 ff.) mit Jahreswechsel in der App
- Saldo-Verlauf über das Jahr
- Szenarien vergleichen (Variante A/B)
- Widget für den Startbildschirm

## 9. Umsetzungsschritte

1. Projektgerüst: Android-Projekt, Build per GitHub Actions, APK als Download
2. Kalenderlogik: Feiertage, Arbeitstage, Schulferien 2027, Brückentage – mit Tests
3. Datenmodell und Speicherung (Room)
4. Übersicht und Liste
5. Eintrag anlegen/bearbeiten inkl. Abdeckung pro Tag
6. Jahreskalender
7. Einstellungen, Export/Import
8. Feinschliff für das Pixel 10
