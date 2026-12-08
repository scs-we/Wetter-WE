# Prüfbericht Wetter-WE 1.9

## Referenzvergleich

| Merkmal | Original 1.5 | Original 1.8 | Quelle 1.9 |
|---|---:|---:|---:|
| Paket | com.softstar.wetterwe | com.softstar.wetterwe | com.softstar.wetterwe |
| versionCode | 15 | 18 | 19 |
| aktuelle Temperatur | 36 sp | 52 sp | 52 sp |
| Stunden-Uhrzeiten | 17 sp | 32 sp | 32 sp |
| Stunden-Temperaturen | 23 sp | 42 sp | 42 sp |
| Tages-Max/Min | 17 sp | 34 sp | 34 sp |
| Tages-Detailblock | 15 sp | 30 sp | 30 sp |
| max. Detailzeilen | 3 | 4 | 4 |
| zusätzlicher Zeilenabstand | 3 dp | 6 dp | 6 dp |

SHA-256 der gelieferten Referenzen:

- `Wetter-WE-1.5.apk`: `060cae10684a00ffa50e56c08c9eae56f4f76333232081f0801656e27ae2fa9b`
- `Wetter-WE-1.8.apk`: `dcfa394087bca071199cd79a657fe39a30d5421301ffd9ff9d424af68ea9ca54`

Der ZIP-Inhaltsvergleich ergab exakt zwei geänderte Einträge zwischen 1.5 und 1.8: `AndroidManifest.xml` und `res/layout/widget_wetter.xml`. `classes.dex`, `classes2.dex` und sämtliche Wettergrafiken waren bytegleich.

## Abgrenzung der 1.9-Änderung

Die globale, bisherige Methode `WeatherText.icon(...)` wurde nicht verändert. Neu ist `WeatherText.detailIcon(...)`; sie wird genau einmal aufgerufen, in der Symbolzeile von `WetterWidgetProvider.detailLine(...)`. Damit bleiben App-Oberfläche, gespeicherte Werte, Datenabruf, Zeit-/Temperaturauswahl und PNG-Zuordnung unverändert.

## Signatur und Updatefähigkeit

Der Projekt-Keystore besitzt den Alias `wetter-we-test` und den Zertifikat-Fingerabdruck:

`B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

Dieser Fingerabdruck entspricht der gelieferten Original-APK 1.8. Paketname bleibt gleich, der Versionscode steigt von 18 auf 19. Der erwartete Updatepfad ist damit korrekt konfiguriert; die abschließende Bestätigung erfordert eine tatsächlich gebaute APK und `apksigner verify`.

## Offene Prüfung

Mangels lokal installiertem Android SDK/Gradle wurde in dieser Umgebung keine neue APK erzeugt. Der enthaltene GitHub-Workflow führt den regulären Java-/Gradle-Build und anschließend die verbindlichen Signatur-, Paket- und Versionsprüfungen aus.
