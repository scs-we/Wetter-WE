# Prüfbericht Wetter-WE 2.1

## Ergebnis

| Prüfung | Ergebnis |
|---|---:|
| Projektstruktur | bestanden |
| Java-Quellen | 9/9 gegen API-Schnittstellenstubs kompiliert |
| Intensitäts-/Grenzwerttests | 13/13 bestanden |
| direkte Symbolzuordnung | 10/10 bestanden |
| Regen-/Schnee-PNGs | 6/6 vorhanden, verschieden und mit 1/2/3 Reihen |
| Widget-Views | 64 |
| Verschachtelung | 5 |
| nicht RemoteViews-sichere Klassen | 0 |
| Detailbitmap-Budget | ca. 825 KiB für fünf Karten |
| vollständiger Android-Build | ausstehend |

## Unterer 5-Tage-Detailverlauf

Für jeden Tag werden 06, 12 und 18 Uhr sowie 00 Uhr des Folgetages aus den stündlichen Open-Meteo-Daten gesucht. Temperatur, Wettercode, `rain` und `snowfall` werden punktgenau an `DailyDetailRenderer` übergeben. Jeder Punkt ruft denselben `WeatherIconMapper` wie die übrigen Widget-Bereiche auf. Damit werden auch die vier kleinen Symbole anhand der tatsächlichen Intensität auf Regen/Schnee mit 1, 2 oder 3 Reihen abgebildet.

Der Detailbitmap-Bereich wurde von 240 × 144 auf 240 × 176 px erhöht. Zeiten verwenden bevorzugt 32 px, Temperaturen 34 px. Transparente Außenränder der Grafiken werden nur in diesem Detailbereich entfernt; die sichtbare Grafik darf höchstens 58 px einer 60-px-Spalte belegen. Texte werden bei langen negativen Temperaturen automatisch auf die Spaltenbreite eingepasst.

## Hintergrund

Der Farbverlauf bleibt mit nur kleinen Differenzen zwischen Anfang, Mitte und Ende nahezu gleichmäßig. Die Helligkeit wurde im HSL-Farbraum angehoben, während der vorhandene blau-graue Farbton erhalten bleibt: `#0A3670`, `#0B3974`, `#0C3E78`.

## Update und Signierung

`versionCode` wurde von 20 auf 21 erhöht; Paketname und Schlüssel blieben unverändert. Der SHA-256-Fingerabdruck des Quellschlüssels und der bereitgestellten Wetter-WE-2.0-APK ist identisch:

`B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

## Einschränkung

Eine APK wurde lokal nicht erzeugt. Die Umgebung enthält weder Gradle noch Android SDK; Downloads von Gradle und den Android Command-line Tools wurden ausdrücklich von der Sandbox blockiert. Der korrigierte GitHub-Workflow installiert Pillow, baut mit SDK 35 und prüft die APK mit `apksigner` und `aapt2`.
