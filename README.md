# Wetter-WE 2.0 – Niederschlagsintensität und ruhiger Widget-Hintergrund

Dieses Projekt ist die updatefähige Quellfassung von Wetter-WE 2.0. Es baut regulär aus Java/XML/PNG-Quellen; keine APK wurde nachträglich verändert.

## Sichtbare Änderungen

- Regen: dunkle Wolke mit kräftig blauen Tropfen in **exakt 1, 2 oder 3 Reihen**.
- Schnee: helle weiße Wolke mit klaren, blau konturierten weißen Flocken in **exakt 1, 2 oder 3 Reihen**.
- Die sechs Grafiken werden in der App, im aktuellen Widget-Wetter, in den fünf Stundenkarten, in den Tageskarten und in den kleinen 06/12/18/00-Verlaufssymbolen verwendet.
- Der Widget-Hintergrund behält den bisherigen dunklen Blauton der linken Seite. Der frühere starke Verlauf ins Hellblaue wurde auf eine sehr dezente Abstufung `#052A5A` → `#062D5E` → `#073162` reduziert.
- Proportionen und Schriftgrößen entsprechen der funktionierenden 1.8-Linie. Die Detailverläufe bleiben innerhalb derselben Tageskartenfläche.

## Niederschlagsdaten und Zuordnung

Die Open-Meteo-Abfrage fordert zusätzlich an:

- aktuell: `rain`, `snowfall` und `interval`
- stündlich: `rain`, `snowfall`

Aktuelle Summen werden über `interval` auf eine Stundenrate normalisiert. Tageskarten verwenden die höchste stündliche Rate des jeweiligen Tages. Falls eine Menge fehlt oder 0 ist, dient der WMO-Wettercode als nachvollziehbarer Fallback.

| Symbolstufe | Regen (mm/h) | Schnee (cm/h) | Darstellung |
|---|---:|---:|---|
| leicht | unter 2,5 | unter 1,0 | 1 Reihe |
| mäßig | 2,5 bis unter 7,5 | 1,0 bis unter 3,0 | 2 Reihen |
| stark | ab 7,5 | ab 3,0 | 3 Reihen |

Gewitter behält bewusst das vorhandene Blitzsymbol, damit der Blitz nicht durch ein reines Regensymbol verdeckt wird. Alle anderen Wettersymbole bleiben unverändert.

## Widget-Sicherheit

Die kleinen 06/12/18/00-Symbole werden je Tageskarte in ein kompaktes 220×120-Pixel-Bitmap gerendert. Dadurch bleibt das RemoteViews-Layout bei **64 Views**, Tiefe 5 und ausschließlich unterstützten Klassen (`LinearLayout`, `TextView`, `ImageView`, `TextClock`). Es entsteht nicht wieder die problematische 180-View-Struktur.

## Updatefähigkeit

- Paket: `com.softstar.wetterwe`
- Version: `2.0` (`versionCode 20`, höher als 1.8/18)
- Signaturzertifikat: `B1:B2:3D:12:45:91:3B:F1:01:53:96:5E:D3:24:92:4E:C0:B3:D9:21:0C:0A:51:4F:AC:48:1F:BC:43:DB:35:4D`

Der enthaltene private Testschlüssel stimmt mit den geprüften APKs 1.2, 1.3, 1.5 und 1.8 überein. Das Repository muss privat bleiben.

## Regulärer Build

Der Workflow `.github/workflows/android.yml` verwendet Java 17, Gradle 8.11.1, Android Gradle Plugin 8.9.1 und Android SDK 35. Er führt Projekt- und Intensitätslogiktests aus, baut anschließend `:app:assembleDebug` und prüft die APK mit `apksigner` und `aapt2`.

1. Projektinhalt in das bestehende **private** Repository übernehmen.
2. GitHub Actions auf `main` ausführen lassen.
3. Nur bei vollständig grünem Lauf das Artefakt `Wetter-WE-2.0-APK` herunterladen.
4. Vor der Installation die bisherige 1.8 nicht deinstallieren; die 2.0 als Update installieren.
5. Danach das Geräteprotokoll in `TESTPROTOKOLL.md` abarbeiten.

## Vorschauen

- `WIDGET-VORSCHAU-2.0.png`: vollständiges Widget mit gleichmäßigem Hintergrund.
- `WETTERSYMBOLE-2.0-VORSCHAU.png`: sechs Intensitätssymbole in 256, 64, 32 und 24 Pixel.

Der vollständige lokale Prüfstatus steht in `BUILD-STATUS.txt` und `PRUEFBERICHT.md`.
