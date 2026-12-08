# Wetter-WE 1.1

Wetter-WE 1.1 ist der zweite, funktionale Entwicklungsschritt der Android-App. Die bewährte einfache App-/Widget-Struktur bleibt erhalten; das hochwertige Cozyla-Design ist bewusst noch nicht Teil dieser Version.

## Enthalten

- Live-Wetterdaten von Open-Meteo, ohne API-Schlüssel
- freie Ortssuche über die Open-Meteo-Geocoding-API
- aktuelles Wetter mit Temperatur, gefühlter Temperatur, Wetterlage und Wind
- 24 Stunden stündlicher Verlauf mit Temperatur, Wetterlage und Regenwahrscheinlichkeit
- 5-Tage-Vorschau mit Höchst-/Tiefsttemperatur und Regenwahrscheinlichkeit
- Homescreen-Widget mit aktuellem Wetter, drei kompakten Tageszeilen und manueller Aktualisierung
- automatische Widget-Aktualisierung durch Android (systemabhängig, frühestens etwa alle 30 Minuten)
- Offline-Anzeige des letzten erfolgreichen Widget-Stands
- GitHub-Actions-Build ohne Android Studio
- stabiler Test-Signaturschlüssel für spätere Updates

## App-Identität und Updatefähigkeit

- Paketname: `com.softstar.wetterwe`
- Version: `1.1`
- `versionCode`: `11`
- Signatur: `signing/wetter-we-test.jks`

Paketname und Schlüsseldatei müssen in allen späteren Versionen unverändert bleiben. Der GitHub-Workflow prüft nach jedem Build automatisch den Zertifikat-Fingerabdruck.

**Hinweis zur bereits installierten 1.0:** Android akzeptiert 1.1 als direktes Update nur, wenn 1.0 mit demselben Paketnamen und demselben privaten Schlüssel signiert wurde. Dieses Projekt konserviert den Schlüssel zuverlässig für 1.1 und alle folgenden Versionen. Falls der frühere 1.0-GitHub-Runner stattdessen einen nur temporären Android-Debugschlüssel erzeugt hat, ist dessen privater Schlüssel nicht wiederherstellbar; dann ist einmalig eine Deinstallation von 1.0 nötig. Ab 1.1 funktionieren Updates dauerhaft mit der beigefügten Schlüsseldatei.

## APK in GitHub bauen

1. Den kompletten Inhalt dieses Ordners in das vorhandene Repository `Wetter-WE` übernehmen.
2. Darauf achten, dass `.github/workflows/android.yml` wirklich als Datei in den beiden Ordnern liegt.
3. Änderungen auf dem Branch `main` speichern.
4. In GitHub **Actions** öffnen.
5. Den Lauf **Wetter-WE 1.1 APK** abwarten oder manuell starten.
6. Nach dem grünen Haken unter **Artifacts** `Wetter-WE-1.1-installierbare-APK` herunterladen.
7. ZIP entpacken und `Wetter-WE-1.1.apk` auf dem Galaxy S24 installieren.

## Bedienung

1. App öffnen. Beim ersten Start wird München geladen.
2. In **Stadt oder Ort eingeben** einen Ort schreiben, zum Beispiel `Taufkirchen`.
3. **Stadt wählen** antippen. Der gefundene Ort wird gespeichert und auch vom Widget verwendet.
4. Mit `↻` werden App oder Widget manuell aktualisiert.
5. Das bestehende Widget sollte nach der App-Aktualisierung weiterarbeiten. Falls der Launcher noch die alte Ansicht zeigt, Widget einmal entfernen und wieder hinzufügen.

## Datenschutz und Technik

Die App sendet nur den eingegebenen Ortsnamen an die Geocoding-API und die zugehörigen Koordinaten an die Forecast-API von Open-Meteo. Es wird kein Gerätestandort abgefragt, kein Benutzerkonto benötigt und keine Werbung eingebunden. Der zuletzt gewählte Ort und eine kleine Widget-Zwischenspeicherung bleiben lokal auf dem Gerät.

Verwendete Endpunkte:

- `https://geocoding-api.open-meteo.com/v1/search`
- `https://api.open-meteo.com/v1/forecast`

## Bewusste Abgrenzung zu 2.0

Noch nicht enthalten sind das freigegebene hochwertige blaue Design, realistische Wettergrafiken und die spezielle Layout-Optimierung für das 15,6-Zoll-Cozyla. Diese Punkte bleiben Version 2.0 vorbehalten.
