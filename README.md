# Urlaubsplaner

Persönliche Android-App zur Planung des Jahresurlaubs 2027 (Urlaub und Saldo),
mit Feiertagen und Schulferien für Hessen.

- Spezifikation: [docs/SPEZIFIKATION.md](docs/SPEZIFIKATION.md)

Alle persönlichen Daten bleiben auf dem Gerät und gehören nicht in dieses Repository.

## App installieren

1. Auf dem Handy im Repository unter **Releases** die neueste Version öffnen.
2. Die Datei `urlaubsplaner-….apk` herunterladen und öffnen.
3. Beim ersten Mal die Installation aus dieser Quelle erlauben.

Neue Versionen werden genauso installiert und überschreiben die alte – die Daten bleiben erhalten.

## Aufbau

- `kalender/` – reine Kotlin-Logik: Feiertage, Arbeitstage, Schulferien, Brückentage, Planung (mit Tests)
- `app/` – Android-App (Jetpack Compose)

Lokal nur die Logik testen (ohne Android-SDK):

```
NUR_LOGIK=1 ./gradlew :kalender:test
```

Die APK baut GitHub Actions bei jedem Push.
