# Testprotokoll Wetter-WE 1.2

## Erfolgreich ausgeführte automatische Prüfungen

- 18 Android-XML-Dateien einschließlich Manifest erfolgreich geparst
- 6 Java-Quelldateien, genau ein Paket `com.softstar.wetterwe`
- 68 Android-Ressourcen und 54 IDs projektweit abgeglichen
- keine fehlenden Java-, Layout-, String-, Farb-, Drawable- oder Widget-Info-Referenzen
- genau ein Widget-Layout und genau eine Widget-Konfiguration
- 8 Wetterillustrationen: jeweils 256 × 256 px, RGBA und transparenter Hintergrund
- geänderte Java-Quellen mit Java 17 und `-Xlint:all` gegen Android-API-Stubs kompiliert
- Speichertest: genau fünf Stunden- und fünf Tageswerte werden vollständig persistiert
- Zuordnungstest: Open-Meteo-Wettercodes wählen die vorgesehenen Wettergrafiken
- Datumstest: `Heute`, `Morgen` und deutsche Wochentage werden korrekt gebildet
- GitHub-Actions-YAML erfolgreich geparst; Build-Job vorhanden
- Test-Signaturschlüssel als `PrivateKeyEntry` geprüft
- unveränderte Wetterpipeline per Dateivergleich bestätigt

Ausführen der Projektprüfung:

```bash
python3 tools/validate_project.py
```

## Grenze der lokalen Prüfung

In der Ausführungsumgebung waren Gradle und Android SDK nicht vorinstalliert; externe Downloads der Binärpakete wurden vom Sandbox-Netzwerk mit HTTP 403 blockiert. Ein vollständiger lokaler APK-Build konnte deshalb nicht ausgeführt werden. Der enthaltene GitHub-Actions-Workflow installiert die festgelegten Werkzeuge und führt `:app:clean :app:assembleDebug`, `apksigner` und `aapt2` aus.

## Gerätetest nach erfolgreichem GitHub-Build

1. APK auf dem Zielgerät installieren.
2. App öffnen, Ort suchen und aktuelle Daten, Stunden- und 5-Tage-Liste prüfen.
3. Altes Widget entfernen und das neue Widget in 8 × 5 Zellen hinzufügen.
4. Uhrzeit, deutsches Datum, Ort, aktuelle Wettergrafik und Temperatur prüfen.
5. Alle fünf Stundenkarten und alle fünf Tageskarten prüfen.
6. Widget antippen; die App muss sich öffnen.
7. WLAN/Mobilfunk kurz deaktivieren; der zuletzt gespeicherte Stand muss sichtbar bleiben.
