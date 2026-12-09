# Wetter-WE 2.1 – gezielte Lesbarkeitskorrektur

Diese Fassung baut auf dem zuletzt getesteten Wetter-WE-2.0-Quellstand auf. Geändert wurden ausschließlich der Grundhintergrund, die vier Detailpunkte je Tageskarte und die für ein echtes Update nötige Versionsnummer. Ortssuche, Open-Meteo-Abfrage, Datenspeicherung, Widget-Aktualisierung und die übrigen Layoutbereiche bleiben unverändert.

## Sichtbare Änderungen

- Der fast gleichmäßige blau-graue Grundhintergrund behält Farbton und geringe horizontale Abstufung, ist aber klarer wahrnehmbar aufgehellt: `#0A3670` → `#0B3974` → `#0C3E78`.
- Nur im unteren Tagesverlauf für 06 / 12 / 18 / 00 Uhr wurden Uhrzeiten und Temperaturen vergrößert.
- Nur dort wird transparente PNG-Randfläche beim Zeichnen entfernt. Dadurch erscheinen die vier Wettersymbole sichtbar größer, ohne die Symbole im Kopf, Stundenverlauf oder in der Tageszusammenfassung zu verändern.
- Jede Tageskarte bleibt ein einzelnes RemoteViews-sicheres Detailbild. Vier Spalten zu je 60 px, maximal 58 px Symbolbreite und getrennte vertikale Text-/Symbolbänder verhindern Überlappungen.

## Niederschlagsintensität in genau diesen vier Symbolen

`WetterWidgetProvider` übergibt für jeden der vier Zeitpunkte den tatsächlichen stündlichen Open-Meteo-Wert `rain` und `snowfall` an `DailyDetailRenderer`. Dieser ruft für jeden Punkt `WeatherIconMapper` auf. Damit gelten auch unten:

| Niederschlag | 1 Reihe | 2 Reihen | 3 Reihen |
|---|---:|---:|---:|
| Regen | unter 2,5 mm/h | 2,5 bis unter 7,5 mm/h | ab 7,5 mm/h |
| Schnee | unter 0,5 cm/h | 0,5 bis unter 1,5 cm/h | ab 1,5 cm/h |

Wenn keine positive Mengenangabe vorliegt, wird die abgestufte WMO-Wettercode-Intensität verwendet. Gewitter behalten das Blitzsymbol.

## Updatefähigkeit

- Paketname: `com.softstar.wetterwe` (unverändert)
- Version: `2.1`, `versionCode 21`
- Signierung: derselbe enthaltene Schlüssel wie bei der bereitgestellten und getesteten APK 2.0
- Widget-Intervall: 30 Minuten (unverändert)

Die aus diesem Projekt gebaute APK kann deshalb als Update über 2.0 installiert werden. Die bestehende App vorher nicht deinstallieren, damit Einstellungen erhalten bleiben.

## Vorschauen

- `WIDGET-VORSCHAU-2.1.png`: vollständiges Layout mit hellerem Hintergrund und vergrößertem unteren Tagesverlauf.
- `WETTERSYMBOLE-2.1-VORSCHAU.png`: sechs Regen-/Schneegrafiken mit 1, 2 und 3 Reihen.

## Build

Der Workflow verwendet Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Pillow wird vor den Bildprüfungen ausdrücklich installiert. Danach folgen Projekt-, Ressourcen-, Niederschlags- und Mapper-Tests, der APK-Build sowie `apksigner`- und `aapt2`-Prüfungen. Das Artefakt heißt `Wetter-WE-2.1-APK`.

Der vollständige lokale Android-Build konnte in der Bearbeitungsumgebung nicht ausgeführt werden, weil Gradle und Android SDK dort fehlen und die offiziellen Binärdownloads durch die Sandbox blockiert wurden. Alle ohne Android SDK möglichen Prüfungen sind in `TESTPROTOKOLL.md` und `BUILD-STATUS.txt` dokumentiert.
