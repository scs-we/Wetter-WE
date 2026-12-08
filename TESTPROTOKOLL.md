# Testprotokoll Wetter-WE 1.9

## Erfolgreich geprüft

- XML-Syntax, Ressourcenverweise, Manifest-Komponenten und Java-Ressourcenverweise
- RemoteViews-Whitelist: ausschließlich `LinearLayout`, `TextView`, `ImageView`, `TextClock`
- Widget-Komplexität unverändert: 64 Views, maximale Verschachtelung 5
- exakte 1.8-Schriftwerte je konkreter View-ID
- fünf Detailfelder mit 30 sp, vier Maximalzeilen und 6 dp zusätzlichem Zeilenabstand
- `detailIcon` ist genau einmal und nur in `detailLine` eingebunden
- Sonne, heiter, Wolken, Nebel, Regen, Schnee und Gewitter sind vollständig abgedeckt
- globale Methode `WeatherText.icon` blieb unverändert
- Version 1.9 / versionCode 19 / Paket `com.softstar.wetterwe`
- Keystore-Alias, Kennwortkonfiguration und Zertifikat-Fingerabdruck
- Workflow enthält regulären Gradle-Build sowie harte Signatur-, Paket- und Versionsprüfung

## Im Build-Workflow zu prüfen

- vollständige Kompilierung gegen Android SDK 35
- APK-Signatur mit `apksigner verify --verbose --print-certs`
- Zertifikat SHA-256 entspricht der Original-APK 1.8
- `aapt2 dump badging` meldet Paket `com.softstar.wetterwe`, versionCode 19, versionName 1.9

## Auf dem Cozyla zu prüfen

- direkte Installation über die funktionierende Originalversion 1.8 ohne Deinstallation
- App startet und behält Ort/Einstellungen
- Widget zeigt aktuelle Wetterwerte und aktualisiert weiter
- nur der untere Tagesverlauf zeigt die neue Wolken-Symbolfamilie
- keine Zeilenumbrüche oder Verschiebungen in den fünf Tageskarten
