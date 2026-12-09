# Prüfbericht Wetter-WE 2.0 – korrigierte Fassung

## Ergebnis

| Prüfung | Ergebnis |
|---|---:|
| Java-Quellen | 9/9 gegen API-Stubs kompiliert |
| Intensitäts-/Grenzwerttests | 13/13 bestanden |
| neue Regen-/Schnee-PNGs | 6/6 vorhanden und verschieden |
| automatisch erkannte Niederschlagsreihen | 1/2/3 je Wetterart korrekt |
| Widget-Views | 64 |
| Verschachtelung | 5 |
| nicht RemoteViews-sichere Klassen | 0 |
| Detailbitmap-Budget | ca. 675 KiB |

## Darstellungspfad

Die Zuordnung erfolgt nicht nur anhand der WMO-Wetterlage. `WeatherClient` ruft die tatsächlichen Mengen `rain` und `snowfall` ab. `WeatherIconMapper` wählt daraus eine der sechs Intensitätsgrafiken. Dieselbe Zuordnung wird für das aktuelle Wetter, die fünf Stundenkarten, die Tagesgrafik (Tagesmaximum) und jeden 06/12/18/00-Uhr-Punkt verwendet.

Die untere Fünf-Tage-Vorschau rendert vier echte PNG-Grafiken pro Tageskarte in ein kompaktes Bitmap. Dadurch bleiben die bisherigen Kartenproportionen und die Gesamtzahl von 64 RemoteViews erhalten, während die Symbole wieder deutlich größer erscheinen.

## Hintergrund

Der vorherige fast gleichmäßige 2.0-Ton `#052A5A` / `#062D5E` / `#073162` wurde je Kanal nur um drei Schritte angehoben. Der blau-graue Charakter und die sehr geringe horizontale Abstufung bleiben erhalten.

## Signierung

Der SHA-256-Fingerabdruck des enthaltenen Testzertifikats lautet:
`B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

Dieser Fingerabdruck wurde direkt aus dem APK-Signing-Block der bereitgestellten Wetter-WE 1.8 bestätigt.
