# Testprotokoll Wetter-WE 1.9

## Erfolgreich geprüft

- XML-Syntax, Ressourcenverweise, Manifest-Komponenten und Java-Ressourcenverweise
- genau ein Widget-Layout, eine Widget-Konfiguration und ein Widget-Provider
- RemoteViews-Whitelist: nur LinearLayout, TextView, ImageView und TextClock
- Widget-Komplexität: 79 Views, maximale Verschachtelung 6
- Versionsdaten 1.9 / versionCode 19
- Paketname `com.softstar.wetterwe`
- Java-17-Kompilierung der geänderten Provider-Logik gegen Schnittstellenstubs
- korrekte PNG-Zuordnung für 16 Wettercodes aus allen Wetterfamilien
- Tagespunkte 06, 12, 18 und 00 Uhr; 00 Uhr stammt korrekt aus dem Folgetag
- alle acht PNG-Dateien bytegleich mit Quellbasis und gelieferter APK 1.8
- skaliertes 64-Pixel-Symbol: Regen enthält deutlich blaue Tropfen; Schnee enthält deutlich weiße Flocken
- skaliertes 64-Pixel-Symbol: Gewitter enthält gelben Blitz; Sonne bleibt leuchtend gelb
- Regen und Schnee unterscheiden sich bei 64 Pixeln in 1.469 deutlich abweichenden Pixeln
- Zertifikat SHA-256: `B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`
- Vorschau 1600 × 900 erfolgreich gerendert

## Im GitHub-Workflow zu prüfen

- vollständiger Android-Gradle-Build gegen SDK 35
- APK-ZIP-Integrität
- APK-v2-Signatur und Zertifikatsfingerabdruck
- Paketname, versionCode 19, versionName 1.9, App-Label und Startaktivität

## Noch geräteabhängig

- direkte Installation über die funktionierende Version 1.8
- Start der App und Anzeige gespeicherter Ortsdaten
- Widget-Anzeige im Cozyla-Launcher
- automatische Aktualisierung nach mindestens 30 Minuten
- Verhalten nach Neustart und längerer Offline-Phase
