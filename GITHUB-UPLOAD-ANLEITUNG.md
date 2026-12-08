# Vorhandenes GitHub-Repository auf Wetter-WE 1.2 aktualisieren

## Empfohlene Variante: Repository-Inhalt ersetzen

1. Dieses ZIP lokal entpacken.
2. Im Repository `Wetter-WE` den Reiter **Code** öffnen.
3. Die vorhandenen Projektdateien durch den vollständigen Inhalt des entpackten Ordners ersetzen.
4. Darauf achten, dass der versteckte Ordner `.github` einschließlich `.github/workflows/android.yml` übernommen wird.
5. Commit-Nachricht `Wetter-WE 1.2 – großes Tablet-Widget` verwenden und auf `main` speichern.
6. Unter **Actions** den Workflow **Wetter-WE 1.2 APK** beobachten.
7. Nach Erfolg das Artifact **Wetter-WE-1.2-APK** herunterladen.

## Bei Aktualisierung über die GitHub-Webseite

GitHub löscht beim Hochladen keine Dateien, die im neuen ZIP nicht mehr vorhanden sind. Deshalb vor oder nach dem Upload ausdrücklich prüfen, dass diese alten Parallelressourcen gelöscht sind:

- `app/src/main/res/layout/widget_weather.xml`
- `app/src/main/res/xml/weather_widget_info.xml`

Erhalten bleiben müssen:

- `app/src/main/res/layout/widget_wetter.xml`
- `app/src/main/res/xml/wetter_widget_info.xml`
- `.github/workflows/android.yml`
- `signing/wetter-we-test.jks`
- `tools/validate_project.py`

Nach der Installation das bisherige Homescreen-Widget einmal entfernen und neu hinzufügen, damit der Launcher die neue große Zielgröße übernimmt.
