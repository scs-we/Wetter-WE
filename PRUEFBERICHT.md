# Prüfbericht Wetter-WE 1.2

## Konsistenzkorrekturen

1. Die veralteten Parallelressourcen `widget_weather.xml` und `weather_widget_info.xml` wurden entfernt.
2. Es verbleiben genau ein Widget-Provider, ein Widget-Layout und eine Widget-Konfiguration.
3. `WeatherStore` speichert die fünf unmittelbar folgenden Stunden und fünf Prognosetage zusätzlich zum aktuellen Wetter.
4. `WetterWidgetProvider` bindet diese Werte an die große Tablet-Ansicht und ordnet Wettercodes den neuen Illustrationen zu.
5. Uhrzeit und Datum laufen im Widget über `TextClock`, unabhängig vom 30-Minuten-Wetterintervall.
6. Versionsnummer, Workflow und Artifact-Name wurden konsistent auf 1.2 / versionCode 12 angehoben.
7. Prüfer und Dokumentation berücksichtigen jetzt auch binäre Android-Ressourcen.
8. Signaturdokumentation und Zertifikatfingerabdruck wurden mit der tatsächlich eingebundenen JKS-Datei abgeglichen.

## Schutz der funktionierenden Bestandteile

Per bytegenauem Vergleich mit dem gelieferten ZIP unverändert geblieben:

- `MainActivity.java`
- `WeatherClient.java`
- `WeatherData.java`
- `WeatherText.java`
- `activity_main.xml`
- `AndroidManifest.xml`

Damit bleiben Ortssuche, Open-Meteo-Abfrage, App-Ansicht und Manifest-Verknüpfung erhalten.

## Prüfergebnis

Die statische Projektprüfung, XML-Prüfung, Java-Syntaxkompilierung der geänderten Daten-/Widget-Schicht, Persistenztests, Wettercode-Zuordnung, deutsche Tagesnamen, Bildressourcen, Workflow-YAML und Test-Signaturschlüssel wurden erfolgreich geprüft. Die verbleibende reale APK-Erstellung ist im GitHub-Actions-Workflow automatisiert; lokal war sie wegen gesperrter Binärdownloads nicht möglich.
