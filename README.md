# Wetter-WE – stabile Android-Testversion

Diese bewusst kleine Testversion dient nur dazu, **App-Start und echtes Homescreen-Widget** zuerst auf dem Samsung Galaxy S24 und danach auf dem Cozyla Calendar+ 2 zu prüfen.

## Enthalten

- Startbare Android-App **Wetter-WE**
- Blaues Testdesign
- Laufende Geräte-Uhrzeit über `TextClock`
- Feste Testtemperatur `21 °C`
- Feste Wettervorschau
- Echtes, größenveränderbares Homescreen-Widget
- Keine Internetberechtigung, keine Wetter-API, keine externe Bibliothek
- Automatische APK-Erstellung mit GitHub Actions

## APK über GitHub Actions erstellen

1. Den kompletten Inhalt dieses Ordners in ein neues oder geleertes GitHub-Repository laden.
2. Darauf achten, dass der Standardbranch `main` heißt.
3. In GitHub den Reiter **Actions** öffnen.
4. Den Workflow **Wetter-WE Test-APK** auswählen und bei Bedarf über **Run workflow** starten.
5. Nach einem grünen Haken den Workflow-Lauf öffnen.
6. Unter **Artifacts** die Datei **Wetter-WE-Test-APK** herunterladen.
7. Die ZIP-Datei entpacken; darin liegt `Wetter-WE-Test.apk`.

## Testreihenfolge

### 1. Samsung Galaxy S24

1. Eine alte GlasWetter-Version muss nicht ersetzt werden: Wetter-WE verwendet einen neuen Paketnamen.
2. `Wetter-WE-Test.apk` installieren.
3. App-Symbol **Wetter-WE** antippen. Die blaue Testansicht muss offen bleiben.
4. Auf dem Homescreen lange drücken, **Widgets** öffnen und **Wetter-WE** auswählen.
5. Das Widget hinzufügen. Es muss Uhrzeit, `21 °C` und `Testwetter · sonnig` zeigen.
6. Das Widget antippen. Dadurch muss sich die App öffnen.

### 2. Cozyla Calendar+ 2

Erst nach erfolgreichem S24-Test dieselbe APK installieren und dieselben fünf Funktionsprüfungen wiederholen. Je nach Cozyla-Launcher kann das Hinzufügen eines Android-Widgets anders bezeichnet sein.

## Bewusst noch nicht enthalten

- Keine Standortabfrage
- Keine Internetabfrage
- Keine Live-Wetterdaten
- Noch nicht das zuvor freigegebene hochwertige Wetterdesign

Diese Punkte kommen erst nach einem erfolgreichen Grundtest hinzu.

## Technische Basis

- Java 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9 (wird im GitHub-Workflow eingerichtet; Android Studio ist nicht nötig)
- `minSdk 23`, `targetSdk 35`, `compileSdk 35`
- Paketname der Test-APK: `de.softstar.wetterwe.debug`
