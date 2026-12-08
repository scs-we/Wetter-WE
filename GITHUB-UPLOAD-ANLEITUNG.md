# Vorhandenes GitHub-Repository auf Wetter-WE 1.3 aktualisieren

## Empfohlene Variante: Repository-Inhalt ersetzen

1. Das bereitgestellte ZIP lokal entpacken.
2. Im Repository `Wetter-WE` den bisherigen Inhalt durch den entpackten Projektinhalt ersetzen.
3. Darauf achten, dass der versteckte Ordner `.github/workflows/android.yml` mit übertragen wird.
4. Prüfen, dass die alten Dateien nicht mehr existieren:
   - `app/src/main/res/layout/widget_weather.xml`
   - `app/src/main/res/xml/weather_widget_info.xml`
5. Mit der Nachricht `Wetter-WE 1.3 Tablet-Widget` auf `main` committen.
6. Unter **Actions** den Workflow **Wetter-WE 1.3 APK** öffnen.
7. Nach grünem Abschluss unter **Artifacts** `Wetter-WE-1.3-APK` herunterladen.

## Nach der Installation

Das bisherige Widget einmal vom Homescreen entfernen und neu hinzufügen. Anschließend auf dem Cozyla im Querformat auf die verfügbare Fläche vergrößern, damit der Launcher die neue Mindestgröße übernimmt.

## Nicht umbenennen oder auslassen

- `app/`
- `.github/workflows/android.yml`
- `signing/wetter-we-test.jks`
- `signing/CERTIFICATE_SHA256.txt`
- `tools/validate_project.py`
