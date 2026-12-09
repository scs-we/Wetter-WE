# Prüfbericht Wetter-WE 1.9

## Umfang

Die Änderung ist auf den unteren Tagesverlauf des Widgets begrenzt. Wetterabruf, Speicherung, Ortssuche, Aktualisierung und die großen Wetteranzeigen wurden nicht funktional geändert.

## Umsetzung

Der bisherige Text enthielt plattformabhängige Wetterglyphen. Version 1.9 zeichnet stattdessen je Tageskarte eine transparente Leiste aus vier vorhandenen PNG-Ressourcen und setzt sie in ein `ImageView`. Zeit- und Temperaturzeile bleiben Text. Damit erscheinen oben und unten dieselben Wetterfamilien, ohne kompilierten APK-Code zu bearbeiten.

Die fünf Detailbereiche bestehen jeweils aus genau drei Zeilen. Das gesamte Widget bleibt mit 79 Views unter der festgelegten Grenze von 80 und mit Tiefe 6 innerhalb der festgelegten RemoteViews-Grenze.

## Abgrenzung Regen / Schnee

Die vorhandene Regengrafik hat eine dunkle graue Wolke und kräftig blaue Tropfen. Die Schneegrafik hat eine weiße Wolke und weiße Schneeflocken. Bei einer Skalierung auf 64 × 64 Pixel wurden 869 blaue Regenpixel, 365 weiße Schneepixel und 1.469 deutlich verschiedene Pixel zwischen beiden Symbolen gemessen.

## Updatepfad

Der enthaltene Keystore und die Original-APK 1.8 besitzen denselben SHA-256-Zertifikatsfingerabdruck. Paketname und Signaturschlüssel bleiben gleich; die neue Version verwendet versionCode 19. Die tatsächliche Updateinstallation muss mit der vom grünen GitHub-Workflow erzeugten APK auf dem Gerät getestet werden.
