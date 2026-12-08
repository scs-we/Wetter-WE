# Wetter-WE 1.1

Android-Wetter-App mit Homescreen-Widget und Wetterdaten von Open-Meteo.

## Funktionsumfang

- unveränderte Ortssuche und Open-Meteo-Abfrage der vorhandenen App
- aktuelles Wetter in App und Widget
- 24-Stunden-Verlauf und 5-Tage-Vorschau in der App
- fünf direkt aufeinanderfolgende Stunden und die vollständige 5-Tage-Vorschau im Widget
- persistente Widget-Daten: Der letzte erfolgreiche Stand bleibt bei Netzwerkfehlern sichtbar
- automatische Widget-Aktualisierung alle 30 Minuten; Antippen öffnet die App

## Konsistenter Projektstand

Es gibt genau ein Java-Paket (`com.softstar.wetterwe`), einen Widget-Provider, ein Widget-Layout (`widget_wetter.xml`) und eine Provider-Konfiguration (`wetter_widget_info.xml`). Die alten parallelen Dateien `widget_weather.xml` und `weather_widget_info.xml` wurden entfernt.

## Lokale Vorprüfung

```bash
python3 tools/validate_project.py
```

## Build in GitHub Actions

Nach einem Push auf `main` startet **Wetter-WE 1.1 APK**. Der Workflow führt Projektprüfung, Android Lint und Debug-Build aus, prüft die APK-Signatur sowie das APK-Metadatenformat und veröffentlicht das Artefakt `Wetter-WE-1.1-APK`.

## Installation

Falls Android eine Aktualisierung wegen einer abweichenden Signatur ablehnt, die ältere Testversion einmal deinstallieren. Version 1.1 verwendet weiterhin den im Projekt enthaltenen stabilen Testschlüssel.

> Der Schlüssel in `signing/wetter-we-test.jks` ist ausschließlich für Tests bestimmt und darf nicht für eine produktiv verteilte App verwendet werden.
