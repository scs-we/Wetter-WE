# Prüfbericht Wetter-WE 2.0

## Ergebnis

Das Quellprojekt ist intern konsistent und für den regulären GitHub-Actions-Build vorbereitet. Ein vollständiger Android-Build und ein Gerätetest konnten in dieser Umgebung nicht durchgeführt werden; deshalb wird bewusst keine unbestätigte APK geliefert.

## Abgleich mit der funktionierenden Basis

| Merkmal | APK 1.8 | Quelle 2.0 |
|---|---:|---:|
| Paket | `com.softstar.wetterwe` | unverändert |
| versionCode | 18 | 20 |
| Zertifikat SHA-256 | `B1:B2:…:35:4D` | Keystore identisch |
| Widget-Views | 64 | 64 |
| Widget-Tiefe | 5 | 5 |
| erlaubte Klassen | 4/4 | 4/4 |
| Kopf/Stunden/Tage | 22/25/53 % | unverändert |

Die in APK 1.8 vergrößerten Schriftwerte wurden aus dem kompilierten Layout abgeglichen und in die Quelle übernommen: aktuelle Temperatur 52sp, Stundenzeiten 32sp, Stundentemperaturen 42sp und Tagesbereiche 34sp.

## Datenfluss

1. Open-Meteo liefert Wettercode, Regen und Schneefall aktuell sowie stündlich.
2. Aktuelle Mengen werden anhand des gelieferten Intervalls auf eine Stundenrate normalisiert.
3. Für jede der 144 gespeicherten Stunden werden Regen- und Schneefallrate gemeinsam mit Zeit, Temperatur und Wettercode gespeichert.
4. Tageskarten erhalten den höchsten Stundenwert ihres Datums.
5. Die Icon-Zuordnung wählt zunächst Gewitter, dann Schnee/Regen und dessen Intensität; bei fehlenden Mengen greift der WMO-Code-Fallback.
6. Alte gespeicherte Daten ohne neue Mengen bleiben darstellbar, weil fehlende Listen als 0 gelesen und über den Wettercode zugeordnet werden.

## Tests

| Prüfung | Ergebnis |
|---|---|
| XML/Manifest/Ressourcen/IDs | bestanden |
| RemoteViews-Klassen/Komplexität | 64 Views, Tiefe 5, bestanden |
| Java-17-Kompilierung gegen API-Stubs | 8/8 Quellen bestanden |
| Intensitätsgrenzen | 13/13 bestanden |
| PNG-Abmessungen/Transparenz | 6/6 bestanden |
| exakt 1/2/3 Reihen | 6/6 automatisch erkannt |
| Regen/Schnee-Kontrast | bestanden |
| Hintergrund-Farbregression | bestanden |
| Keystore gegen APK 1.8 | identisch |
| vollständiger Gradle-Build | ausstehend |
| APK-Signatur/Badging 2.0 | ausstehend bis Build |
| Geräteupdate/Funktion | ausstehend |

## Verbleibendes Risiko

Die neue Detaildarstellung verwendet fünf kleine Bitmaps in RemoteViews. Die View-Anzahl bleibt unverändert und das Rohbitmapbudget liegt unter der üblichen Binder-Größenordnung, dennoch muss die konkrete Launcher-/Cozyla-Kombination per Gerätetest bestätigt werden. Der Workflow prüft Kompilierung, Signatur und Paketdaten; das Geräteprotokoll prüft zusätzlich App-Start, Widget-Start, Ortsspeicherung und automatische Aktualisierung.
