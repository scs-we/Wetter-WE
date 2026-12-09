# Wetter-WE 1.9 – Einheitliche Wettergrafiken im Tagesverlauf

Version 1.9 setzt den vereinbarten Feinschliff **im Java-Quellcode und im regulären Android-Projekt** um. Die kleinen Symbole im unteren Tagesverlauf verwenden jetzt dieselben acht PNG-Wettergrafiken wie die großen Anzeigen oben.

## Gezielte Änderung

Für 06, 12, 18 und 00 Uhr wird pro Tageskarte eine kleine PNG-Leiste erzeugt:

- sonnig: leuchtend gelbe Sonne mit Strahlen
- heiter: Sonne hinter heller Wolke
- bewölkt: graue Wolken
- Regen/Nieselregen: dunkle graue Wolke mit kräftig blauen Tropfen
- Schauer: Sonne bzw. Wolke mit blauen Tropfen
- Schnee/Schneeschauer: weiße Wolke mit klaren Schneeflocken
- Gewitter: dunkle Wolke, gelber Blitz und Regen
- Nebel: helle Wolke mit Nebellinien

Regen und Schnee bleiben auch in 64 × 64 Pixel großen Einzelsymbolen deutlich verschieden. Es werden keine Emoji- oder Schriftzeichen mehr für diesen unteren Symbolbereich verwendet.

## Unverändert

- Paketname `com.softstar.wetterwe`
- Ortssuche, Open-Meteo-Wetterabruf, Datenspeicherung und Widget-Aktualisierung
- alle acht PNG-Wettergrafiken (bytegleich mit der gelieferten Version 1.8)
- Signaturschlüssel und damit vorgesehene direkte Updatefähigkeit über 1.8
- bewährte Schriftgrößen und Proportionen aus 1.8

## Technische Umsetzung

Jede Tageskarte behält den kompakten Aufbau. Der frühere dreizeilige Textbereich wurde durch einen RemoteViews-sicheren Block aus Zeitzeile, einer dynamisch erzeugten PNG-Leiste und Temperaturzeile ersetzt. Das Widget umfasst 79 Views bei maximaler Tiefe 6 und verwendet nur `LinearLayout`, `TextView`, `ImageView` und `TextClock`.

Version: **1.9**, `versionCode 19`.

## Vorschau

`WIDGET-VORSCHAU-1.9.png` zeigt alle wichtigen Fälle, darunter Regen, Schnee und Gewitter im unteren Tagesverlauf.

## Regulärer Build

Der Workflow `.github/workflows/android.yml` baut mit Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Er prüft anschließend ZIP-Integrität, APK-Signatur, Zertifikatsfingerabdruck, Paketname, Versionsdaten, App-Label und Startaktivität und veröffentlicht das Artefakt `Wetter-WE-1.9-APK`.
