# Prüfbericht Wetter-WE 1.5

Die Version übernimmt die einfache, funktionierende RemoteViews-Struktur der stabilen Linie und ergänzt die Detailwerte ohne die 180-View-Struktur der fehlerhaften Version 1.3.

| Merkmal | Version 1.2 (APK) | Version 1.3 (APK) | Version 1.5 (Quelle) |
|---|---:|---:|---:|
| Views im Widget | 67 | 180 | 64 |
| LinearLayout | 22 | 49 | 19 |
| TextView | 32 | 68 | 32 |
| ImageView | 11 | 31 | 11 |
| TextClock | 2 | 1 | 2 |
| nicht sichere Klassen | 0 | 31 | 0 |
| Verschachtelung | 4 | 6 | 5 |
| Detailpunkte je Tag | 0 | 4 | 4 |

Der entscheidende Unterschied: In 1.5 enthält jede Tageskarte nur ein gemeinsames dreizeiliges Detailfeld für Uhrzeiten, Wettersymbole und Temperaturen. Dadurch entstehen nicht 60 zusätzliche Einzel-Views.
