# Wetter-WE 1.2 – großes Tablet-Widget

Wetter-WE 1.2 behält die funktionierende Open-Meteo-Wetterabfrage und die bestehende App bei und gestaltet das Homescreen-Widget für ein 15,6-Zoll-Tablet im Querformat neu.

## Neues Widget

- leuchtend blauer, abgerundeter Hintergrund
- große, automatisch laufende Uhrzeit und deutsches Datum
- deutlich sichtbarer Ort, aktuelle Temperatur, Wetterlage, gefühlte Temperatur und Wind
- acht eigene, transparente Wetterillustrationen für Sonne, Wolken, Nebel, Regen, Schauer, Schnee und Gewitter
- fünf aufeinanderfolgende Stunden mit Uhrzeit, Wettergrafik und Temperatur
- fünf Tage mit deutschem Tagesnamen, Wettergrafik, Höchst- und Tiefsttemperatur
- letzter erfolgreicher Wetterstand bleibt bei einem Netzwerkfehler sichtbar
- Antippen des Widgets öffnet weiterhin die App

Eine Designvorschau liegt als `WIDGET-VORSCHAU.png` bei.

## Bewusst unverändert

`MainActivity.java`, `WeatherClient.java`, `WeatherData.java`, `WeatherText.java`, `activity_main.xml` und `AndroidManifest.xml` entsprechen dem gelieferten, funktionierenden Stand. Die Open-Meteo-Endpunkte und die Ortssuche wurden nicht ausgetauscht.

## GitHub Actions

Ein Push auf `main` startet den Workflow **Wetter-WE 1.2 APK**. Er prüft zuerst die Projektstruktur und baut anschließend mit Java 17, Gradle 8.13, Android SDK 35 und Build Tools 35.0.0. Das Ergebnis wird als Artifact **Wetter-WE-1.2-APK** bereitgestellt.

## Installation

Nach der Installation der neuen APK das bestehende Widget am besten einmal vom Homescreen entfernen und neu hinzufügen. Dadurch übernimmt der Launcher die neue große Zielgröße von 8 × 5 Zellen. Das Widget kann anschließend an den verfügbaren Querformat-Platz angepasst werden.

## Sicherheitshinweis

Der enthaltene Schlüssel ist ausschließlich ein privater Testschlüssel. Er darf nicht für eine produktiv verteilte App verwendet werden.
