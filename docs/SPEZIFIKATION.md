# Urlaubsplaner – Spezifikation

Stand: November 2026 · Planungsjahr: 2027

## 1. Ziel

Eine persönliche Android-App, die das Urlaubsjahr als **eine Liste** plant –
wie eine Tabelle, nur mit automatischer Tagesberechnung.

Ablauf:
1. Freie Tage oder Zeiträume in die Liste eintragen.
2. Zu jedem Eintrag festlegen, wie er abgedeckt wird: **Urlaub**, **Saldo**,
   **Abgedeckt** (jemand anderes übernimmt) oder **Offen** (noch nicht entschieden).
3. Oben steht immer, wie viel Urlaub verplant ist, wie viele Tage über Saldo
   laufen und wie viele Einträge noch offen sind.

Reines Planungswerkzeug: keine Genehmigungen, keine Konten, kein Server, keine
Zeiterfassung.

## 2. Rahmenbedingungen

| Punkt | Festlegung |
|---|---|
| Plattform | Native Android-App, optimiert für Google Pixel 10 |
| Technik | Kotlin, Jetpack Compose, Material 3 |
| Datenhaltung | Nur lokal auf dem Gerät (JSON-Datei im privaten App-Speicher) |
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
| Tage | – | Automatisch berechnet aus Von/Bis |
| Abdeckung | ja | **Urlaub**, **Saldo**, **Abgedeckt** oder **Offen** (Standard: Offen) |
| Notiz | nein | Freitext |

### 4.2 Tagesberechnung

- Gezählt werden Montag bis Freitag.
- Gesetzliche Feiertage in Hessen werden automatisch abgezogen.
- Beispiel: Ein Zeitraum von Karfreitag bis Ostermontag kostet 0 Tage.
- **Firmenregel 24.12. und 31.12.:** Fallen sie auf einen Werktag, zählen sie
  als **halber Tag** (0,5 Urlaub bzw. 0,5 Saldo). Der 1. und 2. Weihnachtsfeiertag
  sind gesetzliche Feiertage und kosten nichts.
  Beispiel 2027: Do 23.12. bis Fr 31.12. = 1 + 0,5 + 4 + 0,5 = 6 Tage.
- Einträge ohne Datum haben keine Tageszahl (Anzeige „?“) und zählen nicht mit.

### 4.3 Abdeckung

- Gilt für den ganzen Eintrag.
- **Urlaub**: Die Tage zählen gegen den Urlaubsanspruch.
- **Saldo**: Die Tage werden als Saldo-Tage gezählt. Es werden keine Stunden
  erfasst; die Stunden stehen im Zeiterfassungssystem.
- **Abgedeckt**: Jemand anderes übernimmt (z. B. Betreuung durch die Partnerin).
  Kostet nichts und zählt nicht als offen. Wer, steht in der Notiz.
- **Offen**: Noch nicht entschieden. Zählt in der Kopfzeile als offen.

### 4.4 Darstellung

- Chronologisch sortiert; Einträge ohne Datum in eigenem Abschnitt am Ende.
- Kompakte Zeilen: links Titel und Zeitraum, rechts ein farbiges Kennzeichen
  mit Tageszahl und Abdeckung (grün = Urlaub, orange = Saldo,
  blau = Abgedeckt, gestrichelt grau = Offen). Saldo zeigt Stunden (−8 h),
  Urlaub Tage.
- Eine Notiz erscheint kursiv hinter dem Datum, z. B. „Fr 12.03. · *Betreuung
  durch Partnerin*“; lange Notizen werden abgeschnitten.
- Ziel: möglichst viele Einträge ohne Scrollen sichtbar.
- Tipp auf eine Zeile öffnet das Bearbeiten-Blatt; „+“ legt einen Eintrag an.

## 5. Kopfzeile über der Liste

Eine einzige Zeile mit drei Feldern:

| Feld | Beispiel |
|---|---|
| Urlaub | „Urlaub 24/30 · 6 frei“ |
| Saldo | „Saldo −36 h“ (8 h pro Tag, 4 h am 24.12./31.12.) |
| Offen | „Offen 3“ (Anzahl Einträge) |

Ist mehr Urlaub verplant als vorhanden, wird das Urlaubsfeld rot.

Keine Filter – die Liste zeigt immer alle Einträge.

## 6. Kalender (Zusatzansicht)

- Monatsansicht, durch 2027 wischbar
- Schulferien Hessen als dezenter Hintergrund
- Feiertage Hessen markiert
- Einträge farbig nach Abdeckung
- Tipp auf einen Tag legt einen neuen Eintrag mit diesem Datum an

Die Liste bleibt die Hauptansicht.

## 7. Brückentag-Vorschläge

Die App zeigt Brückentage 2027 als Vorschläge an. Ein Tipp übernimmt den Tag
als Eintrag in die Liste (Abdeckung Offen).

2027: Fr 07.05. (nach Christi Himmelfahrt), Fr 28.05. (nach Fronleichnam).

## 8. Einstellungen

| Einstellung | Standard |
|---|---|
| Urlaubsanspruch | 30 Tage |

Kein Resturlaub, keine Sollstunden, kein Saldo-Stand.

## 9. Datensicherung

- Export als JSON-Datei über den Android-Teilen-Dialog
- Import einer solchen Datei (nach Rückfrage ersetzt sie den aktuellen Stand)

## 10. Kalenderdaten

**Feiertage Hessen** – berechnet: Neujahr, Karfreitag, Ostermontag, 1. Mai,
Christi Himmelfahrt, Pfingstmontag, Fronleichnam, 3. Oktober, 25./26. Dezember.
2027 auf Werktagen: 01.01., 26.03., 29.03., 06.05., 17.05., 27.05.

**Schulferien Hessen 2027** – fest hinterlegt (Quelle: Hessisches
Kultusministerium, übernommen aus übereinstimmenden Ferienübersichten).
Nur Hintergrundinformation.

| Ferien | Zeitraum |
|---|---|
| Weihnachtsferien 2026/27 | 23.12.2026 – 12.01.2027 |
| Osterferien | 22.03. – 02.04.2027 |
| Sommerferien | 28.06. – 06.08.2027 |
| Herbstferien | 04.10. – 16.10.2027 |
| Weihnachtsferien 2027/28 | 23.12.2027 – 11.01.2028 |

Bewegliche Ferientage legt jede Schule selbst fest; sie werden bei Bedarf als
Einträge angelegt.

**Kita-Konzeptionstage und Schließzeiten** – normale Einträge in der Liste.

## 11. Nicht im Umfang

- Status (fix/unsicher) für Einträge
- Halbe Tage außer am 24.12. und 31.12.
- Filter in der Liste
- Stunden, Sollarbeitszeit, Saldo-Stand
- Aufteilung eines Eintrags auf Urlaub und Saldo
- Genehmigungen, weitere Abwesenheitsarten, Resturlaub
- Sync, Konten, Cloud
- Andere Bundesländer, andere Jahre, iOS

## 12. Umsetzungsschritte

1. Projektgerüst und automatischer APK-Build
2. Kalenderlogik (Feiertage, Arbeitstage, Schulferien, Brückentage) mit Tests
3. Datenmodell und Speicherung (JSON)
4. Liste mit Kopfzeile
5. Eintrag anlegen / bearbeiten / löschen
6. Kalenderansicht
7. Einstellungen, Export/Import
8. Feinschliff für das Pixel 10
