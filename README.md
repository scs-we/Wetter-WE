# Wetter-WE 1.9 – funktionierende 1.8-Basis mit einheitlichem Tagesverlauf

Dieses Projekt rekonstruiert den nachweislich funktionierenden Stand **1.8** aus dem Quellstand 1.5 und ändert ausschließlich die Symbolausgabe in der untersten Detailzeile der fünf Tageskarten.

## Unverändert aus der funktionierenden Version 1.8

- Paket: `com.softstar.wetterwe`
- gesamte Wetterabfrage, Speicherung, Aktualisierung und Widget-Logik
- Widget-Aufteilung: 22 % Kopf, 25 % Stunden, 53 % Tage
- aktuelle Temperatur: 52 sp
- Stundenkarten: Uhrzeit 32 sp, Temperatur 42 sp
- Tageskarten: Maximum/Minimum 34 sp, Detailblock 30 sp
- Detailblock: maximal vier Zeilen, 6 dp zusätzlicher Zeilenabstand
- sämtliche PNG-Wettergrafiken und ihre Größen

Die Werte wurden nicht geschätzt, sondern durch einen Attributvergleich der kompilierten Layouts aus den gelieferten Original-APKs 1.5 und 1.8 ermittelt. Zwischen diesen beiden APKs waren nur Manifest und `widget_wetter.xml` verschieden; beide DEX-Dateien und sämtliche Wettergrafiken waren bytegleich.

## Einzige funktionale Änderung in 1.9

Nur `WetterWidgetProvider.detailLine(...)` verwendet jetzt die neue, getrennte Zuordnung `WeatherText.detailIcon(...)`:

- klar: `☀`
- heiter/leicht bewölkt: `🌤`
- bewölkt: `☁`
- Nebel: `🌫`
- Regen/Schauer: `🌧`
- Schnee/Schneeschauer: `🌨`
- Gewitter: `⛈`

Die bisherige Methode `WeatherText.icon(...)` bleibt unverändert und wird weiterhin von der App-Oberfläche und dem Datenspeicher benutzt. Dadurch ist die Änderung ausdrücklich auf den unteren Tagesverlauf des Widgets begrenzt.

## Version und Updatepfad

- Version: **1.9**
- `versionCode`: **19**
- Paketname: `com.softstar.wetterwe`
- Signaturschlüssel: derselbe Schlüssel wie bei der gelieferten Original-APK 1.8
- Zertifikat SHA-256: `B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

Damit ist der erzeugte Build für ein direktes Update über 1.8 ausgelegt. Eine APK gilt erst nach erfolgreichem Gradle-Build und den Signatur-/Paketprüfungen im Workflow als freigegeben.

## Build

Der Workflow `.github/workflows/android.yml` baut regulär aus dem Java-Quellcode mit Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Anschließend prüft er Signaturzertifikat, Paketname, Versionscode und Versionsname.

Lokal vorprüfen:

```bash
python3 tools/validate_project.py
```

Vollständig bauen:

```bash
gradle :app:clean :app:assembleDebug --stacktrace --warning-mode all
```

Der geprüfte Workflow veröffentlicht das Artefakt `Wetter-WE-1.9-APK`.
