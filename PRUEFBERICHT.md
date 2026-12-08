# Prüfbericht Wetter-WE 1.1

## Ausgangsbefund

Der angelieferte Stand enthielt zwei konkurrierende Widget-Layouts und zwei Provider-XML-Dateien. Das Manifest verwendete nur die ältere, kompakte Variante. Außerdem speicherte `WeatherStore` ausschließlich das aktuelle Wetter; Stunden- und Tageswerte standen dem Widget deshalb nach Prozessende nicht zur Verfügung.

## Umgesetzte Korrektur

- `WeatherClient`, `WeatherData`, `MainActivity` und die vorhandene Open-Meteo-Abfrage blieben funktional unverändert.
- `WeatherStore` persistiert zusätzlich bis zu 24 Stundenwerte und fünf Tageswerte.
- `WetterWidgetProvider` bindet aktuelles Wetter, die nächsten fünf Stunden und alle fünf Tagesprognosen.
- `widget_wetter.xml` ist das einzige Widget-Layout und enthält alle vom Provider verwendeten IDs.
- `wetter_widget_info.xml` ist die einzige Provider-Konfiguration und fordert die für die Prognosen nötige Widget-Höhe an.
- Die widersprüchlichen Altdateien `widget_weather.xml` und `weather_widget_info.xml` wurden entfernt.
- Die App-Version bleibt konsistent auf 1.1; der Workflow nutzt das zu AGP 8.9.1 passende Gradle 8.11.1 und führt zusätzlich Android Lint aus.

## Prüfstatus

Die Ergebnisse der abschließenden lokalen Prüfungen stehen in `PRUEFNACHWEIS.txt`. Der GitHub-Actions-Workflow reproduziert die Strukturprüfung, Android-Lint-Prüfung, APK-Erstellung und APK-Verifikation auf `ubuntu-latest`.
