# Testprotokoll Wetter-WE 1.3

## Automatische Prüfungen

Ausgeführt am 8. Dezember 2026:

- `python3 tools/validate_project.py`: **erfolgreich**
  - 33 XML-Dateien geparst
  - 6 Java-Dateien geprüft
  - 66 Ressourcen und 89 IDs abgeglichen
- alle sechs Produktionsklassen mit Java 17 gegen lokale Android-/JSON-API-Stubs kompiliert: **erfolgreich**
  - `javac -Xlint:all -Werror -encoding UTF-8`
- Widget-Strukturtest: **erfolgreich**
  - zwei Bereiche mit Gewicht 25 und ein Bereich mit Gewicht 50
  - fünf Stundenkarten
  - fünf Tageskarten
  - vier Tagespunkte pro Karte, insgesamt 20
  - genau ein Widget-Provider, ein Widget-Layout und eine Widget-Konfiguration
- Widget-Logiktest: **7/7 erfolgreich**
  - 06-Uhr- und 24-Uhr-Zuordnung
  - „Heute“, „Morgen“ und deutscher Wochentag
  - Auswahl der aktuellen Stunde
  - kompaktes Temperaturformat
- Speichertest: **5/5 erfolgreich**
  - Rundlauf von 144 Stundenwerten, fünf Tageswerten, aktuellem Wettercode und Standortdaten
- Projekt-ZIP nach Erstellung mit `unzip -t` und SHA-256 geprüft

## Grenze der lokalen Build-Prüfung

In der Ausführungsumgebung sind Android SDK, AAPT2 und Gradle nicht installiert. Der Zugriff auf die offiziellen Binärarchive wurde mit HTTP 403 abgewiesen. Deshalb konnte lokal kein echtes APK erzeugt werden. Der enthaltene GitHub-Actions-Workflow führt den vollständigen Build mit Android SDK 35 und Gradle 8.13 aus und prüft danach Signatur und APK-Metadaten.

## Gerätetest nach dem GitHub-Build

1. APK auf dem Galaxy S24 und dem Cozyla installieren.
2. App öffnen und einen Ort suchen; aktuelles Wetter, Stunden- und 5-Tage-Liste prüfen.
3. Vorhandenes Homescreen-Widget entfernen und neu hinzufügen.
4. Cozyla ins Querformat bringen und das Widget auf die verfügbare Fläche vergrößern.
5. Sichtprüfung: ungefähr 25/25/50, alle fünf Tageskarten, je 06/12/18/24 Uhr, lesbare Symbole und Temperaturen.
6. Widget antippen; die App muss sich öffnen.
7. Nach mindestens 30 Minuten Aktualisierungszeit und „Stand … Uhr“ kontrollieren.
8. Netzwerk kurz deaktivieren; der letzte erfolgreiche Datenstand muss sichtbar bleiben.
