# Vorhandenes GitHub-Repository auf 1.1 aktualisieren

## Variante A: GitHub-Webseite

1. ZIP lokal entpacken.
2. Im Repository `Wetter-WE` den Reiter **Code** öffnen.
3. **Add file → Upload files** wählen.
4. Die entpackten Projektdateien und Ordner hochladen und vorhandene Dateien ersetzen.
5. Falls `.github` nicht mit hochgeladen wird: im Repository `.github/workflows/android.yml` öffnen, **Edit** wählen und den Inhalt aus der gleichnamigen Datei dieses Projekts vollständig einsetzen.
6. Commit-Nachricht `Wetter-WE 1.1` verwenden und auf `main` speichern.
7. Unter **Actions** den Build beobachten.

## Wichtig

Die folgenden Elemente dürfen nicht fehlen oder umbenannt werden:

- `app/`
- `.github/workflows/android.yml`
- `signing/wetter-we-test.jks`
- `signing/CERTIFICATE_SHA256.txt`
- `tools/validate_project.py`
- `app/build.gradle`

Die Schlüsseldatei ist für die Updatefähigkeit ab Version 1.1 entscheidend.
