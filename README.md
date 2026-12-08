# Wetter-WE 1.3 – Tablet-Widget

Wetter-WE 1.3 behält die funktionierende Android-App, Ortssuche und Open-Meteo-Abfrage bei und überarbeitet gezielt das Homescreen-Widget für ein 15,6-Zoll-Cozyla-Tablet im Querformat.

## Widget-Aufbau

- **25 % Kopfbereich:** laufende Uhr, deutsches Datum, Standort, aktuelles Wetter, gefühlte Temperatur, Wind und Aktualisierungszeit
- **25 % Stundenbereich:** die nächsten fünf Stunden mit Uhrzeit, Vektorsymbol und Temperatur
- **50 % 5-Tage-Bereich:** fünf große Tageskarten mit Tagesname, Hauptsymbol, Höchst-/Tiefstwert und Verlauf um 06, 12, 18 und 24 Uhr
- Sieben skalierbare Wettergrafiken und sechs dezente statische, wetterabhängige Hintergründe
- Automatische Widget-Aktualisierung im von Android unterstützten 30-Minuten-Intervall
- Antippen des Widgets öffnet weiterhin die App

`WIDGET-VORSCHAU-1.3.png` zeigt die beabsichtigte Querformat-Darstellung. Die tatsächliche Größe hängt vom Raster des verwendeten Launchers ab.

## Wichtig vor dem Upload

Den bisherigen Repository-Inhalt vollständig ersetzen, damit die entfernten Parallelressourcen `widget_weather.xml` und `weather_widget_info.xml` nicht zurückbleiben. Der versteckte Ordner `.github` muss mit hochgeladen werden.

## Build in GitHub

Nach dem Upload auf `main` startet **Wetter-WE 1.3 APK** automatisch. Bei Erfolg liegt unter **Artifacts** die Datei `Wetter-WE-1.3-APK`.

## Installation

Nach dem Update das alte Widget einmal vom Homescreen entfernen und neu hinzufügen. Dadurch übernimmt der Launcher die neue große Zielgröße. Falls Android wegen einer abweichenden Signatur kein Update zulässt, muss die frühere Testversion einmal deinstalliert werden.

## Sicherheitshinweis

Der enthaltene Schlüssel ist ausschließlich ein Testschlüssel und darf nicht für eine produktiv verteilte App verwendet werden.
