# Wetter-WE 1.1 – korrigierte Testversion

Diese Version ersetzt den unvollständigen Stand vollständig. Sie enthält eine startbare Android-App, ein Homescreen-Widget, Open-Meteo-Wetterdaten, Ortssuche, einen 24-Stunden-Verlauf und eine 5-Tage-Vorschau.

## Wichtig vor dem Upload

Den bisherigen Repository-Inhalt vollständig ersetzen, damit keine alten Dateien übrig bleiben. Der Ordner `.github` muss mit hochgeladen werden.

## Build in GitHub

Nach dem Upload startet **Wetter-WE 1.1 APK** automatisch. Bei Erfolg liegt unter **Artifacts** die Datei `Wetter-WE-1.1-APK`.

## Installation

Falls Android die Aktualisierung der alten 1.0 wegen einer anderen Signatur ablehnt, die alte Testversion einmal deinstallieren. Ab dieser 1.1-Version bleibt die Signatur durch `signing/wetter-we-test.jks` stabil.

## Sicherheitshinweis

Der enthaltene Schlüssel ist ausschließlich ein öffentlicher Testschlüssel. Er darf nicht für eine produktiv verteilte App verwendet werden.
