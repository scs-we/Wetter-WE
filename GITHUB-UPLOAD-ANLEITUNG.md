# Wetter-WE 2.0 in GitHub bauen

1. Das bestehende Wetter-WE-Repository muss **privat** sein, weil `signing/wetter-we-test.jks` enthalten ist.
2. Vor Änderungen einen Sicherungsbranch/Tag des funktionierenden 1.8-Stands anlegen.
3. Den vollständigen Inhalt dieses Quellprojekts in den Repository-Root übernehmen; keine APK-Datei manuell bearbeiten.
4. Prüfen, dass `.github/workflows/android.yml`, `app/`, `signing/` und `tools/` vorhanden sind.
5. Auf `main` committen/pushen oder den Workflow manuell starten.
6. In Actions müssen die Schritte Projektprüfung, Niederschlagslogik, APK-Build, APK-Prüfung und Upload grün sein.
7. Das Artefakt `Wetter-WE-2.0-APK` herunterladen. Es enthält `Wetter-WE-2.0.apk`.
8. Die 1.8 auf dem Gerät nicht deinstallieren. Die 2.0 als Update installieren und `TESTPROTOKOLL.md` abarbeiten.

Bei einem roten Workflow keine APK weitergeben. Den vollständigen Fehlertext und den betroffenen Schritt sichern.
